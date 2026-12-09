package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The row of things you can drop into a page (a whole template, a scene break,
 * a dialogue line and so on).
 *
 * It used to sit open on top of the page, five chips wide, before the writer had
 * written a word: the page opened looking like a toolbar instead of a page. Now
 * the row is one quiet word, and the chips appear only when asked for. Nothing
 * was taken away; it moved one tap in.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditorInsertRow(
    isArabic: Boolean,
    textColor: Color,
    accentColor: Color,
    templateLabel: String,
    insertLabels: List<String>,
    onTemplate: () -> Unit,
    onInsert: (index: Int) -> Unit,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false
) {
    var expanded by remember { mutableStateOf(initiallyExpanded) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(textColor.copy(alpha = 0.06f))
                .clickable { expanded = !expanded }
                .padding(horizontal = 11.dp, vertical = 5.dp)
                .testTag("btn_editor_insert_toggle")
        ) {
            Text(
                text = when {
                    isArabic && expanded -> "إخفاء الإدراج"
                    isArabic -> "إدراج +"
                    expanded -> "Hide inserts"
                    else -> "Insert +"
                },
                color = textColor.copy(alpha = 0.72f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }

        if (expanded) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(accentColor.copy(alpha = 0.22f))
                        .clickable { onTemplate() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = templateLabel,
                        color = accentColor,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                insertLabels.forEachIndexed { index, label ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(textColor.copy(alpha = 0.08f))
                            .clickable { onInsert(index) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = label,
                            color = textColor.copy(alpha = 0.85f),
                            fontSize = 11.5.sp
                        )
                    }
                }
            }
        }
    }
}
