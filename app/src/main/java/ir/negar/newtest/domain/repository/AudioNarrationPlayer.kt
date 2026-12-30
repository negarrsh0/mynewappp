package ir.negar.donyayeminoo_khordsalan.domain.repository

interface AudioNarrationPlayer {
    fun playVoice(audioKey: String)
    fun playCorrectChime()
    fun playRetryChime()
    fun playCelebration()
    fun stop()
    fun setMuted(muted: Boolean)
}
