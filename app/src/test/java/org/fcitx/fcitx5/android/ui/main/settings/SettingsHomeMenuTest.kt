/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.ui.main.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsHomeMenuTest {

    @Test
    fun groupsFollowTypingOrder() {
        assertEquals(
            listOf(
                SettingsHomeMenu.Group.Typing,
                SettingsHomeMenu.Group.Keyboard,
                SettingsHomeMenu.Group.Candidates,
                SettingsHomeMenu.Group.Appearance,
                SettingsHomeMenu.Group.Assist,
                SettingsHomeMenu.Group.System,
                SettingsHomeMenu.Group.About,
            ),
            SettingsHomeMenu.groups.map { it.group },
        )
    }

    @Test
    fun everyHomeItemAppearsOnce() {
        val items = SettingsHomeMenu.groups.flatMap { it.items }
        assertEquals(SettingsHomeMenu.Item.entries.toSet(), items.toSet())
        assertEquals(items.size, items.toSet().size)
    }

    @Test
    fun buriedDestinationsAreOnHome() {
        val items = SettingsHomeMenu.groups.flatMap { it.items }.toSet()
        assertTrue(SettingsHomeMenu.Item.CandidatesWindow in items)
        assertTrue(SettingsHomeMenu.Item.Effects in items)
        assertTrue(SettingsHomeMenu.Item.QuickPhrase in items)
        assertTrue(SettingsHomeMenu.Item.UserManual in items)
    }
}
