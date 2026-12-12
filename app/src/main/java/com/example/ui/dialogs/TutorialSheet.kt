package com.example.ui.dialogs

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.AppLanguage
import com.example.ui.LocalAppLanguage
import com.example.ui.theme.LocalAppTheme

/** First-launch flag. Simple SharedPreferences, no async, so it can never hang a frame. */
object TutorialState {
    private const val PREFS = "lampo_tutorial_prefs"
    private const val KEY_SEEN = "seen"

    fun isSeen(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_SEEN, false)

    fun markSeen(context: Context) {
        // commit(), not apply(): the tour (and a user) can kill the app right
        // after skipping, and an async write can be lost, which brings the
        // guide back on the next launch.
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_SEEN, true).commit()
    }
}

private data class TutorialStrings(
    val skip: String,
    val next: String,
    val back: String,
    val done: String,
    val titles: List<String>,
    val bodies: List<String>
)

private fun tutorialStrings(lang: AppLanguage): TutorialStrings = when (lang) {
    AppLanguage.ARABIC -> TutorialStrings(
        skip = "تخطي",
        next = "التالي",
        back = "رجوع",
        done = "ابدأ",
        titles = listOf(
            "أهلًا بك في لامبو نوت",
            "الشخصيات الستة",
            "اكتب ملاحظاتك",
            "أدوات الكاتب",
            "الموسيقى والتركيز",
            "كل شيء بين يديك"
        ),
        bodies = listOf(
            "دفترك الخاص بأسلوب عربي أصيل: ملاحظات، ملصقات، ثيمات ورقية، وفيديوهات قصصية من كلماتك.",
            "تكتب ملاحظة كل يوم بيدك، وكل شخصية تأتي عندما تصل إلى عدد ملاحظات مكتوبة بيدك: مراسل معك من أول ما تفتح، لمعة عند ١، قبضة ٣، حكيم ٥، سهران ٧، سكون ١٠. اضغط على أي واحدة لتعرف دورها ومتى تفتح، والتي بعدها.",
            "اضغط زر الإضافة لبدء ملاحظة جديدة. تُحفظ تلقائيًا أثناء الكتابة، ويمكنك إضافة وسوم وملصقات واختيار ثيم ورقي لكل صفحة.",
            "من داخل الملاحظة افتح أدوات الكاتب: حوّل كلماتك إلى فيديو قصصي بأنماط الكاتبة والتمرير السينمائي والتوهج الكوني، وجرّب رفيق الكتابة الذي يقترح أفكارًا من كلماتك أنت.",
            "شغّل موسيقى هادئة من شريط التشغيل، واستخدم مؤقت بومودورو لتنظيم جلسات الكتابة والراحة.",
            "غيّر اللغة والثيمات من زر الإعدادات بالأعلى، ويمكنك إعادة فتح هذا الشرح في أي وقت من زر علامة الاستفهام بجواره."
        )
    )
    AppLanguage.JAPANESE -> TutorialStrings(
        skip = "スキップ",
        next = "次へ",
        back = "戻る",
        done = "はじめる",
        titles = listOf(
            "Lampo Note へようこそ",
            "6人のなかま",
            "ノートを書く",
            "ライターツール",
            "音楽と集中",
            "すべて手の中に"
        ),
        bodies = listOf(
            "あなたのノートアプリ: ノート、ステッカー、紙のテーマ、そして言葉から作るストーリー動画。",
            "手で書いたノートの数だけ、なかまが増えます。メッセンジャーは初日から、きらめき1、グリップ3、賢者5、夜ふかし7、静けさ10。タップすると役割と、いつ仲間になったか、次が分かります。",
            "追加ボタンで新しいノートを始めましょう。書いている間に自動保存され、タグやステッカーを付けたり、ページごとに紙のテーマを選べます。",
            "ノートの中からライターツールを開くと、言葉をストーリー動画に変えたり、あなたの言葉からアイデアを提案するコンパニオンを試せます。",
            "再生バーから静かな音楽を流し、ポモドーロタイマーで執筆と休憩のリズムを作れます。",
            "言語やテーマは上の設定ボタンから。設定の隣の「?」ボタンでいつでもこの説明を開き直せます。"
        )
    )
    AppLanguage.GERMAN -> TutorialStrings(
        skip = "Überspringen",
        next = "Weiter",
        back = "Zurück",
        done = "Los geht's",
        titles = listOf(
            "Willkommen bei Lampo Note",
            "Die sechs Gefährten",
            "Notizen schreiben",
            "Schreibwerkzeuge",
            "Musik und Fokus",
            "Alles griffbereit"
        ),
        bodies = listOf(
            "Dein Notizbuch: Notizen, Sticker, Papierthemen und Story-Videos aus deinen Worten.",
            "Du schreibst mit der Hand, und mit jeder erreichten Zahl handgetippter Notizen kommt ein Gefährte: Bote ab Tag eins, Funkeln bei 1, Griff bei 3, Weiser bei 5, Nachteule bei 7, Stille bei 10. Tippe einen an, um Rolle, Zeitpunkt und das Nächste zu sehen.",
            "Tippe auf die Plus-Taste für eine neue Notiz. Sie speichert automatisch, und du kannst Tags und Sticker hinzufügen und pro Seite ein Papierthema wählen.",
            "Öffne in der Notiz die Schreibwerkzeuge: Verwandle deine Worte in ein Story-Video und probiere den Schreibbegleiter, der Ideen aus deinen eigenen Worten vorschlägt.",
            "Spiele ruhige Musik über die Abspielleiste und nutze den Pomodoro-Timer für Schreib- und Pausenphasen.",
            "Sprache und Themen änderst du über die Einstellungen oben; über die Fragezeichen-Taste daneben öffnest du diese Einführung jederzeit neu."
        )
    )
    AppLanguage.SPANISH -> TutorialStrings(
        skip = "Saltar",
        next = "Siguiente",
        back = "Atrás",
        done = "Empezar",
        titles = listOf(
            "Bienvenido a Lampo Note",
            "Los seis compañeros",
            "Escribe tus notas",
            "Herramientas de escritura",
            "Música y concentración",
            "Todo a tu alcance"
        ),
        bodies = listOf(
            "Tu cuaderno personal: notas, stickers, temas de papel y videos de historias a partir de tus palabras.",
            "Escribes a mano, y con cada número de notas escritas a mano llega un compañero: Mensajero desde el primer día, Chispa a las 1, Agarre a las 3, Sabio a las 5, Nocturno a las 7, Quietud a las 10. Toca cualquiera para ver su papel, cuándo se abrió y qué viene después.",
            "Pulsa el botón de añadir para crear una nota. Se guarda automáticamente mientras escribes; añade etiquetas y stickers y elige un tema de papel por página.",
            "Abre las herramientas de escritura dentro de la nota: convierte tus palabras en un video de historia y prueba el compañero que propone ideas a partir de tu propio texto.",
            "Reproduce música tranquila desde la barra de reproducción y usa el temporizador Pomodoro para tus sesiones de escritura y descanso.",
            "Cambia el idioma y los temas desde el botón de ajustes; con el botón de ayuda junto a él puedes reabrir esta guía cuando quieras."
        )
    )
    AppLanguage.FRENCH -> TutorialStrings(
        skip = "Passer",
        next = "Suivant",
        back = "Retour",
        done = "Commencer",
        titles = listOf(
            "Bienvenue dans Lampo Note",
            "Les six compagnons",
            "Écris tes notes",
            "Outils d'écriture",
            "Musique et concentration",
            "Tout à portée de main"
        ),
        bodies = listOf(
            "Ton carnet personnel : notes, autocollants, thèmes papier et vidéos d'histoire créées à partir de tes mots.",
            "Tu écris à la main, et un compagnon arrive à chaque palier de notes tapées à la main : Messager dès le premier jour, Étincelle à 1, Prise à 3, Sage à 5, Noctambule à 7, Silence à 10. Touche-en un pour voir son rôle, son ouverture et la suite.",
            "Touche le bouton d'ajout pour créer une note. Elle s'enregistre automatiquement pendant que tu écris ; ajoute des étiquettes et des autocollants et choisis un thème papier par page.",
            "Ouvre les outils d'écriture dans la note : transforme tes mots en vidéo d'histoire et essaie le compagnon qui propose des idées à partir de ton propre texte.",
            "Lance une musique calme depuis la barre de lecture et utilise le minuteur Pomodoro pour rythmer écriture et pauses.",
            "Change la langue et les thèmes depuis le bouton des réglages ; le bouton d'aide à côté permet de rouvrir ce guide à tout moment."
        )
    )
    else -> TutorialStrings(
        skip = "Skip",
        next = "Next",
        back = "Back",
        done = "Start",
        titles = listOf(
            "Welcome to Lampo Note",
            "The six companions",
            "Write your notes",
            "Writer tools",
            "Music and focus",
            "Everything within reach"
        ),
        bodies = listOf(
            "Your personal notebook: notes, stickers, paper themes, and story videos made from your words.",
            "You write a note by hand, and a companion arrives each time you reach a number of hand-typed notes: Messenger is with you from the first time you open the app, Sparkle at 1, Grip at 3, Wise at 5, Night owl at 7, Stillness at 10. Tap any of them to learn its role, when it opens, and what comes next.",
            "Tap the add button to start a new note. It saves automatically as you write; add tags and stickers and pick a paper theme for each page.",
            "Open the writer tools inside a note: turn your words into a story video with the Typewriter, Cinematic Scroll and Cosmic Glow styles, and try the writing companion that suggests ideas from your own words.",
            "Play calm music from the player bar and use the Pomodoro timer to pace your writing and breaks.",
            "Change the language and themes from the settings button above, and reopen this guide any time with the help button next to it."
        )
    )
}

fun tutorialGuideLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.ARABIC -> "شرح التطبيق"
    AppLanguage.JAPANESE -> "アプリガイド"
    AppLanguage.GERMAN -> "App-Anleitung"
    AppLanguage.SPANISH -> "Guía de la app"
    AppLanguage.FRENCH -> "Guide de l'app"
    else -> "App guide"
}

fun tutorialGuideDesc(lang: AppLanguage): String = when (lang) {
    AppLanguage.ARABIC -> "جولة سريعة في كل الميزات"
    AppLanguage.JAPANESE -> "すべての機能のクイックツアー"
    AppLanguage.GERMAN -> "Eine kurze Tour durch alle Funktionen"
    AppLanguage.SPANISH -> "Un recorrido rápido por todas las funciones"
    AppLanguage.FRENCH -> "Un tour rapide de toutes les fonctions"
    else -> "A quick tour of every feature"
}

/**
 * First-launch tutorial: a full-screen, five-page guide. Deliberately plain
 * state (one remembered page index, no animations that can stall) so it can
 * never freeze on any device. Skippable at every step and safe on back press.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun TutorialSheet(
    onFinished: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        // Rotation tears down the dialog window and fires a dismiss that is not
        // the user skipping; only the Skip/Done buttons may close the guide, so
        // the dismiss request is deliberately ignored and the overlay survives
        // configuration changes (visibility state is rememberSaveable at the call site).
        onDismissRequest = {},
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    ) {
        TutorialCard(onFinished = onFinished)
    }
}

/**
 * The guide itself, separate from the window it is shown in so it can be
 * rendered and looked at without a device.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun TutorialCard(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val appTheme = LocalAppTheme.current
    val strings = tutorialStrings(lang)
    val icons: List<ImageVector> = listOf(
        Icons.Default.AutoAwesome,
        Icons.Default.Create,
        Icons.AutoMirrored.Filled.MenuBook,
        Icons.Default.MusicNote,
        Icons.Default.Palette
    )
    var page by rememberSaveable { mutableIntStateOf(0) }
    val lastPage = strings.titles.size - 1
    val index = page.coerceIn(0, lastPage)

    Card(
        colors = CardDefaults.cardColors(containerColor = appTheme.cardColor),
        shape = RoundedCornerShape(24.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .border(1.dp, appTheme.cardBorderColor, RoundedCornerShape(24.dp))
            // Dialog content lives in its own window, so the resource-id
            // mapping from MainActivity does not reach it; opt in again here
            // or uiautomator cannot see any testTag inside the tutorial.
            .semantics { testTagsAsResourceId = true }
            .testTag("tutorial_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 22.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onFinished,
                    modifier = Modifier.testTag("btn_tutorial_skip")
                ) {
                    Text(
                        strings.skip,
                        color = appTheme.textMutedColor,
                        style = androidx.compose.material3.MaterialTheme.typography.labelMedium
                    )
                }
            }

            // The mark of the page, held in a disc of its own colour instead of
            // a bare line icon floating on the card.
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .background(appTheme.primaryColor.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icons[index.coerceAtMost(icons.size - 1)],
                    contentDescription = null,
                    tint = appTheme.primaryColor,
                    modifier = Modifier.size(34.dp)
                )
            }
            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = strings.titles[index],
                color = appTheme.textPrimaryColor,
                style = androidx.compose.material3.MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = strings.bodies[index],
                color = appTheme.textMutedColor,
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(22.dp))

            // Five pages read as a length, so the length is shown: one bar that
            // fills from the edge the reader starts at, not five dots that blink.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(appTheme.textMutedColor.copy(alpha = 0.22f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((index + 1).toFloat() / strings.titles.size)
                        .fillMaxHeight()
                        .background(appTheme.primaryColor)
                )
            }
            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = { if (page < lastPage) page += 1 else onFinished() },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = appTheme.primaryColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("btn_tutorial_next")
            ) {
                Text(
                    text = if (page < lastPage) strings.next else strings.done,
                    color = appTheme.backgroundColor,
                    style = androidx.compose.material3.MaterialTheme.typography.labelLarge
                )
                if (page < lastPage) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = appTheme.backgroundColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (page > 0) {
                TextButton(
                    onClick = { page -= 1 },
                    modifier = Modifier.testTag("btn_tutorial_back")
                ) {
                    Text(
                        strings.back,
                        color = appTheme.textMutedColor,
                        style = androidx.compose.material3.MaterialTheme.typography.labelMedium
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
