package io.github.ice909.microgesture

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

private const val repository = "ice909/microgesture"
internal fun versionParts(version: String): List<Int>? {
    val parts = version.removePrefix("v").split('.')
    if (parts.size != 3 || parts.any { it.isEmpty() || it.any { c -> c !in '0'..'9' } }) return null
    return parts.map { it.toIntOrNull() ?: return null }
}

internal fun isNewerVersion(candidate: String, installed: String): Boolean {
    val next = requireNotNull(versionParts(candidate))
    val current = requireNotNull(versionParts(installed))
    for (i in current.indices) if (next[i] != current[i]) return next[i] > current[i]
    return false
}

private fun latestUpdate(): String? {
    val connection = URL("https://api.github.com/repos/$repository/releases/latest").openConnection() as HttpURLConnection
    try {
        connection.connectTimeout = 8000
        connection.readTimeout = 8000
        connection.setRequestProperty("Accept", "application/vnd.github+json")
        if (connection.responseCode != 200) throw IOException("HTTP ${connection.responseCode}")
        val release = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
        val tag = release.getString("tag_name")
        if (!isNewerVersion(tag, BuildConfig.VERSION_NAME)) return null
        val assets = release.getJSONArray("assets")
        val expected = "MicroGesture-${tag.removePrefix("v")}.apk"
        if ((0 until assets.length()).none { assets.getJSONObject(it).getString("name") == expected }) {
            throw IOException("Missing release APK")
        }
        return tag
    } finally {
        connection.disconnect()
    }
}

@Composable
internal fun UpdateCard() {
    val context = LocalContext.current
    var request by remember { mutableIntStateOf(0) }
    var checking by remember { mutableStateOf(true) }
    var available by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf("") }
    LaunchedEffect(request) {
        checking = true
        try {
            available = withContext(Dispatchers.IO) { latestUpdate() }
            status = available?.let { "发现新版本 $it" } ?: "已是最新版本"
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            status = "检查失败，请稍后重试"
        } finally {
            checking = false
        }
    }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("应用更新 · ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.titleMedium)
            Text(if (checking) "正在检查 GitHub Releases…" else status)
            Row {
                TextButton(enabled = !checking, onClick = { request++ }) { Text("检查更新") }
                available?.let { tag ->
                    TextButton(onClick = {
                        val url = "https://github.com/$repository/releases/download/$tag/MicroGesture-${tag.removePrefix("v")}.apk"
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        } catch (e: ActivityNotFoundException) {
                            status = "请使用浏览器打开 GitHub 发布页下载安装包"
                        }
                    }) { Text("下载新版") }
                }
            }
        }
    }
}
