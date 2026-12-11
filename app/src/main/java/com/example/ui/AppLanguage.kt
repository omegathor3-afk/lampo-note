package com.example.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.monetization.findActivity
import com.example.ui.i18n.AppStringsAr
import com.example.ui.i18n.AppStringsDe
import com.example.ui.i18n.AppStringsDefinition
import com.example.ui.i18n.AppStringsEn
import com.example.ui.i18n.AppStringsEs
import com.example.ui.i18n.AppStringsFr
import com.example.ui.i18n.AppStringsJa
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.DateFormat
import java.text.NumberFormat
import java.util.Date
import java.util.Locale

enum class AppLanguage(val code: String, val displayName: String, val nativeName: String, val flag: String, val isRtl: Boolean) {
    ENGLISH("en", "English", "English", "🇺🇸", false),
    ARABIC("ar", "Arabic", "العربية", "🇸🇦", true),
    JAPANESE("ja", "Japanese", "日本語", "🇯🇵", false),
    GERMAN("de", "German", "Deutsch", "🇩🇪", false),
    SPANISH("es", "Spanish", "Español", "🇪🇸", false),
    FRENCH("fr", "French", "Français", "🇫🇷", false);

    fun toJavaLocale(): Locale = when (this) {
        ENGLISH -> Locale.ENGLISH
        JAPANESE -> Locale.JAPANESE
        GERMAN -> Locale.GERMAN
        FRENCH -> Locale.FRENCH
        else -> Locale.forLanguageTag(code)
    }
}

fun AppLanguage.strings(): AppStringsDefinition = when (this) {
    AppLanguage.ENGLISH -> AppStringsEn
    AppLanguage.ARABIC -> AppStringsAr
    AppLanguage.JAPANESE -> AppStringsJa
    AppLanguage.GERMAN -> AppStringsDe
    AppLanguage.SPANISH -> AppStringsEs
    AppLanguage.FRENCH -> AppStringsFr
}

object LocaleManager {
    private val _currentLanguage = MutableStateFlow(AppLanguage.ENGLISH)
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    private const val PREFS_NAME = "space_ocean_locale_prefs"
    private const val KEY_LANG = "preferred_language"

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val code = prefs.getString(KEY_LANG, null)
        if (code != null) {
            val found = AppLanguage.values().firstOrNull { it.code == code }
            if (found != null) {
                _currentLanguage.value = found
                applyLocale(context, found)
            }
        } else {
            // Nothing chosen yet: follow the phone. An Arabic phone opens an Arabic
            // app with no screen in between, and the switch in settings is still
            // there for anyone who wants another language. Not stored, so a later
            // change of the phone's language still follows.
            val device = AppLanguage.values()
                .firstOrNull { it.code == Locale.getDefault().language }
                ?: AppLanguage.ENGLISH
            _currentLanguage.value = device
            applyLocale(context, device)
        }
    }

    fun setLanguage(language: AppLanguage, context: Context? = null) {
        _currentLanguage.value = language
        if (context != null) {
            applyLocale(context, language)
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_LANG, language.code)
                .apply()
        }
    }

    fun applyLocale(context: Context, language: AppLanguage) {
        try {
            val locale = language.toJavaLocale()
            Locale.setDefault(locale)
            val res = context.resources
            val config = android.content.res.Configuration(res.configuration)
            config.setLocale(locale)
            config.setLayoutDirection(locale)
            @Suppress("DEPRECATION")
            res.updateConfiguration(config, res.displayMetrics)
        } catch (_: Exception) {}
    }

    /**
     * Locale-aware number formatter
     */
    fun formatNumber(number: Number, language: AppLanguage = _currentLanguage.value): String {
        return NumberFormat.getInstance(language.toJavaLocale()).format(number)
    }

    /**
     * Locale-aware date formatter
     */
    fun formatDate(date: Date, language: AppLanguage = _currentLanguage.value): String {
        return DateFormat.getDateInstance(DateFormat.MEDIUM, language.toJavaLocale()).format(date)
    }

    /**
     * Locale-aware date and time formatter
     */
    fun formatDateTime(date: Date, language: AppLanguage = _currentLanguage.value): String {
        return DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, language.toJavaLocale()).format(date)
    }
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.ENGLISH }

object AppStrings {
    fun appName(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().appName()
    fun appSubtitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().appSubtitle()
    fun searchPlaceholder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().searchPlaceholder()
    fun allNotes(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().allNotes()
    fun newList(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().newList()
    fun noNotesYet(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().noNotesYet()
    fun noNotesHint(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().noNotesHint()

    // Settings
    fun settingsTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().settingsTitle()
    fun languageSection(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().languageSection()
    fun languageSubtitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().languageSubtitle()
    fun highContrast(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().highContrast()
    fun highContrastDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().highContrastDesc()
    fun lowPower(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().lowPower()
    fun lowPowerDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().lowPowerDesc()
    fun vaultPin(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().vaultPin()
    fun vaultPinDefault(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().vaultPinDefault()
    fun close(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().close()

    // Themes & Animations
    fun themesAndAnimationsTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().themesAndAnimationsTitle()
    fun themesAndAnimationsDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().themesAndAnimationsDesc()
    fun themesTab(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().themesTab()
    fun animationsTab(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().animationsTab()

    // Card menu & Actions
    fun openInReader(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().openInReader()
    fun lockNote(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().lockNote()
    fun unlockNote(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().unlockNote()
    fun moveToList(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().moveToList()
    fun copyMarkdown(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().copyMarkdown()
    fun deleteNote(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().deleteNote()
    fun lockedWithPin(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().lockedWithPin()

    // Editor
    fun titlePlaceholder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().titlePlaceholder()
    fun contentPlaceholder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().contentPlaceholder()
    fun words(lang: AppLanguage = LocaleManager.currentLanguage.value, count: Int) = lang.strings().words(count)
    fun inspireButton(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().inspireButton()
    fun readerMode(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().readerMode()
    fun moodLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().moodLabel()
    fun assignList(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().assignList()

    // Cosmic Muse
    fun museTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().museTitle()
    fun museSubtitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().museSubtitle()
    fun inspiringWordsTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().inspiringWordsTitle()
    fun useStarterSentence(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().useStarterSentence()
    fun inspireFromWriting(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().inspireFromWriting()
    fun inspireNextLine(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().inspireNextLine()
    fun appendToNote(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().appendToNote()
    fun nextSuggestion(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().nextSuggestion()
    fun appendedSuccess(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().appendedSuccess()

    // Gemini AI Suggestion Sheet
    fun aiSheetTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiSheetTitle()
    fun aiSheetSubtitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiSheetSubtitle()
    fun aiActionFinish(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiActionFinish()
    fun aiActionExpand(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiActionExpand()
    fun aiActionIdeas(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiActionIdeas()
    fun aiActionCustom(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiActionCustom()
    fun aiToneLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiToneLabel()
    fun aiGenerateBtn(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiGenerateBtn()
    fun aiGenerating(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiGenerating()
    fun aiAppendBtn(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiAppendBtn()
    fun aiReplaceBtn(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiReplaceBtn()
    fun aiCopyBtn(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiCopyBtn()
    fun aiCopiedToast(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiCopiedToast()
    fun aiCustomPlaceholder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiCustomPlaceholder()

    // Music Player Bar
    fun playingNow(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().playingNow()
    fun tapToPlay(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().tapToPlay()
    fun ambientSoundscapes(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().ambientSoundscapes()
    fun ambientDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().ambientDesc()
    fun speakerBoost(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().speakerBoost()
    fun speakerBoostDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().speakerBoostDesc()
    fun chooseLanguage(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().chooseLanguage()
    fun languagePickerTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().languagePickerTitle()
    fun languagePickerDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().languagePickerDesc()
    fun emptyTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().emptyTitle()
    fun emptySubtitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().emptySubtitle()
    fun volumePercent(lang: AppLanguage = LocaleManager.currentLanguage.value, pct: Int) = lang.strings().volumePercent(pct)
    fun spaceMusicCategory(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().spaceMusicCategory()
    fun trackCount(lang: AppLanguage = LocaleManager.currentLanguage.value, count: Int) = lang.strings().trackCount(count)
    fun notesTab(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().notesTab()
    fun musicPlaylistsTab(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().musicPlaylistsTab()
    fun playListTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().playListTitle()
    fun tracksInList(lang: AppLanguage = LocaleManager.currentLanguage.value, count: Int) = lang.strings().tracksInList(count)
    fun quickPlay(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().quickPlay()

    // Monetization & Access
    fun monetizationTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().monetizationTitle()
    fun monetizationSubtitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().monetizationSubtitle()
    fun adFreeStatus(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().adFreeStatus()
    fun permanentAdFreeActive(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().permanentAdFreeActive()
    fun adFreeActiveUntil(lang: AppLanguage = LocaleManager.currentLanguage.value, time: String) = lang.strings().adFreeActiveUntil(time)
    fun standardFreeMode(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().standardFreeMode()
    fun aiAccessStatus(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiAccessStatus()
    fun aiAccessActiveUntil(lang: AppLanguage = LocaleManager.currentLanguage.value, time: String, remaining: Int, limit: Int) = lang.strings().aiAccessActiveUntil(time, remaining, limit)
    fun aiAccessInactive(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiAccessInactive()
    fun removeAdsHeader(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().removeAdsHeader()
    fun watchOneAd24h(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().watchOneAd24h()
    fun watchOneAdDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().watchOneAdDesc()
    fun watchAdBtn(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().watchAdBtn()
    fun extendAdFreePass(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().extendAdFreePass()
    fun buyPermanentHeader(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().buyPermanentHeader()
    fun buyPermanentDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().buyPermanentDesc()
    fun buyPermanentBtn(lang: AppLanguage = LocaleManager.currentLanguage.value, price: String) = lang.strings().buyPermanentBtn(price)
    fun aiAccessHeader(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiAccessHeader()
    fun aiAccessExplanation(lang: AppLanguage = LocaleManager.currentLanguage.value, limit: Int) = lang.strings().aiAccessExplanation(limit)
    fun hubTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().hubTitle()
    fun activePassesHeader(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().activePassesHeader()
    fun standardFree(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().standardFree()
    fun timeLeft(lang: AppLanguage = LocaleManager.currentLanguage.value, time: String) = lang.strings().timeLeft(time)
    fun aiCoWriter(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiCoWriter()
    fun inactive(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().inactive()
    fun aiLeftToday(lang: AppLanguage = LocaleManager.currentLanguage.value, remaining: Int, limit: Int) = lang.strings().aiLeftToday(remaining, limit)
    fun adNoContext(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().adNoContext()
    fun adDismissedEarly(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().adDismissedEarly()
    fun rewardedFailed(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().rewardedFailed()
    fun playVersionOnly(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().playVersionOnly()
    fun bannersDisabledForever(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().bannersDisabledForever()
    fun adStep(lang: AppLanguage = LocaleManager.currentLanguage.value, index: Int, done: Boolean) = lang.strings().adStep(index, done)
    fun aiDailyLimitInfo(lang: AppLanguage = LocaleManager.currentLanguage.value, limit: Int) = lang.strings().aiDailyLimitInfo(limit)
    fun loadingRewarded(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().loadingRewarded()
    fun adNotFinished(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().adNotFinished()
    fun ruledLines(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().ruledLines()
    fun pageBorder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().pageBorder()
    fun showPageNumber(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().showPageNumber()
    fun cosmicInspiration(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cosmicInspiration()
    fun translationTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().translationTitle()
    fun writerToolsTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().writerToolsTitle()
    fun closeToolsCd(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().closeToolsCd()
    fun offlineTranslatorTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().offlineTranslatorTitle()
    fun offlineTranslatorSubtitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().offlineTranslatorSubtitle()
    fun aiAdProgress(lang: AppLanguage = LocaleManager.currentLanguage.value, completed: Int, required: Int) = lang.strings().aiAdProgress(completed, required)
    fun watchAiAdBtn(lang: AppLanguage = LocaleManager.currentLanguage.value, step: Int, total: Int) = lang.strings().watchAiAdBtn(step, total)
    fun aiUnlockedToast(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiUnlockedToast()
    fun adsDisabledToast(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().adsDisabledToast()
    fun adUnavailableToast(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().adUnavailableToast()
    fun dailyAiLimitReached(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().dailyAiLimitReached()
    fun unlockAiFor24h(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().unlockAiFor24h()
    fun maybeLater(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().maybeLater()

    // Common Buttons & Dialog Actions
    fun save(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().save()
    fun cancel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cancel()
    fun done(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().done()
    fun edit(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().edit()
    fun back(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().back()
    fun delete(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().delete()
    fun share(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().share()
    fun copied(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().copied()
    fun confirm(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().confirm()
    fun retry(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().retry()
    fun ok(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().ok()
    fun remove(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().remove()

    // List Creation Dialog
    fun createListTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().createListTitle()
    fun listNamePlaceholder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().listNamePlaceholder()
    fun chooseIcon(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().chooseIcon()

    // Backup & Export Dialog
    fun backupTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().backupTitle()
    fun backupSubtitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().backupSubtitle()
    fun exportAllJson(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().exportAllJson()
    fun importJsonPlaceholder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().importJsonPlaceholder()
    fun restoreBackupBtn(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().restoreBackupBtn()
    fun backupExportSuccess(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().backupExportSuccess()
    fun backupRestoreSuccess(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().backupRestoreSuccess()

    // Writer Tools
    fun fontSizeLabel(lang: AppLanguage = LocaleManager.currentLanguage.value, sp: Int) = lang.strings().fontSizeLabel(sp)
    fun lineSpacingLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().lineSpacingLabel()
    fun paperTextureLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().paperTextureLabel()

    // Voice & Pronunciation
    fun pronunciationRuleTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().pronunciationRuleTitle()
    fun wordToReplaceLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().wordToReplaceLabel()
    fun pronounceAsLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().pronounceAsLabel()
    fun previewVoice(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().previewVoice()

    // Notifications
    fun musicChannelName(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().musicChannelName()
    fun musicChannelDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().musicChannelDesc()
    fun playbackChannelName(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().playbackChannelName()
    fun playbackChannelDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().playbackChannelDesc()
    fun nowPlayingTitle(lang: AppLanguage = LocaleManager.currentLanguage.value, category: String) = lang.strings().nowPlayingTitle(category)
    fun ambientSynthesizer(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().ambientSynthesizer()
    fun actionPlay(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().actionPlay()
    fun actionPause(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().actionPause()
    fun actionNext(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().actionNext()
    fun actionPrevious(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().actionPrevious()
    fun actionStop(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().actionStop()
    fun statusPlaying(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().statusPlaying()
    fun statusPaused(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().statusPaused()

    // Google Play Billing
    fun billingPurchasing(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().billingPurchasing()
    fun billingPurchasedSuccess(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().billingPurchasedSuccess()
    fun billingPurchaseCancelled(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().billingPurchaseCancelled()
    fun billingPurchasePending(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().billingPurchasePending()
    fun billingRestoreSuccess(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().billingRestoreSuccess()
    fun billingRestoreNoneFound(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().billingRestoreNoneFound()
    fun billingError(lang: AppLanguage = LocaleManager.currentLanguage.value, error: String) = lang.strings().billingError(error)
    fun billingNotAvailable(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().billingNotAvailable()

    // Privacy Policy & Terms
    fun privacyPolicyTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().privacyPolicyTitle()
    fun termsOfServiceTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().termsOfServiceTitle()
    fun privacyIntro(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().privacyIntro()
    fun privacyDataCollected(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().privacyDataCollected()
    fun privacyAdMobSection(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().privacyAdMobSection()
    fun privacyBillingSection(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().privacyBillingSection()
    fun privacyGeminiAiSection(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().privacyGeminiAiSection()
    fun privacyLocalStorageSection(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().privacyLocalStorageSection()
    fun privacyRetentionSection(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().privacyRetentionSection()
    fun privacyRightsSection(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().privacyRightsSection()
    fun privacyChildrenSection(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().privacyChildrenSection()
    fun privacyContactSection(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().privacyContactSection()
    fun privacyLastUpdated(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().privacyLastUpdated()
    fun termsUsage(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().termsUsage()
    fun termsAiDisclaimer(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().termsAiDisclaimer()
    fun termsPurchases(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().termsPurchases()
    fun termsRefunds(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().termsRefunds()
    fun termsLiability(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().termsLiability()
    fun termsContact(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().termsContact()
    fun viewPrivacyPolicy(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().viewPrivacyPolicy()
    fun viewTermsOfService(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().viewTermsOfService()
    fun consentPrivacyOptions(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().consentPrivacyOptions()

    // Content Descriptions
    fun cdSelected(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdSelected()

    // Accessibility labels: every contentDescription the screens use goes
    // through these, so a screen reader speaks the app's language.
    fun cdActiveTrack(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdActiveTrack()
    fun cdAllNotes(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdAllNotes()
    fun cdAmbientMusicStatus(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdAmbientMusicStatus()
    fun cdAnnotations(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdAnnotations()
    fun cdBiometricVerify(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdBiometricVerify()
    fun cdClose(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdClose()
    fun cdCloseTools(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdCloseTools()
    fun cdCopySuggestion(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdCopySuggestion()
    fun cdCosmicMuse(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdCosmicMuse()
    fun cdCreateList(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdCreateList()
    fun cdCreateNewList(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdCreateNewList()
    fun cdCreateNewWriting(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdCreateNewWriting()
    fun cdCreateWriting(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdCreateWriting()
    fun cdDeleteChapter(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdDeleteChapter()
    fun cdDeleteDigit(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdDeleteDigit()
    fun cdDeleteHighlight(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdDeleteHighlight()
    fun cdDeleteSticker(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdDeleteSticker()
    fun cdDoneEditingSticker(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdDoneEditingSticker()
    fun cdDuplicateSticker(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdDuplicateSticker()
    fun cdEnlargeSticker(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdEnlargeSticker()
    fun cdExitReader(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdExitReader()
    fun cdExportJson(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdExportJson()
    fun cdGeminiAi(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdGeminiAi()
    fun cdImportJson(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdImportJson()
    fun cdLanguage(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdLanguage()
    fun cdLocked(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdLocked()
    fun cdLockedEntry(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdLockedEntry()
    fun cdManageFolders(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdManageFolders()
    fun cdNewSuggestion(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdNewSuggestion()
    fun cdNextChapter(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdNextChapter()
    fun cdNextSegment(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdNextSegment()
    fun cdNextTrack(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdNextTrack()
    fun cdOptions(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdOptions()
    fun cdPlayPause(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdPlayPause()
    fun cdPlaying(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdPlaying()
    fun cdPomodoro(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdPomodoro()
    fun cdPremium(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdPremium()
    fun cdPremiumAccess(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdPremiumAccess()
    fun cdPreviousChapter(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdPreviousChapter()
    fun cdPreviousSegment(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdPreviousSegment()
    fun cdQuote(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdQuote()
    fun cdReadAloud(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdReadAloud()
    fun cdReadMode(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdReadMode()
    fun cdRegenerateSuggestion(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdRegenerateSuggestion()
    fun cdRenameChapter(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdRenameChapter()
    fun cdRepeatMode(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdRepeatMode()
    fun cdRotateSticker(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdRotateSticker()
    fun cdSaveAndGoBack(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdSaveAndGoBack()
    fun cdSearch(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdSearch()
    fun cdSettingsAccessibility(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdSettingsAccessibility()
    fun cdShrinkSticker(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdShrinkSticker()
    fun cdShuffle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdShuffle()
    fun cdSpeakerBoost(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdSpeakerBoost()
    fun cdStop(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdStop()
    fun cdStopReading(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdStopReading()
    fun cdSuggestAnother(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdSuggestAnother()
    fun cdSync(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdSync()
    fun cdSyncBackup(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdSyncBackup()
    fun cdThemes(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdThemes()
    fun cdThemesAndAnimations(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdThemesAndAnimations()
    fun cdTranslator(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdTranslator()
    fun cdVaultSecurity(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdVaultSecurity()
    fun cdVolume(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdVolume()
    fun cdToggleTimer(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdToggleTimer()
    fun cdResetTimer(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdResetTimer()
    fun cdSkipStage(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdSkipStage()
    fun cdToggleAudio(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdToggleAudio()
    fun cdReset(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdReset()
    fun cdRemoveTag(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdRemoveTag()
    fun cdDeleteTagFromDatabase(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdDeleteTagFromDatabase()
    fun cdSwapLanguages(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdSwapLanguages()
    fun cdClear(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdClear()
    fun cdPaste(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdPaste()
    fun cdPronounce(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdPronounce()
    fun cdCopyTranslation(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdCopyTranslation()
    fun cdEditFolder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdEditFolder()
    fun cdDeleteFolder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdDeleteFolder()
    fun cdChangeFolder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdChangeFolder()
    fun cdAddTag(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdAddTag()
    fun cdWriterTools(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdWriterTools()
    fun cdPreviewVoice(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdPreviewVoice()
    fun cdRemoveRule(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdRemoveRule()
    fun cdSyncStatus(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdSyncStatus()
    fun cdOfflineReady(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdOfflineReady()
    fun cdBack(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdBack()
    fun cdChapters(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdChapters()
    fun cdNoChapters(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdNoChapters()
    fun cdMoreOptions(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdMoreOptions()
    fun cdAddNote(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdAddNote()
    fun cdSettings(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdSettings()
    fun settingsBasicSection(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().settingsBasicSection()
    fun settingsBasicSectionDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().settingsBasicSectionDesc()
    fun settingsVibesRow(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().settingsVibesRow()
    fun monetizationRowDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().monetizationRowDesc()
    fun translatorRow(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().translatorRow()
    fun translatorRowDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().translatorRowDesc()
    fun wordSuggestionsRow(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().wordSuggestionsRow()
    fun wordSuggestionsRowDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().wordSuggestionsRowDesc()
    fun localStorageRow(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().localStorageRow()
    fun localStorageStats(lang: AppLanguage = LocaleManager.currentLanguage.value, notes: Int, lists: Int, tags: Int, sessions: Int) = lang.strings().localStorageStats(notes, lists, tags, sessions)
    fun restorePurchases(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().restorePurchases()
    fun allPlaylists(lang: AppLanguage = LocaleManager.currentLanguage.value, count: String) = lang.strings().allPlaylists(count)
    fun writingIdeas(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().writingIdeas()
    fun writingIdeasFromApp(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().writingIdeasFromApp()
    fun untitledNote(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().untitledNote()
    fun noContentStarter(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().noContentStarter()
    fun aiSuggestPrompt(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiSuggestPrompt()
    fun aiGeminiPrompt(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiGeminiPrompt()
    fun styleCosmicPoetic(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().styleCosmicPoetic()
    fun styleDeepReflective(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().styleDeepReflective()
    fun styleClearConcise(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().styleClearConcise()
    fun styleCreativeStory(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().styleCreativeStory()
    fun aiPreparingIdeas(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiPreparingIdeas()
    fun aiSuggestIdeas(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiSuggestIdeas()
    fun syncBackupTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().syncBackupTitle()
    fun syncRealtimeActive(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().syncRealtimeActive()
    fun offlineAccessGuaranteed(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().offlineAccessGuaranteed()
    fun exportOptions(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().exportOptions()
    fun backupCopiedFull(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().backupCopiedFull()
    fun backupCopied(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().backupCopied()
    fun importBackup(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().importBackup()
    fun pasteBackupHint(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().pasteBackupHint()
    fun backupImported(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().backupImported()
    fun dataImported(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().dataImported()
    fun backupParseFailed(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().backupParseFailed()
    fun styleCosmicScifi(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().styleCosmicScifi()
    fun styleDeepOcean(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().styleDeepOcean()
    fun styleCreativeIdeas(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().styleCreativeIdeas()
    fun styleMidnightPeace(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().styleMidnightPeace()
    fun stylePhilosophy(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().stylePhilosophy()
    fun styleFocusFlow(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().styleFocusFlow()
    fun createOrganisedList(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().createOrganisedList()
    fun editListTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().editListTitle()
    fun listNameLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().listNameLabel()
    fun listNameExample(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().listNameExample()
    fun accentColor(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().accentColor()
    fun listNameRequired(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().listNameRequired()
    fun manageFoldersTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().manageFoldersTitle()
    fun manageFoldersSubtitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().manageFoldersSubtitle()
    fun notesCountLabel(lang: AppLanguage = LocaleManager.currentLanguage.value, noteCount: String) = lang.strings().notesCountLabel(noteCount)
    fun createNewFolder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().createNewFolder()
    fun deleteFolder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().deleteFolder()
    fun deleteFolderConfirm(lang: AppLanguage = LocaleManager.currentLanguage.value, name: String) = lang.strings().deleteFolderConfirm(name)
    fun offlineFullBadge(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().offlineFullBadge()
    fun fullLexiconTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().fullLexiconTitle()
    fun lexiconDownloadDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().lexiconDownloadDesc()
    fun downloadingDictionary(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().downloadingDictionary()
    fun lexiconInstalled(lang: AppLanguage = LocaleManager.currentLanguage.value, size: String) = lang.strings().lexiconInstalled(size)
    fun packUpdated(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().packUpdated()
    fun updatePack(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().updatePack()
    fun packInstalled(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().packInstalled()
    fun downloadFullPack(lang: AppLanguage = LocaleManager.currentLanguage.value, sizeMb: String) = lang.strings().downloadFullPack(sizeMb)
    fun englishLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().englishLabel()
    fun arabicLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().arabicLabel()
    fun quickPhrases(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().quickPhrases()
    fun arabicTranslation(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().arabicTranslation()
    fun englishTranslation(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().englishTranslation()
    fun translationCopied(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().translationCopied()
    fun insertIntoNote(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().insertIntoNote()
    fun pomodoroTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().pomodoroTitle()
    fun pomodoroSubtitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().pomodoroSubtitle()
    fun focusingOn(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().focusingOn()
    fun sprintOf(lang: AppLanguage = LocaleManager.currentLanguage.value, cycle: String) = lang.strings().sprintOf(cycle)
    fun readyToStart(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().readyToStart()
    fun flowActive(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().flowActive()
    fun pausedLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().pausedLabel()
    fun sessionCompleted(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().sessionCompleted()
    fun wordsWritten(lang: AppLanguage = LocaleManager.currentLanguage.value, wordsAdded: String) = lang.strings().wordsWritten(wordsAdded)
    fun pauseFlow(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().pauseFlow()
    fun resumeLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().resumeLabel()
    fun startFocus(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().startFocus()
    fun nextSession(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().nextSession()
    fun ambientSyncTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().ambientSyncTitle()
    fun ambientSyncDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().ambientSyncDesc()
    fun curatedSoundscapes(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().curatedSoundscapes()
    fun tagPickerTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().tagPickerTitle()
    fun tagPickerDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().tagPickerDesc()
    fun assignedToNote(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().assignedToNote()
    fun noTagsAssigned(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().noTagsAssigned()
    fun availableTags(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().availableTags()
    fun noTagsInLibrary(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().noTagsInLibrary()
    fun createNewTag(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().createNewTag()
    fun tagExampleHint(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().tagExampleHint()
    fun tagNameRequired(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().tagNameRequired()
    fun tagAccentColor(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().tagAccentColor()
    fun saveApplyTags(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().saveApplyTags()
    fun storyChaptersTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().storyChaptersTitle()
    fun chaptersInManuscript(lang: AppLanguage = LocaleManager.currentLanguage.value, count: String) = lang.strings().chaptersInManuscript(count)
    fun newChapterAdded(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().newChapterAdded()
    fun addChapter(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().addChapter()
    fun chapterPrefix(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().chapterPrefix()
    fun activeLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().activeLabel()
    fun wordsLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().wordsLabel()
    fun completedLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().completedLabel()
    fun draftLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().draftLabel()
    fun pomodoroToolsTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().pomodoroToolsTitle()
    fun pomodoroToolsDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().pomodoroToolsDesc()
    fun flowActiveFocus(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().flowActiveFocus()
    fun pauseLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().pauseLabel()
    fun startLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().startLabel()
    fun restartLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().restartLabel()
    fun expandLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().expandLabel()
    fun ambientSyncTitleShort(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().ambientSyncTitleShort()
    fun vaultLocked(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().vaultLocked()
    fun publicPage(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().publicPage()
    fun requiresPin(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().requiresPin()
    fun unlockedLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().unlockedLabel()
    fun moodTag(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().moodTag()
    fun notebookCollection(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().notebookCollection()
    fun noteTags(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().noteTags()
    fun editTags(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().editTags()
    fun noTagsLinked(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().noTagsLinked()
    fun readerPublishingTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().readerPublishingTitle()
    fun readerPublishingDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().readerPublishingDesc()
    fun openBookReader(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().openBookReader()
    fun shareText(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().shareText()
    fun pageImage(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().pageImage()
    fun generateStoryVideo(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().generateStoryVideo()
    fun storyVideoDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().storyVideoDesc()
    fun storyVideoTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().storyVideoTitle()
    fun storyVideoSubtitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().storyVideoSubtitle()
    fun videoStudioTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().videoStudioTitle()
    fun videoStudioDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().videoStudioDesc()
    fun untitledStory(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().untitledStory()
    fun calmPageDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().calmPageDesc()
    fun generatePreviewNow(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().generatePreviewNow()
    fun whatToWrite(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().whatToWrite()
    fun selectFormatDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().selectFormatDesc()
    fun backToWritingTypes(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().backToWritingTypes()
    fun storyStructure(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().storyStructure()
    fun structurePrompt(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().structurePrompt()
    fun chaptersLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().chaptersLabel()
    fun recommendedNovels(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().recommendedNovels()
    fun chaptersDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().chaptersDesc()
    fun noChapters(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().noChapters()
    fun noChaptersDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().noChaptersDesc()
    fun foldersLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().foldersLabel()
    fun allTags(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().allTags()
    fun startWriting(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().startWriting()
    fun untitledBookNote(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().untitledBookNote()
    fun moveToFolder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().moveToFolder()
    fun markdownCopied(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().markdownCopied()
    fun storyChaptersTab(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().storyChaptersTab()
    fun moveToListAction(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().moveToListAction()
    fun cartoonThemesTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cartoonThemesTitle()
    fun themeVibesList(lang: AppLanguage = LocaleManager.currentLanguage.value, count: String) = lang.strings().themeVibesList(count)
    fun vibesCount(lang: AppLanguage = LocaleManager.currentLanguage.value, count: String) = lang.strings().vibesCount(count)
    fun translatedNote(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().translatedNote()
    fun tracksCount(lang: AppLanguage = LocaleManager.currentLanguage.value, count: String) = lang.strings().tracksCount(count)
    fun saveAndBack(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().saveAndBack()
    fun readerLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().readerLabel()
    fun wordCountSuffix(lang: AppLanguage = LocaleManager.currentLanguage.value, wordCount: String) = lang.strings().wordCountSuffix(wordCount)
    fun listenLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().listenLabel()
    fun exitLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().exitLabel()
    fun savingLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().savingLabel()
    fun savedLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().savedLabel()
    fun retrySave(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().retrySave()
    fun autoLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().autoLabel()
    fun readerModeEnabled(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().readerModeEnabled()
    fun readLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().readLabel()
    fun translateLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().translateLabel()
    fun focusLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().focusLabel()
    fun toolsLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().toolsLabel()
    fun storyTitleHint(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().storyTitleHint()
    fun poemTitleHint(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().poemTitleHint()
    fun conversationTitleHint(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().conversationTitleHint()
    fun scriptTitleHint(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().scriptTitleHint()
    fun planTitleHint(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().planTitleHint()
    fun ideaTitleHint(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().ideaTitleHint()
    fun journalTitleHint(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().journalTitleHint()
    fun tagLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().tagLabel()
    fun poeticStanzas(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().poeticStanzas()
    fun speakerLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().speakerLabel()
    fun convertedToStory(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().convertedToStory()
    fun chapterLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().chapterLabel()
    fun writingLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().writingLabel()
    fun chapterOnePlaceholder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().chapterOnePlaceholder()
    fun poemPlaceholder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().poemPlaceholder()
    fun dialoguePlaceholder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().dialoguePlaceholder()
    fun scenePlaceholder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().scenePlaceholder()
    fun planPlaceholder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().planPlaceholder()
    fun ideaPlaceholder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().ideaPlaceholder()
    fun journalPlaceholder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().journalPlaceholder()
    fun finishChapterNext(lang: AppLanguage = LocaleManager.currentLanguage.value, number: String) = lang.strings().finishChapterNext(number)
    fun translationInserted(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().translationInserted()
    fun untitledCosmicNote(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().untitledCosmicNote()
    fun quietThoughtDefault(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().quietThoughtDefault()
    fun calmPageStoryDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().calmPageStoryDesc()
    fun premiumFreeInAdBuild(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().premiumFreeInAdBuild()
    fun unlockTitle(lang: AppLanguage = LocaleManager.currentLanguage.value, title: String) = lang.strings().unlockTitle(title)
    fun watchAdToUnlock(lang: AppLanguage = LocaleManager.currentLanguage.value, hours: String) = lang.strings().watchAdToUnlock(hours)
    fun loadingAd(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().loadingAd()
    fun adLoadFailed(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().adLoadFailed()
    fun adShowFailed(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().adShowFailed()
    fun adNotReady(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().adNotReady()
    fun unlockedForHours(lang: AppLanguage = LocaleManager.currentLanguage.value, hours: String) = lang.strings().unlockedForHours(hours)
    fun adNotFinishedNothing(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().adNotFinishedNothing()
    fun watchAnAd(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().watchAnAd()
    fun noThanks(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().noThanks()
    fun stickerImageReadFailed(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().stickerImageReadFailed()
    fun drawSomethingFirst(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().drawSomethingFirst()
    fun drawingSaveFailed(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().drawingSaveFailed()
    fun createStickerTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().createStickerTitle()
    fun stickerTextEmoji(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().stickerTextEmoji()
    fun stickerPhoto(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().stickerPhoto()
    fun stickerDraw(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().stickerDraw()
    fun stickerTypeHint(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().stickerTypeHint()
    fun stickerPickOne(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().stickerPickOne()
    fun stickerPhotoDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().stickerPhotoDesc()
    fun stickerChoosePhoto(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().stickerChoosePhoto()
    fun stickerClear(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().stickerClear()
    fun stickerDrawHint(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().stickerDrawHint()
    fun stickerTypeFirst(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().stickerTypeFirst()
    fun addSticker(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().addSticker()
    fun dragHandle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().dragHandle()
    fun videoGenTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().videoGenTitle()
    fun videoGenSubtitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().videoGenSubtitle()
    fun videoPreview(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().videoPreview()
    fun replayLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().replayLabel()
    fun playLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().playLabel()
    fun aspectRatioLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aspectRatioLabel()
    fun animationStyleLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().animationStyleLabel()
    fun styleTypewriter(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().styleTypewriter()
    fun styleCinematicScroll(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().styleCinematicScroll()
    fun styleCosmicGlow(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().styleCosmicGlow()
    fun ambientMusicIncluded(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().ambientMusicIncluded()
    fun noMusic(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().noMusic()
    fun renderingVideo(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().renderingVideo()
    fun videoSavedAt(lang: AppLanguage = LocaleManager.currentLanguage.value, path: String) = lang.strings().videoSavedAt(path)
    fun shareStoryVideo(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().shareStoryVideo()
    fun videoSavedToMovies(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().videoSavedToMovies()
    fun videoExportFailedPrefix(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().videoExportFailedPrefix()
    fun exportShareStoryVideo(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().exportShareStoryVideo()
    fun creativeSpark(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().creativeSpark()
    fun exportPdfOption(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().exportPdfOption()
    fun convertToStory(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().convertToStory()
    fun markdownOption(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().markdownOption()
    fun addChecklistItem(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().addChecklistItem()
    fun renameChapterTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().renameChapterTitle()
    fun chapterTitleLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().chapterTitleLabel()
    fun exportAllCopyJson(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().exportAllCopyJson()
    fun add(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().add()
    fun saveList(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().saveList()
    fun untitledFor(lang: AppLanguage = LocaleManager.currentLanguage.value, name: String) = lang.strings().untitledFor(name)
    fun toastNoteUpdated(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().toastNoteUpdated()
    fun toastVoiceCacheCleared(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().toastVoiceCacheCleared()
    fun toastVoiceCacheFailed(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().toastVoiceCacheFailed()
    fun toastPronunciationSaved(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().toastPronunciationSaved()
    fun toastListCreated(lang: AppLanguage = LocaleManager.currentLanguage.value, name: String) = lang.strings().toastListCreated(name)
    fun toastVaultPinSaved(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().toastVaultPinSaved()
    fun toastPassageSaved(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().toastPassageSaved()
    fun toastChapterFinished(lang: AppLanguage = LocaleManager.currentLanguage.value, current: Int, next: Int) = lang.strings().toastChapterFinished(current, next)
    fun toastStickersCleared(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().toastStickersCleared()
    fun toastNoteUnlocked(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().toastNoteUnlocked()
    fun toastAiPassExpired(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().toastAiPassExpired()
    fun toastImageError(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().toastImageError()
    fun toastPdfError(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().toastPdfError()
    fun toastLoadingAd(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().toastLoadingAd()
    fun chapterHeading(lang: AppLanguage = LocaleManager.currentLanguage.value, number: Int, title: String) = lang.strings().chapterHeading(number, title)
    fun stickerOutlineLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().stickerOutlineLabel()
    fun toastMarkdownCopied(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().toastMarkdownCopied()
    fun toastNoteSecured(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().toastNoteSecured()
}

@Composable
fun ProvideAppLanguage(content: @Composable () -> Unit) {
    val currentLang by LocaleManager.currentLanguage.collectAsState()
    val baseContext = androidx.compose.ui.platform.LocalContext.current
    val layoutDir = if (currentLang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    val localizedContext = androidx.compose.runtime.remember(baseContext, currentLang) {
        try {
            val locale = currentLang.toJavaLocale()
            Locale.setDefault(locale)
            val config = android.content.res.Configuration(baseContext.resources.configuration)
            config.setLocale(locale)
            config.setLayoutDirection(locale)
            baseContext.createConfigurationContext(config)
        } catch (_: Exception) {
            baseContext
        }
    }

    CompositionLocalProvider(
        LocalAppLanguage provides currentLang,
        LocalLayoutDirection provides layoutDir,
        com.example.monetization.LocalAppActivity provides baseContext.findActivity(),
        androidx.compose.ui.platform.LocalContext provides localizedContext
    ) {
        content()
    }
}
