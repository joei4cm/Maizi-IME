/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.input.candidates.floating

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FloatingCandidateSurfaceTest {

    @Test
    fun softKeyboardNeverAllowsFloatingWindow() {
        assertFalse(
            FloatingCandidateSurface.allows(virtualKeyboard = true, inputViewVisible = true)
        )
        assertFalse(
            FloatingCandidateSurface.allows(virtualKeyboard = true, inputViewVisible = false)
        )
    }

    @Test
    fun visibleInputViewBlocksFloatingWindowEvenInPhysicalMode() {
        // 物理模式里符号面板会把输入视图重新亮出来，这时竖排候选仍要收起。
        assertFalse(
            FloatingCandidateSurface.allows(virtualKeyboard = false, inputViewVisible = true)
        )
    }

    @Test
    fun physicalKeyboardAllowsFloatingWindowOnlyWhenInputViewIsHidden() {
        assertTrue(
            FloatingCandidateSurface.allows(virtualKeyboard = false, inputViewVisible = false)
        )
    }

    @Test
    fun floatingWindowShowsOnlyWhenSurfaceIsActiveAndHasContent() {
        assertFalse(FloatingCandidateSurface.shouldShow(surfaceActive = false, hasContent = true))
        assertFalse(FloatingCandidateSurface.shouldShow(surfaceActive = false, hasContent = false))
        assertTrue(FloatingCandidateSurface.shouldShow(surfaceActive = true, hasContent = true))
        assertFalse(FloatingCandidateSurface.shouldShow(surfaceActive = true, hasContent = false))
    }

    @Test
    fun inactiveSurfaceRejectsAnyRequestToShowTheFloatingWindow() {
        assertTrue(
            FloatingCandidateSurface.blocksVisible(surfaceActive = false, requestedVisible = true)
        )
        assertFalse(
            FloatingCandidateSurface.blocksVisible(surfaceActive = false, requestedVisible = false)
        )
        assertFalse(
            FloatingCandidateSurface.blocksVisible(surfaceActive = true, requestedVisible = true)
        )
    }
}
