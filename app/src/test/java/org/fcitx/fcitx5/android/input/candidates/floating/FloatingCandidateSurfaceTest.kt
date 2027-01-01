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
    fun candidateSurfaceIsAlwaysTheHorizontalBar() {
        assertFalse(
            FloatingCandidateSurface.allows(virtualKeyboard = true, inputViewVisible = true)
        )
        assertFalse(
            FloatingCandidateSurface.allows(virtualKeyboard = true, inputViewVisible = false)
        )
        assertFalse(
            FloatingCandidateSurface.allows(virtualKeyboard = false, inputViewVisible = true)
        )
        assertFalse(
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
