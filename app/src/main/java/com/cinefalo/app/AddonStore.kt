package com.cinefalo.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal data class Addon(val name: String, val detail: String, val enabled: Boolean = true, val address: String)

internal class AddonStore(context: Context) {
    private val prefs = context.getSharedPreferences("addons", Context.MODE_PRIVATE)
    fun load(): List<Addon> = runCatching {
        val array = JSONArray(prefs.getString("items", "[]") ?: "[]")
        (0 until array.length()).map { i ->
            val o = array.getJSONObject(i)
            Addon(o.getString("name"), o.optString("detail"), o.optBoolean("enabled", true), o.getString("address"))
        }
    }.getOrDefault(emptyList())
    fun save(items: List<Addon>) {
        val array = JSONArray()
        items.forEach { array.put(JSONObject().put("name", it.name).put("detail", it.detail).put("enabled", it.enabled).put("address", it.address)) }
        prefs.edit().putString("items", array.toString()).apply()
    }
    suspend fun install(input: String): Addon = withContext(Dispatchers.IO) {
        val address = input.trim().replaceFirst(Regex("^stremio://", RegexOption.IGNORE_CASE), "https://")
        val url = URL(address)
        require(url.protocol == "https" && url.host.isNotBlank() && url.userInfo == null && url.path.endsWith("/manifest.json")) { "Introduce una URL HTTPS terminada en /manifest.json" }
        val connection = url.openConnection() as HttpsURLConnection
        try {
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            connection.instanceFollowRedirects = false
            require(connection.responseCode == 200) { "El complemento no responde correctamente" }
            val bytes = connection.inputStream.use { stream ->
                val output = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(8192)
                while (true) {
                    val count = stream.read(buffer)
                    if (count < 0) break
                    require(output.size() + count <= 1048576) { "Manifiesto demasiado grande" }
                    output.write(buffer, 0, count)
                }
                output.toByteArray()
            }
            val manifest = JSONObject(String(bytes, Charsets.UTF_8))
            require(manifest.getString("id").isNotBlank() && manifest.getString("version").isNotBlank()) { "Manifiesto no valido" }
            require(manifest.getJSONArray("resources").length() > 0) { "El complemento no ofrece recursos" }
            Addon(manifest.getString("name").also { require(it.isNotBlank()) }, manifest.optString("description"), true, address)
        } finally { connection.disconnect() }
    }
}
