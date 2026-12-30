/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2021-2026 Fcitx5 for Android Contributors
 */
package org.fcitx.fcitx5.android.ui.main.settings.theme

import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import androidx.annotation.Keep
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.launch
import org.fcitx.fcitx5.android.R
import org.fcitx.fcitx5.android.data.theme.ThemeManager
import splitties.dimensions.dp
import splitties.views.dsl.constraintlayout.below
import splitties.views.dsl.constraintlayout.bottomOfParent
import splitties.views.dsl.constraintlayout.constraintLayout
import splitties.views.dsl.constraintlayout.endOfParent
import splitties.views.dsl.constraintlayout.lParams
import splitties.views.dsl.constraintlayout.startOfParent
import splitties.views.dsl.constraintlayout.topOfParent
import splitties.views.dsl.core.add
import splitties.views.dsl.core.matchParent
import splitties.views.dsl.core.wrapContent
import kotlin.math.min

class ThemeFragment : Fragment() {

    private lateinit var previewUi: KeyboardPreviewUi

    private lateinit var tabLayout: TabLayout

    private lateinit var viewPager: ViewPager2

    @Keep
    private val onThemeChangeListener = ThemeManager.OnThemeChangeListener {
        lifecycleScope.launch {
            previewUi.setTheme(it)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = with(requireContext()) {
        previewUi = KeyboardPreviewUi(this, ThemeManager.activeTheme)
        ThemeManager.addOnChangedListener(onThemeChangeListener)

        val pageBg = ContextCompat.getColor(this, R.color.settings_page_bg)
        val cardBg = ContextCompat.getColor(this, R.color.card_bg)
        val stroke = ContextCompat.getColor(this, R.color.card_stroke)

        val preview = previewUi.root.apply {
            pivotX = 0f
            pivotY = 0f
        }
        val previewCard = FrameLayout(this).apply {
            outlineProvider = ViewOutlineProvider.BACKGROUND
            clipToOutline = true
            background = GradientDrawable().apply {
                cornerRadius = dp(14f)
                setColor(cardBg)
                setStroke(dp(1), stroke)
            }
            addView(
                preview,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                ),
            )
        }
        fun fitPreview() {
            val srcW = previewUi.intrinsicWidth
            val srcH = previewUi.intrinsicHeight
            val dstW = previewCard.width
            if (srcW <= 0 || srcH <= 0 || dstW <= 0) return
            val lp = preview.layoutParams
            if (lp.width != srcW || lp.height != srcH) {
                preview.layoutParams = FrameLayout.LayoutParams(srcW, srcH)
            }
            // 预览按宽度铺满会占掉大半屏。高度封在 168dp，主题卡片留在下面好选。
            val maxH = dp(168)
            val scale = min(dstW.toFloat() / srcW, maxH.toFloat() / srcH)
            preview.scaleX = scale
            preview.scaleY = scale
            preview.translationX = (dstW - srcW * scale) / 2f
            val scaledH = (srcH * scale).toInt().coerceAtLeast(dp(112))
            if (previewCard.layoutParams.height != scaledH) {
                previewCard.layoutParams = previewCard.layoutParams.apply { height = scaledH }
            }
        }
        previewUi.onSizeMeasured = { _, _ -> previewCard.post { fitPreview() } }
        previewCard.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> fitPreview() }

        tabLayout = TabLayout(this).apply {
            setBackgroundColor(pageBg)
            setSelectedTabIndicatorColor(ContextCompat.getColor(this@with, R.color.tab_text_selected))
            setTabTextColors(
                ContextCompat.getColor(this@with, R.color.tab_text_default),
                ContextCompat.getColor(this@with, R.color.tab_text_selected),
            )
        }

        viewPager = ViewPager2(this).apply {
            adapter = object : FragmentStateAdapter(this@ThemeFragment) {
                override fun getItemCount() = 2
                override fun createFragment(position: Int): Fragment = when (position) {
                    0 -> ThemeListFragment()
                    else -> ThemeSettingsFragment()
                }
            }
        }

        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = getString(
                when (position) {
                    0 -> R.string.theme
                    else -> R.string.configure
                }
            )
        }.attach()

        constraintLayout {
            setBackgroundColor(pageBg)
            add(previewCard, lParams(matchParent, dp(160)) {
                topOfParent(dp(12))
                startOfParent(dp(16))
                endOfParent(dp(16))
            })
            add(tabLayout, lParams(matchParent, wrapContent) {
                below(previewCard, dp(8))
                startOfParent()
                endOfParent()
            })
            add(viewPager, lParams {
                below(tabLayout)
                startOfParent()
                endOfParent()
                bottomOfParent()
            })
        }
    }

    override fun onStop() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            ThemeManager.syncToDeviceEncryptedStorage()
        }
        super.onStop()
    }

    override fun onDestroy() {
        ThemeManager.removeOnChangedListener(onThemeChangeListener)
        super.onDestroy()
    }
}
