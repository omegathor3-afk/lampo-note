package com.example.ui.i18n

import com.example.ui.AppLanguage

/**
 * Text for the community screens. Kept in one place so the six shipped
 * languages stay in step without touching the big per-language files.
 */
object CommunityText {

    private fun pick(
        lang: AppLanguage,
        en: String,
        ar: String,
        ja: String,
        de: String,
        es: String,
        fr: String
    ): String = when (lang) {
        AppLanguage.ENGLISH -> en
        AppLanguage.ARABIC -> ar
        AppLanguage.JAPANESE -> ja
        AppLanguage.GERMAN -> de
        AppLanguage.SPANISH -> es
        AppLanguage.FRENCH -> fr
    }

    fun tab(lang: AppLanguage) = pick(
        lang, "Community", "المجتمع", "コミュニティ", "Community", "Comunidad", "Communauté"
    )

    fun title(lang: AppLanguage) = pick(
        lang, "Community", "المجتمع", "コミュニティ", "Community", "Comunidad", "Communauté"
    )

    fun subtitle(lang: AppLanguage) = pick(
        lang,
        "Stories and poems other writers shared from their notebook",
        "قصص وشعر شاركها أناس كتبوها في دفاترهم",
        "ほかの書き手がノートから共有した物語と詩",
        "Geschichten und Gedichte, die andere aus ihrem Notizbuch geteilt haben",
        "Historias y poemas que otros compartieron desde su cuaderno",
        "Histoires et poèmes partagés par d'autres depuis leur carnet"
    )

    fun searchPlaceholder(lang: AppLanguage) = pick(
        lang, "Search posts", "ابحث في المنشورات", "投稿を検索", "Beiträge suchen", "Buscar publicaciones", "Rechercher"
    )

    fun allKinds(lang: AppLanguage) = pick(
        lang, "All", "الكل", "すべて", "Alle", "Todo", "Tout"
    )

    fun stories(lang: AppLanguage) = pick(
        lang, "Stories", "قصص", "物語", "Geschichten", "Historias", "Histoires"
    )

    fun poems(lang: AppLanguage) = pick(
        lang, "Poetry", "شعر", "詩", "Gedichte", "Poesía", "Poésie"
    )

    fun notes(lang: AppLanguage) = pick(
        lang, "Notes", "خواطر", "ノート", "Notizen", "Notas", "Notes"
    )

    fun newest(lang: AppLanguage) = pick(
        lang, "Newest", "الأحدث", "新着", "Neueste", "Recientes", "Récents"
    )

    fun top(lang: AppLanguage) = pick(
        lang, "Most liked", "الأكثر إعجابًا", "いいね順", "Beliebteste", "Más gustados", "Les plus aimés"
    )

    fun emptyTitle(lang: AppLanguage) = pick(
        lang,
        "No posts here yet",
        "لا توجد منشورات هنا بعد",
        "まだ投稿はありません",
        "Noch keine Beiträge",
        "Todavía no hay publicaciones",
        "Aucune publication pour l'instant"
    )

    fun emptyHint(lang: AppLanguage) = pick(
        lang,
        "Write something in your notebook, then share it here from the note menu.",
        "اكتب شيئًا في دفترك، ثم شاركه من قائمة الملاحظة.",
        "ノートに何か書いて、ノートのメニューから共有してください。",
        "Schreib etwas in dein Notizbuch und teile es über das Notizmenü.",
        "Escribe algo en tu cuaderno y compártelo desde el menú de la nota.",
        "Écrivez quelque chose dans votre carnet, puis partagez-le depuis le menu de la note."
    )

    fun retry(lang: AppLanguage) = pick(
        lang, "Try again", "حاول مرة أخرى", "再試行", "Erneut versuchen", "Reintentar", "Réessayer"
    )

    fun loading(lang: AppLanguage) = pick(
        lang, "Loading…", "جارٍ التحميل…", "読み込み中…", "Wird geladen…", "Cargando…", "Chargement…"
    )

    fun offline(lang: AppLanguage) = pick(
        lang,
        "The community needs a connection. Your notebook still works offline.",
        "المجتمع يحتاج إلى الإنترنت. دفترك يعمل عاديًا بدون اتصال.",
        "コミュニティには接続が必要です。ノートはオフラインでも使えます。",
        "Die Community braucht eine Verbindung. Dein Notizbuch funktioniert offline weiter.",
        "La comunidad necesita conexión. Tu cuaderno sigue funcionando sin conexión.",
        "La communauté a besoin d'une connexion. Votre carnet fonctionne hors ligne."
    )

    fun shareTitle(lang: AppLanguage) = pick(
        lang, "Share to community", "شارك في المجتمع", "コミュニティに共有", "In der Community teilen", "Compartir en la comunidad", "Partager dans la communauté"
    )

    fun shareHint(lang: AppLanguage) = pick(
        lang,
        "Everyone using Lampo Note will see this post.",
        "كل من يستخدم لامبو نوت سيرى هذا المنشور.",
        "Lampo Note を使っている人全員に表示されます。",
        "Alle, die Lampo Note nutzen, sehen diesen Beitrag.",
        "Todos los que usan Lampo Note verán esta publicación.",
        "Tous les utilisateurs de Lampo Note verront cette publication."
    )

    fun authorLabel(lang: AppLanguage) = pick(
        lang, "Your name", "اسمك", "名前", "Dein Name", "Tu nombre", "Votre nom"
    )

    fun authorPlaceholder(lang: AppLanguage) = pick(
        lang, "Lampo writer", "كاتب لامبو", "Lampo の書き手", "Lampo-Schreiber", "Escritor de Lampo", "Plume de Lampo"
    )

    fun postTitleLabel(lang: AppLanguage) = pick(
        lang, "Title", "العنوان", "タイトル", "Titel", "Título", "Titre"
    )

    fun kindLabel(lang: AppLanguage) = pick(
        lang, "Type", "النوع", "種類", "Art", "Tipo", "Type"
    )

    fun publish(lang: AppLanguage) = pick(
        lang, "Publish", "انشر", "公開", "Veröffentlichen", "Publicar", "Publier"
    )

    fun publishing(lang: AppLanguage) = pick(
        lang, "Publishing…", "جارٍ النشر…", "公開中…", "Wird veröffentlicht…", "Publicando…", "Publication…"
    )

    fun published(lang: AppLanguage) = pick(
        lang, "Published to the community", "نُشر في المجتمع", "コミュニティに公開しました", "In der Community veröffentlicht", "Publicado en la comunidad", "Publié dans la communauté"
    )

    fun publishFailed(lang: AppLanguage) = pick(
        lang, "Could not publish. Check the connection and try again.", "مقدرتش أنشر. اتأكد من النت وحاول مرة أخرى.", "公開できませんでした。接続を確認してください。", "Veröffentlichen fehlgeschlagen. Verbindung prüfen.", "No se pudo publicar. Revisa la conexión.", "Publication impossible. Vérifiez la connexion."
    )

    fun like(lang: AppLanguage) = pick(
        lang, "Like", "إعجاب", "いいね", "Gefällt mir", "Me gusta", "J'aime"
    )

    fun dislike(lang: AppLanguage) = pick(
        lang, "Dislike", "لا يعجبني", "よくない", "Gefällt nicht", "No me gusta", "Je n'aime pas"
    )

    fun comment(lang: AppLanguage) = pick(
        lang, "Comment", "علّق", "コメント", "Kommentieren", "Comentar", "Commenter"
    )

    fun comments(lang: AppLanguage) = pick(
        lang, "Comments", "التعليقات", "コメント", "Kommentare", "Comentarios", "Commentaires"
    )

    fun noComments(lang: AppLanguage) = pick(
        lang, "No comments yet", "لا توجد تعليقات بعد", "コメントはまだありません", "Noch keine Kommentare", "Sin comentarios todavía", "Aucun commentaire"
    )

    fun commentPlaceholder(lang: AppLanguage) = pick(
        lang, "Write a comment", "اكتب تعليق", "コメントを書く", "Kommentar schreiben", "Escribe un comentario", "Écrire un commentaire"
    )

    fun send(lang: AppLanguage) = pick(
        lang, "Send", "أرسل", "送信", "Senden", "Enviar", "Envoyer"
    )

    fun commentFailed(lang: AppLanguage) = pick(
        lang, "Comment did not send. Try again.", "التعليق مبعتش. حاول مرة أخرى.", "コメントを送信できませんでした。", "Kommentar nicht gesendet.", "El comentario no se envió.", "Le commentaire n'a pas été envoyé."
    )

    fun report(lang: AppLanguage) = pick(
        lang, "Report", "بلّغ", "通報", "Melden", "Reportar", "Signaler"
    )

    fun reportTitle(lang: AppLanguage) = pick(
        lang, "Report this post", "بلّغ عن المنشور", "この投稿を通報", "Diesen Beitrag melden", "Reportar esta publicación", "Signaler cette publication"
    )

    fun reportHint(lang: AppLanguage) = pick(
        lang,
        "The owner reviews every report. Three reports hide a post until then.",
        "صاحب التطبيق يراجع كل بلاغ. ثلاثة بلاغات تخفي المنشور حتى يراجعه.",
        "運営がすべての通報を確認します。3件で非表示になります。",
        "Der Betreiber prüft jede Meldung. Drei Meldungen blenden den Beitrag aus.",
        "El dueño revisa cada reporte. Tres reportes ocultan la publicación.",
        "Le propriétaire examine chaque signalement. Trois signalements masquent la publication."
    )

    fun reportSpam(lang: AppLanguage) = pick(
        lang, "Spam", "سبام", "スパム", "Spam", "Spam", "Spam"
    )

    fun reportAbuse(lang: AppLanguage) = pick(
        lang, "Insult or abuse", "إساءة أو شتيمة", "侮辱・虐待", "Beleidigung", "Insulto o abuso", "Insulte ou abus"
    )

    fun reportOther(lang: AppLanguage) = pick(
        lang, "Something else", "شيء آخر", "その他", "Etwas anderes", "Otra cosa", "Autre chose"
    )

    fun reportSent(lang: AppLanguage) = pick(
        lang, "Report sent to the owner", "وصل البلاغ إلى صاحب التطبيق", "運営に通報しました", "Meldung gesendet", "Reporte enviado", "Signalement envoyé"
    )

    fun reportFailed(lang: AppLanguage) = pick(
        lang, "Report did not send. Try again.", "البلاغ مبعتش. حاول مرة أخرى.", "通報できませんでした。", "Meldung nicht gesendet.", "El reporte no se envió.", "Le signalement n'a pas été envoyé."
    )

    fun adminTitle(lang: AppLanguage) = pick(
        lang, "Owner dashboard", "لوحة صاحب التطبيق", "運営ダッシュボード", "Betreiber-Dashboard", "Panel del dueño", "Tableau du propriétaire"
    )

    fun adminHint(lang: AppLanguage) = pick(
        lang,
        "Reports waiting for review, newest first.",
        "البلاغات التي تنتظر المراجعة، الأحدث أولًا.",
        "確認待ちの通報（新しい順）。",
        "Meldungen zur Prüfung, neueste zuerst.",
        "Reportes pendientes, los más recientes primero.",
        "Signalements en attente, les plus récents d'abord."
    )

    fun adminKeyLabel(lang: AppLanguage) = pick(
        lang, "Owner key", "مفتاح المالك", "運営キー", "Betreiber-Schlüssel", "Clave del dueño", "Clé du propriétaire"
    )

    fun adminOpen(lang: AppLanguage) = pick(
        lang, "Open", "افتح", "開く", "Öffnen", "Abrir", "Ouvrir"
    )

    fun adminWrongKey(lang: AppLanguage) = pick(
        lang, "That key is not accepted.", "هذا المفتاح غير مقبول.", "このキーは使えません。", "Dieser Schlüssel wird nicht akzeptiert.", "Esa clave no se acepta.", "Cette clé n'est pas acceptée."
    )

    fun adminNoReports(lang: AppLanguage) = pick(
        lang, "No open reports", "لا توجد بلاغات مفتوحة", "未処理の通報はありません", "Keine offenen Meldungen", "Sin reportes abiertos", "Aucun signalement ouvert"
    )

    fun adminHide(lang: AppLanguage) = pick(
        lang, "Remove post", "احذف المنشور", "投稿を削除", "Beitrag entfernen", "Quitar publicación", "Retirer la publication"
    )

    fun adminKeep(lang: AppLanguage) = pick(
        lang, "Keep post", "اترك المنشور", "投稿を残す", "Beitrag behalten", "Mantener publicación", "Garder la publication"
    )

    fun reportsCount(lang: AppLanguage, count: Int) = pick(
        lang,
        if (count == 1) "1 report" else "$count reports",
        if (count == 1) "بلاغ واحد" else "$count بلاغ",
        "通報 $count 件",
        if (count == 1) "1 Meldung" else "$count Meldungen",
        if (count == 1) "1 reporte" else "$count reportes",
        if (count == 1) "1 signalement" else "$count signalements"
    )

    fun close(lang: AppLanguage) = pick(
        lang, "Close", "إغلاق", "閉じる", "Schließen", "Cerrar", "Fermer"
    )

    fun byAuthor(lang: AppLanguage, name: String) = pick(
        lang, "by $name", "بقلم $name", "$name 作", "von $name", "por $name", "par $name"
    )

    fun sharedFromNote(lang: AppLanguage) = pick(
        lang, "Shared from a Lampo notebook", "مُشارَك من دفتر لامبو", "Lampo ノートから共有", "Aus einem Lampo-Notizbuch geteilt", "Compartido desde un cuaderno Lampo", "Partagé depuis un carnet Lampo"
    )
}
