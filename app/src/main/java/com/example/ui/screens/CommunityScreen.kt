package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.community.CommunityApi
import com.example.community.CommunityComment
import com.example.community.CommunityPost
import com.example.community.CommunityReport
import com.example.community.communityAgeLabel
import com.example.ui.AppLanguage
import com.example.ui.LocalAppLanguage
import com.example.ui.i18n.CommunityText
import com.example.ui.theme.LocalAppTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

private val communityKinds = listOf("story", "poem", "note")

/**
 * Community tab: what other Lampo writers published from their notebooks.
 * Simple by design: one search field, one row of filters, one row of sort.
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)

/**
 * A Latin paragraph inside an Arabic screen would have its full stop pushed to
 * the left edge by bidi mirroring. Wrapping the text in an isolate (FSI/PDI) and
 * letting the paragraph pick its own direction keeps English left to right with
 * the period at the end, while the Arabic chrome around it stays right to left.
 */
private fun bidiIsolated(text: String): String =
    if (text.isBlank()) text else "\u2068$text\u2069"

@Composable
fun CommunityScreen(
    api: CommunityApi,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val theme = LocalAppTheme.current
    val scope = rememberCoroutineScope()
    val dateFmt = remember { SimpleDateFormat("MMM d", Locale.getDefault()) }

    var posts by remember { mutableStateOf<List<CommunityPost>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var failed by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf<String?>(null) }
    var topFirst by remember { mutableStateOf(false) }
    var myVotes by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var openPost by remember { mutableStateOf<CommunityPost?>(null) }
    var adminOpen by remember { mutableStateOf(false) }
    var reloads by remember { mutableStateOf(0) }

    LaunchedEffect(query, kind, topFirst, reloads) {
        if (query.isNotBlank()) delay(350)
        loading = true
        failed = false
        try {
            posts = api.feed(kind, query, topFirst)
        } catch (e: Exception) {
            failed = true
        }
        loading = false
    }

    Column(modifier = modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .combinedClickable(
                        onClick = {},
                        onLongClick = { adminOpen = true }
                    )
            ) {
                Text(
                    text = CommunityText.title(lang),
                    color = theme.textPrimaryColor,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = CommunityText.subtitle(lang),
                    color = theme.textMutedColor,
                    fontSize = 11.5.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = { reloads += 1 },
                modifier = Modifier.testTag("community_refresh")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = CommunityText.retry(lang),
                    tint = theme.primaryColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = {
                Text(
                    CommunityText.searchPlaceholder(lang),
                    color = theme.textMutedColor,
                    fontSize = 13.sp,
                    maxLines = 1
                )
            },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = theme.textPrimaryColor,
                unfocusedTextColor = theme.textPrimaryColor,
                focusedBorderColor = theme.primaryColor,
                unfocusedBorderColor = theme.cardBorderColor,
                focusedContainerColor = theme.cardColor,
                unfocusedContainerColor = theme.cardColor
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("community_search")
        )

        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            CommunityChip(
                label = CommunityText.allKinds(lang),
                selected = kind == null,
                testTag = "community_filter_all",
                onClick = { kind = null }
            )
            CommunityChip(
                label = CommunityText.stories(lang),
                selected = kind == "story",
                testTag = "community_filter_story",
                onClick = { kind = if (kind == "story") null else "story" }
            )
            CommunityChip(
                label = CommunityText.poems(lang),
                selected = kind == "poem",
                testTag = "community_filter_poem",
                onClick = { kind = if (kind == "poem") null else "poem" }
            )
            CommunityChip(
                label = CommunityText.notes(lang),
                selected = kind == "note",
                testTag = "community_filter_note",
                onClick = { kind = if (kind == "note") null else "note" }
            )
            CommunityChip(
                label = if (topFirst) CommunityText.top(lang) else CommunityText.newest(lang),
                selected = topFirst,
                testTag = "community_sort",
                onClick = { topFirst = !topFirst }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        when {
            loading && posts.isEmpty() -> Box(
                modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(
                        color = theme.primaryColor,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(CommunityText.loading(lang), color = theme.textMutedColor, fontSize = 12.sp)
                }
            }

            failed && posts.isEmpty() -> Column(
                modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = CommunityText.offline(lang),
                    color = theme.textMutedColor,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = { reloads += 1 },
                    modifier = Modifier.testTag("community_retry")
                ) {
                    Text(CommunityText.retry(lang), color = theme.primaryColor)
                }
            }

            posts.isEmpty() -> Column(
                modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = CommunityText.emptyTitle(lang),
                    color = theme.textPrimaryColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = CommunityText.emptyHint(lang),
                    color = theme.textMutedColor,
                    fontSize = 12.sp
                )
            }

            else -> LazyColumn(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(posts, key = { it.id }) { post ->
                    CommunityPostCard(
                        post = post,
                        myVote = myVotes[post.id] ?: 0,
                        ageLabel = communityAgeLabel(
                            com.example.community.CommunityApi.parseTime(post.createdAt),
                            System.currentTimeMillis(),
                            dateFmt
                        ),
                        onLike = {
                            scope.launch {
                                val next = if ((myVotes[post.id] ?: 0) == 1) 0 else 1
                                try {
                                    val counts = api.vote(post.id, next)
                                    myVotes = myVotes + (post.id to next)
                                    posts = posts.map {
                                        if (it.id == post.id) it.copy(likes = counts.first, dislikes = counts.second) else it
                                    }
                                } catch (e: Exception) {
                                    onToast(CommunityText.offline(lang))
                                }
                            }
                        },
                        onDislike = {
                            scope.launch {
                                val next = if ((myVotes[post.id] ?: 0) == -1) 0 else -1
                                try {
                                    val counts = api.vote(post.id, next)
                                    myVotes = myVotes + (post.id to next)
                                    posts = posts.map {
                                        if (it.id == post.id) it.copy(likes = counts.first, dislikes = counts.second) else it
                                    }
                                } catch (e: Exception) {
                                    onToast(CommunityText.offline(lang))
                                }
                            }
                        },
                        onOpen = { openPost = post },
                        onReport = { openPost = post }
                    )
                }
            }
        }
    }

    openPost?.let { post ->
        CommunityPostSheet(
            api = api,
            post = post,
            onToast = onToast,
            onDismiss = { openPost = null }
        )
    }

    if (adminOpen) {
        CommunityAdminDialog(
            api = api,
            onToast = onToast,
            onDismiss = { adminOpen = false }
        )
    }
}

@Composable
private fun CommunityChip(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val theme = LocalAppTheme.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(9.dp),
        color = if (selected) theme.primaryColor.copy(alpha = 0.22f) else theme.cardColor,
        border = BorderStroke(
            0.8.dp,
            if (selected) theme.primaryColor else theme.cardBorderColor
        ),
        modifier = Modifier.heightIn(min = 32.dp).testTag(testTag)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = if (selected) theme.textPrimaryColor else theme.textMutedColor,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CommunityPostCard(
    post: CommunityPost,
    myVote: Int,
    ageLabel: String,
    onLike: () -> Unit,
    onDislike: () -> Unit,
    onOpen: () -> Unit,
    onReport: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val theme = LocalAppTheme.current
    Card(
        colors = CardDefaults.cardColors(containerColor = theme.cardColor.copy(alpha = 0.94f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, theme.cardBorderColor.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            .clickable { onOpen() }
            .testTag("community_post_${post.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = theme.primaryColor.copy(alpha = 0.14f),
                    border = BorderStroke(0.8.dp, theme.primaryColor.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = when (post.kind) {
                            "story" -> CommunityText.stories(lang)
                            "poem" -> CommunityText.poems(lang)
                            else -> CommunityText.notes(lang)
                        },
                        color = theme.primaryColor,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = ageLabel,
                    color = theme.textMutedColor,
                    fontSize = 10.5.sp,
                    maxLines = 1
                )
            }

            if (post.title.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = bidiIsolated(post.title),
                    textDirection = TextDirection.ContentOrLtr,
                    color = theme.textPrimaryColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = bidiIsolated(post.body),
                textDirection = TextDirection.ContentOrLtr,
                color = theme.textMutedColor,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = CommunityText.byAuthor(lang, post.author),
                    color = theme.accentColor,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onReport,
                    modifier = Modifier.size(30.dp).testTag("community_report_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Flag,
                        contentDescription = CommunityText.report(lang),
                        tint = theme.textMutedColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                CommunityAction(
                    icon = Icons.Default.ThumbUp,
                    label = post.likes.toString(),
                    active = myVote == 1,
                    testTag = "community_like_${post.id}",
                    onClick = onLike
                )
                Spacer(modifier = Modifier.width(4.dp))
                CommunityAction(
                    icon = Icons.Default.ThumbDown,
                    label = post.dislikes.toString(),
                    active = myVote == -1,
                    testTag = "community_dislike_${post.id}",
                    onClick = onDislike
                )
                Spacer(modifier = Modifier.width(4.dp))
                CommunityAction(
                    icon = Icons.Default.Send,
                    label = post.commentCount.toString(),
                    active = false,
                    testTag = "community_comment_${post.id}",
                    onClick = onOpen
                )
            }
        }
    }
}

@Composable
private fun CommunityAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val theme = LocalAppTheme.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(9.dp),
        color = if (active) theme.primaryColor.copy(alpha = 0.2f) else Color.Transparent,
        modifier = Modifier.heightIn(min = 32.dp).testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) theme.primaryColor else theme.textMutedColor,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                color = if (active) theme.primaryColor else theme.textMutedColor,
                fontSize = 11.5.sp,
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
}

/** One post in full, with its comments and the report control. */
@Composable
private fun CommunityPostSheet(
    api: CommunityApi,
    post: CommunityPost,
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val theme = LocalAppTheme.current
    val scope = rememberCoroutineScope()
    var comments by remember { mutableStateOf<List<CommunityComment>>(emptyList()) }
    var draft by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var reportOpen by remember { mutableStateOf(false) }
    val dateFmt = remember { SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()) }

    LaunchedEffect(post.id) {
        try {
            comments = api.comments(post.id)
        } catch (e: Exception) {
            comments = emptyList()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = theme.surfaceColor,
        title = {
            Text(
                text = if (post.title.isBlank()) CommunityText.notes(lang) else bidiIsolated(post.title),
                color = theme.textPrimaryColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = CommunityText.byAuthor(lang, post.author),
                    color = theme.accentColor,
                    fontSize = 11.5.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = bidiIsolated(post.body),
                    color = theme.textPrimaryColor,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = CommunityText.comments(lang),
                    color = theme.textPrimaryColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                if (comments.isEmpty()) {
                    Text(
                        text = CommunityText.noComments(lang),
                        color = theme.textMutedColor,
                        fontSize = 12.sp
                    )
                } else {
                    comments.forEach { c ->
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Text(
                                text = c.author + " · " + communityAgeLabel(
                                    CommunityApi.parseTime(c.createdAt),
                                    System.currentTimeMillis(),
                                    dateFmt
                                ),
                                color = theme.accentColor,
                                fontSize = 11.sp
                            )
                            Text(
                                text = c.body,
                                color = theme.textMutedColor,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = {
                        Text(
                            CommunityText.commentPlaceholder(lang),
                            color = theme.textMutedColor,
                            fontSize = 12.sp
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = theme.textPrimaryColor,
                        unfocusedTextColor = theme.textPrimaryColor,
                        focusedBorderColor = theme.primaryColor,
                        unfocusedBorderColor = theme.cardBorderColor,
                        focusedContainerColor = theme.cardColor,
                        unfocusedContainerColor = theme.cardColor
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("community_comment_input")
                )
            }
        },
        confirmButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { reportOpen = true },
                    modifier = Modifier.testTag("community_report_open")
                ) {
                    Icon(
                        imageVector = Icons.Default.Flag,
                        contentDescription = CommunityText.report(lang),
                        tint = theme.textMutedColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                TextButton(
                    enabled = !sending && draft.isNotBlank(),
                    onClick = {
                        val body = draft.trim()
                        if (body.isEmpty()) return@TextButton
                        sending = true
                        scope.launch {
                            try {
                                api.addComment(post.id, body, api.displayName("Lampo writer"))
                                draft = ""
                                comments = api.comments(post.id)
                            } catch (e: Exception) {
                                onToast(CommunityText.commentFailed(lang))
                            }
                            sending = false
                        }
                    },
                    modifier = Modifier.testTag("community_comment_send")
                ) {
                    Text(CommunityText.send(lang), color = theme.primaryColor)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(CommunityText.close(lang), color = theme.textMutedColor)
            }
        }
    )

    if (reportOpen) {
        ReportDialog(
            api = api,
            post = post,
            onToast = onToast,
            onDismiss = { reportOpen = false }
        )
    }
}

@Composable
private fun ReportDialog(
    api: CommunityApi,
    post: CommunityPost,
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val theme = LocalAppTheme.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }

    fun send(reason: String) {
        if (busy) return
        busy = true
        scope.launch {
            try {
                api.report(post.id, reason)
                onToast(CommunityText.reportSent(lang))
                onDismiss()
            } catch (e: Exception) {
                onToast(CommunityText.reportFailed(lang))
                busy = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = theme.surfaceColor,
        title = { Text(CommunityText.reportTitle(lang), color = theme.textPrimaryColor, fontSize = 15.sp) },
        text = {
            Column {
                Text(
                    text = CommunityText.reportHint(lang),
                    color = theme.textMutedColor,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                listOf(
                    CommunityText.reportSpam(lang),
                    CommunityText.reportAbuse(lang),
                    CommunityText.reportOther(lang)
                ).forEach { label ->
                    Text(
                        text = label,
                        color = theme.textPrimaryColor,
                        fontSize = 13.5.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { send(label) }
                            .padding(vertical = 9.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(CommunityText.close(lang), color = theme.textMutedColor)
            }
        }
    )
}

/** Owner-only screen: what people reported, and remove or keep each post. */
@Composable
private fun CommunityAdminDialog(
    api: CommunityApi,
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val theme = LocalAppTheme.current
    val scope = rememberCoroutineScope()
    var key by remember { mutableStateOf(api.adminKey()) }
    var reports by remember { mutableStateOf<List<CommunityReport>?>(null) }
    var error by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    fun load(withKey: String) {
        if (withKey.isBlank() || busy) return
        busy = true
        error = false
        scope.launch {
            try {
                val list = api.openReports(withKey)
                api.setAdminKey(withKey)
                reports = list
            } catch (e: Exception) {
                error = true
                reports = null
            }
            busy = false
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = theme.surfaceColor,
        title = { Text(CommunityText.adminTitle(lang), color = theme.textPrimaryColor, fontSize = 16.sp) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = CommunityText.adminHint(lang),
                    color = theme.textMutedColor,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = key,
                    onValueChange = { key = it },
                    placeholder = {
                        Text(
                            CommunityText.adminKeyLabel(lang),
                            color = theme.textMutedColor,
                            fontSize = 12.sp
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = theme.textPrimaryColor,
                        unfocusedTextColor = theme.textPrimaryColor,
                        focusedBorderColor = theme.primaryColor,
                        unfocusedBorderColor = theme.cardBorderColor,
                        focusedContainerColor = theme.cardColor,
                        unfocusedContainerColor = theme.cardColor
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("community_admin_key")
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = { load(key.trim()) },
                    modifier = Modifier.testTag("community_admin_open")
                ) {
                    Text(CommunityText.adminOpen(lang), color = theme.primaryColor)
                }
                if (error) {
                    Text(
                        text = CommunityText.adminWrongKey(lang),
                        color = theme.accentColor,
                        fontSize = 12.sp
                    )
                }
                val list = reports
                if (list != null && list.isEmpty()) {
                    Text(
                        text = CommunityText.adminNoReports(lang),
                        color = theme.textMutedColor,
                        fontSize = 12.sp
                    )
                }
                list?.forEach { report ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .testTag("community_admin_row_${report.reportId}")
                    ) {
                        Text(
                            text = CommunityText.reportsCount(lang, report.reportCount) + " · " +
                                CommunityText.byAuthor(lang, report.author),
                            color = theme.accentColor,
                            fontSize = 11.sp
                        )
                        if (report.title.isNotBlank()) {
                            Text(
                                text = report.title,
                                color = theme.textPrimaryColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = report.body,
                            color = theme.textMutedColor,
                            fontSize = 12.sp,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = report.reason,
                            color = theme.textMutedColor,
                            fontSize = 11.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row {
                            TextButton(onClick = {
                                scope.launch {
                                    try {
                                        api.moderate(key.trim(), report.postId, "hidden")
                                        reports = api.openReports(key.trim())
                                    } catch (e: Exception) {
                                        onToast(CommunityText.offline(lang))
                                    }
                                }
                            }) {
                                Text(CommunityText.adminHide(lang), color = theme.accentColor)
                            }
                            TextButton(onClick = {
                                scope.launch {
                                    try {
                                        api.moderate(key.trim(), report.postId, "visible")
                                        reports = api.openReports(key.trim())
                                    } catch (e: Exception) {
                                        onToast(CommunityText.offline(lang))
                                    }
                                }
                            }) {
                                Text(CommunityText.adminKeep(lang), color = theme.primaryColor)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(CommunityText.close(lang), color = theme.textMutedColor)
            }
        }
    )
}

/**
 * "Share to community" sheet, opened from a note card's menu. The note text is
 * carried over unchanged; the writer picks a name and a type.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CommunityShareDialog(
    api: CommunityApi,
    noteTitle: String,
    noteBody: String,
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val theme = LocalAppTheme.current
    val scope = rememberCoroutineScope()
    var author by remember { mutableStateOf(api.displayName(CommunityText.authorPlaceholder(lang))) }
    var kind by remember { mutableStateOf("story") }
    var title by remember { mutableStateOf(noteTitle) }
    var busy by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = theme.surfaceColor,
        title = { Text(CommunityText.shareTitle(lang), color = theme.textPrimaryColor, fontSize = 16.sp) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = CommunityText.shareHint(lang),
                    color = theme.textMutedColor,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text(CommunityText.authorLabel(lang), fontSize = 11.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = theme.textPrimaryColor,
                        unfocusedTextColor = theme.textPrimaryColor,
                        focusedBorderColor = theme.primaryColor,
                        unfocusedBorderColor = theme.cardBorderColor,
                        focusedContainerColor = theme.cardColor,
                        unfocusedContainerColor = theme.cardColor
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("community_share_author")
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(CommunityText.postTitleLabel(lang), fontSize = 11.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = theme.textPrimaryColor,
                        unfocusedTextColor = theme.textPrimaryColor,
                        focusedBorderColor = theme.primaryColor,
                        unfocusedBorderColor = theme.cardBorderColor,
                        focusedContainerColor = theme.cardColor,
                        unfocusedContainerColor = theme.cardColor
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("community_share_title")
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CommunityChip(
                        label = CommunityText.stories(lang),
                        selected = kind == "story",
                        testTag = "community_share_kind_story",
                        onClick = { kind = "story" }
                    )
                    CommunityChip(
                        label = CommunityText.poems(lang),
                        selected = kind == "poem",
                        testTag = "community_share_kind_poem",
                        onClick = { kind = "poem" }
                    )
                    CommunityChip(
                        label = CommunityText.notes(lang),
                        selected = kind == "note",
                        testTag = "community_share_kind_note",
                        onClick = { kind = "note" }
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = noteBody.take(400),
                    color = theme.textMutedColor,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    maxLines = 8,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !busy && noteBody.isNotBlank(),
                onClick = {
                    if (busy) return@TextButton
                    busy = true
                    scope.launch {
                        try {
                            api.publish(
                                title = title.trim(),
                                body = noteBody,
                                kind = kind,
                                author = author.trim().ifBlank { CommunityText.authorPlaceholder(lang) },
                                lang = lang.code
                            )
                            api.setDisplayName(author.trim())
                            onToast(CommunityText.published(lang))
                            onDismiss()
                        } catch (e: Exception) {
                            onToast(CommunityText.publishFailed(lang))
                            busy = false
                        }
                    }
                },
                modifier = Modifier.testTag("community_share_publish")
            ) {
                Text(
                    if (busy) CommunityText.publishing(lang) else CommunityText.publish(lang),
                    color = theme.primaryColor
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(CommunityText.close(lang), color = theme.textMutedColor)
            }
        }
    )
}
