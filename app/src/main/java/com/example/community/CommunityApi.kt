package com.example.community

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

/** Raised when the community server refuses or cannot be reached. */
class CommunityError(message: String) : Exception(message)

data class CommunityPost(
    val id: String,
    val author: String,
    val title: String,
    val body: String,
    val kind: String,
    val likes: Int,
    val dislikes: Int,
    val commentCount: Int,
    val createdAt: String
)

data class CommunityComment(
    val id: String,
    val author: String,
    val body: String,
    val createdAt: String
)

data class CommunityReport(
    val reportId: String,
    val postId: String,
    val reason: String,
    val author: String,
    val title: String,
    val body: String,
    val kind: String,
    val likes: Int,
    val dislikes: Int,
    val reportCount: Int,
    val reviewState: String,
    val createdAt: String
)

/**
 * The community feed for Lampo Note.
 *
 * Posts, comments, likes, dislikes and reports live on the owner's Supabase
 * project (the same one his other app uses); every table is prefixed `lampo_`.
 * Writes only happen through server functions, so the anon key in the APK can
 * read the feed and nothing else.
 */
class CommunityApi(private val context: Context) {

    companion object {
        const val SUPABASE_URL = "https://wzntzpqnxgckuoortmze.supabase.co"
        // Public anon key, by design: it can only read the feed and call the
        // community functions.
        const val ANON_KEY =
            "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Ind6bnR6cHFueGdja3Vvb3J0bXplIiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTYyNzEyMzgsImV4cCI6MjExMTg0NzIzOH0.IxDOyexmmUje_a6-Ri1pSzDpse2ZeWIBk-1kAPIhthc"

        private const val PREFS = "lampo_community"
        private const val KEY_DEVICE = "device_key"
        private const val KEY_NAME = "display_name"
        private const val KEY_ADMIN = "admin_key"
        private const val KEY_REPORTED = "reported_posts"

        fun parseTime(iso: String): Long {
            return try {
                val clean = iso.take(19)
                val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
                fmt.timeZone = TimeZone.getTimeZone("UTC")
                fmt.parse(clean)?.time ?: 0L
            } catch (e: Exception) {
                0L
            }
        }
    }

    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Stable per-install id so one device counts as one voter. */
    fun deviceKey(): String {
        val existing = prefs.getString(KEY_DEVICE, null)
        if (!existing.isNullOrBlank()) return existing
        val fresh = UUID.randomUUID().toString()
        prefs.edit().putString(KEY_DEVICE, fresh).apply()
        return fresh
    }

    fun displayName(fallback: String): String =
        prefs.getString(KEY_NAME, null)?.takeIf { it.isNotBlank() } ?: fallback

    fun setDisplayName(name: String) {
        prefs.edit().putString(KEY_NAME, name.trim()).apply()
    }

    fun adminKey(): String = prefs.getString(KEY_ADMIN, null).orEmpty()

    fun setAdminKey(key: String) {
        prefs.edit().putString(KEY_ADMIN, key.trim()).apply()
    }

    fun hasReported(postId: String): Boolean =
        prefs.getStringSet(KEY_REPORTED, emptySet())?.contains(postId) == true

    private fun markReported(postId: String) {
        val current = prefs.getStringSet(KEY_REPORTED, emptySet())?.toMutableSet() ?: mutableSetOf()
        current.add(postId)
        prefs.edit().putStringSet(KEY_REPORTED, current).apply()
    }

    private suspend fun request(method: String, path: String, body: String? = null): String =
        withContext(Dispatchers.IO) {
            val url = URL(SUPABASE_URL + path)
            val conn = url.openConnection() as HttpURLConnection
            try {
                conn.requestMethod = method
                conn.connectTimeout = 15000
                conn.readTimeout = 20000
                conn.setRequestProperty("apikey", ANON_KEY)
                conn.setRequestProperty("Authorization", "Bearer $ANON_KEY")
                conn.setRequestProperty("Content-Type", "application/json")
                if (body != null) {
                    conn.doOutput = true
                    conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
                }
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val text = stream?.bufferedReader()?.use { it.readText() } ?: ""
                if (code !in 200..299) {
                    val message = try {
                        JSONObject(text).optString("message", text)
                    } catch (e: Exception) {
                        text
                    }
                    throw CommunityError(message.ifBlank { "HTTP $code" })
                }
                text
            } catch (e: CommunityError) {
                throw e
            } catch (e: Exception) {
                throw CommunityError(e.message ?: "network")
            } finally {
                conn.disconnect()
            }
        }

    private fun enc(value: String): String = URLEncoder.encode(value, "UTF-8")

    private fun postFrom(o: JSONObject) = CommunityPost(
        id = o.optString("id"),
        author = o.optString("author_name"),
        title = o.optString("title"),
        body = o.optString("body"),
        kind = o.optString("kind", "note"),
        likes = o.optInt("likes"),
        dislikes = o.optInt("dislikes"),
        commentCount = o.optInt("comment_count"),
        createdAt = o.optString("created_at")
    )

    suspend fun feed(kind: String?, query: String, topFirst: Boolean, limit: Int = 60): List<CommunityPost> {
        val fields = "select=id,author_name,title,body,kind,likes,dislikes,comment_count,created_at"
        val order = if (topFirst) "order=likes.desc,created_at.desc" else "order=created_at.desc"
        val builder = StringBuilder("/rest/v1/lampo_posts?$fields&$order&limit=$limit")
        if (kind != null) builder.append("&kind=eq.").append(enc(kind))
        val q = query.trim()
        if (q.isNotEmpty()) {
            builder.append("&or=(title.ilike.*").append(enc(q)).append("*,body.ilike.*").append(enc(q)).append("*)")
        }
        val text = request("GET", builder.toString())
        val array = JSONArray(text)
        return (0 until array.length()).map { postFrom(array.getJSONObject(it)) }
    }

    suspend fun publish(
        title: String,
        body: String,
        kind: String,
        author: String,
        lang: String
    ): String {
        val payload = JSONObject()
            .put("p_author", author)
            .put("p_title", title)
            .put("p_body", body)
            .put("p_kind", kind)
            .put("p_lang", lang)
            .put("p_device", deviceKey())
        val text = request("POST", "/rest/v1/rpc/lampo_post", payload.toString())
        return text.trim().trim('"')
    }

    suspend fun comments(postId: String): List<CommunityComment> {
        val path = "/rest/v1/lampo_comments?select=id,author_name,body,created_at&post_id=eq." +
            enc(postId) + "&order=created_at.asc&limit=200"
        val array = JSONArray(request("GET", path))
        return (0 until array.length()).map {
            val o = array.getJSONObject(it)
            CommunityComment(
                id = o.optString("id"),
                author = o.optString("author_name"),
                body = o.optString("body"),
                createdAt = o.optString("created_at")
            )
        }
    }

    suspend fun addComment(postId: String, body: String, author: String) {
        val payload = JSONObject()
            .put("p_post", postId)
            .put("p_author", author)
            .put("p_body", body)
            .put("p_device", deviceKey())
        request("POST", "/rest/v1/rpc/lampo_comment", payload.toString())
    }

    /** Returns likes to dislikes after applying [vote] (1, -1, or 0 to clear). */
    suspend fun vote(postId: String, vote: Int): Pair<Int, Int> {
        val payload = JSONObject()
            .put("p_post", postId)
            .put("p_device", deviceKey())
            .put("p_vote", vote)
        val array = JSONArray(request("POST", "/rest/v1/rpc/lampo_vote", payload.toString()))
        if (array.length() == 0) return 0 to 0
        val o = array.getJSONObject(0)
        return o.optInt("likes") to o.optInt("dislikes")
    }

    suspend fun myVote(postId: String): Int {
        val payload = JSONObject().put("p_post", postId).put("p_device", deviceKey())
        val text = request("POST", "/rest/v1/rpc/lampo_my_vote", payload.toString())
        return text.trim().toIntOrNull() ?: 0
    }

    suspend fun report(postId: String, reason: String) {
        val payload = JSONObject()
            .put("p_post", postId)
            .put("p_comment", JSONObject.NULL)
            .put("p_reason", reason)
            .put("p_device", deviceKey())
        request("POST", "/rest/v1/rpc/lampo_report", payload.toString())
        markReported(postId)
    }

    suspend fun openReports(key: String): List<CommunityReport> {
        val payload = JSONObject().put("p_key", key)
        val array = JSONArray(request("POST", "/rest/v1/rpc/lampo_admin_open", payload.toString()))
        return (0 until array.length()).map {
            val o = array.getJSONObject(it)
            CommunityReport(
                reportId = o.optString("report_id"),
                postId = o.optString("post_id"),
                reason = o.optString("reason"),
                author = o.optString("author"),
                title = o.optString("title"),
                body = o.optString("body"),
                kind = o.optString("kind"),
                likes = o.optInt("likes"),
                dislikes = o.optInt("dislikes"),
                reportCount = o.optInt("report_count"),
                reviewState = o.optString("review_state"),
                createdAt = o.optString("created_at")
            )
        }
    }

    suspend fun moderate(key: String, postId: String, state: String) {
        val payload = JSONObject().put("p_key", key).put("p_post", postId).put("p_state", state)
        request("POST", "/rest/v1/rpc/lampo_admin_set", payload.toString())
    }
}

/** "3m", "2h", "5d", then a plain date. */
fun communityAgeLabel(millis: Long, now: Long = System.currentTimeMillis(), dateFmt: SimpleDateFormat): String {
    if (millis <= 0L) return ""
    val delta = (now - millis) / 1000L
    return when {
        delta < 60 -> "now"
        delta < 3600 -> "${delta / 60}m"
        delta < 86_400 -> "${delta / 3600}h"
        delta < 7 * 86_400 -> "${delta / 86_400}d"
        else -> dateFmt.format(Date(millis))
    }
}
