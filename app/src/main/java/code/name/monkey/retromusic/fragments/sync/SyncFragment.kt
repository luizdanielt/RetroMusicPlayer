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
package code.name.monkey.retromusic.fragments.sync

import android.content.Context
import android.content.Intent
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.DocumentsContract
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.documentfile.provider.DocumentFile
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import code.name.monkey.retromusic.R
import code.name.monkey.retromusic.databinding.FragmentSyncBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest

/**
 * Lado B: sincronizacao com o PC pela rede local (Wi-Fi), sem conta.
 *
 * Protocolo (servidor = programa no PC):
 *  - base http://<endereco>, header X-LadoB-Code: <codigo de 6 digitos>
 *  - GET /api/list -> {"files":[{"path":"Artista/Album/01 - Faixa.mp3",
 *    "size":123,"mtime":1699999999,"sha256":"..."}]}
 *  - GET /api/file?path=<urlencoded> -> bytes do arquivo
 *
 * Destino: pasta escolhida pelo usuario via SAF (permissao persistida).
 * Arquivo que ja existe com o mesmo tamanho e pulado; tamanho diferente
 * baixa de novo por cima. Nada e apagado, nunca.
 */
class SyncFragment : Fragment(R.layout.fragment_sync) {

    private var _binding: FragmentSyncBinding? = null
    private val binding get() = _binding!!
    private var syncing = false

    private val prefs
        get() = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val folderPicker =
        registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
            if (uri != null) {
                try {
                    requireContext().contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION or
                            Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    )
                } catch (e: SecurityException) {
                    // Sem permissao persistente a pasta vale so nesta sessao;
                    // a checagem antes de sincronizar avisa se nao der.
                }
                prefs.edit().putString(KEY_FOLDER_URI, uri.toString()).apply()
                updateFolderLabel()
            }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentSyncBinding.bind(view)

        binding.addressInput.setText(prefs.getString(KEY_ADDRESS, "").orEmpty())
        binding.codeInput.setText(prefs.getString(KEY_CODE, "").orEmpty())
        updateFolderLabel()

        binding.chooseFolderButton.setOnClickListener {
            folderPicker.launch(null)
        }
        binding.syncButton.setOnClickListener {
            startSync()
        }
    }

    override fun onPause() {
        super.onPause()
        if (_binding != null) saveInputs()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun saveInputs() {
        prefs.edit()
            .putString(KEY_ADDRESS, binding.addressInput.text?.toString()?.trim().orEmpty())
            .putString(KEY_CODE, binding.codeInput.text?.toString()?.trim().orEmpty())
            .apply()
    }

    private fun folderUri(): Uri? =
        prefs.getString(KEY_FOLDER_URI, null)?.takeIf { it.isNotBlank() }?.let(Uri::parse)

    private fun updateFolderLabel() {
        val uri = folderUri()
        binding.folderName.text = if (uri == null) {
            getString(R.string.sync_folder_none)
        } else {
            try {
                DocumentFile.fromTreeUri(requireContext(), uri)?.name
                    ?: uri.lastPathSegment
                    ?: getString(R.string.sync_folder_none)
            } catch (e: Exception) {
                getString(R.string.sync_folder_none)
            }
        }
    }

    private fun showStatus(text: String) {
        if (_binding == null) return
        binding.syncStatus.isVisible = true
        binding.syncStatus.text = text
    }

    private fun setSyncingUi(running: Boolean) {
        if (_binding == null) return
        binding.syncButton.isEnabled = !running
        binding.chooseFolderButton.isEnabled = !running
        binding.addressInput.isEnabled = !running
        binding.codeInput.isEnabled = !running
        binding.syncProgress.isVisible = running
        if (running) binding.syncProgress.progress = 0
    }

    private fun startSync() {
        if (syncing) return
        val address = normalizeAddress(binding.addressInput.text?.toString().orEmpty())
        val code = binding.codeInput.text?.toString()?.trim().orEmpty()
        val treeUri = folderUri()

        when {
            address == null -> {
                showStatus(getString(R.string.sync_error_address))
                return
            }
            !code.matches(Regex("\\d{6}")) -> {
                showStatus(getString(R.string.sync_error_code))
                return
            }
            treeUri == null -> {
                showStatus(getString(R.string.sync_error_folder))
                return
            }
        }
        saveInputs()

        val appContext = requireContext().applicationContext
        // Textos capturados antes de sair da thread principal: se a tela
        // fechar no meio, getString() nao pode derrubar a sincronizacao.
        val folderError = getString(R.string.sync_error_folder)
        val progressTemplate = getString(R.string.sync_progress)
        val doneTemplate = getString(R.string.sync_done)
        val connectTemplate = getString(R.string.sync_error_connect)
        syncing = true
        setSyncingUi(true)
        showStatus(getString(R.string.sync_listing))

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val summary = withContext(Dispatchers.IO) {
                    runSync(appContext, address, code, treeUri, folderError, progressTemplate)
                }
                if (_binding != null) {
                    binding.syncProgress.progress = 100
                    showStatus(
                        doneTemplate.format(
                            summary.newCount,
                            summary.skippedCount,
                            summary.errorCount
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                showStatus(
                    connectTemplate.format(e.message ?: e.javaClass.simpleName)
                )
            } finally {
                syncing = false
                setSyncingUi(false)
                // Mantem a barra visivel no fim para a porcentagem final
                // nao sumir junto com o resumo.
                if (_binding != null) binding.syncProgress.isVisible = true
            }
        }
    }

    private data class RemoteFile(
        val path: String,
        val size: Long,
        val sha256: String?
    )

    private data class Summary(
        val newCount: Int,
        val skippedCount: Int,
        val errorCount: Int
    )

    private suspend fun runSync(
        context: Context,
        address: String,
        code: String,
        treeUri: Uri,
        folderError: String,
        progressTemplate: String
    ): Summary {
        val root = DocumentFile.fromTreeUri(context, treeUri)
            ?: throw IOException(folderError)
        if (!root.isDirectory || !root.canWrite()) {
            throw IOException(folderError)
        }
        val destination = SyncDestination(root)
        val remoteFiles = fetchList(address, code)

        var skipped = 0
        var errors = 0
        val toDownload = mutableListOf<RemoteFile>()
        for (remote in remoteFiles) {
            currentCoroutineContext().ensureActive()
            try {
                val existing = destination.existingFile(segmentsOf(remote.path))
                if (existing != null && existing.length() == remote.size) {
                    skipped++
                } else {
                    toDownload.add(remote)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errors++
            }
        }

        val totalBytes = toDownload.sumOf { it.size.coerceAtLeast(0L) }
        var downloadedBytes = 0L
        var lastPercent = -1
        var newCount = 0
        val downloadedPaths = mutableListOf<String>()

        suspend fun reportProgress(currentPath: String, force: Boolean) {
            val percent = if (totalBytes > 0) {
                ((downloadedBytes * 100) / totalBytes).toInt().coerceIn(0, 100)
            } else {
                100
            }
            if (force || percent != lastPercent) {
                lastPercent = percent
                withContext(Dispatchers.Main) {
                    if (_binding != null) {
                        binding.syncProgress.progress = percent
                        showStatus(progressTemplate.format(percent, currentPath))
                    }
                }
            }
        }

        val tempDir = File(context.cacheDir, "ladob-sync-temp").apply { mkdirs() }
        for (remote in toDownload) {
            currentCoroutineContext().ensureActive()
            reportProgress(remote.path, force = true)
            val bytesBeforeFile = downloadedBytes
            var tempFile: File? = null
            try {
                tempFile = File.createTempFile("ladob-sync-", ".part", tempDir)
                downloadFile(address, code, remote, tempFile) { fileBytes ->
                    downloadedBytes = bytesBeforeFile + fileBytes
                    reportProgress(remote.path, force = false)
                }
                writeToDestination(context, destination, remote, tempFile)
                downloadedBytes = bytesBeforeFile + remote.size.coerceAtLeast(0L)
                newCount++
                downloadedPaths.add(remote.path)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errors++
                downloadedBytes = bytesBeforeFile + remote.size.coerceAtLeast(0L)
            } finally {
                tempFile?.delete()
            }
            reportProgress(remote.path, force = false)
        }

        if (downloadedPaths.isNotEmpty()) {
            scanDownloaded(context, treeUri, downloadedPaths)
        }
        return Summary(newCount, skipped, errors)
    }

    private fun fetchList(address: String, code: String): List<RemoteFile> {
        val connection = openConnection("http://$address/api/list", code)
        try {
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("HTTP ${connection.responseCode}")
            }
            val body = connection.inputStream.bufferedReader(Charsets.UTF_8).readText()
            val files = JSONObject(body).optJSONArray("files")
                ?: throw IOException("resposta sem lista de arquivos")
            val result = mutableListOf<RemoteFile>()
            for (i in 0 until files.length()) {
                val item = files.optJSONObject(i) ?: continue
                val path = item.optString("path").trim()
                if (path.isEmpty() || !isAudioPath(path) || !isSafePath(path)) continue
                result.add(
                    RemoteFile(
                        path = path,
                        size = item.optLong("size", -1L),
                        sha256 = item.optString("sha256").takeIf { it.isNotBlank() }
                    )
                )
            }
            return result
        } finally {
            connection.disconnect()
        }
    }

    private suspend fun downloadFile(
        address: String,
        code: String,
        remote: RemoteFile,
        tempFile: File,
        onBytes: suspend (Long) -> Unit
    ) {
        val encodedPath = URLEncoder.encode(remote.path, "UTF-8").replace("+", "%20")
        val connection = openConnection("http://$address/api/file?path=$encodedPath", code)
        try {
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("HTTP ${connection.responseCode}")
            }
            val digest = MessageDigest.getInstance("SHA-256")
            var written = 0L
            connection.inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        digest.update(buffer, 0, read)
                        written += read
                        onBytes(written)
                    }
                }
            }
            if (remote.size >= 0 && written != remote.size) {
                throw IOException("tamanho diferente do anunciado")
            }
            val expectedSha = remote.sha256
            if (!expectedSha.isNullOrBlank()) {
                val actualSha = digest.digest().joinToString("") { "%02x".format(it) }
                if (!actualSha.equals(expectedSha, ignoreCase = true)) {
                    throw IOException("sha256 nao confere")
                }
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun writeToDestination(
        context: Context,
        destination: SyncDestination,
        remote: RemoteFile,
        tempFile: File
    ) {
        val segments = segmentsOf(remote.path)
        val parent = destination.ensureParent(segments)
        val fileName = segments.last()
        val existing = destination.child(parent, fileName)?.takeIf { it.isFile }
        val target = existing
            ?: parent.createFile(mimeTypeOf(fileName), fileName)
            ?: throw IOException("nao consegui criar $fileName")
        if (existing == null) destination.register(parent, target)

        // "wt" trunca antes de gravar: arquivo de tamanho diferente e
        // substituido inteiro, nunca remendado. Nada e apagado.
        val output = context.contentResolver.openOutputStream(target.uri, "wt")
            ?: throw IOException("nao consegui abrir $fileName para gravar")
        output.use { out ->
            tempFile.inputStream().use { input -> input.copyTo(out) }
        }
    }

    /**
     * Avisa o MediaStore dos arquivos novos (quando a pasta SAF e uma
     * pasta comum do armazenamento) para eles aparecerem na biblioteca
     * sem esperar a proxima varredura do Android.
     */
    private fun scanDownloaded(context: Context, treeUri: Uri, relativePaths: List<String>) {
        try {
            val documentId = DocumentsContract.getTreeDocumentId(treeUri)
            val parts = documentId.split(":", limit = 2)
            if (parts.size < 2) return
            val base = if (parts[0] == "primary") {
                Environment.getExternalStorageDirectory().absolutePath
            } else {
                "/storage/${parts[0]}"
            }
            val folder = if (parts[1].isEmpty()) base else "$base/${parts[1]}"
            val paths = relativePaths.map { "$folder/$it" }.toTypedArray()
            MediaScannerConnection.scanFile(context, paths, null, null)
        } catch (e: Exception) {
            // Sem varredura imediata o Android indexa depois; nao e erro
            // da sincronizacao em si.
        }
    }

    private fun openConnection(url: String, code: String): HttpURLConnection {
        return (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 30_000
            requestMethod = "GET"
            setRequestProperty("X-LadoB-Code", code)
            setRequestProperty("Accept", "application/json")
        }
    }

    private fun normalizeAddress(raw: String): String? {
        val cleaned = raw.trim()
            .removePrefix("http://")
            .removePrefix("https://")
            .trimEnd('/')
        if (!cleaned.matches(Regex("[A-Za-z0-9.\\-]+(:\\d{1,5})?"))) return null
        val port = cleaned.substringAfter(':', "").toIntOrNull()
        if (cleaned.contains(':') && (port == null || port !in 1..65535)) return null
        return cleaned
    }

    private fun segmentsOf(path: String): List<String> =
        path.split('/').filter { it.isNotBlank() }

    private fun isSafePath(path: String): Boolean {
        if (path.startsWith("/") || path.contains('\\')) return false
        val segments = segmentsOf(path)
        return segments.isNotEmpty() && segments.none { it == "." || it == ".." }
    }

    private fun isAudioPath(path: String): Boolean {
        val lower = path.lowercase()
        return AUDIO_EXTENSIONS.any { lower.endsWith(it) }
    }

    private fun mimeTypeOf(fileName: String): String {
        return when (fileName.substringAfterLast('.', "").lowercase()) {
            "mp3" -> "audio/mpeg"
            "m4a" -> "audio/mp4"
            "flac" -> "audio/flac"
            "ogg" -> "audio/ogg"
            "opus" -> "audio/opus"
            "wav" -> "audio/wav"
            else -> "application/octet-stream"
        }
    }

    /**
     * Acesso a pasta de destino com cache das listagens: sem isso, cada
     * arquivo pediria a lista inteira da pasta ao provedor SAF de novo.
     */
    private class SyncDestination(private val root: DocumentFile) {
        private val dirCache = mutableMapOf("" to root)
        private val childrenCache = mutableMapOf<String, MutableMap<String, DocumentFile>>()

        fun child(dir: DocumentFile, name: String): DocumentFile? {
            val children = childrenCache.getOrPut(dir.uri.toString()) {
                dir.listFiles()
                    .mapNotNull { file -> file.name?.let { it to file } }
                    .toMap()
                    .toMutableMap()
            }
            return children[name]
        }

        fun register(dir: DocumentFile, file: DocumentFile) {
            val name = file.name ?: return
            childrenCache[dir.uri.toString()]?.put(name, file)
        }

        fun existingFile(segments: List<String>): DocumentFile? {
            var dir = root
            for (segment in segments.dropLast(1)) {
                dir = child(dir, segment)?.takeIf { it.isDirectory } ?: return null
            }
            return child(dir, segments.last())?.takeIf { it.isFile }
        }

        fun ensureParent(segments: List<String>): DocumentFile {
            var dir = root
            var relative = ""
            for (segment in segments.dropLast(1)) {
                relative = if (relative.isEmpty()) segment else "$relative/$segment"
                val cached = dirCache[relative]
                dir = if (cached != null) {
                    cached
                } else {
                    val created = child(dir, segment)?.takeIf { it.isDirectory }
                        ?: dir.createDirectory(segment)
                        ?: throw IOException("nao consegui criar a pasta $segment")
                    dirCache[relative] = created
                    register(dir, created)
                    created
                }
            }
            return dir
        }
    }

    companion object {
        private const val PREFS_NAME = "ladob_sync"
        private const val KEY_ADDRESS = "pc_address"
        private const val KEY_CODE = "pairing_code"
        private const val KEY_FOLDER_URI = "folder_uri"
        private val AUDIO_EXTENSIONS =
            listOf(".mp3", ".m4a", ".flac", ".ogg", ".opus", ".wav")
    }
}
