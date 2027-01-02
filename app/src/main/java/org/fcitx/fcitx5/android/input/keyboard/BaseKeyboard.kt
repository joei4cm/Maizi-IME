/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2021-2025 Fcitx5 for Android Contributors
 */
package org.fcitx.fcitx5.android.input.keyboard

import android.content.Context
import android.graphics.Rect
import android.view.MotionEvent
import android.view.View
import androidx.annotation.CallSuper
import androidx.annotation.DrawableRes
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.children
import androidx.core.view.updateLayoutParams
import org.fcitx.fcitx5.android.core.FcitxKeyMapping
import org.fcitx.fcitx5.android.core.InputMethodEntry
import org.fcitx.fcitx5.android.core.KeyStates
import org.fcitx.fcitx5.android.core.KeySym
import org.fcitx.fcitx5.android.data.InputFeedbacks
import org.fcitx.fcitx5.android.data.prefs.AppPrefs
import org.fcitx.fcitx5.android.data.prefs.ManagedPreference
import org.fcitx.fcitx5.android.data.theme.Theme
import org.fcitx.fcitx5.android.input.keyboard.CustomGestureView.GestureType
import org.fcitx.fcitx5.android.input.keyboard.CustomGestureView.OnGestureListener
import org.fcitx.fcitx5.android.input.popup.PopupAction
import org.fcitx.fcitx5.android.input.popup.PopupActionListener
import splitties.dimensions.dp
import splitties.views.dsl.constraintlayout.above
import splitties.views.dsl.constraintlayout.below
import splitties.views.dsl.constraintlayout.bottomOfParent
import splitties.views.dsl.constraintlayout.centerHorizontally
import splitties.views.dsl.constraintlayout.centerVertically
import splitties.views.dsl.constraintlayout.constraintLayout
import splitties.views.dsl.constraintlayout.lParams
import splitties.views.dsl.constraintlayout.leftOfParent
import splitties.views.dsl.constraintlayout.leftToRightOf
import splitties.views.dsl.constraintlayout.rightOfParent
import splitties.views.dsl.constraintlayout.rightToLeftOf
import splitties.views.dsl.constraintlayout.topOfParent
import splitties.views.dsl.core.add
import kotlin.math.absoluteValue

abstract class BaseKeyboard(
    context: Context,
    protected val theme: Theme,
    private val keyLayout: List<List<KeyDef>>
) : ConstraintLayout(context) {

    var keyActionListener: KeyActionListener? = null

    /**
     * Soft-keyboard fly-text (Titan Elite–style up-swipe by column). Wired by [KeyboardWindow]
     * onto letter / T9 keys; null when the input view is detached.
     */
    var softFlyTextListener: OnGestureListener? = null

    private val prefs = AppPrefs.getInstance()

    private val popupOnKeyPress by prefs.keyboard.popupOnKeyPress
    private val expandKeypressArea by prefs.keyboard.expandKeypressArea
    private val swipeSymbolDirection by prefs.keyboard.swipeSymbolDirection

    private val spaceSwipeMoveCursor = prefs.keyboard.spaceSwipeMoveCursor
    private val spaceKeys = mutableListOf<KeyView>()
    private val spaceSwipeChangeListener = ManagedPreference.OnChangeListener<Boolean> { _, v ->
        spaceKeys.forEach {
            it.swipeEnabled = v
        }
    }

    private val hapticOnRepeat by prefs.keyboard.hapticOnRepeat

    var popupActionListener: PopupActionListener? = null

    private val selectionSwipeThreshold = dp(10f)
    private val inputSwipeThreshold = dp(36f)

    // a rather large threshold effectively disables swipe of the direction
    private val disabledSwipeThreshold = dp(800f)

    private val bounds = Rect()
    private val keyRows: List<ConstraintLayout>
    private val keyViews = mutableListOf<KeyView>()
    private var inputLocked = false

    /**
     * HashMap of [PointerId (Int)][MotionEvent.getPointerId] to [KeyView]
     */
    private val touchTarget = hashMapOf<Int, View>()

    init {
        isMotionEventSplittingEnabled = true
        SoftTouchOffset.load(context)
        keyRows = keyLayout.map { row ->
            val keyViews = row.map(::createKeyView)
            this.keyViews.addAll(keyViews)
            constraintLayout Row@{
                var totalWidth = 0f
                keyViews.forEachIndexed { index, view ->
                    add(view, lParams {
                        centerVertically()
                        if (index == 0) {
                            leftOfParent()
                            horizontalChainStyle = LayoutParams.CHAIN_PACKED
                        } else {
                            leftToRightOf(keyViews[index - 1])
                        }
                        if (index == keyViews.size - 1) {
                            rightOfParent()
                            // for RTL
                            horizontalChainStyle = LayoutParams.CHAIN_PACKED
                        } else {
                            rightToLeftOf(keyViews[index + 1])
                        }
                        val def = row[index]
                        matchConstraintPercentWidth = def.appearance.percentWidth
                    })
                    row[index].appearance.percentWidth.let {
                        // 0f means fill remaining space, thus does not need expanding
                        totalWidth += if (it != 0f) it else 1f
                    }
                }
                // Gboard-like: A-row is 9 equal letters centered under Q (side margins stay empty).
                // Growing A/L into those margins made edge faces ~1.5× wider than S…K and skewed
                // hit centers vs the glyph — a top source of soft mistypes without any swipe.
                // Only expand short non-letter rows (e.g. custom tool strips), never alphabet rows.
                val letterRow = row.any { it is AlphabetKey || it is AlphabetDigitKey }
                if (expandKeypressArea && totalWidth < 1f && !letterRow) {
                    val free = (1f - totalWidth) / 2f
                    keyViews.first().apply {
                        updateLayoutParams<LayoutParams> {
                            matchConstraintPercentWidth += free
                        }
                        layoutMarginLeft = free / (row.first().appearance.percentWidth + free)
                    }
                    keyViews.last().apply {
                        updateLayoutParams<LayoutParams> {
                            matchConstraintPercentWidth += free
                        }
                        layoutMarginRight = free / (row.last().appearance.percentWidth + free)
                    }
                }
            }
        }
        // Equal row bands for every keyboardHeightPercent — avoids QWERTY/T9 row skew when
        // taller T9 key chrome would otherwise steal height from unconstrained wrap rows.
        val rowPercent = 1f / keyRows.size
        keyRows.forEachIndexed { index, row ->
            add(row, lParams {
                height = 0 // MATCH_CONSTRAINT
                matchConstraintPercentHeight = rowPercent
                if (index == 0) topOfParent()
                else below(keyRows[index - 1])
                if (index == keyRows.size - 1) bottomOfParent()
                else above(keyRows[index + 1])
                centerHorizontally()
            })
        }
        spaceSwipeMoveCursor.registerOnChangeListener(spaceSwipeChangeListener)
    }

    private fun createKeyView(def: KeyDef): KeyView {
        return when (def.appearance) {
            is KeyDef.Appearance.T9 -> T9KeyView(context, theme, def.appearance)
            is KeyDef.Appearance.AltText -> AltTextKeyView(context, theme, def.appearance)
            is KeyDef.Appearance.ImageText -> ImageTextKeyView(context, theme, def.appearance)
            is KeyDef.Appearance.Text -> TextKeyView(context, theme, def.appearance)
            is KeyDef.Appearance.Image -> ImageKeyView(context, theme, def.appearance)
        }.apply {
            soundEffect = when (def) {
                is SpaceKey -> InputFeedbacks.SoundEffect.SpaceBar
                is MiniSpaceKey -> InputFeedbacks.SoundEffect.SpaceBar
                is BackspaceKey -> InputFeedbacks.SoundEffect.Delete
                is ReturnKey -> InputFeedbacks.SoundEffect.Return
                else -> InputFeedbacks.SoundEffect.Standard
            }
            if (def is SpaceKey) {
                spaceKeys.add(this)
                swipeEnabled = spaceSwipeMoveCursor.getValue()
                swipeRepeatEnabled = true
                swipeThresholdX = selectionSwipeThreshold
                swipeThresholdY = disabledSwipeThreshold
                onGestureListener = OnGestureListener { view, event ->
                    when (event.type) {
                        GestureType.Move -> when (val count = event.countX) {
                            0 -> false
                            else -> {
                                val sym =
                                    if (count > 0) FcitxKeyMapping.FcitxKey_Right else FcitxKeyMapping.FcitxKey_Left
                                val action = KeyAction.SymAction(KeySym(sym), KeyStates.Virtual)
                                repeat(count.absoluteValue) {
                                    onAction(action)
                                    if (hapticOnRepeat) InputFeedbacks.hapticFeedback(view)
                                }
                                true
                            }
                        }
                        else -> false
                    }
                }
            } else if (def is BackspaceKey) {
                swipeEnabled = true
                swipeRepeatEnabled = true
                swipeThresholdX = selectionSwipeThreshold
                swipeThresholdY = disabledSwipeThreshold
                onGestureListener = OnGestureListener { view, event ->
                    when (event.type) {
                        GestureType.Move -> {
                            val count = event.countX
                            if (count != 0) {
                                onAction(KeyAction.MoveSelectionAction(count))
                                if (hapticOnRepeat) InputFeedbacks.hapticFeedback(view)
                                true
                            } else false
                        }
                        GestureType.Up -> {
                            onAction(KeyAction.DeleteSelectionAction(event.totalX))
                            false
                        }
                        else -> false
                    }
                }
            }
            def.behaviors.forEach {
                when (it) {
                    is KeyDef.Behavior.Press -> {
                        setOnClickListener { _ ->
                            onAction(it.action)
                        }
                    }
                    is KeyDef.Behavior.LongPress -> {
                        setOnLongClickListener { _ ->
                            onAction(it.action)
                            true
                        }
                    }
                    is KeyDef.Behavior.Repeat -> {
                        repeatEnabled = true
                        onRepeatListener = { view ->
                            onAction(it.action)
                            if (hapticOnRepeat) InputFeedbacks.hapticFeedback(view)
                        }
                    }
                    is KeyDef.Behavior.Swipe -> {
                        swipeEnabled = true
                        swipeThresholdX = disabledSwipeThreshold
                        swipeThresholdY = inputSwipeThreshold
                        val oldOnGestureListener = onGestureListener ?: OnGestureListener.Empty
                        onGestureListener = OnGestureListener { view, event ->
                            when (event.type) {
                                GestureType.Up -> {
                                    if (!event.consumed && swipeSymbolDirection.checkY(event.totalY)) {
                                        onAction(it.action)
                                        true
                                    } else {
                                        false
                                    }
                                }
                                else -> false
                            } || oldOnGestureListener.onGesture(view, event)
                        }
                    }
                    is KeyDef.Behavior.DoubleTap -> {
                        doubleTapEnabled = true
                        onDoubleTapListener = { _ ->
                            onAction(it.action)
                        }
                    }
                }
            }
            def.popup?.forEach {
                when (it) {
                    // TODO: gesture processing middleware
                    is KeyDef.Popup.Menu -> {
                        setOnLongClickListener { view ->
                            view as KeyView
                            onPopupAction(PopupAction.ShowMenuAction(view.id, it, view.bounds))
                            // Consume so UP does not also performClick the base key (Gboard-like).
                            true
                        }
                        val oldOnGestureListener = onGestureListener ?: OnGestureListener.Empty
                        swipeEnabled = true
                        onGestureListener = OnGestureListener { view, event ->
                            view as KeyView
                            when (event.type) {
                                GestureType.Move -> {
                                    onPopupChangeFocus(view.id, event.x, event.y)
                                }
                                GestureType.Up -> {
                                    onPopupTrigger(view.id)
                                }
                                else -> false
                            } || oldOnGestureListener.onGesture(view, event)
                        }
                    }
                    is KeyDef.Popup.Keyboard -> {
                        setOnLongClickListener { view ->
                            view as KeyView
                            onPopupAction(PopupAction.ShowKeyboardAction(view.id, it, view.bounds))
                            // Consume so UP does not also performClick the base key (Gboard-like).
                            true
                        }
                        val oldOnGestureListener = onGestureListener ?: OnGestureListener.Empty
                        swipeEnabled = true
                        onGestureListener = OnGestureListener { view, event ->
                            view as KeyView
                            when (event.type) {
                                GestureType.Move -> {
                                    onPopupChangeFocus(view.id, event.x, event.y)
                                }
                                GestureType.Up -> {
                                    onPopupTrigger(view.id)
                                }
                                else -> false
                            } || oldOnGestureListener.onGesture(view, event)
                        }
                    }
                    is KeyDef.Popup.AltPreview -> {
                        val oldOnGestureListener = onGestureListener ?: OnGestureListener.Empty
                        onGestureListener = OnGestureListener { view, event ->
                            view as KeyView
                            if (popupOnKeyPress) {
                                when (event.type) {
                                    GestureType.Down -> onPopupAction(
                                        PopupAction.PreviewAction(view.id, it.content, view.bounds)
                                    )
                                    GestureType.Move -> {
                                        val triggered = swipeSymbolDirection.checkY(event.totalY)
                                        val text = if (triggered) it.alternative else it.content
                                        onPopupAction(
                                            PopupAction.PreviewUpdateAction(view.id, text)
                                        )
                                    }
                                    GestureType.Up -> {
                                        onPopupAction(PopupAction.DismissAction(view.id))
                                    }
                                }
                            }
                            // never consume gesture in preview popup
                            oldOnGestureListener.onGesture(view, event)
                        }
                    }
                    is KeyDef.Popup.Preview -> {
                        val oldOnGestureListener = onGestureListener ?: OnGestureListener.Empty
                        onGestureListener = OnGestureListener { view, event ->
                            view as KeyView
                            if (popupOnKeyPress) {
                                when (event.type) {
                                    GestureType.Down -> onPopupAction(
                                        PopupAction.PreviewAction(view.id, it.content, view.bounds)
                                    )
                                    GestureType.Up -> {
                                        onPopupAction(PopupAction.DismissAction(view.id))
                                    }
                                    else -> {}
                                }
                            }
                            // never consume gesture in preview popup
                            oldOnGestureListener.onGesture(view, event)
                        }
                    }
                }
            }
            if (def is FlickKey) {
                swipeEnabled = true
                swipeThresholdX = inputSwipeThreshold
                swipeThresholdY = inputSwipeThreshold
                var downX = 0f
                var downY = 0f
                val flickThreshold = inputSwipeThreshold
                val oldOnGestureListener = onGestureListener ?: OnGestureListener.Empty
                onGestureListener = OnGestureListener { _, event ->
                    when (event.type) {
                        GestureType.Down -> {
                            downX = event.x
                            downY = event.y
                            oldOnGestureListener.onGesture(this, event)
                        }
                        GestureType.Up -> {
                            val direction = JapaneseFlick.direction(
                                event.x - downX,
                                event.y - downY,
                                flickThreshold,
                            )
                            if (direction == JapaneseFlick.Direction.Tap) {
                                oldOnGestureListener.onGesture(this, event)
                            } else {
                                val kana = def.spec.kana(direction)
                                val action = if (def.modifier) {
                                    KeyAction.JapaneseModifierAction(modifierFor(direction))
                                } else {
                                    KeyAction.JapaneseKanaAction(kana)
                                }
                                onAction(action)
                                true
                            }
                        }
                        else -> oldOnGestureListener.onGesture(this, event)
                    }
                }
            }
            // Titan Elite–style fly-text on soft letter/T9 keys: check before swipe-symbol so an
            // up-swipe with candidates picks a word instead of inserting punctuation.
            if (supportsSoftFlyText(def)) {
                swipeEnabled = true
                if (swipeThresholdY >= disabledSwipeThreshold) {
                    swipeThresholdY = inputSwipeThreshold
                }
                val oldOnGestureListener = onGestureListener ?: OnGestureListener.Empty
                onGestureListener = OnGestureListener { view, event ->
                    val fly = softFlyTextListener?.onGesture(view, event) == true
                    fly || oldOnGestureListener.onGesture(view, event)
                }
            }
        }
    }

    private fun supportsSoftFlyText(def: KeyDef): Boolean = when (def) {
        is AlphabetKey, is AlphabetDigitKey, is T9Key, is SymbolKey, is CommaKey, is NumPadKey -> true
        else -> false
    }

    private fun modifierFor(direction: JapaneseFlick.Direction): JapaneseFlick.Modifier =
        when (direction) {
            JapaneseFlick.Direction.Left -> JapaneseFlick.Modifier.Small
            JapaneseFlick.Direction.Up -> JapaneseFlick.Modifier.Dakuten
            JapaneseFlick.Direction.Right -> JapaneseFlick.Modifier.Handakuten
            JapaneseFlick.Direction.Tap, JapaneseFlick.Direction.Down -> JapaneseFlick.Modifier.Cycle
        }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        refreshWindowBounds()
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        // Candidate-bar / chip-strip height changes move this view without resizing it.
        refreshWindowBounds()
    }

    private fun refreshWindowBounds() {
        if (width <= 0 || height <= 0) return
        val (x, y) = intArrayOf(0, 0).also { getLocationInWindow(it) }
        bounds.set(x, y, x + width, y + height)
    }

    /**
     * Parent owns the stroke so [KeyHitResolver] picks the key. View hit-testing walks children
     * from the right and gives a right-edge overlap to the next key (G tap becomes H).
     * Letter rows also compete in 2D with the adjacent row so vertical near-misses (G/T, H/N)
     * go to the nearer key instead of a hard horizontal band.
     *
     * While a soft 26-key pinyin buffer is pending, syllable-plausible next letters get a soft
     * prior (iOS-style dynamic hit map): near-boundary misses lean toward allowed continuations.
     */
    private fun findTargetChild(x: Float, y: Float, recordHit: Boolean = true): View? {
        refreshWindowBounds()
        if (keyRows.isEmpty() || bounds.height() <= 0) return null
        val rowHeight = bounds.height().toFloat() / keyRows.size
        // Pull the row band up on letter / T9 rows so a sagging tap still sees the intended
        // row. Space-row bias is 0, so a tap on space is not lifted into ZXCV.
        val geometricRow = KeyHitResolver.rowIndex(y, bounds.height(), keyRows.size, null)
        val yBias = KeyHitResolver.touchYBiasFraction(geometricRow, keyRows.size)
        val rawRow = KeyHitResolver.rowIndex(
            KeyHitResolver.compensateY(y, rowHeight, yBias),
            bounds.height(),
            keyRows.size,
            null,
        )
        val allowLetterSteal = KeyHitResolver.bottomRowAllowsLetterSteal(
            y, rowHeight, keyRows.size, rawRow,
        )
        val keys = ArrayList<KeyView>(32)
        val letterish = ArrayList<Boolean>(32)
        val keyRowsOf = ArrayList<Int>(32)
        for ((rowIndex, row) in keyRows.withIndex()) {
            if (kotlin.math.abs(rowIndex - rawRow) > 1) continue
            val rowKeys = row.children.filterIsInstance<KeyView>()
                .onEach { it.updateBounds() }
                .filter { it.bounds.width() > 0 && it.isEnabled }
                .toList()
            if (rowKeys.isEmpty()) continue
            val letterRow = rowKeys.size >= 8
            // Non-letter rows (space/mod) only compete when they are the raw row.
            if (!letterRow && rowIndex != rawRow) continue
            // Deep taps on the space row stay on space / comma / enter.
            if (letterRow && rowIndex != rawRow && !allowLetterSteal) continue
            for (k in rowKeys) {
                keys.add(k)
                letterish.add(letterRow)
                keyRowsOf.add(rowIndex)
            }
        }
        if (inputLocked) {
            keys.removeAll { it.id != org.fcitx.fcitx5.android.R.id.button_lang }
        }
        if (keys.isEmpty()) return null
        val touchX = x + bounds.left
        val touchY = y + bounds.top
        val rawCentersX = FloatArray(keys.size) { keys[it].bounds.exactCenterX() }
        val rawCentersY = FloatArray(keys.size) {
            KeyHitResolver.sweetSpotY(
                keys[it].bounds.exactCenterY(),
                rowHeight,
                keyRowsOf[it],
                keyRows.size,
            )
        }
        val centersX = FloatArray(keys.size) { i ->
            val ch = letterOf(keys[i])
            rawCentersX[i] + if (ch != null) SoftTouchOffset.dx(ch) else 0f
        }
        val centersY = FloatArray(keys.size) { i ->
            val ch = letterOf(keys[i])
            rawCentersY[i] + if (ch != null) SoftTouchOffset.dy(ch) else 0f
        }
        val widths = FloatArray(keys.size) { keys[it].bounds.width().toFloat() }
        val heights = FloatArray(keys.size) { keys[it].bounds.height().toFloat() }
        val minW = widths.minOrNull() ?: return null
        val forgive = BooleanArray(keys.size) {
            letterish[it] && widths[it] <= minW * 1.25f
        }
        val priors = syllablePriorsFor(keys)
        var idx = KeyHitResolver.pick2D(
            touchX, touchY, centersX, centersY, widths, forgive, priors = priors, heights = heights,
        )
        idx = preferLegalBoundaryLetter(idx, touchX, touchY, centersX, centersY, widths, heights, forgive, priors, keys)
        if (recordHit) {
            rememberHit(idx, touchX, touchY, centersX, centersY, rawCentersX, rawCentersY, widths, heights, forgive, priors, keys)
        }
        return keys.getOrNull(idx)
    }

    private fun rememberHit(
        winner: Int,
        touchX: Float,
        touchY: Float,
        centersX: FloatArray,
        centersY: FloatArray,
        rawCentersX: FloatArray,
        rawCentersY: FloatArray,
        widths: FloatArray,
        heights: FloatArray,
        forgive: BooleanArray,
        priors: FloatArray?,
        keys: List<KeyView>,
    ) {
        if (winner !in keys.indices) {
            SoftTouchHit.pending = null
            return
        }
        val letter = letterOf(keys[winner])
        if (letter == null) {
            SoftTouchHit.pending = null
            return
        }
        val second = KeyHitResolver.runnerUp2D(
            touchX, touchY, centersX, centersY, widths, forgive, winner, priors, heights,
        )
        val alt = keys.getOrNull(second)?.let { letterOf(it) }
        val primaryScore = KeyHitResolver.score2D(
            touchX, touchY, centersX[winner], centersY[winner], forgive[winner],
            widths[winner], heights[winner],
        )
        val altScore = if (second in keys.indices) {
            KeyHitResolver.score2D(
                touchX, touchY, centersX[second], centersY[second], forgive[second],
                widths[second], heights[second],
            )
        } else {
            primaryScore
        }
        val confident = KeyHitResolver.insideAnchor(
            touchX, touchY, centersX[winner], centersY[winner], widths[winner], heights[winner],
        )
        SoftTouchHit.pending = SoftTouchHit.Sample(
            letter = letter,
            alternate = alt?.takeIf { !confident },
            // Rank uses the normalized gap, so a near-tie alternate can sit next to the first word.
            alternateCost = (altScore - primaryScore).coerceAtLeast(0f),
            confident = confident,
            sampleDx = touchX - rawCentersX[winner],
            sampleDy = touchY - rawCentersY[winner],
            keyWidth = widths[winner],
            keyHeight = heights[winner],
        )
    }

    /**
     * Boundary tap whose winner cannot continue the current syllable: keep the runner-up
     * when that letter is legal and the two scores are close. Center taps stay on the
     * anchored key because [KeyHitResolver.pick2D] already ignored the prior there.
     */
    private fun preferLegalBoundaryLetter(
        winner: Int,
        touchX: Float,
        touchY: Float,
        centersX: FloatArray,
        centersY: FloatArray,
        widths: FloatArray,
        heights: FloatArray,
        forgive: BooleanArray,
        priors: FloatArray?,
        keys: List<KeyView>,
    ): Int {
        val prefix = SoftPinyinPrefix.currentPrefix()
        if (prefix.isEmpty() || winner !in keys.indices) return winner
        val primary = letterOf(keys[winner]) ?: return winner
        if (SoftPinyinPrefix.isNextLetterAllowed(prefix, primary)) return winner
        val height = keys[winner].bounds.height().toFloat()
        if (KeyHitResolver.insideAnchor(
                touchX, touchY, centersX[winner], centersY[winner], widths[winner], height,
            )
        ) {
            return winner
        }
        val second = KeyHitResolver.runnerUp2D(
            touchX, touchY, centersX, centersY, widths, forgive, winner, priors, heights,
        )
        if (second !in keys.indices) return winner
        val alt = letterOf(keys[second]) ?: return winner
        if (!SoftPinyinPrefix.isNextLetterAllowed(prefix, alt)) return winner
        return second
    }

    /** Soft prior array aligned with [keys], or null when no pinyin preedit tail is active. */
    private fun syllablePriorsFor(keys: List<KeyView>): FloatArray? {
        val prefix = SoftPinyinPrefix.currentPrefix()
        if (prefix.isEmpty()) return null
        val mask = SoftPinyinPrefix.allowedNextMask(prefix)
        if (mask == 0) return null
        return FloatArray(keys.size) { i ->
            val ch = letterOf(keys[i]) ?: return@FloatArray 0f
            SoftPinyinPrefix.nextLetterPrior(prefix, ch)
        }
    }

    private fun letterOf(view: KeyView): Char? {
        val text = (view.def as? KeyDef.Appearance.Text)?.displayText ?: return null
        if (text.length != 1) return null
        val c = text[0].lowercaseChar()
        return c.takeIf { it in 'a'..'z' }
    }

    private fun dispatchToChild(
        child: View,
        event: MotionEvent,
        action: Int,
        pointerIndex: Int
    ) {
        val loc = intArrayOf(0, 0)
        child.getLocationInWindow(loc)
        val childX = event.getX(pointerIndex) + bounds.left - loc[0]
        val childY = event.getY(pointerIndex) + bounds.top - loc[1]
        val transformed = MotionEvent.obtain(
            event.downTime, event.eventTime, action,
            childX, childY, event.getPressure(pointerIndex), event.getSize(pointerIndex),
            event.metaState, event.xPrecision, event.yPrecision,
            event.deviceId, event.edgeFlags
        )
        try {
            child.dispatchTouchEvent(transformed)
        } finally {
            transformed.recycle()
        }
    }

    private val touchDown = HashMap<Int, Pair<Float, Float>>()

    private fun pointDown(event: MotionEvent, pointerIndex: Int) {
        val x = event.getX(pointerIndex)
        val y = event.getY(pointerIndex)
        val target = findTargetChild(x, y) ?: return
        val pid = event.getPointerId(pointerIndex)
        touchTarget[pid] = target
        touchDown[pid] = x to y
        dispatchToChild(target, event, MotionEvent.ACTION_DOWN, pointerIndex)
    }

    /** A short slide toward a neighbor stays on the down key, but that neighbor becomes the lattice alternate. */
    private fun noteReleaseMotion(pointerId: Int, x: Float, y: Float) {
        val down = touchDown.remove(pointerId) ?: return
        val sample = SoftTouchHit.pending ?: return
        val dx = x - down.first
        val dy = y - down.second
        val dist = kotlin.math.hypot(dx, dy)
        val density = resources.displayMetrics.density
        val slop = org.fcitx.fcitx5.android.input.swipe.SOFT_FLY_BASE_SLOP_DP * density
        if (dist < 8f * density || dist >= slop) return
        val released = keyLetterAt(x, y) ?: return
        if (released == sample.letter) return
        SoftTouchHit.pending = sample.copy(alternate = released, confident = false)
    }

    private fun keyLetterAt(x: Float, y: Float): Char? {
        val target = findTargetChild(x, y, recordHit = false) as? KeyView ?: return null
        return letterOf(target)
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        // Own ACTION_DOWN so the rest of the stroke uses nearest-key hit testing.
        return if (ev.actionMasked == MotionEvent.ACTION_DOWN) true
        else super.onInterceptTouchEvent(ev)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                pointDown(event, 0)
                return true
            }
            MotionEvent.ACTION_POINTER_DOWN -> {
                pointDown(event, event.actionIndex)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                // Stay on the key from ACTION_DOWN. Sliding to a neighbor must not retarget:
                // cancelling the first key delivers an UP into fly-text and pages candidates.
                for (i in 0 until event.pointerCount) {
                    val target = touchTarget[event.getPointerId(i)] ?: continue
                    dispatchToChild(target, event, MotionEvent.ACTION_MOVE, i)
                }
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                val i = event.actionIndex
                val pid = event.getPointerId(i)
                val target = touchTarget.remove(pid) ?: return true
                noteReleaseMotion(pid, event.getX(i), event.getY(i))
                dispatchToChild(target, event, MotionEvent.ACTION_UP, i)
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                val targets = touchTarget.toMap()
                touchTarget.clear()
                touchDown.clear()
                for ((pid, target) in targets) {
                    val i = event.findPointerIndex(pid)
                    if (i < 0) continue
                    dispatchToChild(target, event, MotionEvent.ACTION_CANCEL, i)
                }
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    @CallSuper
    protected open fun onAction(
        action: KeyAction,
        source: KeyActionListener.Source = KeyActionListener.Source.Keyboard
    ) {
        keyActionListener?.onKeyAction(action, source)
    }

    @CallSuper
    protected open fun onPopupAction(action: PopupAction) {
        popupActionListener?.onPopupAction(action)
    }

    private fun onPopupChangeFocus(viewId: Int, x: Float, y: Float): Boolean {
        val changeFocusAction = PopupAction.ChangeFocusAction(viewId, x, y)
        popupActionListener?.onPopupAction(changeFocusAction)
        return changeFocusAction.outResult
    }

    private fun onPopupTrigger(viewId: Int): Boolean {
        val triggerAction = PopupAction.TriggerAction(viewId)
        // ask popup keyboard whether there's a pending KeyAction
        onPopupAction(triggerAction)
        val action = triggerAction.outAction ?: return false
        onAction(action, KeyActionListener.Source.Popup)
        onPopupAction(PopupAction.DismissAction(viewId))
        return true
    }

    open fun onAttach() {
        // do nothing by default
    }

    open fun onReturnDrawableUpdate(@DrawableRes returnDrawable: Int) {
        // do nothing by default
    }

    open fun onPunctuationUpdate(mapping: Map<String, String>) {
        // do nothing by default
    }

    open fun onInputMethodUpdate(ime: InputMethodEntry) {
        // do nothing by default
    }

    /**
     * Gray every key except the globe. Used while the Chinese engine is still loading,
     * so a tap cannot fall through as a Latin letter.
     */
    fun setInputLocked(locked: Boolean) {
        if (inputLocked == locked) return
        inputLocked = locked
        for (key in keyViews) {
            val globe = key.id == org.fcitx.fcitx5.android.R.id.button_lang
            key.isEnabled = !locked || globe
        }
        onPinyinLoading(locked)
    }

    open fun onPinyinLoading(loading: Boolean) {
        // Space bar label is updated by the text / nine-key layouts.
    }

    open fun onDetach() {
        // do nothing by default
    }

}