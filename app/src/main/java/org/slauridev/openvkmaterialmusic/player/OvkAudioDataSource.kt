package org.slauridev.openvkmaterialmusic.player

import android.net.Uri
import androidx.media3.common.C
import androidx.media3.datasource.BaseDataSource
import androidx.media3.datasource.DataSpec
import org.slauridev.openvkmaterialmusic.data.OvkAudioContainer
import java.io.IOException
import java.io.RandomAccessFile

class OvkAudioDataSource : BaseDataSource(false) {

    private var file: RandomAccessFile? = null
    private var uri: Uri? = null
    private var bytesRemaining = 0L
    private var opened = false

    override fun open(dataSpec: DataSpec): Long {
        transferInitializing(dataSpec)

        val fileUri = dataSpec.uri
        if (fileUri.scheme != "file") {
            throw IOException("OvkAudio поддерживает только локальные файлы")
        }

        val path = fileUri.path
            ?: throw IOException("Не указан путь к OVK Audio")

        val sourceFile = RandomAccessFile(path, "r")

        try {
            val header = OvkAudioContainer.readHeader(sourceFileToFile(path))
            val payloadLength = sourceFile.length() - header.payloadOffset

            if (payloadLength < 0L) {
                throw IOException("Некорректный размер OVK Audio")
            }

            if (dataSpec.position > payloadLength) {
                throw IOException("Позиция чтения выходит за пределы файла")
            }

            sourceFile.seek(header.payloadOffset + dataSpec.position)

            bytesRemaining = if (dataSpec.length == C.LENGTH_UNSET.toLong()) {
                payloadLength - dataSpec.position
            } else {
                minOf(dataSpec.length, payloadLength - dataSpec.position)
            }

            file = sourceFile
            uri = fileUri
            opened = true

            transferStarted(dataSpec)

            return bytesRemaining
        } catch (error: Exception) {
            sourceFile.close()
            throw if (error is IOException) {
                error
            } else {
                IOException("Не удалось открыть OVK Audio", error)
            }
        }
    }

    override fun read(
        buffer: ByteArray,
        offset: Int,
        length: Int
    ): Int {
        if (length == 0) return 0
        if (bytesRemaining == 0L) return C.RESULT_END_OF_INPUT

        val bytesToRead = minOf(length.toLong(), bytesRemaining).toInt()

        val bytesRead = file?.read(buffer, offset, bytesToRead)
            ?: throw IOException("Источник данных не открыт")

        if (bytesRead == -1) {
            throw IOException("Неожиданный конец файла OVK Audio")
        }

        bytesRemaining -= bytesRead
        bytesTransferred(bytesRead)

        return bytesRead
    }

    override fun getUri(): Uri? = uri

    override fun getResponseHeaders(): Map<String, List<String>> = emptyMap()

    override fun close() {
        try {
            file?.close()
        } finally {
            file = null
            uri = null
            bytesRemaining = 0L

            if (opened) {
                opened = false
                transferEnded()
            }
        }
    }

    private fun sourceFileToFile(path: String) =
        java.io.File(path)
}
