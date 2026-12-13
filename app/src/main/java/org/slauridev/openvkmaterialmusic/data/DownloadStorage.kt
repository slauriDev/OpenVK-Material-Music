package org.slauridev.openvkmaterialmusic.data

import android.content.Context
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.OutputStream

class DownloadStorage(context: Context) {

    private val appContext = context.applicationContext

    val rootDir: File = File(
        appContext.getExternalFilesDir(null) ?: appContext.filesDir,
        "downloads"
    )

    val audioDir = File(rootDir, "audio")
    val lyricsDir = File(rootDir, "lyrics")

    val manifestFile = File(rootDir, "downloads.json")

    init {
        rootDir.mkdirs()
        audioDir.mkdirs()
        lyricsDir.mkdirs()
    }

    fun audioFile(ownerId: Long, audioId: Long) =
        File(audioDir, "${ownerId}_${audioId}.ovkaudio")

    fun audioTempFile(ownerId: Long, audioId: Long) =
        File(audioDir, "${ownerId}_${audioId}.ovkaudio.part")

    fun lyricsFile(ownerId: Long, audioId: Long) =
        File(lyricsDir, "${ownerId}_${audioId}.ovklyrics")
}

object OvkAudioContainer {

    private val MAGIC = byteArrayOf(
        0x4F, 0x56, 0x4B, 0x41,
        0x55, 0x44, 0x30, 0x31
    )

    data class Header(
        val mimeType: String,
        val payloadOffset: Long
    )

    fun writeHeader(
        output: OutputStream,
        mimeType: String
    ): Long {
        val mimeBytes = mimeType
            .takeIf { it.isNotBlank() }
            ?.toByteArray(Charsets.UTF_8)
            ?: "audio/mpeg".toByteArray(Charsets.UTF_8)

        require(mimeBytes.size in 1..1024)

        val header = DataOutputStream(output)

        header.write(MAGIC)
        header.writeShort(mimeBytes.size)
        header.write(mimeBytes)
        header.flush()

        return MAGIC.size.toLong() + 2L + mimeBytes.size
    }

    fun readHeader(file: File): Header {
        DataInputStream(file.inputStream().buffered()).use { input ->

            val magic = ByteArray(MAGIC.size)
            input.readFully(magic)

            require(magic.contentEquals(MAGIC)) {
                "Некорректный формат OVK Audio"
            }

            val mimeLength = input.readUnsignedShort()

            require(mimeLength in 1..1024) {
                "Некорректная длина MIME-заголовка"
            }

            val mimeBytes = ByteArray(mimeLength)
            input.readFully(mimeBytes)

            return Header(
                mimeType = String(mimeBytes, Charsets.UTF_8),
                payloadOffset = MAGIC.size.toLong() + 2L + mimeLength
            )
        }
    }
}
