package com.example.smsbook.update

import com.example.smsbook.AppConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseInfo(
    val tag: String,
    val name: String,
    val url: String,
    val notes: String
)

/** GitHub Releases 更新检查。纯 HTTP + org.json，不引入额外依赖。 */
class UpdateManager(private val repo: String = AppConfig.GITHUB_REPO) {

    suspend fun checkLatest(): Result<ReleaseInfo> = withContext(Dispatchers.IO) {
        runCatching {
            val conn = URL("https://api.github.com/repos/$repo/releases/latest")
                .openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.setRequestProperty("Accept", "application/vnd.github+json")
            conn.setRequestProperty("User-Agent", "SmsBook")
            conn.connectTimeout = 10_000
            conn.readTimeout = 10_000

            if (conn.responseCode != HttpURLConnection.HTTP_OK) {
                error("HTTP ${conn.responseCode}")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val obj = JSONObject(body)
            ReleaseInfo(
                tag = obj.getString("tag_name"),
                name = obj.optString("name", obj.getString("tag_name")),
                url = obj.getString("html_url"),
                notes = obj.optString("body", "")
            )
        }
    }
}
