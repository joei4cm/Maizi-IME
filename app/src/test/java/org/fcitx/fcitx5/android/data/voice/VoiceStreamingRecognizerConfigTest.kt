/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */

package org.fcitx.fcitx5.android.data.voice

import org.junit.Assert.assertEquals
import org.junit.Test

class VoiceStreamingRecognizerConfigTest {

    @Test
    fun streamingModelTypeIsZipformer2() {
        // X-ASR 的 encoder 元数据是 zipformer2。写成 zipformer 时 native 会直接退出进程。
        assertEquals("zipformer2", VoiceStreamingRecognizer.MODEL_TYPE)
    }
}
