/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.data.voice

import org.fcitx.fcitx5.android.R
import org.fcitx.fcitx5.android.data.prefs.ManagedPreferenceEnum
import java.util.Locale

/**
 * TinyASR 一次只认一种语言，而且每种语言属于一份模型包。
 * [Auto] 先听说话内容再选语言；听不清或太短时用系统语言，系统语言不在列表里时用简体中文。
 * 英语走 en-ru-uk，这份的英语错误率低于另外几份带英语的包。
 */
enum class VoiceTinyAsrLang(
    val code: String,
    val pack: String,
    override val stringRes: Int,
) : ManagedPreferenceEnum {
    Auto("", "", R.string.voice_tinyasr_lang_auto),
    ZhHans("zh-Hans", "zh", R.string.voice_tinyasr_lang_zh_hans),
    ZhHant("zh-Hant", "zh", R.string.voice_tinyasr_lang_zh_hant),
    Yue("yue", "yue", R.string.voice_tinyasr_lang_yue),
    En("en", "en-ru-uk", R.string.voice_tinyasr_lang_en),
    Ja("ja", "ja", R.string.voice_tinyasr_lang_ja),
    Ko("ko", "ko", R.string.voice_tinyasr_lang_ko),
    Es("es", "en-es-it-pt", R.string.voice_tinyasr_lang_es),
    It("it", "en-es-it-pt", R.string.voice_tinyasr_lang_it),
    Pt("pt", "en-es-it-pt", R.string.voice_tinyasr_lang_pt),
    Fr("fr", "fr-de", R.string.voice_tinyasr_lang_fr),
    De("de", "fr-de", R.string.voice_tinyasr_lang_de),
    Ru("ru", "en-ru-uk", R.string.voice_tinyasr_lang_ru),
    Uk("uk", "en-ru-uk", R.string.voice_tinyasr_lang_uk),
    Nl("nl", "nl-sv-no-da-is-af", R.string.voice_tinyasr_lang_nl),
    Sv("sv", "nl-sv-no-da-is-af", R.string.voice_tinyasr_lang_sv),
    Nb("no-Bokmål", "nl-sv-no-da-is-af", R.string.voice_tinyasr_lang_nb),
    Nn("no-Nynorsk", "nl-sv-no-da-is-af", R.string.voice_tinyasr_lang_nn),
    Da("da", "nl-sv-no-da-is-af", R.string.voice_tinyasr_lang_da),
    Is("is", "nl-sv-no-da-is-af", R.string.voice_tinyasr_lang_is),
    Af("af", "nl-sv-no-da-is-af", R.string.voice_tinyasr_lang_af),
    Pl("pl", "pl-cs-sk", R.string.voice_tinyasr_lang_pl),
    Cs("cs", "pl-cs-sk", R.string.voice_tinyasr_lang_cs),
    Sk("sk", "pl-cs-sk", R.string.voice_tinyasr_lang_sk),
    Ro("ro", "ro-sq", R.string.voice_tinyasr_lang_ro),
    Sq("sq", "ro-sq", R.string.voice_tinyasr_lang_sq),
    El("el", "el", R.string.voice_tinyasr_lang_el),
    Hu("hu", "hu-fi-et", R.string.voice_tinyasr_lang_hu),
    Fi("fi", "hu-fi-et", R.string.voice_tinyasr_lang_fi),
    Et("et", "hu-fi-et", R.string.voice_tinyasr_lang_et),
    Lt("lt", "lt-lv", R.string.voice_tinyasr_lang_lt),
    Lv("lv", "lt-lv", R.string.voice_tinyasr_lang_lv),
    Bg("bg", "bg-sr-hr-bs-sl-mk", R.string.voice_tinyasr_lang_bg),
    Sr("sr", "bg-sr-hr-bs-sl-mk", R.string.voice_tinyasr_lang_sr),
    SrLatn("sr_latn", "bg-sr-hr-bs-sl-mk", R.string.voice_tinyasr_lang_sr_latn),
    Hr("hr", "bg-sr-hr-bs-sl-mk", R.string.voice_tinyasr_lang_hr),
    Bs("bs", "bg-sr-hr-bs-sl-mk", R.string.voice_tinyasr_lang_bs),
    Sl("sl", "bg-sr-hr-bs-sl-mk", R.string.voice_tinyasr_lang_sl),
    Mk("mk", "bg-sr-hr-bs-sl-mk", R.string.voice_tinyasr_lang_mk),
    Be("be", "be", R.string.voice_tinyasr_lang_be),
    Tr("tr", "tr-az", R.string.voice_tinyasr_lang_tr),
    Az("az", "tr-az", R.string.voice_tinyasr_lang_az),
    Ar("ar", "ar", R.string.voice_tinyasr_lang_ar),
    He("he", "he", R.string.voice_tinyasr_lang_he),
    Fa("fa", "fa", R.string.voice_tinyasr_lang_fa),
    Hi("hi", "hi-mr-ur", R.string.voice_tinyasr_lang_hi),
    Mr("mr", "hi-mr-ur", R.string.voice_tinyasr_lang_mr),
    Ur("ur", "hi-mr-ur", R.string.voice_tinyasr_lang_ur),
    Bn("bn", "bn", R.string.voice_tinyasr_lang_bn),
    Gu("gu", "gu-bn-pa-si-or-as", R.string.voice_tinyasr_lang_gu),
    Pa("pa", "gu-bn-pa-si-or-as", R.string.voice_tinyasr_lang_pa),
    Si("si", "gu-bn-pa-si-or-as", R.string.voice_tinyasr_lang_si),
    Or("or", "gu-bn-pa-si-or-as", R.string.voice_tinyasr_lang_or),
    As("as", "gu-bn-pa-si-or-as", R.string.voice_tinyasr_lang_as),
    Ta("ta", "ta-te-kn-ml", R.string.voice_tinyasr_lang_ta),
    Te("te", "ta-te-kn-ml", R.string.voice_tinyasr_lang_te),
    Kn("kn", "ta-te-kn-ml", R.string.voice_tinyasr_lang_kn),
    Ml("ml", "ta-te-kn-ml", R.string.voice_tinyasr_lang_ml),
    Th("th", "th-lo", R.string.voice_tinyasr_lang_th),
    Lo("lo", "th-lo", R.string.voice_tinyasr_lang_lo),
    Vi("vi", "vi", R.string.voice_tinyasr_lang_vi),
    Id("id", "id-ms", R.string.voice_tinyasr_lang_id),
    Ms("ms", "id-ms", R.string.voice_tinyasr_lang_ms),
    Km("km", "en-km", R.string.voice_tinyasr_lang_km),
    My("my", "my", R.string.voice_tinyasr_lang_my),
    Ka("ka", "ka-hy", R.string.voice_tinyasr_lang_ka),
    Hy("hy", "ka-hy", R.string.voice_tinyasr_lang_hy),
    Kk("kk", "kk-ky", R.string.voice_tinyasr_lang_kk),
    Ky("ky", "kk-ky", R.string.voice_tinyasr_lang_ky),
    UzLatn("uz-Latn", "uz", R.string.voice_tinyasr_lang_uz_latn),
    UzCyrl("uz-Cyrl", "uz", R.string.voice_tinyasr_lang_uz_cyrl),
    Mn("mn", "mn", R.string.voice_tinyasr_lang_mn),
    Tg("tg", "tg", R.string.voice_tinyasr_lang_tg),
    Tk("tk", "tk", R.string.voice_tinyasr_lang_tk),
    Tt("tt", "tt-ba", R.string.voice_tinyasr_lang_tt),
    Ba("ba", "tt-ba", R.string.voice_tinyasr_lang_ba),
    KuKurmanji("ku-Kurmanji", "ku", R.string.voice_tinyasr_lang_ku_kmr),
    KuSorani("ku-Sorani", "ku", R.string.voice_tinyasr_lang_ku_ckb),
    Am("am", "am", R.string.voice_tinyasr_lang_am),
    ;

    companion object {
        fun resolve(choice: VoiceTinyAsrLang, locale: Locale = Locale.getDefault()): VoiceTinyAsrLang {
            if (choice != Auto) return choice
            return fromLocale(locale)
        }

        fun fromLocale(locale: Locale): VoiceTinyAsrLang {
            val language = locale.language.lowercase(Locale.ROOT)
            val script = locale.script
            val country = locale.country.uppercase(Locale.ROOT)
            if (language == "zh" || language == "yue") {
                if (language == "yue") return Yue
                val hant = script.equals("Hant", ignoreCase = true) ||
                    country == "TW" || country == "HK" || country == "MO"
                return if (hant) ZhHant else ZhHans
            }
            if (language == "no" || language == "nb") return Nb
            if (language == "nn") return Nn
            if (language == "sr") {
                return if (script.equals("Latn", ignoreCase = true)) SrLatn else Sr
            }
            if (language == "uz") {
                return if (script.equals("Cyrl", ignoreCase = true)) UzCyrl else UzLatn
            }
            if (language == "ku" || language == "kmr") return KuKurmanji
            if (language == "ckb") return KuSorani
            return entries.firstOrNull { it.code.equals(language, ignoreCase = true) } ?: ZhHans
        }
    }
}
