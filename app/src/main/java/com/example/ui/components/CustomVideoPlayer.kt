package com.example.ui.components

import android.net.Uri
import android.widget.VideoView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.data.model.AudioTrack
import com.example.data.model.CaptionCue
import com.example.data.model.Movie
import com.example.data.model.SubtitleTrack
import com.example.data.model.WatchPartySession
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.NeonCyan
import kotlinx.coroutines.delay

@Composable
fun CustomVideoPlayer(
  movie: Movie,
  watchPartySession: WatchPartySession? = null,
  onBackClick: () -> Unit,
  onSendReaction: (String) -> Unit = {},
  onSendMessage: (String) -> Unit = {},
  onTogglePartyPlay: () -> Unit = {},
  onPartySeek: (Long) -> Unit = {},
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current

  // Player state
  var isPlaying by remember { mutableStateOf(watchPartySession?.isPlaying ?: true) }
  var currentPositionMs by remember { mutableLongStateOf(watchPartySession?.currentPositionMs ?: 0L) }
  val durationMs = remember { (movie.durationMinutes * 60 * 1000L).coerceAtLeast(60000L) }
  var controlsVisible by remember { mutableStateOf(true) }
  var isFullscreen by remember { mutableStateOf(false) }
  var isChatDrawerOpen by remember { mutableStateOf(false) }

  // Audio Dubbing & Subtitles Selection
  var selectedAudioTrack by remember { mutableStateOf(movie.audioTracks.firstOrNull() ?: AudioTrack("def", "Original", "en")) }
  var selectedSubtitleTrack by remember { mutableStateOf<SubtitleTrack?>(movie.subtitleTracks.firstOrNull()) }
  var selectedQuality by remember { mutableStateOf("1080p Full HD") }
  var playbackSpeed by remember { mutableFloatStateOf(1.0f) }

  // Dialog toggles
  var showAudioDialog by remember { mutableStateOf(false) }
  var showSubtitleDialog by remember { mutableStateOf(false) }
  var showQualityDialog by remember { mutableStateOf(false) }
  var showSpeedDialog by remember { mutableStateOf(false) }

  // Reference to Android VideoView
  var videoViewRef by remember { mutableStateOf<VideoView?>(null) }

  // Sync with watch party session if present
  LaunchedEffect(watchPartySession?.isPlaying, watchPartySession?.currentPositionMs) {
    if (watchPartySession != null) {
      isPlaying = watchPartySession.isPlaying
      currentPositionMs = watchPartySession.currentPositionMs
      videoViewRef?.let { vv ->
        if (isPlaying) {
          if (!vv.isPlaying) vv.start()
        } else {
          if (vv.isPlaying) vv.pause()
        }
      }
    }
  }

  // Playback timer loop
  LaunchedEffect(isPlaying) {
    while (isPlaying) {
      delay(1000)
      if (watchPartySession == null) {
        currentPositionMs = (currentPositionMs + 1000L).coerceAtMost(durationMs)
      }
    }
  }

  // Auto-hide controls after 4 seconds of inactivity
  LaunchedEffect(controlsVisible) {
    if (controlsVisible) {
      delay(4000)
      controlsVisible = false
    }
  }

  // Current Subtitle Text calculation
  val currentCaptionText: String? = remember(selectedSubtitleTrack, currentPositionMs) {
    val sub = selectedSubtitleTrack
    if (sub == null || sub.languageCode == "off") {
      null
    } else {
      val cues = movie.captionCues[sub.languageCode] ?: movie.captionCues["en"]
      val loopedMs = currentPositionMs % 30000L // Loop demo cues smoothly
      cues?.find { loopedMs in it.startMs..it.endMs }?.text
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(Color.Black)
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null
      ) {
        controlsVisible = !controlsVisible
      }
      .testTag("custom_video_player")
  ) {
    // 1. Video Playback View with safe fallback
    AndroidView(
      factory = { ctx ->
        VideoView(ctx).apply {
          try {
            setVideoURI(Uri.parse(movie.videoStreamUrl))
            setOnPreparedListener { mp ->
              mp.isLooping = true
              mp.setVolume(1f, 1f)
              if (isPlaying) start()
            }
            setOnErrorListener { _, _, _ ->
              // Graceful fallback to animated backdrop if offline / emulator media codec issue
              true
            }
          } catch (e: Exception) {
            // Handled
          }
          videoViewRef = this
        }
      },
      update = { vv ->
        try {
          if (isPlaying && !vv.isPlaying) {
            vv.start()
          } else if (!isPlaying && vv.isPlaying) {
            vv.pause()
          }
        } catch (_: Exception) {}
      },
      modifier = Modifier.fillMaxSize()
    )

    // Fallback backdrop image in case video is buffering or network unavailable
    if (videoViewRef == null || !videoViewRef!!.isPlaying) {
      AsyncImage(
        model = movie.backdropUrl,
        contentDescription = null,
        modifier = Modifier
          .fillMaxSize()
          .background(Color.Black.copy(alpha = 0.4f))
      )
    }

    // 2. On-screen Captions / Subtitle Rendering
    if (!currentCaptionText.isNullOrBlank()) {
      Box(
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .padding(bottom = if (controlsVisible) 90.dp else 40.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(Color.Black.copy(alpha = 0.8f))
          .padding(horizontal = 14.dp, vertical = 6.dp)
      ) {
        Text(
          text = currentCaptionText,
          color = Color(0xFFFFEB3B), // High contrast cinema yellow CC
          fontSize = 15.sp,
          fontWeight = FontWeight.Bold,
          textAlign = TextAlign.Center
        )
      }
    }

    // 3. Watch Party HUD overlay (Floating emojis & real-time chat)
    if (watchPartySession != null) {
      WatchPartyHud(
        session = watchPartySession,
        isChatOpen = isChatDrawerOpen,
        onToggleChat = { isChatDrawerOpen = !isChatDrawerOpen },
        onSendReaction = onSendReaction,
        onSendMessage = onSendMessage,
        onLeaveRoom = onBackClick
      )
    }

    // 4. Player Controls Overlay (Vignette, Scrub bar, Play/Pause, Audio/Subtitles)
    AnimatedVisibility(
      visible = controlsVisible,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier = Modifier.fillMaxSize()
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              listOf(
                Color.Black.copy(alpha = 0.75f),
                Color.Transparent,
                Color.Black.copy(alpha = 0.85f)
              )
            )
          )
      ) {
        // TOP CONTROL BAR
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.TopCenter)
            .padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
          ) {
            IconButton(onClick = onBackClick, modifier = Modifier.testTag("player_back_btn")) {
              Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color.White
              )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column {
              Text(
                text = movie.title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = "${selectedAudioTrack.name} • $selectedQuality",
                color = NeonCyan,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
              )
            }
          }

          // Top Action Icons: Audio Dubbing, Subtitles, Speed, Settings
          Row(verticalAlignment = Alignment.CenterVertically) {
            // Audio Dubbing Picker
            IconButton(
              onClick = { showAudioDialog = true },
              modifier = Modifier.testTag("btn_audio_tracks")
            ) {
              Icon(
                Icons.Default.Headphones,
                contentDescription = "Audio Dubbing",
                tint = if (selectedAudioTrack.languageCode != "en") AmberAccent else Color.White
              )
            }

            // Subtitles CC Picker
            IconButton(
              onClick = { showSubtitleDialog = true },
              modifier = Modifier.testTag("btn_subtitles")
            ) {
              Icon(
                Icons.Default.ClosedCaption,
                contentDescription = "Subtitles",
                tint = if (selectedSubtitleTrack != null) NeonCyan else Color.White.copy(alpha = 0.6f)
              )
            }

            // Playback Speed
            IconButton(onClick = { showSpeedDialog = true }) {
              Icon(Icons.Default.Speed, contentDescription = "Speed", tint = Color.White)
            }

            // Quality
            IconButton(onClick = { showQualityDialog = true }) {
              Icon(Icons.Default.Settings, contentDescription = "Quality", tint = Color.White)
            }

            // Chat toggle for watch party
            if (watchPartySession != null) {
              IconButton(
                onClick = { isChatDrawerOpen = !isChatDrawerOpen },
                modifier = Modifier
                  .background(if (isChatDrawerOpen) CrimsonPrimary else Color.White.copy(alpha = 0.2f), CircleShape)
                  .size(36.dp)
              ) {
                Icon(Icons.Default.Chat, contentDescription = "Chat", tint = Color.White, modifier = Modifier.size(18.dp))
              }
            }
          }
        }

        // CENTER CONTROLS (Rewind, Play/Pause, Forward)
        Row(
          modifier = Modifier.align(Alignment.Center),
          horizontalArrangement = Arrangement.spacedBy(28.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          // -10s Jump
          IconButton(
            onClick = {
              val newPos = (currentPositionMs - 10000L).coerceAtLeast(0L)
              currentPositionMs = newPos
              if (watchPartySession != null) onPartySeek(newPos)
            },
            modifier = Modifier
              .size(48.dp)
              .background(Color.Black.copy(alpha = 0.5f), CircleShape)
          ) {
            Icon(Icons.Default.FastRewind, contentDescription = "-10s", tint = Color.White, modifier = Modifier.size(28.dp))
          }

          // Play / Pause glowing button
          IconButton(
            onClick = {
              if (watchPartySession != null) {
                onTogglePartyPlay()
              } else {
                isPlaying = !isPlaying
              }
            },
            modifier = Modifier
              .size(68.dp)
              .background(CrimsonPrimary, CircleShape)
              .testTag("player_play_pause_btn")
          ) {
            Icon(
              imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
              contentDescription = if (isPlaying) "Pause" else "Play",
              tint = Color.White,
              modifier = Modifier.size(38.dp)
            )
          }

          // +10s Jump
          IconButton(
            onClick = {
              val newPos = (currentPositionMs + 10000L).coerceAtMost(durationMs)
              currentPositionMs = newPos
              if (watchPartySession != null) onPartySeek(newPos)
            },
            modifier = Modifier
              .size(48.dp)
              .background(Color.Black.copy(alpha = 0.5f), CircleShape)
          ) {
            Icon(Icons.Default.FastForward, contentDescription = "+10s", tint = Color.White, modifier = Modifier.size(28.dp))
          }
        }

        // BOTTOM SCRUBBER & TIMESTAMPS
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.BottomCenter)
            .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
          Slider(
            value = (currentPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f),
            onValueChange = { fraction ->
              val newMs = (fraction * durationMs).toLong()
              currentPositionMs = newMs
              if (watchPartySession != null) onPartySeek(newMs)
            },
            colors = SliderDefaults.colors(
              thumbColor = CrimsonPrimary,
              activeTrackColor = CrimsonPrimary,
              inactiveTrackColor = Color.White.copy(alpha = 0.3f)
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("player_seekbar")
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = formatDuration(currentPositionMs),
              color = Color.White,
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = formatDuration(durationMs),
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp
              )
              Spacer(modifier = Modifier.width(12.dp))
              IconButton(
                onClick = { isFullscreen = !isFullscreen },
                modifier = Modifier.size(24.dp)
              ) {
                Icon(
                  imageVector = if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                  contentDescription = "Fullscreen",
                  tint = Color.White
                )
              }
            }
          }
        }
      }
    }

    // AUDIO DUBBING SELECTION DIALOG
    if (showAudioDialog) {
      AlertDialog(
        onDismissRequest = { showAudioDialog = false },
        title = { Text("Select Audio & Dubbing Track", fontWeight = FontWeight.Bold) },
        text = {
          Column {
            movie.audioTracks.forEach { track ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable {
                    selectedAudioTrack = track
                    showAudioDialog = false
                  }
                  .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                RadioButton(
                  selected = selectedAudioTrack.id == track.id,
                  onClick = {
                    selectedAudioTrack = track
                    showAudioDialog = false
                  },
                  colors = RadioButtonDefaults.colors(selectedColor = CrimsonPrimary)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                  Text(text = track.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                  if (track.languageCode == "hi" || track.languageCode == "ur") {
                    Text(text = "Dubbed in studio quality", fontSize = 11.sp, color = AmberAccent)
                  }
                }
              }
            }
          }
        },
        confirmButton = {
          TextButton(onClick = { showAudioDialog = false }) { Text("Close") }
        }
      )
    }

    // SUBTITLES SELECTION DIALOG
    if (showSubtitleDialog) {
      AlertDialog(
        onDismissRequest = { showSubtitleDialog = false },
        title = { Text("Subtitles / Captions (CC)", fontWeight = FontWeight.Bold) },
        text = {
          Column {
            // Off Option
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  selectedSubtitleTrack = null
                  showSubtitleDialog = false
                }
                .padding(vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              RadioButton(
                selected = selectedSubtitleTrack == null,
                onClick = {
                  selectedSubtitleTrack = null
                  showSubtitleDialog = false
                },
                colors = RadioButtonDefaults.colors(selectedColor = CrimsonPrimary)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text("Off", fontWeight = FontWeight.SemiBold)
            }

            movie.subtitleTracks.forEach { sub ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable {
                    selectedSubtitleTrack = sub
                    showSubtitleDialog = false
                  }
                  .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                RadioButton(
                  selected = selectedSubtitleTrack?.id == sub.id,
                  onClick = {
                    selectedSubtitleTrack = sub
                    showSubtitleDialog = false
                  },
                  colors = RadioButtonDefaults.colors(selectedColor = CrimsonPrimary)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = sub.name, fontWeight = FontWeight.SemiBold)
              }
            }
          }
        },
        confirmButton = {
          TextButton(onClick = { showSubtitleDialog = false }) { Text("Done") }
        }
      )
    }

    // QUALITY SELECTION DIALOG
    if (showQualityDialog) {
      AlertDialog(
        onDismissRequest = { showQualityDialog = false },
        title = { Text("Streaming Quality", fontWeight = FontWeight.Bold) },
        text = {
          Column {
            listOf("4K Ultra HD (HDR)", "1080p Full HD", "720p HD", "480p Data Saver").forEach { q ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable {
                    selectedQuality = q
                    showQualityDialog = false
                  }
                  .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                RadioButton(
                  selected = selectedQuality == q,
                  onClick = {
                    selectedQuality = q
                    showQualityDialog = false
                  },
                  colors = RadioButtonDefaults.colors(selectedColor = CrimsonPrimary)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = q, fontWeight = FontWeight.SemiBold)
              }
            }
          }
        },
        confirmButton = {
          TextButton(onClick = { showQualityDialog = false }) { Text("Close") }
        }
      )
    }

    // SPEED SELECTION DIALOG
    if (showSpeedDialog) {
      AlertDialog(
        onDismissRequest = { showSpeedDialog = false },
        title = { Text("Playback Speed", fontWeight = FontWeight.Bold) },
        text = {
          Column {
            listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { spd ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable {
                    playbackSpeed = spd
                    showSpeedDialog = false
                  }
                  .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                RadioButton(
                  selected = playbackSpeed == spd,
                  onClick = {
                    playbackSpeed = spd
                    showSpeedDialog = false
                  },
                  colors = RadioButtonDefaults.colors(selectedColor = CrimsonPrimary)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "${spd}x ${if (spd == 1.0f) "(Normal)" else ""}", fontWeight = FontWeight.SemiBold)
              }
            }
          }
        },
        confirmButton = {
          TextButton(onClick = { showSpeedDialog = false }) { Text("Close") }
        }
      )
    }
  }
}

private fun formatDuration(ms: Long): String {
  val totalSec = ms / 1000
  val hours = totalSec / 3600
  val minutes = (totalSec % 3600) / 60
  val seconds = totalSec % 60
  return if (hours > 0) {
    String.format("%d:%02d:%02d", hours, minutes, seconds)
  } else {
    String.format("%02d:%02d", minutes, seconds)
  }
}
