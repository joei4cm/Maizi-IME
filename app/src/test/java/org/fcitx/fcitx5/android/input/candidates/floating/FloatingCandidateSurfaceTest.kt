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
    fun softKeyboardNeverShowsFloatingWindow() {
        assertFalse(FloatingCandidateSurface.shouldShow(handleEvents = false, hasContent = true))
        assertFalse(FloatingCandidateSurface.shouldShow(handleEvents = false, hasContent = false))
    }

    @Test
    fun physicalKeyboardShowsFloatingWindowOnlyWhenThereIsContent() {
        assertTrue(FloatingCandidateSurface.shouldShow(handleEvents = true, hasContent = true))
        assertFalse(FloatingCandidateSurface.shouldShow(handleEvents = true, hasContent = false))
    }

    @Test
    fun softKeyboardRejectsAnyRequestToShowTheFloatingWindow() {
        assertTrue(FloatingCandidateSurface.blocksVisible(handleEvents = false, requestedVisible = true))
        assertFalse(FloatingCandidateSurface.blocksVisible(handleEvents = false, requestedVisible = false))
        assertFalse(FloatingCandidateSurface.blocksVisible(handleEvents = true, requestedVisible = true))
    }
}
