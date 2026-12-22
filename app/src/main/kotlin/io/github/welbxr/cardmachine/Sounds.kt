package io.github.welbxr.cardmachine

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.CombinedVibration
import android.os.VibrationEffect
import android.os.VibratorManager
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.sign
import kotlin.math.sin

/** Os sons do protótipo, sintetizados na hora: bipes curtos, sem arquivos de áudio. */
class Sounds(context: Context) {
    enum class Kind { READ, REFUSE, KEY, OUT, IN }

    private data class Note(val f: Double, val t: Double, val dur: Double, val wave: Char, val vol: Double, val f2: Double = f)

    private val rate = 22050
    private val vibrator = context.getSystemService(VibratorManager::class.java)
    private val tracks = HashMap<Kind, AudioTrack>()

    private val notes = mapOf(
        Kind.READ to listOf(Note(1046.0, 0.0, .09, 't', .3), Note(1568.0, .08, .16, 't', .3)),
        Kind.REFUSE to listOf(Note(196.0, 0.0, .14, 's', .12), Note(165.0, .17, .22, 's', .12)),
        Kind.KEY to listOf(Note(880.0, 0.0, .035, 's', .06, 640.0)),
        Kind.OUT to (0 until 6).map { Note(1300.0 - it * 130, it * .1, .12, 't', .2) },
        Kind.IN to (0 until 6).map { Note(700.0 + it * 150, it * .1, .12, 't', .2) } +
            listOf(Note(2093.0, .62, .4, 'n', .2), Note(2637.0, .66, .45, 'n', .14)),
    )

    private var countTrack: AudioTrack? = null

    private fun render(kind: Kind): AudioTrack = render(notes.getValue(kind))

    private fun render(list: List<Note>): AudioTrack {
        val total = list.maxOf { it.t + it.dur }
        val samples = FloatArray((total * rate).toInt() + 1)
        for (n in list) {
            val start = (n.t * rate).toInt()
            val len = (n.dur * rate).toInt()
            var phase = 0.0
            for (i in 0 until len) {
                val k = i.toDouble() / len
                val f = n.f * exp(ln(n.f2 / n.f) * k)
                phase += 2 * PI * f / rate
                val s = sin(phase)
                val wave = when (n.wave) {
                    's' -> sign(s)
                    't' -> 2 / PI * kotlin.math.asin(s)
                    else -> s
                }
                val gain = n.vol * exp(ln(0.0001 / n.vol) * k)
                if (start + i < samples.size) samples[start + i] += (wave * gain).toFloat()
            }
        }
        val pcm = ShortArray(samples.size) { (samples[it].coerceIn(-1f, 1f) * 32767).toInt().toShort() }
        val track = AudioTrack.Builder()
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
            .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(rate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(pcm.size * 2)
            .build()
        track.write(pcm, 0, pcm.size)
        return track
    }

    fun play(kind: Kind) {
        val track = synchronized(tracks) { tracks.getOrPut(kind) { render(kind) } }
        runCatching {
            track.stop()
            track.reloadStaticData()
            track.play()
        }
    }

    /**
     * O som da contagem do Saldo: um bipe por degrau, no mesmo ritmo dos números, e o fecho no último degrau.
     * A saída desce de tom e a entrada sobe, para o som acabar junto com a animação.
     */
    fun playCount(out: Boolean, steps: Int, pauseMs: Long): Boolean {
        val gap = pauseMs / 1000.0
        // cada bipe acaba antes do próximo: bipes sobrepostos em ritmo rápido viram ruído
        val dur = (gap * .8).coerceIn(.03, .12)
        val list = (0 until steps).map { i ->
            val k = if (steps == 1) 1.0 else i.toDouble() / (steps - 1)
            Note(if (out) 1300.0 - 650 * k else 700.0 + 750 * k, i * gap, dur, 't', .2)
        }.toMutableList()
        val end = (steps - 1) * gap
        if (out) list += Note(520.0, end, .16, 't', .16)
        else list += listOf(Note(2093.0, end, .22, 'n', .2), Note(2637.0, end + .03, .2, 'n', .14))
        stopCount()
        val track = render(list)
        countTrack = track
        return runCatching { track.play() }.isSuccess
    }

    /** Quanto do som da contagem já tocou, em ms: os números do visor andam por ele. */
    fun countElapsedMs(): Long = countTrack?.let { runCatching { it.playbackHeadPosition * 1000L / rate }.getOrNull() } ?: 0L

    fun stopCount() {
        countTrack?.let { runCatching { it.stop() }; it.release() }
        countTrack = null
    }

    fun vibrate(kind: Kind) {
        val effect = when (kind) {
            Kind.READ -> VibrationEffect.createOneShot(60, VibrationEffect.DEFAULT_AMPLITUDE)
            Kind.REFUSE -> VibrationEffect.createWaveform(longArrayOf(0, 50, 60, 50), -1)
            else -> return
        }
        runCatching { vibrator?.vibrate(CombinedVibration.createParallel(effect)) }
    }

    fun release() {
        stopCount()
        synchronized(tracks) { tracks.values.forEach { it.release() }; tracks.clear() }
    }
}
