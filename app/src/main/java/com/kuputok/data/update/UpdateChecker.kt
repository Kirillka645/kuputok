package com.kuputok.data.update

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class UpdateInfo(
    val version: String,
    val releaseUrl: String,
    val notes: String,
    val prerelease: Boolean
)

/**
 * Проверка обновлений через публичные GitHub Releases.
 *
 * Приложение НЕ скачивает и НЕ устанавливает исполняемые файлы автоматически:
 * пользователь получает ссылку на страницу релиза, где APK подписан ключом
 * сборки. Никаких «тихих» OTA-обновлений.
 */
object UpdateChecker {

    private const val OWNER = "Kirillka645"
    private const val REPO = "kuputok"

    fun check(channel: String): Result<UpdateInfo?> {
        return try {
        val url = if (channel == "stable") {
            "https://api.github.com/repos/$OWNER/$REPO/releases/latest"
        } else {
            "https://api.github.com/repos/$OWNER/$REPO/releases?per_page=10"
        }

        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 10_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "KupuTok-Android")
        }

        try {
            if (connection.responseCode != 200) {
                return Result.success(null)
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }

            val info = if (channel == "stable") {
                parseRelease(JSONObject(body))
            } else {
                val array = JSONArray(body)
                (0 until array.length())
                    .map { array.getJSONObject(it) }
                    .firstOrNull { !it.optBoolean("draft", false) }
                    ?.let { parseRelease(it) }
            }
            Result.success(info)
        } finally {
            connection.disconnect()
        }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseRelease(json: JSONObject): UpdateInfo = UpdateInfo(
        version = json.optString("tag_name").trim().removePrefix("v"),
        releaseUrl = json.optString("html_url"),
        notes = json.optString("body"),
        prerelease = json.optBoolean("prerelease", false)
    )

    /** Возвращает true, если remote новее current (сравнение по числам). */
    fun isNewer(remote: String, current: String): Boolean {
        fun parts(v: String) = v.split(".", "-")
            .map { it.takeWhile { c -> c.isDigit() }.toIntOrNull() ?: 0 }
        val r = parts(remote)
        val c = parts(current)
        for (i in 0 until maxOf(r.size, c.size)) {
            val rv = r.getOrElse(i) { 0 }
            val cv = c.getOrElse(i) { 0 }
            if (rv > cv) return true
            if (rv < cv) return false
        }
        return false
    }
}