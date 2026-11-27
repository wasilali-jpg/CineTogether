package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChatMessage
import com.example.data.model.FloatingReaction
import com.example.data.model.WatchPartySession
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NeonCyan
import kotlinx.coroutines.launch

@Composable
fun WatchPartyHud(
  session: WatchPartySession,
  isChatOpen: Boolean,
  onToggleChat: () -> Unit,
  onSendReaction: (String) -> Unit,
  onSendMessage: (String) -> Unit,
  onLeaveRoom: () -> Unit,
  modifier: Modifier = Modifier
) {
  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val maxHeightPx = constraints.maxHeight.toFloat()
    val maxWidthPx = constraints.maxWidth.toFloat()

    // 1. Floating Reactions Animation
    session.activeReactions.forEach { reaction ->
      FloatingEmojiItem(
        reaction = reaction,
        containerHeight = maxHeightPx,
        containerWidth = maxWidthPx
      )
    }

    // 2. Top Synced Status Bar
    Surface(
      color = Color.Black.copy(alpha = 0.75f),
      shape = RoundedCornerShape(12.dp),
      border = androidx.compose.foundation.BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f)),
      modifier = Modifier
        .align(Alignment.TopCenter)
        .padding(top = 10.dp)
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Box(
          modifier = Modifier
            .size(8.dp)
            .background(if (session.isConnected) EmeraldSuccess else AmberAccent, CircleShape)
        )

        Text(
          text = session.roomCode,
          color = NeonCyan,
          fontWeight = FontWeight.Black,
          fontSize = 12.sp
        )

        Text(
          text = "•",
          color = Color.Gray,
          fontSize = 12.sp
        )

        Icon(
          imageVector = Icons.Default.Wifi,
          contentDescription = "Sync",
          tint = EmeraldSuccess,
          modifier = Modifier.size(13.dp)
        )

        Text(
          text = if (session.isConnected) "${session.syncLatencyMs}ms Sync" else "Waiting...",
          color = Color.White,
          fontSize = 11.sp,
          fontWeight = FontWeight.Medium
        )

        Icon(
          imageVector = Icons.Default.Lock,
          contentDescription = "E2E",
          tint = AmberAccent,
          modifier = Modifier.size(11.dp)
        )

        Text(
          text = "E2EE",
          color = AmberAccent,
          fontSize = 10.sp,
          fontWeight = FontWeight.Bold
        )

        if (session.guestName != null) {
          Text(
            text = "•  ${session.guestName}",
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
          )
        }
      }
    }

    // 3. Quick Emoji Reactions Bar (Bottom Center)
    Row(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(bottom = 68.dp)
        .clip(RoundedCornerShape(24.dp))
        .background(Color.Black.copy(alpha = 0.7f))
        .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
        .padding(horizontal = 10.dp, vertical = 4.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      listOf("❤️", "🔥", "😂", "😱", "🍿", "👏").forEach { emoji ->
        Text(
          text = emoji,
          fontSize = 20.sp,
          modifier = Modifier
            .clickable { onSendReaction(emoji) }
            .padding(4.dp)
            .testTag("reaction_$emoji")
        )
      }
    }

    // 4. Slide-in Chat Drawer (Bottom Sheet style)
    AnimatedVisibility(
      visible = isChatOpen,
      enter = slideInVertically(initialOffsetY = { it }),
      exit = slideOutVertically(targetOffsetY = { it }),
      modifier = Modifier.align(Alignment.BottomEnd)
    ) {
      PartyChatDrawer(
        messages = session.chatMessages,
        onClose = onToggleChat,
        onSendMessage = onSendMessage
      )
    }
  }
}

@Composable
private fun FloatingEmojiItem(
  reaction: FloatingReaction,
  containerHeight: Float,
  containerWidth: Float
) {
  val animY = remember { Animatable(containerHeight * 0.85f) }
  val animAlpha = remember { Animatable(1f) }
  val animScale = remember { Animatable(0.6f) }

  LaunchedEffect(reaction.id) {
    launch {
      animY.animateTo(
        targetValue = containerHeight * 0.15f,
        animationSpec = tween(durationMillis = 2800, easing = FastOutSlowInEasing)
      )
    }
    launch {
      animScale.animateTo(
        targetValue = 1.4f,
        animationSpec = tween(durationMillis = 500)
      )
    }
    launch {
      kotlinx.coroutines.delay(1800)
      animAlpha.animateTo(
        targetValue = 0f,
        animationSpec = tween(durationMillis = 1000)
      )
    }
  }

  val xPos = (containerWidth * reaction.startFraction).toInt()

  Box(
    modifier = Modifier
      .offset { IntOffset(xPos, animY.value.toInt()) }
      .alpha(animAlpha.value)
      .scale(animScale.value)
  ) {
    Text(
      text = reaction.emoji,
      fontSize = 32.sp
    )
  }
}

@Composable
private fun PartyChatDrawer(
  messages: List<ChatMessage>,
  onClose: () -> Unit,
  onSendMessage: (String) -> Unit
) {
  var textInput by remember { mutableStateOf("") }
  val listState = rememberLazyListState()
  val scope = rememberCoroutineScope()

  LaunchedEffect(messages.size) {
    if (messages.isNotEmpty()) {
      listState.animateScrollToItem(messages.size - 1)
    }
  }

  Surface(
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
    modifier = Modifier
      .fillMaxWidth()
      .height(260.dp)
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Party Chat (Synchronized)",
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
          color = MaterialTheme.colorScheme.onSurface
        )
        IconButton(onClick = onClose, modifier = Modifier.size(24.dp)) {
          Icon(Icons.Default.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurface)
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      LazyColumn(
        state = listState,
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        items(messages) { msg ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (msg.senderName == "You") Arrangement.End else Arrangement.Start
          ) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(
                  if (msg.senderName == "You") CrimsonPrimary else MaterialTheme.colorScheme.surfaceVariant
                )
                .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
              Column {
                if (msg.senderName != "You") {
                  Text(
                    text = msg.senderName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = NeonCyan
                  )
                }
                Text(
                  text = msg.text,
                  color = Color.White,
                  fontSize = 12.sp
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        OutlinedTextField(
          value = textInput,
          onValueChange = { textInput = it },
          placeholder = { Text("Send synced reaction...", fontSize = 12.sp) },
          colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
          ),
          shape = RoundedCornerShape(12.dp),
          singleLine = true,
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("chat_input")
        )

        Spacer(modifier = Modifier.width(8.dp))

        IconButton(
          onClick = {
            if (textInput.isNotBlank()) {
              onSendMessage(textInput)
              textInput = ""
              scope.launch {
                listState.animateScrollToItem(messages.size)
              }
            }
          },
          modifier = Modifier
            .size(44.dp)
            .background(CrimsonPrimary, CircleShape)
            .testTag("send_chat_btn")
        ) {
          Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(18.dp))
        }
      }
    }
  }
}
