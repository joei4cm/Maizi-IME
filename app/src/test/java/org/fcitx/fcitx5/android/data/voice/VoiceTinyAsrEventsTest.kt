/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.data.voice

import org.fcitx.fcitx5.android.data.voice.VoiceTinyAsrEvents.Snapshot
import org.junit.Assert.assertEquals
import org.junit.Test

class VoiceTinyAsrEventsTest {

    private fun apply(previous: Snapshot, json: String?) = VoiceTinyAsrEvents.apply(previous, json)

    @Test
    fun partialThenCommitBuildsPreview() {
        val partial = apply(
            Snapshot(),
            """[{"type":"partial","open":[{"text":"你好"}],"tail":[{"text":"世"}]}]""",
        )
        assertEquals("你好世", partial.preview)

        val committed = apply(partial, """[{"type":"commit","words":[{"text":"你好世界"}]}]""")
        assertEquals("你好世界", committed.committed)
        assertEquals("", committed.partial)
        assertEquals("你好世界", committed.preview)
    }

    @Test
    fun partialSurvivesChunksWithoutNewText() {
        val partial = apply(
            Snapshot("今天。"),
            """[{"type":"partial","open":[{"text":"明"},{"text":"天","join":true}],"tail":[]}]""",
        )
        assertEquals("今天。明天", apply(partial, "[]").preview)
        assertEquals("今天。明天", apply(partial, """[{"type":"eou","at":3.1,"p":0.2}]""").preview)
        assertEquals("今天。", apply(partial, """[{"type":"partial","open":[],"tail":[]}]""").preview)
    }

    @Test
    fun englishWordsKeepASpace() {
        val snap = apply(
            Snapshot(),
            """[{"type":"commit","words":[{"text":"hello,"},{"text":"big"},{"text":"world"}]}]""",
        )
        assertEquals("hello, big world", snap.preview)
    }

    @Test
    fun joinedUnitsStayTogether() {
        val snap = apply(
            Snapshot(),
            """[{"type":"commit","words":[{"text":"3%"},{"text":"5","join":true},{"text":"点","join":true}]}]""",
        )
        assertEquals("3%5点", snap.preview)
    }

    @Test
    fun nextCommitDoesNotRepeatThePeriod() {
        val first = apply(Snapshot(), """[{"type":"commit","words":[{"text":"你好。"}]}]""")
        val next = apply(first, """[{"type":"commit","words":[{"text":"。今天"}]}]""")
        assertEquals("你好。今天", next.preview)
    }

    @Test
    fun replaceRewritesCommittedText() {
        val snap = apply(Snapshot("旧的"), """[{"type":"replace","words":[{"text":"新的一段"}]}]""")
        assertEquals("新的一段", snap.preview)
    }

    @Test
    fun emptyOrBrokenEventsKeepCommittedText() {
        assertEquals("你好", apply(Snapshot("你好"), "[]").preview)
        assertEquals("你好", apply(Snapshot("你好"), "not-json").preview)
        assertEquals("你好", apply(Snapshot("你好"), null).preview)
    }
}
