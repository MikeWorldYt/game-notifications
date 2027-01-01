// Decides whether imported bytes are audio, since neither the extension nor a Content-Type proves it.
package com.gamenotif.app.data

import android.media.MediaMetadataRetriever
import com.gamenotif.app.R
import com.gamenotif.app.l10n.UiText
import java.io.File

private const val HEADER_BYTES = 12

// Returns the MIME type the platform parser detected.
fun requireAudio(file: File): String? {
    val notAudio = UiText(R.string.sound_error_audio)
    // Unknown content never reaches the native media parser.
    if (!hasAudioHeader(file)) throw SoundImportException(notAudio)
    val retriever = MediaMetadataRetriever()
    try {
        retriever.setDataSource(file.absolutePath)
        val playable = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO) != null &&
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO) == null &&
            (retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0) > 0
        if (!playable) throw SoundImportException(notAudio)
        return retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE)
    } catch (e: RuntimeException) {
        throw SoundImportException(notAudio, e)
    } finally {
        retriever.release()
    }
}

private fun hasAudioHeader(file: File): Boolean {
    val header = ByteArray(HEADER_BYTES)
    val count = file.inputStream().use { it.read(header) }
    if (count < HEADER_BYTES) return false
    fun at(offset: Int, magic: String) = magic.indices.all { header[offset + it] == magic[it].code.toByte() }
    val second = header[1].toInt()
    // A bare MP3 starts with a frame sync and a non-zero layer.
    val mp3Frame = header[0] == 0xFF.toByte() && second and 0xE0 == 0xE0 && second and 0x06 != 0
    return mp3Frame || at(0, "ID3") || at(0, "OggS") || at(0, "fLaC") || at(4, "ftyp") ||
        (at(0, "RIFF") && at(8, "WAVE"))
}
