package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Movie
import com.example.data.model.WatchPartySession
import com.example.data.repository.MovieRepository
import com.example.ui.strings.AppText
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NeonCyan

@Composable
fun WatchPartyScreen(
  session: WatchPartySession?,
  strings: AppText,
  onCreateParty: (Movie) -> Unit,
  onJoinParty: (String) -> Unit,
  onOpenPlayer: (Movie) -> Unit,
  onLeaveParty: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  var joinCodeInput by remember { mutableStateOf("") }
  var selectedMovieForParty by remember { mutableStateOf(MovieRepository.allMovies.first()) }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp)
      .testTag("watch_party_screen"),
    contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Top Hero Card
    item {
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = androidx.compose.foundation.BorderStroke(
          width = 1.dp,
          brush = Brush.horizontalGradient(listOf(NeonCyan, AmberAccent))
        ),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(40.dp)
                  .background(Brush.linearGradient(listOf(NeonCyan, CrimsonPrimary)), CircleShape),
                contentAlignment = Alignment.Center
              ) {
                Icon(Icons.Default.Groups, contentDescription = null, tint = Color.White)
              }
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = "Long-Distance Watch Party",
                  fontWeight = FontWeight.Black,
                  fontSize = 17.sp,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = "Synchronized 2-Person Cinema Stream",
                  fontSize = 11.sp,
                  color = NeonCyan,
                  fontWeight = FontWeight.SemiBold
                )
              }
            }

            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(Color.Black.copy(alpha = 0.6f))
                .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Lock, contentDescription = "E2E", tint = AmberAccent, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("256-bit E2EE", color = AmberAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "Watch Hollywood, Bollywood, cartoons, or sci-fi synchronously with your friend, partner, or family member across distances with zero audio drift, synced timestamps, and live reactions.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 17.sp
          )
        }
      }
    }

    // ACTIVE SESSION CARD (If connected)
    if (session != null) {
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          border = androidx.compose.foundation.BorderStroke(1.5.dp, CrimsonPrimary),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(10.dp)
                    .background(if (session.isConnected) EmeraldSuccess else AmberAccent, CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = if (session.isConnected) "Synchronized Stream Active" else "Waiting for Partner...",
                  fontWeight = FontWeight.Bold,
                  fontSize = 14.sp,
                  color = if (session.isConnected) EmeraldSuccess else AmberAccent
                )
              }

              IconButton(onClick = onLeaveParty) {
                Icon(Icons.Default.ExitToApp, contentDescription = "Leave", tint = CrimsonPrimary)
              }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Movie Mini Card
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color.Black.copy(alpha = 0.5f))
                .padding(8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              AsyncImage(
                model = session.movie.posterUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(54.dp, 75.dp)
                  .clip(RoundedCornerShape(8.dp))
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = session.movie.title,
                  fontWeight = FontWeight.Bold,
                  fontSize = 14.sp,
                  color = Color.White,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Text(
                  text = "${session.movie.year} • ${session.movie.industry.title}",
                  fontSize = 11.sp,
                  color = Color.Gray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.Wifi, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(12.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = "${session.syncLatencyMs}ms Ping • Synced",
                    fontSize = 11.sp,
                    color = EmeraldSuccess,
                    fontWeight = FontWeight.Bold
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Room Code Box & Share
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 14.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text("ROOM CODE", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                Text(session.roomCode, fontSize = 20.sp, fontWeight = FontWeight.Black, color = NeonCyan)
              }

              Row {
                IconButton(
                  onClick = {
                    clipboardManager.setText(AnnotatedString("https://cinetogether.app/party/${session.roomCode}"))
                    Toast.makeText(context, "Room link copied to clipboard!", Toast.LENGTH_SHORT).show()
                  }
                ) {
                  Icon(Icons.Default.ContentCopy, contentDescription = "Copy Link", tint = Color.White)
                }

                IconButton(
                  onClick = {
                    shareRoomInvite(context, session.roomCode, session.movie.title)
                  }
                ) {
                  Icon(Icons.Default.Share, contentDescription = "Share", tint = NeonCyan)
                }
              }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
              onClick = { onOpenPlayer(session.movie) },
              colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("launch_synced_player_btn")
            ) {
              Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
              Spacer(modifier = Modifier.width(8.dp))
              Text("Open Synchronized Screen", fontWeight = FontWeight.Bold, color = Color.White)
            }
          }
        }
      }
    } else {
      // 1. CREATE PARTY SECTION
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              text = "1. Create a New Watch Room",
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp,
              color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Select a movie or cartoon to watch together with your partner:",
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Movie horizontal picker
            LazyRow(
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              items(MovieRepository.allMovies) { movie ->
                val isSelected = movie.id == selectedMovieForParty.id
                Column(
                  modifier = Modifier
                    .width(100.dp)
                    .clickable { selectedMovieForParty = movie }
                ) {
                  Box(
                    modifier = Modifier
                      .size(100.dp, 135.dp)
                      .clip(RoundedCornerShape(8.dp))
                      .border(
                        width = if (isSelected) 2.dp else 0.dp,
                        color = if (isSelected) CrimsonPrimary else Color.Transparent,
                        shape = RoundedCornerShape(8.dp)
                      )
                  ) {
                    AsyncImage(
                      model = movie.posterUrl,
                      contentDescription = movie.title,
                      contentScale = ContentScale.Crop,
                      modifier = Modifier.fillMaxSize()
                    )
                  }
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = movie.title,
                    fontSize = 11.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) CrimsonPrimary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
              onClick = { onCreateParty(selectedMovieForParty) },
              colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("create_party_btn")
            ) {
              Icon(Icons.Default.Sync, contentDescription = null, tint = Color.White)
              Spacer(modifier = Modifier.width(8.dp))
              Text("Create Watch Party Room", fontWeight = FontWeight.Bold, color = Color.White)
            }
          }
        }
      }

      // 2. JOIN PARTY SECTION
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              text = "2. Join with Room Code or URL",
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp,
              color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Enter the 6-digit sync code (e.g. SYNC-4892) or link sent by your friend:",
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
              value = joinCodeInput,
              onValueChange = { joinCodeInput = it.uppercase() },
              placeholder = { Text("e.g. SYNC-4892 or invite link", fontSize = 13.sp) },
              singleLine = true,
              colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.background,
                unfocusedContainerColor = MaterialTheme.colorScheme.background,
                focusedBorderColor = NeonCyan
              ),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("join_code_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
              onClick = {
                if (joinCodeInput.isNotBlank()) {
                  onJoinParty(joinCodeInput)
                } else {
                  Toast.makeText(context, "Please enter a room code or URL", Toast.LENGTH_SHORT).show()
                }
              },
              border = androidx.compose.foundation.BorderStroke(1.dp, NeonCyan),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("join_party_btn")
            ) {
              Icon(Icons.Default.Groups, contentDescription = null, tint = NeonCyan)
              Spacer(modifier = Modifier.width(8.dp))
              Text("Join Stream & Synchronize", fontWeight = FontWeight.Bold, color = NeonCyan)
            }
          }
        }
      }
    }
  }
}

private fun shareRoomInvite(context: Context, code: String, movieTitle: String) {
  val inviteText = "🍿 Hey! Join my CineTogether watch party for '$movieTitle'!\n" +
    "Room Code: $code\n" +
    "Link: https://cinetogether.app/party/$code\n" +
    "Let's watch simultaneously on one synchronized screen!"

  val intent = Intent(Intent.ACTION_SEND).apply {
    type = "text/plain"
    putExtra(Intent.EXTRA_SUBJECT, "CineTogether Watch Party Invite")
    putExtra(Intent.EXTRA_TEXT, inviteText)
  }
  context.startActivity(Intent.createChooser(intent, "Share Watch Party via"))
}
