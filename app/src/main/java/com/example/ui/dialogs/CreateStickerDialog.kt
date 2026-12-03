package com.example.ui.dialogs

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.book.CustomStickerStore
import com.example.book.StickerDefinition
import com.example.ui.AppLanguage
import com.example.ui.LocalAppLanguage
import com.example.ui.theme.LocalAppTheme

private enum class StickerMode { TEXT, PHOTO, DRAW }

private val quickGlyphs = listOf(
    "✨", "💫", "🌙", "⭐", "🌸", "🍃", "💌", "🕊️",
    "أحبك", "الحمد لله", "يا رب", "Lampo", "☕", "🎧"
)

private tailrec fun android.content.Context.findComponentActivity(): androidx.activity.ComponentActivity? = when (this) {
    is androidx.activity.ComponentActivity -> this
    is android.content.ContextWrapper -> baseContext.findComponentActivity()
    else -> null
}

/**
 * Inside a bottom sheet window the activity result registry is not in the composition,
 * so the photo picker used to crash the app the moment this dialog opened. Provide it
 * from the hosting activity before the dialog asks for a launcher.
 */
@Composable
fun CreateStickerDialog(
    onDismiss: () -> Unit,
    onCreate: (StickerDefinition) -> Unit
) {
    val host = LocalContext.current.findComponentActivity() ?: com.example.MainActivity.current
    if (host != null) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.activity.compose.LocalActivityResultRegistryOwner provides host
        ) {
            CreateStickerDialogContent(onDismiss, onCreate)
        }
    } else {
        CreateStickerDialogContent(onDismiss, onCreate)
    }
}

@Composable
private fun CreateStickerDialogContent(
    onDismiss: () -> Unit,
    onCreate: (StickerDefinition) -> Unit
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val theme = LocalAppTheme.current
    val isArabic = lang == AppLanguage.ARABIC

    var mode by remember { mutableStateOf(StickerMode.TEXT) }
    var text by remember { mutableStateOf("") }
    val strokes = remember { mutableStateListOf<List<Offset>>() }
    var currentStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val def = CustomStickerStore.addImage(context, uri)
            if (def != null) {
                onCreate(def)
            } else {
                error = if (isArabic) "تعذّر قراءة الصورة" else "Could not read that image"
            }
        }
    }

    fun commitDrawing() {
        val all = strokes.toMutableList().also { if (currentStroke.isNotEmpty()) it.add(currentStroke) }
        if (all.isEmpty()) {
            error = if (isArabic) "ارسم شيئاً أولاً" else "Draw something first"
            return
        }
        val size = 512
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)
        val paint = android.graphics.Paint().apply {
            isAntiAlias = true
            color = android.graphics.Color.WHITE
            style = android.graphics.Paint.Style.STROKE
            strokeWidth = 18f
            strokeCap = android.graphics.Paint.Cap.ROUND
            strokeJoin = android.graphics.Paint.Join.ROUND
        }
        all.forEach { stroke ->
            if (stroke.size == 1) {
                canvas.drawCircle(stroke[0].x, stroke[0].y, 9f, paint)
            } else {
                val path = android.graphics.Path()
                path.moveTo(stroke[0].x, stroke[0].y)
                for (i in 1 until stroke.size) path.lineTo(stroke[i].x, stroke[i].y)
                canvas.drawPath(path, paint)
            }
        }
        val def = CustomStickerStore.addBitmap(context, bitmap)
        if (def != null) {
            onCreate(def)
        } else {
            error = if (isArabic) "تعذّر حفظ الرسم" else "Could not save the drawing"
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = theme.surfaceColor,
        title = {
            Text(
                if (isArabic) "أنشئ ملصقاً" else "Create a sticker",
                color = theme.textPrimaryColor,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        },
        text = {
            Column {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        Triple(StickerMode.TEXT, if (isArabic) "نص أو إيموجي" else "Text / emoji", "✨"),
                        Triple(StickerMode.PHOTO, if (isArabic) "صورة" else "Photo", "🖼️"),
                        Triple(StickerMode.DRAW, if (isArabic) "رسم" else "Draw", "✏️")
                    ).forEach { (m, label, icon) ->
                        val selected = mode == m
                        Surface(
                            onClick = { mode = m; error = null },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) theme.primaryColor.copy(alpha = 0.22f) else theme.cardColor,
                            border = BorderStroke(1.dp, if (selected) theme.primaryColor else theme.cardBorderColor)
                        ) {
                            Text(
                                "$icon $label",
                                color = if (selected) theme.primaryColor else theme.textPrimaryColor,
                                fontSize = 11.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                when (mode) {
                    StickerMode.TEXT -> {
                        OutlinedTextField(
                            value = text,
                            onValueChange = { text = it.take(24); error = null },
                            placeholder = {
                                Text(
                                    if (isArabic) "اكتب كلمة أو إيموجي" else "Type a word or an emoji",
                                    fontSize = 13.sp
                                )
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            if (isArabic) "أو اختر سريعاً:" else "Or pick one:",
                            color = theme.textMutedColor, fontSize = 11.5.sp
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(quickGlyphs) { glyph ->
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(theme.cardColor, RoundedCornerShape(10.dp))
                                        .border(1.dp, theme.cardBorderColor, RoundedCornerShape(10.dp))
                                        .clickable { text = glyph },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(glyph, fontSize = if (glyph.length > 2) 9.sp else 18.sp)
                                }
                            }
                        }
                    }

                    StickerMode.PHOTO -> {
                        Text(
                            if (isArabic) "اختر صورة من المعرض لتصبح ملصقاً على الصفحة." else "Pick a photo from your gallery and it becomes a sticker on the page.",
                            color = theme.textMutedColor, fontSize = 12.sp
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = theme.primaryColor)
                        ) {
                            Text(if (isArabic) "اختر صورة" else "Choose photo")
                        }
                    }

                    StickerMode.DRAW -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .background(Color.White, RoundedCornerShape(12.dp))
                                .border(1.dp, theme.cardBorderColor, RoundedCornerShape(12.dp))
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragStart = { offset -> currentStroke = listOf(offset) },
                                        onDrag = { change, _ ->
                                            change.consume()
                                            currentStroke = currentStroke + change.position
                                        },
                                        onDragEnd = {
                                            if (currentStroke.isNotEmpty()) {
                                                strokes.add(currentStroke)
                                                currentStroke = emptyList()
                                            }
                                        }
                                    )
                                }
                        ) {
                            Canvas(modifier = Modifier.fillMaxWidth().height(220.dp)) {
                                (strokes.toList() + listOf(currentStroke)).forEach { stroke ->
                                    if (stroke.size > 1) {
                                        val path = Path()
                                        path.moveTo(stroke[0].x, stroke[0].y)
                                        for (i in 1 until stroke.size) path.lineTo(stroke[i].x, stroke[i].y)
                                        drawPath(
                                            path = path,
                                            color = Color(0xFF101820),
                                            style = Stroke(width = 8f, cap = StrokeCap.Round)
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            TextButton(onClick = { strokes.clear(); currentStroke = emptyList() }) {
                                Text(if (isArabic) "مسح" else "Clear", color = theme.textMutedColor)
                            }
                            Text(
                                if (isArabic) "ارسم بإصبعك" else "Draw with your finger",
                                color = theme.textMutedColor, fontSize = 11.5.sp
                            )
                        }
                    }
                }

                error?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = Color(0xFFFF6B6B), fontSize = 11.5.sp)
                }
            }
        },
        confirmButton = {
            if (mode != StickerMode.PHOTO) {
                Button(
                    onClick = {
                        if (mode == StickerMode.TEXT) {
                            val def = CustomStickerStore.addText(context, text)
                            if (def != null) {
                                onCreate(def)
                            } else {
                                error = if (isArabic) "اكتب شيئاً أولاً" else "Type something first"
                            }
                        } else {
                            commitDrawing()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = theme.accentColor)
                ) {
                    Text(if (isArabic) "أضف الملصق" else "Add sticker", color = Color.White)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isArabic) "إلغاء" else "Cancel", color = theme.textMutedColor)
            }
        }
    )
}
