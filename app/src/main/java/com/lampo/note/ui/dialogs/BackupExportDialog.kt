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
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lampo.note.data.repository.NoteRepository
import com.lampo.note.ui.AppLanguage
import com.lampo.note.ui.LocalAppLanguage
import com.lampo.note.ui.theme.BioluminescentCyan
import com.lampo.note.ui.theme.CosmicCardBorder
import com.lampo.note.ui.theme.CosmicCardSurface
import com.lampo.note.ui.theme.OceanTeal
import com.lampo.note.ui.theme.OceanTrenchSurface
import com.lampo.note.ui.theme.StarWhite
import com.lampo.note.ui.theme.StardustMuted
import kotlinx.coroutines.launch

@Composable
fun BackupExportDialog(
    repository: NoteRepository,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val currentLang = LocalAppLanguage.current
    val scope = rememberCoroutineScope()

    var importJsonText by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OceanTrenchSurface,
        title = {
            Text(
                text = AppStrings.syncBackupTitle(),
                color = StarWhite,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Real-time Sync & Offline status badge
                Card(
                    colors = CardDefaults.cardColors(containerColor = CosmicCardSurface),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CloudDone,
                                contentDescription = AppStrings.cdSync(),
                                tint = OceanTeal,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = AppStrings.syncRealtimeActive(),
                                color = OceanTeal,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.WifiOff,
                                contentDescription = AppStrings.cdOfflineReady(),
                                tint = StardustMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = AppStrings.offlineAccessGuaranteed(),
                                color = StardustMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                Text(
                    text = AppStrings.exportOptions(),
                    color = StarWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Export Full Backup JSON
                Button(
                    onClick = {
                        scope.launch {
                            val json = repository.exportAllAsBackupJson()
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("SpaceOceanBackup", json))
                            statusMessage = AppStrings.backupCopiedFull()
                            Toast.makeText(context, AppStrings.backupCopied(), Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CosmicCardSurface,
                        contentColor = BioluminescentCyan
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BioluminescentCyan.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .testTag("btn_export_json_backup")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Download, contentDescription = AppStrings.cdExportJson())
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = AppStrings.exportAllCopyJson(),
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = AppStrings.importBackup(),
                    color = StarWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                OutlinedTextField(
                    value = importJsonText,
                    onValueChange = { importJsonText = it },
                    placeholder = {
                        Text(
                            text = AppStrings.pasteBackupHint(),
                            color = StardustMuted,
                            fontSize = 12.sp
                        )
                    },
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = StarWhite,
                        unfocusedTextColor = StarWhite,
                        focusedBorderColor = BioluminescentCyan,
                        unfocusedBorderColor = CosmicCardBorder,
                        focusedContainerColor = CosmicCardSurface,
                        unfocusedContainerColor = CosmicCardSurface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_import_json")
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = {
                        if (importJsonText.isNotBlank()) {
                            scope.launch {
                                val success = repository.importBackupJson(importJsonText.trim())
                                if (success) {
                                    statusMessage = AppStrings.backupImported()
                                    importJsonText = ""
                                    Toast.makeText(context, AppStrings.dataImported(), Toast.LENGTH_SHORT).show()
                                } else {
                                    statusMessage = AppStrings.backupParseFailed()
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BioluminescentCyan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_confirm_import")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Upload, contentDescription = AppStrings.cdImportJson())
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = AppStrings.restoreBackupBtn(),
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (statusMessage.isNotEmpty()) {
                    Text(
                        text = statusMessage,
                        color = OceanTeal,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = BioluminescentCyan)
            ) {
                Text(AppStrings.done())
            }
        }
    )
}
