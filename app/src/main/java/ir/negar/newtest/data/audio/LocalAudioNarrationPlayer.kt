package ir.negar.donyayeminoo_khordsalan.data.audio

import android.content.Context
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.negar.donyayeminoo_khordsalan.domain.repository.AudioNarrationPlayer
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalAudioNarrationPlayer @Inject constructor(
    @ApplicationContext private val context: Context,
) : AudioNarrationPlayer {

    private var mediaPlayer: MediaPlayer? = null
    private var toneGenerator: ToneGenerator? = null
    private var isMuted: Boolean = false

    override fun playVoice(audioKey: String) {
        if (isMuted) return
        stop()
        val assetPath = if (audioKey.startsWith("audio/")) audioKey else "audio/$audioKey"
        try {
            val afd = context.assets.openFd(assetPath)
            mediaPlayer = MediaPlayer().apply {
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                setOnCompletionListener { it.release(); if (mediaPlayer === it) mediaPlayer = null }
                prepare()
                start()
            }
        } catch (_: IOException) {
            Log.d(TAG, "Voice asset not bundled yet ($assetPath). Playing gentle prompt tone.")
            playTone(ToneGenerator.TONE_PROP_BEEP, 90)
        } catch (t: Throwable) {
            Log.w(TAG, "Audio playback fallback for $assetPath", t)
        }
    }

    override fun playCorrectChime() {
        if (isMuted) return
        playTone(ToneGenerator.TONE_PROP_ACK, 140)
    }

    override fun playRetryChime() {
        if (isMuted) return
        playTone(ToneGenerator.TONE_PROP_NACK, 120)
    }

    override fun playCelebration() {
        if (isMuted) return
        playTone(ToneGenerator.TONE_SUP_CONFIRM, 240)
    }

    override fun stop() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        } catch (_: Throwable) {
            // Safe cleanup for already-released players
        } finally {
            mediaPlayer = null
        }
    }

    override fun setMuted(muted: Boolean) {
        isMuted = muted
        if (muted) stop()
    }

    private fun playTone(toneType: Int, durationMs: Int) {
        try {
            if (toneGenerator == null) {
                toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 45)
            }
            toneGenerator?.startTone(toneType, durationMs)
        } catch (_: Throwable) {
            // Ignore in headless/test environments without audio mixer
        }
    }

    companion object {
        private const val TAG = "AudioNarrationPlayer"
    }
}
