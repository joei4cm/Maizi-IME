/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.data.voice

import org.junit.Assert.assertEquals
import org.junit.Test

class VoiceTinyAsrEventsTest {

    @Test
    fun partialThenCommitBuildsPreview() {
        val partial = VoiceTinyAsrEvents.apply(
            "",
            """[{"type":"partial","open":[{"text":"你好"}],"tail":[{"text":"世"}]}]""",
        )
        assertEquals("你好世", partial.preview)

        val committed = VoiceTinyAsrEvents.apply(
            partial.committed,
            """[{"type":"commit","words":[{"text":"你好世界"}]}]""",
        )
        assertEquals("你好世界", committed.committed)
        assertEquals("", committed.partial)
        assertEquals("你好世界", committed.preview)
    }

    @Test
    fun englishWordsKeepASpace() {
        val snap = VoiceTinyAsrEvents.apply(
            "",
            """[{"type":"commit","words":[{"text":"hello"},{"text":"world"}]}]""",
        )
        assertEquals("hello world", snap.preview)
    }

    @Test
    fun replaceRewritesCommittedText() {
        val snap = VoiceTinyAsrEvents.apply(
            "旧的",
            """[{"type":"replace","words":[{"text":"新的一段"}]}]""",
        )
        assertEquals("新的一段", snap.preview)
    }

    @Test
    fun emptyOrBrokenEventsKeepCommittedText() {
        assertEquals("你好", VoiceTinyAsrEvents.apply("你好", "[]").preview)
        assertEquals("你好", VoiceTinyAsrEvents.apply("你好", "not-json").preview)
        assertEquals("你好", VoiceTinyAsrEvents.apply("你好", null).preview)
    }
}
