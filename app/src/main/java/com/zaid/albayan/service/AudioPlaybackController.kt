package com.zaid.albayan.service

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Build
import com.zaid.albayan.data.AudioTrack
import com.zaid.albayan.data.RepeatMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AudioEngineState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentTrack: AudioTrack? = null,
    val queue: List<AudioTrack> = emptyList(),
    val shuffledQueue: List<AudioTrack> = emptyList(),
    val isShuffle: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val progressMs: Int = 0,
    val durationMs: Int = 0,
    val volume: Float = 1.0f,
    val playbackRate: Float = 1.0f,
    val sleepTimerRemainingSec: Int? = null,
    val errorMessage: String? = null
)

object AudioPlaybackController {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var appContext: android.content.Context? = null
    private var mediaPlayer: MediaPlayer? = null
    private var isPrepared = false
    private var progressJob: Job? = null
    private var sleepTimerJob: Job? = null

    private val _state = MutableStateFlow(AudioEngineState())
    val state: StateFlow<AudioEngineState> = _state.asStateFlow()

    init {
        startProgressPoller()
    }

    fun attachContext(context: android.content.Context) {
        appContext = context.applicationContext
    }

    private fun notifySystemControls() {
        val ctx = appContext ?: return
        val currentState = _state.value
        MediaNotificationHelper.showOrUpdateNotification(ctx, currentState)
        currentState.currentTrack?.let { track ->
            com.zaid.albayan.widget.AlBayanWidgetProvider.syncWidgetData(
                context = ctx,
                lastSurahText = "التلاوة الحالية: ${track.surahName} (${track.reciterName})"
            )
        }
    }

    private fun startProgressPoller() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                try {
                    val mp = mediaPlayer
                    if (mp != null && isPrepared && mp.isPlaying) {
                        _state.update {
                            it.copy(
                                isPlaying = true,
                                progressMs = mp.currentPosition.coerceAtLeast(0),
                                durationMs = mp.duration.coerceAtLeast(1)
                            )
                        }
                    }
                } catch (_: Exception) {
                }
                delay(500L)
            }
        }
    }

    fun playTrackWithQueue(track: AudioTrack, fullQueue: List<AudioTrack>) {
        val shuffled = if (_state.value.isShuffle) {
            val others = fullQueue.filter { it.id != track.id }.shuffled()
            listOf(track) + others
        } else {
            emptyList()
        }

        _state.update {
            it.copy(
                currentTrack = track,
                queue = fullQueue,
                shuffledQueue = shuffled,
                progressMs = 0,
                durationMs = 0,
                isBuffering = true,
                errorMessage = null
            )
        }
        notifySystemControls()
        prepareAndStart(track)
    }

    private fun prepareAndStart(track: AudioTrack) {
        try {
            isPrepared = false
            mediaPlayer?.reset()
            if (mediaPlayer == null) {
                mediaPlayer = MediaPlayer()
            }
            mediaPlayer?.apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(track.url)
                setOnPreparedListener { mp ->
                    isPrepared = true
                    val vol = _state.value.volume
                    mp.setVolume(vol, vol)
                    applySpeedInternal(mp, _state.value.playbackRate)
                    mp.start()
                    _state.update {
                        it.copy(
                            isBuffering = false,
                            isPlaying = true,
                            durationMs = mp.duration.coerceAtLeast(1),
                            errorMessage = null
                        )
                    }
                    notifySystemControls()
                }
                setOnCompletionListener {
                    handleTrackEnded()
                }
                setOnErrorListener { _, _, _ ->
                    isPrepared = false
                    _state.update {
                        it.copy(
                            isBuffering = false,
                            isPlaying = false,
                            errorMessage = "تعذر تشغيل المقطع الصوتي، تحقق من اتصال الإنترنت."
                        )
                    }
                    true
                }
                prepareAsync()
            }
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    errorMessage = "حدث خطأ أثناء تحميل التلاوة."
                )
            }
        }
    }

    private fun handleTrackEnded() {
        val currentState = _state.value
        if (currentState.repeatMode == RepeatMode.ONE && currentState.currentTrack != null) {
            seekTo(0)
            setPlaying(true)
            return
        }
        val activeList = getActiveQueue()
        val current = currentState.currentTrack ?: return
        val idx = activeList.indexOfFirst { it.id == current.id }
        if (idx != -1 && idx < activeList.size - 1) {
            val next = activeList[idx + 1]
            _state.update { it.copy(currentTrack = next, progressMs = 0, isBuffering = true) }
            prepareAndStart(next)
        } else if (currentState.repeatMode == RepeatMode.ALL && activeList.isNotEmpty()) {
            val first = activeList.first()
            _state.update { it.copy(currentTrack = first, progressMs = 0, isBuffering = true) }
            prepareAndStart(first)
        } else {
            _state.update { it.copy(isPlaying = false, progressMs = 0) }
        }
    }

    fun getActiveQueue(): List<AudioTrack> {
        val s = _state.value
        return if (s.isShuffle && s.shuffledQueue.isNotEmpty()) s.shuffledQueue else s.queue
    }

    fun togglePlayPause() {
        setPlaying(!_state.value.isPlaying)
    }

    fun setPlaying(play: Boolean) {
        val mp = mediaPlayer
        val current = _state.value.currentTrack ?: return
        if (mp != null && isPrepared) {
            try {
                if (play) {
                    applySpeedInternal(mp, _state.value.playbackRate)
                    mp.start()
                    _state.update { it.copy(isPlaying = true) }
                } else {
                    mp.pause()
                    _state.update { it.copy(isPlaying = false) }
                }
                notifySystemControls()
            } catch (_: Exception) {
            }
        } else if (play) {
            prepareAndStart(current)
        }
    }

    fun nextTrack() {
        val activeList = getActiveQueue()
        val current = _state.value.currentTrack ?: return
        if (activeList.isEmpty()) return
        val idx = activeList.indexOfFirst { it.id == current.id }
        val nextIdx = if (idx < activeList.size - 1) idx + 1 else 0
        val next = activeList[nextIdx]
        _state.update { it.copy(currentTrack = next, progressMs = 0, isBuffering = true) }
        prepareAndStart(next)
    }

    fun prevTrack() {
        val activeList = getActiveQueue()
        val current = _state.value.currentTrack ?: return
        if (activeList.isEmpty()) return
        if (_state.value.progressMs > 5000 && isPrepared) {
            seekTo(0)
            return
        }
        val idx = activeList.indexOfFirst { it.id == current.id }
        val prevIdx = if (idx > 0) idx - 1 else activeList.size - 1
        val prev = activeList[prevIdx]
        _state.update { it.copy(currentTrack = prev, progressMs = 0, isBuffering = true) }
        prepareAndStart(prev)
    }

    fun seekTo(positionMs: Int) {
        val mp = mediaPlayer
        if (mp != null && isPrepared) {
            try {
                val target = positionMs.coerceIn(0, _state.value.durationMs.coerceAtLeast(1))
                mp.seekTo(target)
                _state.update { it.copy(progressMs = target) }
            } catch (_: Exception) {
            }
        }
    }

    fun setVolume(volume: Float) {
        val v = volume.coerceIn(0f, 1f)
        _state.update { it.copy(volume = v) }
        if (isPrepared) {
            try {
                mediaPlayer?.setVolume(v, v)
            } catch (_: Exception) {
            }
        }
    }

    fun toggleRepeatMode() {
        val nextMode = when (_state.value.repeatMode) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
        _state.update { it.copy(repeatMode = nextMode) }
    }

    fun toggleShuffle() {
        val currentState = _state.value
        val newShuffle = !currentState.isShuffle
        val newShuffledQueue = if (newShuffle && currentState.queue.isNotEmpty()) {
            val activeTrack = currentState.currentTrack
            val others = currentState.queue.filter { it.id != activeTrack?.id }.shuffled()
            if (activeTrack != null) listOf(activeTrack) + others else others
        } else {
            emptyList()
        }
        _state.update {
            it.copy(
                isShuffle = newShuffle,
                shuffledQueue = newShuffledQueue
            )
        }
    }

    fun setPlaybackRate(rate: Float) {
        val r = rate.coerceIn(0.75f, 1.75f)
        _state.update { it.copy(playbackRate = r) }
        val mp = mediaPlayer
        if (mp != null && isPrepared && mp.isPlaying) {
            applySpeedInternal(mp, r)
        }
    }

    private fun applySpeedInternal(mp: MediaPlayer, rate: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                val params = mp.playbackParams ?: PlaybackParams()
                params.speed = rate
                mp.playbackParams = params
            } catch (_: Exception) {
            }
        }
    }

    fun setSleepTimerMinutes(minutes: Int?) {
        sleepTimerJob?.cancel()
        if (minutes == null || minutes <= 0) {
            _state.update { it.copy(sleepTimerRemainingSec = null) }
            return
        }
        val totalSeconds = minutes * 60
        _state.update { it.copy(sleepTimerRemainingSec = totalSeconds) }
        sleepTimerJob = scope.launch {
            var rem = totalSeconds
            while (rem > 0) {
                delay(1000L)
                rem--
                _state.update { it.copy(sleepTimerRemainingSec = rem) }
            }
            setPlaying(false)
            _state.update { it.copy(sleepTimerRemainingSec = null) }
        }
    }
}
