package com.example.ui.i18n

/**
 * Strict contract defining all user-visible strings in LAMPO Note.
 * Every supported language (en, ar, ja, de) MUST implement 100% of these methods.
 * No missing keys or English fallbacks permitted.
 */
interface AppStringsDefinition {
    // App identity
    fun appName(): String
    fun appSubtitle(): String
    fun searchPlaceholder(): String
    fun allNotes(): String
    fun newList(): String
    fun noNotesYet(): String
    fun noNotesHint(): String

    // Settings
    fun settingsTitle(): String
    fun languageSection(): String
    fun languageSubtitle(): String
    fun highContrast(): String
    fun highContrastDesc(): String
    fun lowPower(): String
    fun lowPowerDesc(): String
    fun vaultPin(): String
    fun vaultPinDefault(): String
    fun close(): String

    // Themes & Animations
    fun themesAndAnimationsTitle(): String
    fun themesAndAnimationsDesc(): String
    fun themesTab(): String
    fun animationsTab(): String

    // Card menu & Actions
    fun openInReader(): String
    fun lockNote(): String
    fun unlockNote(): String
    fun moveToList(): String
    fun copyMarkdown(): String
    fun deleteNote(): String
    fun lockedWithPin(): String

    // Editor
    fun titlePlaceholder(): String
    fun contentPlaceholder(): String
    fun words(count: Int): String
    fun inspireButton(): String
    fun readerMode(): String
    fun moodLabel(): String
    fun assignList(): String

    // Cosmic Muse
    fun museTitle(): String
    fun museSubtitle(): String
    fun inspiringWordsTitle(): String
    fun useStarterSentence(): String
    fun inspireFromWriting(): String
    fun inspireNextLine(): String
    fun appendToNote(): String
    fun nextSuggestion(): String
    fun appendedSuccess(): String

    // Gemini AI Suggestion Sheet
    fun aiSheetTitle(): String
    fun aiSheetSubtitle(): String
    fun aiActionFinish(): String
    fun aiActionExpand(): String
    fun aiActionIdeas(): String
    fun aiActionCustom(): String
    fun aiToneLabel(): String
    fun aiGenerateBtn(): String
    fun aiGenerating(): String
    fun aiAppendBtn(): String
    fun aiReplaceBtn(): String
    fun aiCopyBtn(): String
    fun aiCopiedToast(): String
    fun aiCustomPlaceholder(): String

    // Music Player Bar
    fun playingNow(): String
    fun tapToPlay(): String
    fun ambientSoundscapes(): String
    fun ambientDesc(): String
    fun speakerBoost(): String
    fun speakerBoostDesc(): String
    fun chooseLanguage(): String
    fun languagePickerTitle(): String
    fun languagePickerDesc(): String
    fun emptyTitle(): String
    fun emptySubtitle(): String
    fun volumePercent(pct: Int): String
    fun spaceMusicCategory(): String
    fun trackCount(count: Int): String
    fun notesTab(): String
    fun musicPlaylistsTab(): String
    fun playListTitle(): String
    fun tracksInList(count: Int): String
    fun quickPlay(): String
    fun playlistsTitle(): String
    fun allTracks(): String
    fun likedTracks(): String
    fun newPlaylist(): String
    fun playlistNameHint(): String
    fun playAll(): String
    fun shufflePlay(): String
    fun sleepTimer(): String
    fun sleepTimerOff(): String
    fun sleepTimerMinutes(minutes: Int): String
    fun addToPlaylist(): String
    fun removeFromPlaylist(): String
    fun deletePlaylist(): String
    fun renamePlaylist(): String
    fun emptyPlaylist(): String
    fun openLibrary(): String
    fun nowPlayingHeader(): String
    fun cdShuffle(): String
    fun cdRepeatMode(): String
    fun noPlaylistsYet(): String

    // Monetization & Access
    fun monetizationTitle(): String
    fun monetizationSubtitle(): String
    fun adFreeStatus(): String
    fun permanentAdFreeActive(): String
    fun adFreeActiveUntil(time: String): String
    fun standardFreeMode(): String
    fun aiAccessStatus(): String
    fun aiAccessActiveUntil(time: String, remaining: Int, limit: Int): String
    fun aiAccessInactive(): String
    fun removeAdsHeader(): String
    fun watchOneAd24h(): String
    fun watchOneAdDesc(): String
    fun watchAdBtn(): String

    /** The button that adds another twenty-four hours of no ads. */
    fun extendAdFreePass(): String = "Extend 24-Hour Pass"
    fun buyPermanentHeader(): String
    fun buyPermanentDesc(): String
    fun buyPermanentBtn(price: String): String
    fun aiAccessHeader(): String
    fun aiAccessExplanation(limit: Int): String
    fun aiAdProgress(completed: Int, required: Int): String
    fun watchAiAdBtn(step: Int, total: Int): String
    fun aiUnlockedToast(): String
    fun adsDisabledToast(): String
    fun adUnavailableToast(): String
    fun dailyAiLimitReached(): String
    fun unlockAiFor24h(): String
    fun maybeLater(): String

    // Common Buttons & Dialog Actions
    fun save(): String
    fun cancel(): String
    fun done(): String
    fun edit(): String
    fun back(): String
    fun delete(): String
    fun share(): String
    fun copied(): String
    fun confirm(): String
    fun retry(): String
    fun ok(): String
    fun remove(): String

    // List Creation Dialog
    fun createListTitle(): String
    fun listNamePlaceholder(): String
    fun chooseIcon(): String

    // Backup & Export Dialog
    fun backupTitle(): String
    fun backupSubtitle(): String
    fun exportAllJson(): String
    fun importJsonPlaceholder(): String
    fun restoreBackupBtn(): String
    fun backupExportSuccess(): String
    fun backupRestoreSuccess(): String

    // Writer Tools
    fun fontSizeLabel(sp: Int): String
    fun lineSpacingLabel(): String
    fun writerToolsTitle(): String
    fun paperTextureLabel(): String

    // Voice & Pronunciation
    fun pronunciationRuleTitle(): String
    fun wordToReplaceLabel(): String
    fun pronounceAsLabel(): String
    fun previewVoice(): String

    // Notifications
    fun musicChannelName(): String
    fun musicChannelDesc(): String
    fun playbackChannelName(): String
    fun playbackChannelDesc(): String
    fun nowPlayingTitle(category: String): String
    fun ambientSynthesizer(): String
    fun actionPlay(): String
    fun actionPause(): String
    fun actionNext(): String
    fun actionPrevious(): String
    fun actionStop(): String
    fun statusPlaying(): String
    fun statusPaused(): String

    // Google Play Billing
    fun billingPurchasing(): String
    fun billingPurchasedSuccess(): String
    fun billingPurchaseCancelled(): String
    fun billingPurchasePending(): String
    fun billingRestoreSuccess(): String
    fun billingRestoreNoneFound(): String
    fun billingError(error: String): String
    fun billingNotAvailable(): String

    // Privacy Policy & Terms
    fun privacyPolicyTitle(): String
    fun termsOfServiceTitle(): String
    fun privacyIntro(): String
    fun privacyDataCollected(): String
    fun privacyAdMobSection(): String
    fun privacyBillingSection(): String
    fun privacyGeminiAiSection(): String
    fun privacyLocalStorageSection(): String
    fun privacyRetentionSection(): String
    fun privacyRightsSection(): String
    fun privacyChildrenSection(): String
    fun privacyContactSection(): String
    fun privacyLastUpdated(): String
    fun termsUsage(): String
    fun termsAiDisclaimer(): String
    fun termsPurchases(): String
    fun termsRefunds(): String
    fun termsLiability(): String
    fun termsContact(): String
    fun viewPrivacyPolicy(): String
    fun viewTermsOfService(): String
    fun consentPrivacyOptions(): String

    // Content Descriptions
    fun cdSelected(): String
    fun cdPreviewVoice(): String
    fun cdRemoveRule(): String
    fun cdSyncStatus(): String
    fun cdOfflineReady(): String
    fun cdBack(): String
    fun cdChapters(): String
    fun cdNoChapters(): String
    fun cdMoreOptions(): String
    fun cdAddNote(): String
    fun cdSettings(): String

    // Additional UI Strings
    fun wordInTextLabel(): String
    fun pronounceAsExampleLabel(): String
    fun createListPlaceholder(): String
    fun saveList(): String
    fun exportAllCopyJson(): String
    fun fontSizeTitle(): String
    fun pageMarginTitle(): String
    fun ruledLinesOption(): String
    fun decorativeBorderOption(): String
    fun showPageNumberOption(): String
    fun notebookCollectionTitle(): String
    fun shareTextOption(): String
    fun pageImageOption(): String
    fun exportPdfOption(): String
    fun markdownOption(): String
    fun renameChapterTitle(): String
    fun chapterTitleLabel(): String
    fun addChecklistItem(): String
    fun creativeSpark(): String
    fun convertToStory(): String
    fun addSpeakerTitle(): String
    fun speakerNameLabel(): String
    fun add(): String
    fun addReflectionLabel(): String

    // Policy & Terms Section Titles
    fun policySectionDataCollection(): String
    fun policySectionAdMob(): String
    fun policySectionBilling(): String
    fun policySectionGeminiAi(): String
    fun policySectionLocalStorage(): String
    fun policySectionDataRetention(): String
    fun policySectionYourRights(): String
    fun policySectionChildren(): String
    fun policySectionContactDeletion(): String
    fun termsSectionUsageLicense(): String
    fun termsSectionAiDisclaimer(): String
    fun termsSectionPurchases(): String
    fun termsSectionRefundPolicy(): String
    fun termsSectionLiability(): String
    fun termsSectionContact(): String

    // Additional Content Descriptions
    fun cdExportJson(): String
    fun cdImportJson(): String
    fun cdCloseTools(): String
    fun cdRenameChapter(): String
    fun cdDeleteChapter(): String
    fun cdVaultSecurity(): String
    fun cdDeleteDigit(): String
    fun cdBiometricVerify(): String
    fun cdCosmicMuse(): String
    fun cdNewSuggestion(): String
    fun cdQuote(): String
    fun cdSuggestAnother(): String
    fun cdGeminiAi(): String
    fun cdClose(): String
    fun cdCopySuggestion(): String
    fun cdRegenerateSuggestion(): String
    fun cdStopReading(): String
    fun cdAmbientMusicStatus(): String
    fun cdNextTrack(): String
    fun cdPlayPause(): String
    fun cdActiveTrack(): String
    fun cdSpeakerBoost(): String
    fun cdVolume(): String
    fun cdRotateSticker(): String
    fun cdEnlargeSticker(): String
    fun cdShrinkSticker(): String
    fun cdDuplicateSticker(): String
    fun cdDeleteSticker(): String
    fun cdDoneEditingSticker(): String
    fun cdThemesAndAnimations(): String
    fun cdLanguage(): String
    fun cdSyncBackup(): String
    fun cdPremiumAccess(): String
    fun cdSettingsAccessibility(): String
    fun cdSearch(): String
    fun cdAllNotes(): String
    fun cdCreateNewList(): String
    fun cdCreateNewWriting(): String
    fun cdLockedEntry(): String
    fun cdPlaying(): String
    fun cdExitReader(): String
    fun cdReadAloud(): String
    fun cdAnnotations(): String
    fun cdPreviousSegment(): String
    fun cdNextSegment(): String
    fun cdStop(): String
    fun cdDeleteHighlight(): String
    fun cdSaveAndGoBack(): String
    fun cdReadMode(): String
    fun cdWriterTools(): String
    fun cdPreviousChapter(): String
    fun cdNextChapter(): String

    // Settings sheet & basic-settings rows
    fun settingsBasicSection(): String
    fun settingsBasicSectionDesc(): String
    fun settingsVibesRow(): String
    fun monetizationRowDesc(): String
    fun translatorRow(): String
    fun translatorRowDesc(): String
    fun wordSuggestionsRow(): String
    fun wordSuggestionsRowDesc(): String
    fun localStorageRow(): String
    fun localStorageStats(notes: Int, lists: Int, tags: Int, sessions: Int): String

    // Voice Reader Studio
    fun voiceReaderStudio(): String
    fun addCustomPronunciation(): String
    fun phoneticHint(): String
    fun narrationSpeed(): String
    fun readEntireStory(): String
    fun smartReading(): String
    fun smartReadingDesc(): String
    fun multiSpeakerPitch(): String
    fun multiSpeakerPitchDesc(): String
    fun aiCloudVoices(): String
    fun audioCacheLabel(size: String): String
    fun clearCache(): String
    fun customPronRules(): String
    fun customPronRulesDesc(): String
    fun addRule(): String
    fun noRulesYet(): String
    fun noVoiceInstalled(lang: String): String
    fun defaultEngineNote(): String

    // Writer tools & reader (batch 3)
    fun wtBookPageTheme(): String
    fun wtBookPageThemeDesc(): String
    fun wtPageAppearance(): String
    fun wtPageAppearanceDesc(): String
    fun wtFontFamily(): String
    fun wtStickersLibrary(): String
    fun wtStickersHint(n: String): String
    fun wtClearAll(): String
    fun wtAssistantStats(): String
    fun wtAssistantStatsDesc(): String
    fun wtQuickKeys(): String
    fun wtGeminiMuse(): String
    fun wtGeminiMuseDesc(): String
    fun wtAnalyzeDesc(): String
    fun wtMuseStarters(): String
    fun wtMuseStartersDesc(): String
    fun wtAmbient(): String
    fun wtAmbientDesc(): String
    fun wtDeepBoost(): String
    fun wtDocProps(): String
    fun wtDocPropsDesc(): String
    fun rdReadFromHere(): String
    fun rdSavedAnnotations(n: String): String
    fun rdNoAnnotations(): String
    fun rdNotePrefix(n: String): String

    // Writing pulse card
    fun pulseTitle(): String
    fun pulseStreak(): String
    fun pulseWords(): String
    fun pulseNotes(): String

    // Accessibility labels
    fun cdPomodoro(): String
    fun cdThemes(): String
    fun cdTranslator(): String
    fun cdSync(): String
    fun cdPremium(): String
    fun cdCreateList(): String
    fun cdManageFolders(): String
    fun cdCreateWriting(): String
    fun cdLocked(): String
    fun cdOptions(): String

    fun pulseGoalLabel(n: Int, g: Int): String

    fun readMinutes(m: Int): String

    fun sortNewest(): String
    fun sortOldest(): String
    fun sortAz(): String
    fun sortLongest(): String

    fun revisitTitle(d: Int): String

    fun menuShare(): String
    fun menuDuplicate(): String

    fun noteDeletedMsg(): String
    fun undoLabel(): String


    // Accessibility labels for controls that had none
    fun cdToggleTimer(): String
    fun cdResetTimer(): String
    fun cdSkipStage(): String
    fun cdToggleAudio(): String
    fun cdReset(): String
    fun cdRemoveTag(): String
    fun cdDeleteTagFromDatabase(): String
    fun cdSwapLanguages(): String
    fun cdClear(): String
    fun cdPaste(): String
    fun cdPronounce(): String
    fun cdCopyTranslation(): String
    fun cdEditFolder(): String
    fun cdDeleteFolder(): String
    fun cdChangeFolder(): String
    fun cdAddTag(): String

    // Monetization, ad gate & page decorations (added in the all-language audit)
    fun hubTitle(): String
    fun activePassesHeader(): String
    fun standardFree(): String
    fun timeLeft(time: String): String
    fun aiCoWriter(): String
    fun inactive(): String
    fun aiLeftToday(remaining: Int, limit: Int): String
    fun adNoContext(): String
    fun adDismissedEarly(): String
    fun rewardedFailed(): String
    fun playVersionOnly(): String
    fun bannersDisabledForever(): String
    fun adStep(index: Int, done: Boolean): String
    fun aiDailyLimitInfo(limit: Int): String
    fun loadingRewarded(): String
    fun adNotFinished(): String
    fun ruledLines(): String
    fun pageBorder(): String
    fun showPageNumber(): String
    fun cosmicInspiration(): String
    fun translationTitle(): String

    fun closeToolsCd(): String
    fun offlineTranslatorTitle(): String
    fun offlineTranslatorSubtitle(): String

    // i18n audit batch (inline pairs)
    fun restorePurchases(): String
    fun allPlaylists(count: String): String
    fun writingIdeas(): String
    fun writingIdeasFromApp(): String
    fun untitledNote(): String
    fun noContentStarter(): String
    fun aiSuggestPrompt(): String
    fun aiGeminiPrompt(): String
    fun styleCosmicPoetic(): String
    fun styleDeepReflective(): String
    fun styleClearConcise(): String
    fun styleCreativeStory(): String
    fun aiPreparingIdeas(): String
    fun aiSuggestIdeas(): String
    fun syncBackupTitle(): String
    fun syncRealtimeActive(): String
    fun offlineAccessGuaranteed(): String
    fun exportOptions(): String
    fun backupCopiedFull(): String
    fun backupCopied(): String
    fun importBackup(): String
    fun pasteBackupHint(): String
    fun backupImported(): String
    fun dataImported(): String
    fun backupParseFailed(): String
    fun styleCosmicScifi(): String
    fun styleDeepOcean(): String
    fun styleCreativeIdeas(): String
    fun styleMidnightPeace(): String
    fun stylePhilosophy(): String
    fun styleFocusFlow(): String
    fun createOrganisedList(): String
    fun editListTitle(): String
    fun listNameLabel(): String
    fun listNameExample(): String
    fun accentColor(): String
    fun listNameRequired(): String
    fun manageFoldersTitle(): String
    fun manageFoldersSubtitle(): String
    fun notesCountLabel(noteCount: String): String
    fun createNewFolder(): String
    fun deleteFolder(): String
    fun deleteFolderConfirm(name: String): String
    fun offlineFullBadge(): String
    fun fullLexiconTitle(): String
    fun lexiconDownloadDesc(): String
    fun downloadingDictionary(): String
    fun lexiconInstalled(size: String): String
    fun packUpdated(): String
    fun updatePack(): String
    fun packInstalled(): String
    fun downloadFullPack(sizeMb: String): String
    fun englishLabel(): String
    fun arabicLabel(): String
    fun quickPhrases(): String
    fun arabicTranslation(): String
    fun englishTranslation(): String
    fun translationCopied(): String
    fun insertIntoNote(): String
    fun pomodoroTitle(): String
    fun pomodoroSubtitle(): String
    fun focusingOn(): String
    fun sprintOf(cycle: String): String
    fun readyToStart(): String
    fun flowActive(): String
    fun pausedLabel(): String
    fun sessionCompleted(): String
    fun wordsWritten(wordsAdded: String): String
    fun pauseFlow(): String
    fun resumeLabel(): String
    fun startFocus(): String
    fun nextSession(): String
    fun ambientSyncTitle(): String
    fun ambientSyncDesc(): String
    fun curatedSoundscapes(): String
    fun tagPickerTitle(): String
    fun tagPickerDesc(): String
    fun assignedToNote(): String
    fun noTagsAssigned(): String
    fun availableTags(): String
    fun noTagsInLibrary(): String
    fun createNewTag(): String
    fun tagExampleHint(): String
    fun tagNameRequired(): String
    fun tagAccentColor(): String
    fun saveApplyTags(): String
    fun storyChaptersTitle(): String
    fun chaptersInManuscript(count: String): String
    fun newChapterAdded(): String
    fun addChapter(): String
    fun chapterPrefix(): String
    fun activeLabel(): String
    fun wordsLabel(): String
    fun completedLabel(): String
    fun draftLabel(): String
    fun pomodoroToolsTitle(): String
    fun pomodoroToolsDesc(): String
    fun flowActiveFocus(): String
    fun pauseLabel(): String
    fun startLabel(): String
    fun restartLabel(): String
    fun expandLabel(): String
    fun ambientSyncTitleShort(): String
    fun vaultLocked(): String
    fun publicPage(): String
    fun requiresPin(): String
    fun unlockedLabel(): String
    fun moodTag(): String
    fun notebookCollection(): String
    fun noteTags(): String
    fun editTags(): String
    fun noTagsLinked(): String
    fun readerPublishingTitle(): String
    fun readerPublishingDesc(): String
    fun openBookReader(): String
    fun shareText(): String
    fun pageImage(): String
    fun generateStoryVideo(): String
    fun storyVideoDesc(): String
    fun storyVideoTitle(): String
    fun storyVideoSubtitle(): String
    fun videoStudioTitle(): String
    fun videoStudioDesc(): String
    fun untitledStory(): String
    fun calmPageDesc(): String
    fun generatePreviewNow(): String
    fun whatToWrite(): String
    fun selectFormatDesc(): String
    fun backToWritingTypes(): String
    fun storyStructure(): String
    fun structurePrompt(): String
    fun chaptersLabel(): String
    fun recommendedNovels(): String
    fun chaptersDesc(): String
    fun noChapters(): String
    fun noChaptersDesc(): String
    fun foldersLabel(): String
    fun allTags(): String
    fun startWriting(): String
    fun untitledBookNote(): String
    fun moveToFolder(): String
    fun markdownCopied(): String
    fun storyChaptersTab(): String
    fun moveToListAction(): String
    fun cartoonThemesTitle(): String
    fun themeVibesList(count: String): String
    fun vibesCount(count: String): String
    fun translatedNote(): String
    fun tracksCount(count: String): String
    fun saveAndBack(): String
    fun readerLabel(): String
    fun wordCountSuffix(wordCount: String): String
    fun listenLabel(): String
    fun exitLabel(): String
    fun savingLabel(): String
    fun savedLabel(): String
    fun retrySave(): String
    fun autoLabel(): String
    fun readerModeEnabled(): String
    fun readLabel(): String
    fun translateLabel(): String
    fun focusLabel(): String
    fun toolsLabel(): String
    fun storyTitleHint(): String
    fun poemTitleHint(): String
    fun conversationTitleHint(): String
    fun scriptTitleHint(): String
    fun planTitleHint(): String
    fun ideaTitleHint(): String
    fun journalTitleHint(): String
    fun tagLabel(): String
    fun poeticStanzas(): String
    fun speakerLabel(): String
    fun convertedToStory(): String
    fun chapterLabel(): String
    fun writingLabel(): String
    fun chapterOnePlaceholder(): String
    fun poemPlaceholder(): String
    fun dialoguePlaceholder(): String
    fun scenePlaceholder(): String
    fun planPlaceholder(): String
    fun ideaPlaceholder(): String
    fun journalPlaceholder(): String
    fun finishChapterNext(number: String): String
    fun translationInserted(): String
    fun untitledCosmicNote(): String
    fun quietThoughtDefault(): String
    fun calmPageStoryDesc(): String
    fun premiumFreeInAdBuild(): String
    fun unlockTitle(title: String): String
    fun watchAdToUnlock(hours: String): String
    fun loadingAd(): String
    fun adLoadFailed(): String
    fun adShowFailed(): String
    fun adNotReady(): String
    fun unlockedForHours(hours: String): String
    fun adNotFinishedNothing(): String
    fun watchAnAd(): String
    fun noThanks(): String
    fun stickerImageReadFailed(): String
    fun drawSomethingFirst(): String
    fun drawingSaveFailed(): String
    fun createStickerTitle(): String
    fun stickerTextEmoji(): String
    fun stickerPhoto(): String
    fun stickerDraw(): String
    fun stickerTypeHint(): String
    fun stickerPickOne(): String
    fun stickerPhotoDesc(): String
    fun stickerChoosePhoto(): String
    fun stickerClear(): String
    fun stickerDrawHint(): String
    fun stickerTypeFirst(): String
    fun addSticker(): String
    fun dragHandle(): String
    fun videoGenTitle(): String
    fun videoGenSubtitle(): String
    fun videoPreview(): String
    fun replayLabel(): String
    fun playLabel(): String
    fun aspectRatioLabel(): String
    fun animationStyleLabel(): String
    fun styleTypewriter(): String
    fun styleCinematicScroll(): String
    fun styleCosmicGlow(): String
    fun ambientMusicIncluded(): String
    fun noMusic(): String
    fun renderingVideo(): String
    fun videoSavedAt(path: String): String
    fun shareStoryVideo(): String
    fun videoSavedToMovies(): String
    fun videoExportFailedPrefix(): String
    fun exportShareStoryVideo(): String
    fun untitledFor(name: String): String

    // The moments where the app talks back: a toast or a label. Each one is a
    // string like every other, so a language that forgets one fails to compile
    // instead of showing English in a reader's hands.
    fun toastNoteUpdated(): String
    fun toastVoiceCacheCleared(): String
    fun toastVoiceCacheFailed(): String
    fun toastPronunciationSaved(): String
    fun toastListCreated(name: String): String
    fun toastVaultPinSaved(): String
    fun toastPassageSaved(): String
    fun toastChapterFinished(current: Int, next: Int): String
    fun toastStickersCleared(): String
    fun toastNoteUnlocked(): String
    fun toastAiPassExpired(): String
    fun toastImageError(): String
    fun toastPdfError(): String
    fun toastLoadingAd(): String
    fun chapterHeading(number: Int, title: String): String
    fun stickerOutlineLabel(): String
    fun toastMarkdownCopied(): String
    fun toastNoteSecured(): String

    // The home card and the house behind it. The card only appears in the
    // languages the bank ships, but its labels live here with every other line
    // so no English can survive inside another language.
    fun wisdomTodayLine(): String
    fun wisdomHouseLabel(): String
    fun wisdomHouseSubtitle(): String
    fun wisdomHouseEmpty(): String
    fun wisdomShareTitle(): String

    // The first thing the home screen says, before the line of the day. Two
    // halves of the day: a greeting that is six hours wrong reads like a
    // machine wrote it.
    fun homeGreetingMorning(): String
    fun homeGreetingEvening(): String
}
