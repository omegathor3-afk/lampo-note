/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ui.dialogs

import com.lampo.note.ui.AppStrings
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.GTranslate
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lampo.note.engine.LanguagePackManager
import com.lampo.note.engine.OfflineTranslatorEngine
import com.lampo.note.ui.AppLanguage
import com.lampo.note.ui.LocalAppLanguage
import com.lampo.note.ui.theme.LocalAppTheme
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfflineTranslatorSheet(
    initialText: String = "",
    onDismissRequest: () -> Unit,
    onInsertIntoNote: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val appTheme = LocalAppTheme.current
    val currentLang = LocalAppLanguage.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val packState by LanguagePackManager.packState.collectAsState()

    LaunchedEffect(Unit) {
        LanguagePackManager.init(context)
    }

    var direction by remember { mutableStateOf(OfflineTranslatorEngine.Direction.EN_TO_AR) }
    var inputText by remember { mutableStateOf(initialText) }
    var translatedText by remember { mutableStateOf("") }
    var isTranslating by remember { mutableStateOf(false) }

    // TTS engine setup
    var ttsInstance by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(Unit) {
        var tts: TextToSpeech? = null
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsInstance = tts
            }
        }
        onDispose {
            tts?.stop()
            tts?.shutdown()
        }
    }

    // Perform translation function
    fun doTranslate(textToTranslate: String = inputText) {
        if (textToTranslate.isBlank()) {
            translatedText = ""
            return
        }
        isTranslating = true
        translatedText = OfflineTranslatorEngine.translate(textToTranslate, direction)
        isTranslating = false
    }

    // Auto-translate initial text if provided
    LaunchedEffect(initialText, direction) {
        if (inputText.isNotBlank()) {
            doTranslate(inputText)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = appTheme.surfaceColor,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState())
                .testTag("offline_translator_sheet")
        ) {
            // Header: Title & 100% Offline Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(appTheme.primaryColor.copy(alpha = 0.2f))
                            .border(1.dp, appTheme.primaryColor.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.GTranslate,
                            contentDescription = null,
                            tint = appTheme.primaryColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AppStrings.offlineTranslatorTitle(currentLang),
                            color = appTheme.textPrimaryColor,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = AppStrings.offlineTranslatorSubtitle(currentLang),
                            color = appTheme.textMutedColor,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = appTheme.accentColor.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, appTheme.accentColor.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = AppStrings.offlineFullBadge(),
                        color = appTheme.accentColor,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Offline Language Pack Download & Status Card
            Card(
                colors = CardDefaults.cardColors(containerColor = appTheme.cardColor.copy(alpha = 0.9f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, appTheme.cardBorderColor.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                    .testTag("card_offline_language_pack")
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(appTheme.primaryColor.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudDownload,
                                    contentDescription = null,
                                    tint = appTheme.primaryColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = AppStrings.fullLexiconTitle(),
                                    color = appTheme.textPrimaryColor,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = AppStrings.lexiconDownloadDesc(),
                                    color = appTheme.textMutedColor,
                                    fontSize = 10.5.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    when (val state = packState) {
                        is LanguagePackManager.PackState.Downloading -> {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = AppStrings.downloadingDictionary(),
                                        color = appTheme.primaryColor,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${(state.progress * 100).toInt()}%",
                                        color = appTheme.primaryColor,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { state.progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = appTheme.primaryColor,
                                    trackColor = appTheme.primaryColor.copy(alpha = 0.2f)
                                )
                            }
                        }
                        is LanguagePackManager.PackState.Installed -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = Color(0xFF4CAF50),
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = AppStrings.lexiconInstalled(size = "${state.size}"),
                                        color = Color(0xFF4CAF50),
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Surface(
                                    onClick = {
                                        LanguagePackManager.downloadLanguagePack(context) {
                                            doTranslate()
                                            Toast.makeText(context, AppStrings.packUpdated(), Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    color = appTheme.primaryColor.copy(alpha = 0.15f),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, appTheme.primaryColor.copy(alpha = 0.35f))
                                ) {
                                    Text(
                                        text = AppStrings.updatePack(),
                                        color = appTheme.primaryColor,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        LanguagePackManager.PackState.NotInstalled -> {
                            Button(
                                onClick = {
                                    LanguagePackManager.downloadLanguagePack(context) {
                                        doTranslate()
                                        Toast.makeText(context, AppStrings.packInstalled(), Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = appTheme.primaryColor),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("btn_download_language_pack")
                            ) {
                                Icon(imageVector = Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = AppStrings.downloadFullPack(sizeMb = "${LanguagePackManager.PACK_SIZE_MB}"),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Direction Selector Card with Swap Button
            Card(
                colors = CardDefaults.cardColors(containerColor = appTheme.cardColor.copy(alpha = 0.95f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, appTheme.cardBorderColor, RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val fromLabel = if (direction == OfflineTranslatorEngine.Direction.EN_TO_AR) {
                        AppStrings.englishLabel()
                    } else {
                        AppStrings.arabicLabel()
                    }
                    val toLabel = if (direction == OfflineTranslatorEngine.Direction.EN_TO_AR) {
                        AppStrings.arabicLabel()
                    } else {
                        AppStrings.englishLabel()
                    }

                    Text(
                        text = fromLabel,
                        color = appTheme.textPrimaryColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            direction = if (direction == OfflineTranslatorEngine.Direction.EN_TO_AR) {
                                OfflineTranslatorEngine.Direction.AR_TO_EN
                            } else {
                                OfflineTranslatorEngine.Direction.EN_TO_AR
                            }
                            // Swap input and output text if available
                            if (translatedText.isNotBlank()) {
                                val temp = inputText
                                inputText = translatedText
                                translatedText = temp
                            }
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(appTheme.primaryColor.copy(alpha = 0.18f))
                            .testTag("btn_swap_translation_direction")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = AppStrings.cdSwapLanguages(),
                            tint = appTheme.primaryColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = toLabel,
                        color = appTheme.accentColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Quick Phrase Starters
            Text(
                text = AppStrings.quickPhrases(),
                color = appTheme.textMutedColor,
                fontSize = 11.5.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            val quickPhrases = if (direction == OfflineTranslatorEngine.Direction.EN_TO_AR) {
                listOf("Good morning", "Deep thoughts", "Quiet space", "Beautiful book", "Peace and serenity", "How are you", "Thank you very much")
            } else {
                listOf("صباح الخير", "افكار عميقه", "سلام وسكينه", "كتاب جميل", "كيف حالك", "شكرا جزيلا", "كان يا ما كان")
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(quickPhrases) { phrase ->
                    Surface(
                        onClick = {
                            inputText = phrase
                            doTranslate(phrase)
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = appTheme.cardColor,
                        border = androidx.compose.foundation.BorderStroke(1.dp, appTheme.cardBorderColor)
                    ) {
                        Text(
                            text = phrase,
                            color = appTheme.textPrimaryColor,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Source Input TextField
            OutlinedTextField(
                value = inputText,
                onValueChange = {
                    inputText = it
                    doTranslate(it)
                },
                placeholder = {
                    Text(
                        text = if (direction == OfflineTranslatorEngine.Direction.EN_TO_AR) "Type English text here..." else "اكتب النص العربي هنا...",
                        color = appTheme.textMutedColor.copy(alpha = 0.5f),
                        fontSize = 13.5.sp
                    )
                },
                textStyle = TextStyle(
                    color = appTheme.textPrimaryColor,
                    fontSize = 14.sp
                ),
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (inputText.isNotEmpty()) {
                            IconButton(onClick = {
                                inputText = ""
                                translatedText = ""
                            }) {
                                Icon(Icons.Default.Clear, contentDescription = AppStrings.cdClear(), tint = appTheme.textMutedColor, modifier = Modifier.size(18.dp))
                            }
                        }
                        IconButton(onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            val item = clipboard?.primaryClip?.getItemAt(0)
                            val pasteText = item?.text?.toString()
                            if (!pasteText.isNullOrBlank()) {
                                inputText = pasteText
                                doTranslate(pasteText)
                            }
                        }) {
                            Icon(Icons.Default.ContentPaste, contentDescription = AppStrings.cdPaste(), tint = appTheme.primaryColor, modifier = Modifier.size(18.dp))
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = appTheme.primaryColor,
                    unfocusedBorderColor = appTheme.cardBorderColor,
                    focusedContainerColor = appTheme.cardColor.copy(alpha = 0.5f),
                    unfocusedContainerColor = appTheme.cardColor.copy(alpha = 0.3f)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 100.dp)
                    .testTag("input_translate_source")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Translation Output Card
            AnimatedVisibility(visible = translatedText.isNotBlank()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = appTheme.cardColor),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            Brush.horizontalGradient(
                                listOf(appTheme.accentColor.copy(alpha = 0.6f), appTheme.primaryColor.copy(alpha = 0.6f))
                            ),
                            RoundedCornerShape(16.dp)
                        )
                        .testTag("card_translation_result")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (direction == OfflineTranslatorEngine.Direction.EN_TO_AR) {
                                    AppStrings.arabicTranslation()
                                } else {
                                    AppStrings.englishTranslation()
                                },
                                color = appTheme.accentColor,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Speak / Listen button
                                IconButton(
                                    onClick = {
                                        ttsInstance?.let { tts ->
                                            val loc = if (direction == OfflineTranslatorEngine.Direction.EN_TO_AR) Locale.forLanguageTag("ar") else Locale.US
                                            tts.language = loc
                                            tts.speak(translatedText, TextToSpeech.QUEUE_FLUSH, null, "translator_tts")
                                        }
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = AppStrings.cdPronounce(),
                                        tint = appTheme.primaryColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                // Copy button
                                IconButton(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        clipboard?.setPrimaryClip(ClipData.newPlainText("Translation", translatedText))
                                        Toast.makeText(context, AppStrings.translationCopied(), Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = AppStrings.cdCopyTranslation(),
                                        tint = appTheme.accentColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = translatedText,
                            color = appTheme.textPrimaryColor,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 22.sp
                        )

                        // Insert into Note action button if callback provided
                        if (onInsertIntoNote != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    onInsertIntoNote(translatedText)
                                    onDismissRequest()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = appTheme.accentColor),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("btn_insert_translation_into_note")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.NoteAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = AppStrings.insertIntoNote(),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
