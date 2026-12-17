/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lampo.note.encourage.OceanDepthStore
import com.lampo.note.ui.LocalAppLanguage
import com.lampo.note.ui.AppLanguage
import com.lampo.note.ui.theme.LocalAppTheme

@Composable
fun OceanDepthCard(modifier: Modifier = Modifier) {
    val theme = LocalAppTheme.current
    val metres by OceanDepthStore.metres.collectAsState()
    val ar = LocalAppLanguage.current == AppLanguage.ARABIC
    val zone = OceanDepthStore.zone(metres)
    val names = if (ar) listOf("على اليابسة", "المياه الضحلة", "الحديقة المرجانية", "البحر المفتوح", "منطقة الشفق", "أعماق المحيط")
        else listOf("On land", "The shallows", "Coral garden", "Open sea", "Twilight zone", "Deep ocean")
    val lines = if (ar) listOf(
        "ابدأ بسطر اليوم، وعد غدًا لنخطو معًا إلى الماء.",
        "الماء يلامس قدميك. اكتب فكرة وخذها معك أبعد قليلًا.",
        "بين المرجان حكايات كثيرة. أضف حكايتك في الصفحة التالية.",
        "الأفق واسع هنا. دع كلماتك تسبح نحو شيء لم تقله بعد.",
        "الهدوء يفتح بابًا جديدًا. امنح الفكرة الخافتة سطرًا آخر.",
        "وصلت إلى عالمك العميق. ما الذي ستضيئه كلماتك اليوم؟"
    ) else listOf(
        "Begin with a line today. Come back tomorrow and step into the water.",
        "The water meets your feet. Write a thought and carry it a little further.",
        "There are stories among the coral. Add yours on the next page.",
        "The horizon is wide here. Let your words swim toward something unsaid.",
        "Quiet opens another door. Give that faint idea one more line.",
        "You have reached your deep world. What will your words light up today?"
    )
    Card(
        modifier = modifier.fillMaxWidth().testTag("card_ocean_depth"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = theme.cardColor),
        border = BorderStroke(1.dp, theme.cardBorderColor)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            OceanDepthIcon(theme.primaryColor, Modifier.size(46.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(if (ar) "${names[zone]} · $metres م" else "${names[zone]} · $metres m",
                    color = theme.textPrimaryColor, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(lines[zone], color = theme.textMutedColor, fontSize = 12.sp)
            }
        }
    }
}

/** A drawn whale crossing depth contours, distinct from the lamp and music controls. */
@Composable
fun OceanDepthIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width; val h = size.height
        for (i in 0..2) drawLine(color.copy(alpha = 0.18f), Offset(w*.08f,h*(.70f+i*.11f)), Offset(w*.92f,h*(.70f+i*.11f)), 2.dp.toPx())
        drawOval(color, Offset(w*.08f,h*.28f), Size(w*.66f,h*.40f))
        val tail = Path().apply {
            moveTo(w*.65f,h*.44f); lineTo(w*.90f,h*.22f); lineTo(w*.88f,h*.43f)
            lineTo(w*.98f,h*.51f); lineTo(w*.73f,h*.56f); close()
        }
        drawPath(tail,color)
        drawCircle(Color(0xFF12213D), w*.035f, Offset(w*.24f,h*.43f))
        drawLine(color,Offset(w*.31f,h*.27f),Offset(w*.31f,h*.13f),3.dp.toPx())
        drawCircle(color,w*.035f,Offset(w*.23f,h*.12f))
        drawCircle(color,w*.035f,Offset(w*.39f,h*.12f))
    }
}
