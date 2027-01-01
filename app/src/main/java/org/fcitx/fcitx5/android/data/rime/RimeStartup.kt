/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.data.rime

import org.fcitx.fcitx5.android.input.keyboard.PinyinEngineKind

/**
 * 在 fcitx 启动前写好方案文件，并挪走用户目录里的标记。
 * 中州韵若在启动时就加载，第一次维护就能只编译当前方案，也不会因为标记文件重新部署。
 */
object RimeStartup {

    fun prepare(kind: PinyinEngineKind) {
        RimePackStore.migrateActiveMarker()
        RimeDeployState.migrateLegacyMarker()
        val schemaId = kind.rimeSchemaId ?: return
        if (kind.needsDownload && !RimeDownloadablePack.isReady(kind)) return
        RimeSchemaSwitcher.apply(schemaId)
    }
}
