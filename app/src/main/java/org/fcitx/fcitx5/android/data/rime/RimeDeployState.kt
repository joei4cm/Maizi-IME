/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.data.rime

import java.io.File

/**
 * 记录最近一次成功请求的 Rime Deploy 指纹，避免每次启动 / 切回同一方案都跑全量维护。
 * 指纹 = schemaId + 当前 active pack（或 bundled）。
 */
object RimeDeployState {

    private const val MARKER = ".tapfeet_deployed"

    @Volatile
    private var memory: String? = null

    fun fingerprint(schemaId: String): String {
        val active = RimePackStore.readActive()
        return if (active != null) {
            "$schemaId|${active.first}|${active.second}"
        } else {
            "$schemaId|bundled"
        }
    }

    fun isCurrent(schemaId: String): Boolean {
        if (!workspaceReady(schemaId)) return false
        val fp = fingerprint(schemaId)
        if (memory == fp) return true
        val disk = readMarker() ?: return false
        if (disk == fp) {
            memory = fp
            return true
        }
        return false
    }

    fun workspaceReady(schemaId: String): Boolean =
        File(RimePaths.userDir(), "build/$schemaId.schema.yaml").isFile

    fun mark(schemaId: String) {
        val fp = fingerprint(schemaId)
        memory = fp
        markerFile().writeText(fp)
        legacyMarkerFile().delete()
    }

    /** 包文件被替换或清空后调用，强制下次 sync 重新 Deploy。 */
    fun invalidate() {
        memory = null
        markerFile().delete()
        legacyMarkerFile().delete()
    }

    /** 旧标记在 `data/rime/` 里，挪走以免目录修改时间触发重新维护。 */
    fun migrateLegacyMarker() {
        val legacy = legacyMarkerFile()
        if (!legacy.isFile) return
        val current = markerFile()
        if (!current.isFile) {
            current.writeText(legacy.readText())
        }
        legacy.delete()
    }

    private fun readMarker(): String? {
        val current = markerFile()
        if (current.isFile) return current.readText().trim()
        val legacy = legacyMarkerFile()
        if (!legacy.isFile) return null
        return legacy.readText().trim()
    }

    private fun markerFile(): File = File(RimePaths.metaDir(), MARKER)

    private fun legacyMarkerFile(): File = File(RimePaths.userDir(), MARKER)
}
