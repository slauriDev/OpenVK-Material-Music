package org.slauridev.openvkmaterialmusic.player

import androidx.media3.common.C
import androidx.media3.common.PlaybackParameters
import android.os.Handler
import android.os.Looper
import androidx.media3.common.Player
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import org.slauridev.openvkmaterialmusic.data.AudioEffectsSettings
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/**
 * PCM effects chain: five-band parametric EQ, bass boost and preamp.
 * Settings are replaced atomically and picked up by the audio thread.
 */
class AudioEffectsProcessor : BaseAudioProcessor() {
    @Volatile
    private var settings = AudioEffectsSettings()

    private var activeSettings: AudioEffectsSettings? = null
    private var filters: Array<Array<Biquad>> = emptyArray()
    private var bassFilters: Array<Biquad> = emptyArray()
    private var preampGain = 1f
    private var configuredChannels = 0

    fun setSettings(value: AudioEffectsSettings) {
        settings = value.normalized()
    }

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT &&
            inputAudioFormat.encoding != C.ENCODING_PCM_FLOAT
        ) {
            throw AudioProcessor.UnhandledAudioFormatException(inputAudioFormat)
        }
        return inputAudioFormat
    }

    override fun onFlush(streamMetadata: AudioProcessor.StreamMetadata) {
        rebuildFilters(settings)
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        if (!inputBuffer.hasRemaining()) return

        val format = inputAudioFormat
        val channels = format.channelCount.coerceAtLeast(1)
        val current = settings
        if (activeSettings != current || configuredChannels != channels) {
            rebuildFilters(current)
        }

        val bytesPerSample = if (format.encoding == C.ENCODING_PCM_FLOAT) 4 else 2
        val byteCount = inputBuffer.remaining()
        val outputBuffer = replaceOutputBuffer(byteCount).order(ByteOrder.nativeOrder())
        inputBuffer.order(ByteOrder.nativeOrder())
        var sampleIndex = 0

        if (format.encoding == C.ENCODING_PCM_FLOAT) {
            while (inputBuffer.remaining() >= bytesPerSample) {
                val channel = sampleIndex++ % channels
                var sample = inputBuffer.getFloat()
                sample = processSample(sample, channel)
                outputBuffer.putFloat(sample.coerceIn(-1f, 1f))
            }
        } else {
            while (inputBuffer.remaining() >= bytesPerSample) {
                val channel = sampleIndex++ % channels
                var sample = inputBuffer.getShort().toFloat() / 32768f
                sample = processSample(sample, channel)
                val pcm = (sample.coerceIn(-1f, 1f) * 32767f).toInt()
                outputBuffer.putShort(pcm.toShort())
            }
        }

        inputBuffer.position(inputBuffer.limit())
        outputBuffer.flip()
    }

    private fun processSample(input: Float, channel: Int): Float {
        var sample = input
        val channelFilters = filters.getOrNull(channel)
        if (channelFilters != null) {
            for (filter in channelFilters) sample = filter.process(sample)
        }
        sample = bassFilters.getOrNull(channel)?.process(sample) ?: sample
        return sample * preampGain
    }

    private fun rebuildFilters(value: AudioEffectsSettings) {
        val channels = inputAudioFormat.channelCount.coerceAtLeast(1)
        val sampleRate = inputAudioFormat.sampleRate.toFloat().coerceAtLeast(1f)
        val activeBands = if (value.equalizerEnabled) {
            value.equalizerBandsDb.withIndex().filter { it.value != 0f }
        } else {
            emptyList()
        }
        filters = Array(channels) {
            activeBands.map { (band, gain) ->
                Biquad.peaking(
                    sampleRate,
                    AudioEffectsSettings.bandFrequenciesHz[band].toFloat(),
                    1.0f,
                    gain
                )
            }.toTypedArray()
        }
        val bassGain = listOf(0f, 3f, 6f, 9f)[value.bassLevel]
        bassFilters = if (bassGain == 0f) {
            emptyArray()
        } else {
            Array(channels) {
                Biquad.peaking(sampleRate, 85f, 0.8f, bassGain)
            }
        }
        preampGain = 10.0.pow(value.preampDb / 20.0).toFloat()
        configuredChannels = channels
        activeSettings = value
    }

    private class Biquad(
        private val b0: Float,
        private val b1: Float,
        private val b2: Float,
        private val a1: Float,
        private val a2: Float
    ) {
        private var x1 = 0f
        private var x2 = 0f
        private var y1 = 0f
        private var y2 = 0f

        fun process(input: Float): Float {
            val output = b0 * input + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2
            x2 = x1
            x1 = input
            y2 = y1
            y1 = output
            return output
        }

        companion object {
            fun peaking(sampleRate: Float, frequency: Float, q: Float, gainDb: Float): Biquad {
                if (gainDb == 0f) return Biquad(1f, 0f, 0f, 0f, 0f)
                val f = frequency.coerceIn(20f, sampleRate * 0.45f)
                val a = 10.0.pow(gainDb / 40.0).toFloat()
                val omega = (2.0 * PI * f / sampleRate).toFloat()
                val alpha = sin(omega) / (2f * q)
                val cosOmega = cos(omega)
                val a0 = 1f + alpha / a
                return Biquad(
                    (1f + alpha * a) / a0,
                    (-2f * cosOmega) / a0,
                    (1f - alpha * a) / a0,
                    (-2f * cosOmega) / a0,
                    (1f - alpha / a) / a0
                )
            }
        }
    }
}


/** In-process bridge between the UI and the service-owned audio processor. */
object AudioEffectsRuntime {
    @Volatile
    private var activeProcessor: AudioEffectsProcessor? = null

    @Volatile
    private var activePlayer: Player? = null

    internal fun attach(processor: AudioEffectsProcessor?, player: Player?) {
        activeProcessor = processor
        activePlayer = player
    }

    fun apply(settings: AudioEffectsSettings) {
        activeProcessor?.setSettings(settings)
        val player = activePlayer ?: return
        val applySpeed = {
            if (activePlayer === player) {
                player.setPlaybackParameters(PlaybackParameters(settings.playbackSpeed))
            }
        }
        if (Looper.myLooper() == player.applicationLooper) {
            applySpeed()
        } else {
            Handler(player.applicationLooper).post(applySpeed)
        }
    }
}
