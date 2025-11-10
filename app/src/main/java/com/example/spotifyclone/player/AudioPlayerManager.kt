package com.example.spotifyclone.Compos

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

object AudioPlayerManager {
    private var exoPlayer: ExoPlayer? = null
    private var playlist: List<String> = emptyList()
    private var songTitles: List<String> = emptyList()
    private var artistNames: List<String> = emptyList()
    private var imageUrls: List<String> = emptyList()
    private var currentIndex = 0
    private var currentPlaylistId: String? = null
    private var progressJob: Job? = null

    // ------------------- Estados observables -------------------
    private val _isPlaying = MutableStateFlow(false)
    val isPlaying = _isPlaying.asStateFlow()

    private val _currentSongTitle = MutableStateFlow("")
    val currentSongTitle = _currentSongTitle.asStateFlow()

    private val _currentArtistName = MutableStateFlow("")
    val currentArtistName = _currentArtistName.asStateFlow()

    private val _currentImageUrl = MutableStateFlow("")
    val currentImageUrl = _currentImageUrl.asStateFlow()

    private val _currentTitle = MutableStateFlow("")
    val currentTitle = _currentTitle.asStateFlow()

    private val _currentIndexFlow = MutableStateFlow(-1)
    val currentIndexFlow = _currentIndexFlow.asStateFlow()

    private val _currentPlaylistFlow = MutableStateFlow<String?>(null)
    val currentPlaylistFlow = _currentPlaylistFlow.asStateFlow()

    private val _currentPosition = MutableStateFlow(0L)
    val currentPosition = _currentPosition.asStateFlow()

    private val _totalDuration = MutableStateFlow(0L)
    val totalDuration = _totalDuration.asStateFlow()

    // ------------------- Shuffle & Repeat -------------------
    private var isShuffle = false
    private var isRepeat = false

    private val _isShuffleActive = MutableStateFlow(false)
    val isShuffleActive: StateFlow<Boolean> = _isShuffleActive.asStateFlow()

    private val _repeatMode = MutableStateFlow(0) // 0=OFF,1=ONE,2=ALL
    val repeatMode: StateFlow<Int> = _repeatMode.asStateFlow()

    val isRepeatMode: Boolean
        get() = isRepeat

    // ------------------- Inicialización -------------------
    fun initPlayer(context: Context) {
        if (exoPlayer == null) {
            exoPlayer = ExoPlayer.Builder(context).build().apply {
                addListener(object : Player.Listener {
                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        _isPlaying.value = isPlaying
                        if (isPlaying) startProgressUpdates() else stopProgressUpdates()
                    }

                    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                        currentIndex = currentMediaItemIndex
                        _currentIndexFlow.value = currentIndex
                        _totalDuration.value = exoPlayer?.duration ?: 0L
                        updateCurrentTitleAndImage()
                    }

                    override fun onPlaybackStateChanged(playbackState: Int) {
                        if (playbackState == Player.STATE_READY) {
                            _totalDuration.value = exoPlayer?.duration ?: 0L
                        }
                    }
                })
            }
        }
    }

    // ------------------- Playlist -------------------
    fun setPlaylist(
        context: Context,
        urls: List<String>,
        songTitles: List<String>,
        artistNames: List<String>,
        imageUrls: List<String>,
        startIndex: Int = 0,
        playlistId: String? = null
    ) {
        initPlayer(context)
        playlist = urls
        this.songTitles = songTitles
        this.artistNames = artistNames
        this.imageUrls = imageUrls
        currentIndex = startIndex
        currentPlaylistId = playlistId
        _currentPlaylistFlow.value = playlistId
        _currentIndexFlow.value = startIndex

        exoPlayer?.apply {
            stop()
            clearMediaItems()
            val mediaItems = urls.map { MediaItem.fromUri(it) }
            setMediaItems(mediaItems, startIndex, 0L)
            updateCurrentTitleAndImage()
            prepare()
            play()
        }
    }

    // ------------------- Reproducción -------------------
    private fun updateCurrentTitleAndImage() {
        val title = songTitles.getOrNull(currentIndex) ?: ""
        val artist = artistNames.getOrNull(currentIndex) ?: ""
        _currentTitle.value = "$title - $artist"
        _currentSongTitle.value = title
        _currentArtistName.value = artist
        _currentImageUrl.value = imageUrls.getOrNull(currentIndex) ?: ""
    }

    fun playPause() { exoPlayer?.let { if (it.isPlaying) it.pause() else it.play() } }
    fun stop() { exoPlayer?.stop(); clearCurrentSong() }

    fun next() {
        if (isShuffle) {
            currentIndex = playlist.indices.random()
            exoPlayer?.seekTo(currentIndex, 0L)
        } else {
            exoPlayer?.seekToNextMediaItem()
        }
    }

    fun previous() { exoPlayer?.seekToPreviousMediaItem() }

    // ------------------- Shuffle & Repeat -------------------
    fun toggleShuffle() {
        _isShuffleActive.value = !_isShuffleActive.value
        isShuffle = _isShuffleActive.value
    }

    fun cycleRepeatMode() {
        _repeatMode.value = (_repeatMode.value + 1) % 3
        isRepeat = _repeatMode.value != 0
        exoPlayer?.repeatMode = when (_repeatMode.value) {
            0 -> Player.REPEAT_MODE_OFF
            1 -> Player.REPEAT_MODE_ONE
            2 -> Player.REPEAT_MODE_ALL
            else -> Player.REPEAT_MODE_OFF
        }
    }

    // ------------------- Seek -------------------
    fun seekTo(position: Long) { exoPlayer?.seekTo(position) }

    // ------------------- Progress -------------------
    private fun startProgressUpdates() {
        progressJob?.cancel()
        progressJob = CoroutineScope(Dispatchers.Main).launch {
            while (isActive) {
                _currentPosition.value = exoPlayer?.currentPosition ?: 0L
                delay(1000)
            }
        }
    }

    private fun stopProgressUpdates() { progressJob?.cancel() }

    // ------------------- Limpieza -------------------
    fun release() {
        stopProgressUpdates()
        exoPlayer?.release()
        exoPlayer = null
    }

    fun clearCurrentSong() {
        _currentTitle.value = ""
        _currentSongTitle.value = ""
        _currentArtistName.value = ""
        _currentImageUrl.value = ""
    }
}
