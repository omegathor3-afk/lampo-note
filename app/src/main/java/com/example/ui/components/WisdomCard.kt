package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.encourage.WisdomShare
import com.example.encourage.WisdomStore
import com.example.ui.AppLanguage
import com.example.ui.strings
import com.example.ui.theme.LocalAppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * The line for today, on the home screen.
 *
 * One line, once a day. The card asks the store for the line for the phone's
 * local date, so it is stable across recompositions and rotation, and it does
 * not exist at all in a language the bank does not ship.
 */
@Composable
fun WisdomCard(
    languageCode: String,
    onOpenHouse: () -> Unit,
    modifier: Modifier = Modifier,
    // Compact is the home screen's version: the same line, the same two links,
    // no card around it. The home shows one line, not a block with a border.
    compact: Boolean = false
) {
    if (!WisdomStore.supports(languageCode)) return
    val arabic = languageCode.lowercase().startsWith("ar")
    val lang = remember(languageCode) {
        AppLanguage.values().firstOrNull { languageCode.lowercase().startsWith(it.code) } ?: AppLanguage.ENGLISH
    }
    val S = lang.strings()
    val context = LocalContext.current
    val appTheme = LocalAppTheme.current
    val today = remember { WisdomStore.today() }
    val scope = rememberCoroutineScope()
    var line by remember(today, arabic) { mutableStateOf("") }
    LaunchedEffect(today, arabic) {
        line = WisdomStore.lineFor(context, today, arabic)
    }
    if (line.isBlank()) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (compact) {
                    Modifier
                        .background(appTheme.cardColor.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                        .border(1.dp, appTheme.cardBorderColor.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                } else {
                    Modifier
                        .background(appTheme.cardColor.copy(alpha = 0.92f), RoundedCornerShape(18.dp))
                        .border(1.dp, appTheme.cardBorderColor, RoundedCornerShape(18.dp))
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                }
            )
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .background(appTheme.accentColor, androidx.compose.foundation.shape.CircleShape)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = S.wisdomTodayLine(),
                color = appTheme.accentColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.3.sp
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = S.share(),
                color = appTheme.accentColor,
                fontSize = 11.sp,
                modifier = Modifier.clickable {
                    val appName = context.getString(R.string.app_name)
                    val colors = WisdomShare.Colors(
                        background = appTheme.cardColor.toArgb(),
                        text = appTheme.textPrimaryColor.toArgb(),
                        accent = appTheme.accentColor.toArgb()
                    )
                    scope.launch {
                        val uri = withContext(Dispatchers.IO) {
                            val picture = WisdomShare.render(line, appName, arabic, colors)
                            WisdomShare.uriFor(
                                context,
                                WisdomShare.write(context, picture, System.currentTimeMillis())
                            )
                        }
                        WisdomShare.openChooser(context, uri, arabic)
                    }
                }
            )
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = S.wisdomHouseLabel(),
                color = appTheme.textMutedColor,
                fontSize = 11.sp,
                modifier = Modifier.clickable { onOpenHouse() }
            )
        }
        Spacer(modifier = Modifier.height(if (compact) 6.dp else 8.dp))
        Text(
            text = line,
            color = appTheme.textPrimaryColor,
            fontSize = if (compact) 15.sp else 17.sp,
            lineHeight = if (compact) 22.sp else 26.sp,
            maxLines = if (compact) 2 else Int.MAX_VALUE,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.sp,
            textAlign = TextAlign.Start,
            modifier = if (compact) Modifier.fillMaxWidth() else Modifier
        )
    }
}

/**
 * The house: the lines already shown, newest first, from the store's own
 * history. Nothing is fetched and nothing is generated here; if a line is on
 * this screen it was on the home screen on a day the reader opened the app.
 */
@Composable
fun WisdomHouseDialog(
    languageCode: String,
    onDismiss: () -> Unit
) {
    val arabic = languageCode.lowercase().startsWith("ar")
    val lang = remember(languageCode) {
        AppLanguage.values().firstOrNull { languageCode.lowercase().startsWith(it.code) } ?: AppLanguage.ENGLISH
    }
    val S = lang.strings()
    val context = LocalContext.current
    val appTheme = LocalAppTheme.current
    val lines = remember(arabic) { WisdomStore.recentLines(context, arabic) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .background(appTheme.surfaceColor, RoundedCornerShape(22.dp))
                .border(1.dp, appTheme.cardBorderColor, RoundedCornerShape(22.dp))
                .padding(18.dp)
        ) {
            Text(
                text = S.wisdomHouseLabel(),
                color = appTheme.textPrimaryColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = S.wisdomHouseSubtitle(),
                color = appTheme.textMutedColor,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            if (lines.isEmpty()) {
                Text(
                    text = S.wisdomHouseEmpty(),
                    color = appTheme.textMutedColor,
                    fontSize = 13.sp
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(lines) { entry ->
                        Text(
                            text = entry,
                            color = appTheme.textPrimaryColor,
                            fontSize = 14.sp,
                            lineHeight = 22.sp
                        )
                    }
                }
            }
        }
    }
}
