package com.example.spotifyclone.Compos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun PlayerControls(
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    isShuffle: Boolean = false,
    onShuffle: () -> Unit,
    repeatMode: Int = 0,
    onRepeatModeChange: () -> Unit,
    modifier: Modifier = Modifier,
    buttonSize: Dp = 38.dp,
    playPauseButtonSize: Dp = 72.dp
) {
    Row(
        modifier = modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 🔀 Aleatorio
        IconButton(onClick = onShuffle) {
            Icon(
                imageVector = Icons.Default.Shuffle,
                contentDescription = "Aleatorio",
                tint = if (isShuffle) Color(0xFF1DB954) else Color.White,
                modifier = Modifier.size(buttonSize)
            )
        }

        // ⏮️ Anterior
        IconButton(onClick = onPrevious) {
            Icon(
                imageVector = Icons.Default.SkipPrevious,
                contentDescription = "Anterior",
                tint = Color.White,
                modifier = Modifier.size(buttonSize)
            )
        }

        // ▶️ / ⏸️ Play / Pause
        IconButton(onClick = onPlayPause) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.PauseCircle else Icons.Default.PlayCircle,
                contentDescription = "Play/Pause",
                tint = Color.White,
                modifier = Modifier.size(playPauseButtonSize)
            )
        }

        // ⏭️ Siguiente
        IconButton(onClick = onNext) {
            Icon(
                imageVector = Icons.Default.SkipNext,
                contentDescription = "Siguiente",
                tint = Color.White,
                modifier = Modifier.size(buttonSize)
            )
        }

        // 🔁 Repetir
        IconButton(onClick = onRepeatModeChange) {
            Icon(
                imageVector = when (repeatMode) {
                    1 -> Icons.Default.RepeatOne
                    2 -> Icons.Default.Repeat
                    else -> Icons.Default.Repeat
                },
                contentDescription = "Repetir",
                tint = if (repeatMode > 0) Color(0xFF1DB954) else Color.White,
                modifier = Modifier.size(buttonSize)
            )
        }
    }
}
