/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.ui.main.settings.behavior

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.preference.Preference
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceScreen
import kotlinx.coroutines.launch
import org.fcitx.fcitx5.android.R
import org.fcitx.fcitx5.android.data.prefs.AppPrefs
import org.fcitx.fcitx5.android.data.prefs.ManagedPreferenceFragment
import org.fcitx.fcitx5.android.data.voice.VoiceAsrKind
import org.fcitx.fcitx5.android.data.voice.VoiceModelManager
import org.fcitx.fcitx5.android.utils.setup
import org.fcitx.fcitx5.android.utils.toast

class VoiceSettingsFragment : ManagedPreferenceFragment(AppPrefs.getInstance().voice) {

    private val modelPrefs = mutableMapOf<VoiceAsrKind, Preference>()

    override fun onPreferenceUiCreated(screen: PreferenceScreen) {
        val ctx = screen.context
        val cat = PreferenceCategory(ctx).apply {
            setTitle(R.string.voice_model_management)
            isIconSpaceReserved = false
            order = 10_000
        }
        screen.addPreference(cat)

        VoiceAsrKind.entries.forEachIndexed { index, kind ->
            val pref = Preference(ctx).apply {
                setup(ctx.getString(kind.stringRes), icon = R.drawable.ic_baseline_mic_24) {
                    onModelClicked(kind)
                }
                order = 10_010 + index
            }
            modelPrefs[kind] = pref
            cat.addPreference(pref)
        }
        updateUi(VoiceModelManager.catalog.value)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                VoiceModelManager.catalog.collect { updateUi(it) }
            }
        }
    }

    private fun updateUi(catalog: VoiceModelManager.Catalog) {
        val ctx = context ?: return
        val busy = catalog.downloadingKind
        for (kind in VoiceAsrKind.entries) {
            val pref = modelPrefs[kind] ?: continue
            val error = catalog.errors[kind]
            pref.summary = when {
                busy == kind -> downloadSummary(ctx, catalog)
                VoiceModelManager.isReady(kind) -> ctx.getString(
                    R.string.voice_model_row_ready,
                    formatSize(VoiceModelManager.modelSizeBytes(kind)),
                )
                error != null -> ctx.getString(R.string.voice_model_row_error, error)
                else -> ctx.getString(R.string.voice_model_row_missing, kind.approxSizeMb)
            }
            pref.isEnabled = busy == null || busy == kind
        }
    }

    private fun downloadSummary(ctx: android.content.Context, catalog: VoiceModelManager.Catalog): String {
        return if (catalog.totalBytes > 0) {
            val pct = (catalog.downloadedBytes * 100 / catalog.totalBytes).toInt().coerceIn(0, 100)
            ctx.getString(R.string.voice_model_status_downloading, pct)
        } else {
            ctx.getString(
                R.string.voice_model_status_downloading_bytes,
                catalog.downloadedBytes / (1024L * 1024L),
            )
        }
    }

    private fun onModelClicked(kind: VoiceAsrKind) {
        if (VoiceModelManager.isDownloadInProgress()) {
            if (VoiceModelManager.catalog.value.downloadingKind != kind) {
                context?.toast(R.string.voice_model_download_busy)
            }
            return
        }
        if (VoiceModelManager.isReady(kind)) {
            showReadyActions(kind)
        } else {
            startDownload(kind)
        }
    }

    private fun showReadyActions(kind: VoiceAsrKind) {
        val ctx = context ?: return
        val name = ctx.getString(kind.stringRes)
        AlertDialog.Builder(ctx)
            .setTitle(name)
            .setItems(
                arrayOf(
                    ctx.getString(R.string.voice_model_redownload),
                    ctx.getString(R.string.voice_model_delete),
                )
            ) { _, which ->
                when (which) {
                    0 -> confirmRedownload(kind)
                    1 -> confirmDelete(kind)
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun confirmRedownload(kind: VoiceAsrKind) {
        val ctx = context ?: return
        AlertDialog.Builder(ctx)
            .setTitle(R.string.voice_model_redownload)
            .setMessage(
                ctx.getString(
                    R.string.voice_model_redownload_confirm,
                    ctx.getString(kind.stringRes),
                    kind.approxSizeMb,
                )
            )
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                VoiceModelManager.deleteModel(kind)
                startDownload(kind)
            }
            .show()
    }

    private fun startDownload(kind: VoiceAsrKind) {
        val ctx = context ?: return
        ctx.toast(ctx.getString(R.string.voice_input_model_download_start, kind.approxSizeMb))
        VoiceModelManager.ensureDownloaded(
            kind = kind,
            onSuccess = { context?.toast(R.string.voice_input_model_download_done) },
            onFailure = { context?.toast(R.string.voice_input_model_download_error) },
        )
    }

    private fun confirmDelete(kind: VoiceAsrKind) {
        val ctx = context ?: return
        AlertDialog.Builder(ctx)
            .setTitle(R.string.voice_model_delete)
            .setMessage(
                ctx.getString(
                    R.string.voice_model_delete_confirm,
                    ctx.getString(kind.stringRes),
                    kind.approxSizeMb,
                )
            )
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                VoiceModelManager.deleteModel(kind)
                ctx.toast(R.string.voice_model_deleted)
            }
            .show()
    }

    private fun formatSize(bytes: Long): String {
        return if (bytes < 1024 * 1024L) "${bytes / 1024} KB"
        else "${bytes / (1024 * 1024)} MB"
    }
}
