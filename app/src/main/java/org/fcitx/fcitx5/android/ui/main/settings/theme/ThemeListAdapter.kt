/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2021-2026 Fcitx5 for Android Contributors
 */
package org.fcitx.fcitx5.android.ui.main.settings.theme

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import org.fcitx.fcitx5.android.data.theme.Theme
import splitties.views.dsl.core.Ui

/** One card in the theme grid. Follow-system cards carry both sides of a pair. */
data class ThemeChoice(
    val id: String,
    val preview: Theme,
    val title: String,
    val light: Theme? = null,
    val dark: Theme? = null,
) {
    val editable: Theme.Custom?
        get() = preview as? Theme.Custom
}

abstract class ThemeListAdapter : RecyclerView.Adapter<ThemeListAdapter.ViewHolder>() {
    class ViewHolder(val ui: Ui) : RecyclerView.ViewHolder(ui.root)

    val entries = mutableListOf<ThemeChoice>()

    private var selectedIds = emptySet<String>()

    fun setChoices(choices: List<ThemeChoice>) {
        entries.clear()
        entries.addAll(choices)
        notifyDataSetChanged()
    }

    fun setSelectedIds(ids: Set<String>) {
        if (selectedIds == ids) return
        selectedIds = ids
        notifyDataSetChanged()
    }

    fun prependChoice(choice: ThemeChoice) {
        entries.add(0, choice)
        notifyItemInserted(OFFSET)
    }

    fun removeChoice(id: String) {
        val index = entries.indexOfFirst { it.id == id || it.preview.name == id }
        if (index < 0) return
        entries.removeAt(index)
        notifyItemRemoved(index + OFFSET)
    }

    fun replaceChoice(choice: ThemeChoice) {
        val index = entries.indexOfFirst { it.preview.name == choice.preview.name }
        if (index < 0) {
            prependChoice(choice)
            return
        }
        entries.removeAt(index)
        entries.add(0, choice)
        notifyItemMoved(index + OFFSET, OFFSET)
        notifyItemChanged(OFFSET)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(
            when (viewType) {
                ADD_THEME -> NewThemeEntryUi(parent.context)
                THEME -> ThemeThumbnailUi(parent.context)
                else -> throw IllegalArgumentException(INVALID_TYPE + viewType)
            }
        )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        when (val it = getItemViewType(position)) {
            ADD_THEME -> holder.ui.root.setOnClickListener { onAddNewTheme() }
            THEME -> (holder.ui as ThemeThumbnailUi).apply {
                val choice = entries[position - OFFSET]
                val theme = choice.preview
                setTheme(theme, choice.title)
                setChecked(
                    if (choice.id in selectedIds) ThemeThumbnailUi.State.Selected
                    else ThemeThumbnailUi.State.Normal
                )
                root.setOnClickListener {
                    onSelectTheme(choice)
                }
                root.setOnLongClickListener {
                    if (theme is Theme.Custom) {
                        onExportTheme(theme)
                        true
                    } else if (theme is Theme.Monet) {
                        onExportTheme(theme.toCustom())
                        true
                    } else false
                }
                editButton.setOnClickListener {
                    if (theme is Theme.Custom) onEditTheme(theme)
                }
            }
            else -> throw IllegalArgumentException(INVALID_TYPE + it)
        }
    }

    override fun getItemCount() = entries.size + 1

    override fun getItemViewType(position: Int) = if (position == 0) ADD_THEME else THEME

    abstract fun onAddNewTheme()

    abstract fun onSelectTheme(choice: ThemeChoice)

    abstract fun onEditTheme(theme: Theme.Custom)

    abstract fun onExportTheme(theme: Theme.Custom)

    companion object {
        const val OFFSET = 1

        const val ADD_THEME = 0
        const val THEME = 1

        const val INVALID_TYPE = "Invalid ItemView Type: "
    }
}
