package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class MusicPlayerUiState(
    val trackName: String = "No Track Loaded",
    val trackUriString: String? = null,
    val hasTrack: Boolean = false,
    val isPlaying: Boolean = false,
    val isLooping: Boolean = true,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val volume: Float = 0.85f,
    val errorMessage: String? = null
)

class InCabMusicPlayer {

    private val _state = MutableStateFlow(MusicPlayerUiState())
    val state: StateFlow<MusicPlayerUiState> = _state.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    fun loadTrack(context: Context, uri: Uri) {
        val displayName = resolveFileName(context, uri)
        releasePlayerOnly()
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(context.applicationContext, uri)
                isLooping = _state.value.isLooping
                val vol = _state.value.volume
                setVolume(vol, vol)
                setOnPreparedListener { prepared ->
                    val dur = prepared.duration.coerceAtLeast(0)
                    prepared.start()
                    _state.value = _state.value.copy(
                        trackName = displayName,
                        trackUriString = uri.toString(),
                        hasTrack = true,
                        isPlaying = true,
                        positionMs = 0,
                        durationMs = dur,
                        errorMessage = null
                    )
                    startProgressLoop()
                }
                setOnCompletionListener {
                    if (!it.isLooping) {
                        _state.value = _state.value.copy(isPlaying = false, positionMs = 0)
                        stopProgressLoop()
                    }
                }
                setOnErrorListener { _, _, _ ->
                    _state.value = _state.value.copy(
                        isPlaying = false,
                        errorMessage = "Unsupported audio file"
                    )
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
            _state.value = _state.value.copy(
                trackName = displayName,
                trackUriString = uri.toString(),
                hasTrack = true,
                errorMessage = null
            )
        } catch (_: Exception) {
            _state.value = _state.value.copy(
                hasTrack = false,
                isPlaying = false,
                errorMessage = "Could not open audio file"
            )
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: return
        try {
            if (mp.isPlaying) {
                mp.pause()
                stopProgressLoop()
                _state.value = _state.value.copy(isPlaying = false)
            } else {
                mp.start()
                startProgressLoop()
                _state.value = _state.value.copy(isPlaying = true)
            }
        } catch (_: IllegalStateException) {
            _state.value = _state.value.copy(isPlaying = false)
        }
    }

    fun seekTo(positionMs: Int) {
        val mp = mediaPlayer ?: return
        val clamped = positionMs.coerceIn(0, _state.value.durationMs.coerceAtLeast(1))
        try {
            mp.seekTo(clamped)
            _state.value = _state.value.copy(positionMs = clamped)
        } catch (_: IllegalStateException) {
            Unit
        }
    }

    fun toggleLoop() {
        val next = !_state.value.isLooping
        try {
            mediaPlayer?.isLooping = next
        } catch (_: IllegalStateException) {
            Unit
        }
        _state.value = _state.value.copy(isLooping = next)
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        try {
            mediaPlayer?.setVolume(clamped, clamped)
        } catch (_: IllegalStateException) {
            Unit
        }
        _state.value = _state.value.copy(volume = clamped)
    }

    private fun startProgressLoop() {
        stopProgressLoop()
        progressJob = scope.launch {
            while (isActive) {
                val mp = mediaPlayer
                if (mp != null) {
                    try {
                        if (mp.isPlaying) {
                            _state.value = _state.value.copy(
                                positionMs = mp.currentPosition.coerceAtLeast(0),
                                durationMs = mp.duration.coerceAtLeast(_state.value.durationMs)
                            )
                        }
                    } catch (_: IllegalStateException) {
                        break
                    }
                }
                delay(250L)
            }
        }
    }

    private fun stopProgressLoop() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun resolveFileName(context: Context, uri: Uri): String {
        try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val name = cursor.getString(idx)
                        if (!name.isNullOrBlank()) return name
                    }
                }
            }
        } catch (_: Exception) {
            // fallback below
        }
        return uri.lastPathSegment?.substringAfterLast('/') ?: "Loaded Audio Track"
    }

    private fun releasePlayerOnly() {
        stopProgressLoop()
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
            Unit
        }
        mediaPlayer = null
    }

    fun release() {
        releasePlayerOnly()
    }
}
