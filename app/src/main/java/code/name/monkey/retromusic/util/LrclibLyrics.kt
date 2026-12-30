/*
 * Copyright (c) 2026 Daniel Tenorio.
 *
 * Licensed under the GNU General Public License v3
 *
 * This is free software: you can redistribute it and/or modify it under
 * the terms of the GNU General Public License as published by
 * the Free Software Foundation either version 3 of the License, or (at your option) any later version.
 *
 * This software is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY;
 * without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 */
package code.name.monkey.retromusic.util

import android.content.Context
import android.util.Log
import code.name.monkey.retromusic.model.Song
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Lado B: letras sincronizadas automaticas via LRCLIB (lrclib.net),
 * API gratuita, sem conta e sem chave. So vao para a rede titulo,
 * artista, album e duracao da faixa. O resultado fica em cache
 * local (pasta interna do app) para funcionar offline depois.
 */
object LrclibLyrics {
    private const val TAG = "LrclibLyrics"
    private const val BASE = "https://lrclib.net/api"

    data class Result(val synced: String?, val plain: String?)

    private fun cacheDir(context: Context): File =
        File(context.filesDir, "ladob-lyrics").apply { mkdirs() }

    private fun cacheBase(song: Song): String =
        "${song.title} - ${song.artistName}"
            .replace(Regex("[\\\\/:*?\"<>|]"), "_")

    fun cached(context: Context, song: Song): Result? {
        val dir = cacheDir(context)
        val synced = File(dir, cacheBase(song) + ".lrc")
            .takeIf { it.exists() }?.readText()?.takeIf { it.isNotBlank() }
        val plain = File(dir, cacheBase(song) + ".txt")
            .takeIf { it.exists() }?.readText()?.takeIf { it.isNotBlank() }
        return if (synced != null || plain != null) Result(synced, plain) else null
    }

    private fun saveCache(context: Context, song: Song, result: Result) {
        try {
            val dir = cacheDir(context)
            result.synced?.takeIf { it.isNotBlank() }
                ?.let { File(dir, cacheBase(song) + ".lrc").writeText(it) }
            result.plain?.takeIf { it.isNotBlank() }
                ?.let { File(dir, cacheBase(song) + ".txt").writeText(it) }
        } catch (e: Exception) {
            Log.w(TAG, "cache falhou", e)
        }
    }

    private fun enc(value: String): String = URLEncoder.encode(value, "UTF-8")

    private fun getJson(url: String): String? {
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty(
                    "User-Agent",
                    "LadoB/0.9 (https://github.com/luizdanielt/RetroMusicPlayer)"
                )
            }
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                null
            } else {
                connection.inputStream.bufferedReader().readText()
            }
        } catch (e: Exception) {
            Log.w(TAG, "rede falhou: $url", e)
            null
        } finally {
            connection?.disconnect()
        }
    }

    private fun parse(obj: JSONObject): Result? {
        val synced = obj.optString("syncedLyrics").takeIf { it.isNotBlank() }
        val plain = obj.optString("plainLyrics").takeIf { it.isNotBlank() }
        return if (synced != null || plain != null) Result(synced, plain) else null
    }

    /**
     * Busca no LRCLIB. Chamar fora da thread principal.
     * Retorna null em offline/404/sem letra, sem lancar excecao.
     */
    fun fetch(context: Context, song: Song): Result? {
        cached(context, song)?.let { return it }
        if (song.title.isBlank() || song.artistName.isBlank()) return null

        val durationSec = (song.duration / 1000).toInt()
        val getUrl = StringBuilder("$BASE/get?")
            .append("artist_name=").append(enc(song.artistName))
            .append("&track_name=").append(enc(song.title))
            .apply {
                if (song.albumName.isNotBlank()) {
                    append("&album_name=").append(enc(song.albumName))
                }
                if (durationSec > 0) append("&duration=").append(durationSec)
            }.toString()

        getJson(getUrl)?.let { body ->
            try {
                parse(JSONObject(body))?.let { result ->
                    saveCache(context, song, result)
                    return result
                }
            } catch (e: Exception) {
                Log.w(TAG, "parse /get falhou", e)
            }
        }

        // Fallback: busca livre e pega o primeiro com letra sincronizada,
        // senao o primeiro com letra simples.
        val searchUrl = "$BASE/search?track_name=${enc(song.title)}" +
            "&artist_name=${enc(song.artistName)}"
        getJson(searchUrl)?.let { body ->
            try {
                val array = JSONArray(body)
                var plainOnly: Result? = null
                for (i in 0 until array.length()) {
                    val result = parse(array.optJSONObject(i) ?: continue) ?: continue
                    if (result.synced != null) {
                        saveCache(context, song, result)
                        return result
                    }
                    if (plainOnly == null) plainOnly = result
                }
                plainOnly?.let {
                    saveCache(context, song, it)
                    return it
                }
            } catch (e: Exception) {
                Log.w(TAG, "parse /search falhou", e)
            }
        }
        return null
    }
}
