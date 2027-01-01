// Keeps imported reminder sounds in app-private storage and shares them with the system through a FileProvider.
package com.gamenotif.app.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import com.gamenotif.app.R
import com.gamenotif.app.l10n.UiText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.security.DigestInputStream
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

private const val TAG = "ReminderSoundStore"
private const val SYSTEM_UI = "com.android.systemui"
private const val NAME_MAX = 40

private fun authority(context: Context) = "${context.packageName}.sounds"

fun isImportedSound(context: Context, uri: Uri): Boolean = uri.authority == authority(context)

// Stored as "<content hash>-<name>.<extension>".
fun importedSoundTitle(context: Context, uri: Uri): String? =
    if (isImportedSound(context, uri)) uri.lastPathSegment?.substringAfter('-')?.substringBeforeLast('.') else null

class ReminderSoundStore(private val context: Context, private val downloader: SoundDownloader = SoundDownloader()) {
    private val dir get() = File(context.filesDir, "reminder_sounds")

    suspend fun importFile(source: Uri, onProgress: (Float?) -> Unit): String = store(R.string.sound_error_read) { temp ->
        var name = source.lastPathSegment.orEmpty()
        var size = -1L
        context.contentResolver.query(source, null, null, null, null)?.use { cursor ->
            if (!cursor.moveToFirst()) return@use
            val nameColumn = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeColumn = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (nameColumn >= 0) name = cursor.getString(nameColumn) ?: name
            if (sizeColumn >= 0 && !cursor.isNull(sizeColumn)) size = cursor.getLong(sizeColumn)
        }
        val input = context.contentResolver.openInputStream(source) ?: throw IOException("No stream for $source")
        input.use { it.copySound(temp, size, onProgress) }
        name
    }

    suspend fun importLink(link: String, onProgress: (Float?) -> Unit): String = store(R.string.sound_error_network) { temp ->
        Uri.parse(downloader.download(link, temp, onProgress).toString()).lastPathSegment.orEmpty()
    }

    // SystemUI plays channel sounds; the grant dies on reboot, so it is renewed before every notification.
    fun grantToSystem(uri: Uri): Boolean {
        if (!isImportedSound(context, uri)) return true
        return try {
            context.grantUriPermission(SYSTEM_UI, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            true
        } catch (e: SecurityException) {
            Log.w(TAG, "Could not share $uri with the system", e)
            false
        }
    }

    // Restarts the grace period, so a sound just released by a delete survives its undo.
    suspend fun touch(uri: String?) {
        val file = uri?.let(::fileFor) ?: return
        withContext(Dispatchers.IO) {
            if (file.exists() && !file.setLastModified(System.currentTimeMillis())) Log.w(TAG, "Could not touch ${file.name}")
        }
    }

    // Young files may still belong to an unsaved form or a pending undo.
    suspend fun prune(inUse: Set<String>) = withContext(Dispatchers.IO) {
        val keep = inUse.mapNotNull(::fileFor).toSet()
        val limit = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(1)
        dir.listFiles().orEmpty().filter { it !in keep && it.lastModified() < limit }.forEach {
            if (!it.delete()) Log.w(TAG, "Could not delete sound ${it.name}")
        }
    }

    private fun fileFor(uri: String): File? {
        val parsed = Uri.parse(uri)
        return if (isImportedSound(context, parsed)) parsed.lastPathSegment?.let { File(dir, it) } else null
    }

    // The fill writes the bytes and returns the original file name.
    private suspend fun store(ioError: Int, fill: suspend (File) -> String): String = withContext(Dispatchers.IO) {
        var temp: File? = null
        try {
            dir.mkdirs()
            val part = File.createTempFile("import", ".part", dir).also { temp = it }
            val original = fill(part)
            val mime = requireAudio(part)
            val extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime)
                ?: original.substringAfterLast('.', "audio")
            val target = File(dir, "${hash(part)}-${safeName(original)}.${safeName(extension)}")
            if (!part.renameTo(target)) throw IOException("Could not move the sound to ${target.name}")
            target.setLastModified(System.currentTimeMillis())
            FileProvider.getUriForFile(context, authority(context), target).toString()
        } catch (e: IOException) {
            throw SoundImportException(UiText(ioError), e)
        } finally {
            temp?.let { if (it.exists() && !it.delete()) Log.w(TAG, "Could not delete ${it.name}") }
        }
    }

    private fun safeName(name: String): String = name.substringBeforeLast('.')
        .map { if (it.isLetterOrDigit() || it in " _-") it else '_' }
        .joinToString("")
        .take(NAME_MAX)
        .ifBlank { "sound" }

    private fun hash(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        DigestInputStream(file.inputStream(), digest).use { input ->
            val buffer = ByteArray(16 * 1024)
            while (input.read(buffer) >= 0) Unit
        }
        return digest.digest().joinToString("") { "%02x".format(it) }.take(16)
    }
}
