package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DailyWatchTime
import com.example.data.model.GenreWatchStat
import com.example.ui.theme.CrimsonPrimary

@Composable
fun GenreDonutChart(
  stats: List<GenreWatchStat>,
  totalHours: Float,
  modifier: Modifier = Modifier
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    modifier = modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text(
        text = "Top Genres Viewed",
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        color = MaterialTheme.colorScheme.onSurface
      )
      Spacer(modifier = Modifier.height(16.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceAround
      ) {
        // Donut Canvas
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.size(130.dp)
        ) {
          Canvas(modifier = Modifier.size(120.dp)) {
            var startAngle = -90f
            val strokeWidth = 24.dp.toPx()
            val canvasSize = size.minDimension - strokeWidth
            val topLeft = Offset((size.width - canvasSize) / 2, (size.height - canvasSize) / 2)

            stats.forEach { stat ->
              val sweepAngle = stat.percentage * 360f
              drawArc(
                color = Color(stat.colorHex),
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = topLeft,
                size = Size(canvasSize, canvasSize),
                style = Stroke(width = strokeWidth)
              )
              startAngle += sweepAngle
            }
          }

          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = "${totalHours.toInt()}h",
              fontWeight = FontWeight.Black,
              fontSize = 18.sp,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "Total",
              fontSize = 10.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        // Legend
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          stats.forEach { stat ->
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(10.dp)
                  .background(Color(stat.colorHex), CircleShape)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = stat.genreName,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "${(stat.percentage * 100).toInt()}%",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun WeeklyWatchBarChart(
  dailyData: List<DailyWatchTime>,
  modifier: Modifier = Modifier
) {
  val maxMinutes = (dailyData.maxOfOrNull { it.minutes } ?: 1).coerceAtLeast(60)

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    modifier = modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Weekly Watch Time (Minutes)",
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = "Peak: $maxMinutes m",
          fontSize = 11.sp,
          color = CrimsonPrimary,
          fontWeight = FontWeight.Bold
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(120.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
      ) {
        dailyData.forEach { item ->
          val barFraction = (item.minutes.toFloat() / maxMinutes.toFloat()).coerceIn(0.1f, 1f)
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1f)
          ) {
            Text(
              text = "${item.minutes}m",
              fontSize = 9.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Box(
              modifier = Modifier
                .width(16.dp)
                .height((80 * barFraction).dp)
                .background(
                  if (item.minutes == maxMinutes) CrimsonPrimary else MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                  RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = item.dayLabel,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface
            )
          }
        }
      }
    }
  }
}

@Composable
fun StorageBreakdownCard(
  downloadsMb: Float,
  cacheMb: Float,
  freeGb: Float = 64.2f,
  onClearCacheClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val totalSimulatedSpaceMb = 128f * 1024f
  val dlFraction = (downloadsMb / totalSimulatedSpaceMb).coerceIn(0.02f, 0.5f)
  val cacheFraction = (cacheMb / totalSimulatedSpaceMb).coerceIn(0.01f, 0.3f)

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    modifier = modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Storage & Cache Management",
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          color = MaterialTheme.colorScheme.onSurface
        )

        Box(
          modifier = Modifier
            .background(CrimsonPrimary.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
          Text(
            text = "E2E Safe",
            color = CrimsonPrimary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Gauge Bar
      Canvas(
        modifier = Modifier
          .fillMaxWidth()
          .height(12.dp)
      ) {
        val w = size.width
        val h = size.height

        // Background free space
        drawRoundRect(
          color = Color.DarkGray.copy(alpha = 0.4f),
          size = Size(w, h),
          cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx())
        )

        // Downloads Segment
        val dlWidth = w * dlFraction
        drawRoundRect(
          color = CrimsonPrimary,
          size = Size(dlWidth, h),
          cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx())
        )

        // Cache Segment
        val cacheWidth = w * cacheFraction
        drawRoundRect(
          color = Color(0xFFFFB800),
          topLeft = Offset(dlWidth, 0f),
          size = Size(cacheWidth, h),
          cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx())
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
          Column {
            Text(text = "Offline Downloads", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
              text = String.format("%.1f GB", downloadsMb / 1024f),
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp,
              color = CrimsonPrimary
            )
          }

          Column {
            Text(text = "App Cache", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
              text = String.format("%.0f MB", cacheMb),
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp,
              color = Color(0xFFFFB800)
            )
          }
        }

        androidx.compose.material3.OutlinedButton(
          onClick = onClearCacheClick,
          shape = RoundedCornerShape(8.dp)
        ) {
          Text("Clear Cache", fontSize = 11.sp)
        }
      }
    }
  }
}
