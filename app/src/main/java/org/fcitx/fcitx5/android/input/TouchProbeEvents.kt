/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.input

import org.fcitx.fcitx5.android.core.FcitxEvent

/** Candidate and preedit events emitted while a neighbor spelling is probed stay hidden. */
internal fun FcitxEvent<*>.hidesDuringTouchProbe(): Boolean =
    this is FcitxEvent.CandidateListEvent ||
        this is FcitxEvent.PagedCandidateEvent ||
        this is FcitxEvent.InputPanelEvent ||
        this is FcitxEvent.ClientPreeditEvent
