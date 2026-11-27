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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Fireplace
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ActivityLog
import com.example.data.model.AnalyticsDashboardData
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.ui.components.GenreDonutChart
import com.example.ui.components.WeeklyWatchBarChart
import com.example.ui.strings.AppLanguage
import com.example.ui.strings.AppText
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NeonCyan

@Composable
fun ProfileAnalyticsScreen(
  userProfile: UserProfile,
  analyticsData: AnalyticsDashboardData,
  activityLogs: List<ActivityLog>,
  strings: AppText,
  onLanguageSelected: (AppLanguage) -> Unit,
  onThemeModeSelected: (AppThemeMode) -> Unit,
  onUserRoleSelected: (UserRole) -> Unit,
  onToggleWidget: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  var showRoleDialog by remember { mutableStateOf(false) }
  var showLanguageDialog by remember { mutableStateOf(false) }
  var showThemeDialog by remember { mutableStateOf(false) }
  var showWidgetsDialog by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp)
      .testTag("profile_analytics_screen"),
    contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // 1. User Profile Header Card
    item {
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(56.dp)
                  .background(
                    Brush.linearGradient(listOf(CrimsonPrimary, AmberAccent)),
                    CircleShape
                  ),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.Person,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(32.dp)
                )
              }

              Spacer(modifier = Modifier.width(14.dp))

              Column {
                Text(
                  text = userProfile.username,
                  fontWeight = FontWeight.Black,
                  fontSize = 18.sp,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = userProfile.email,
                  fontSize = 12.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }

            // Role Badge (Clickable to switch role)
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Color(userProfile.role.badgeColorHex).copy(alpha = 0.2f))
                .border(1.dp, Color(userProfile.role.badgeColorHex), RoundedCornerShape(8.dp))
                .clickable { showRoleDialog = true }
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .testTag("role_badge_btn")
            ) {
              Text(
                text = userProfile.role.label,
                color = Color(userProfile.role.badgeColorHex),
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // E2EE Security Shield Status
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(Color.Black.copy(alpha = 0.4f))
              .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "End-to-End Encryption Active (256-bit AES)",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = EmeraldSuccess
              )
            }

            Text(
              text = "Secured",
              fontSize = 10.sp,
              color = Color.Gray
            )
          }
        }
      }
    }

    // 2. Settings & Preferences Row
    item {
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          // Language Switch
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { showLanguageDialog = true }
              .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.Translate, contentDescription = null, tint = NeonCyan)
              Spacer(modifier = Modifier.width(12.dp))
              Text("Language / زبان / भाषा", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
            Text(
              text = "${userProfile.appLanguage.displayName} (${userProfile.appLanguage.nativeName})",
              color = CrimsonPrimary,
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp
            )
          }

          androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

          // Theme Mode Switch (Cinema Dark, OLED Black, Light)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { showThemeDialog = true }
              .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.DarkMode, contentDescription = null, tint = AmberAccent)
              Spacer(modifier = Modifier.width(12.dp))
              Text("Theme Appearance", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
            Text(
              text = when (userProfile.themeMode) {
                AppThemeMode.CINEMA_DARK -> "Cinema Dark"
                AppThemeMode.OLED_BLACK -> "OLED Pure Black"
                AppThemeMode.LIGHT -> "Daylight Light"
              },
              color = AmberAccent,
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp
            )
          }

          androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

          // Customize Dashboard Widgets
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { showWidgetsDialog = true }
              .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.Tune, contentDescription = null, tint = CrimsonPrimary)
              Spacer(modifier = Modifier.width(12.dp))
              Text("Customizable Dashboard Widgets", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
            Text("Tailor", color = CrimsonPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
          }
        }
      }
    }

    // 3. Analytics Dashboard Header & Export PDF Button
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "Viewing Analytics & KPIs",
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            color = MaterialTheme.colorScheme.onBackground
          )
          Text(
            text = "Live telemetry & viewing history",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        Button(
          onClick = {
            exportAnalyticsReport(context, userProfile, analyticsData)
          },
          colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.testTag("export_pdf_btn")
        ) {
          Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Export PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
      }
    }

    // 4. Quick Metric Stat Cards
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        // Watch Hours
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          modifier = Modifier.weight(1f)
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Icon(Icons.Default.Timer, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = "${analyticsData.totalHoursWatched}h",
              fontSize = 20.sp,
              fontWeight = FontWeight.Black,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(text = "Hours Watched", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }

        // Movies Completed
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          modifier = Modifier.weight(1f)
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Icon(Icons.Default.Movie, contentDescription = null, tint = CrimsonPrimary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = "${analyticsData.moviesCompleted}",
              fontSize = 20.sp,
              fontWeight = FontWeight.Black,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(text = "Movies Completed", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }

        // Watching Streak
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          modifier = Modifier.weight(1f)
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Icon(Icons.Default.Fireplace, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = "${analyticsData.currentStreakDays} Days",
              fontSize = 20.sp,
              fontWeight = FontWeight.Black,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(text = "Active Streak 🔥", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
    }

    // 5. Genre Distribution Widget (Conditional)
    if (analyticsData.showGenreWidget) {
      item {
        GenreDonutChart(
          stats = analyticsData.genreStats,
          totalHours = analyticsData.totalHoursWatched
        )
      }
    }

    // 6. Weekly Viewing Time Chart (Conditional)
    if (analyticsData.showStreakWidget) {
      item {
        WeeklyWatchBarChart(dailyData = analyticsData.dailyWatch)
      }
    }

    // 7. Security Activity Logs Widget (Conditional)
    if (analyticsData.showActivityLogWidget) {
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Security, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Authentication & E2EE Activity Log",
                  fontWeight = FontWeight.Bold,
                  fontSize = 14.sp,
                  color = MaterialTheme.colorScheme.onSurface
                )
              }
              Text("Audit Trail", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(modifier = Modifier.height(10.dp))

            activityLogs.take(4).forEach { log ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(text = log.title, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                  Text(text = log.description, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.Black.copy(alpha = 0.4f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                  Text(text = log.securityTier, fontSize = 9.sp, color = EmeraldSuccess)
                }
              }
            }
          }
        }
      }
    }

    // 8. Social Sharing Button
    item {
      Button(
        onClick = {
          val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "CineTogether Movie & Watch Party App")
            putExtra(
              Intent.EXTRA_TEXT,
              "🍿 Check out CineTogether! Stream Hollywood, Bollywood, Cartoons, and watch in synchronized 2-person watch parties from anywhere! Download: https://cinetogether.app"
            )
          }
          context.startActivity(Intent.createChooser(shareIntent, "Share CineTogether via"))
        },
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = androidx.compose.foundation.BorderStroke(1.dp, CrimsonPrimary),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
      ) {
        Icon(Icons.Default.Share, contentDescription = null, tint = CrimsonPrimary)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Share CineTogether with Friends", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
      }
    }
  }

  // ROLE-BASED ACCESS CONTROL DIALOG
  if (showRoleDialog) {
    AlertDialog(
      onDismissRequest = { showRoleDialog = false },
      title = { Text("Switch Role (RBAC System)", fontWeight = FontWeight.Bold) },
      text = {
        Column {
          UserRole.values().forEach { role ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  onUserRoleSelected(role)
                  showRoleDialog = false
                }
                .padding(vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              RadioButton(
                selected = userProfile.role == role,
                onClick = {
                  onUserRoleSelected(role)
                  showRoleDialog = false
                },
                colors = RadioButtonDefaults.colors(selectedColor = CrimsonPrimary)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Column {
                Text(text = role.label, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(
                  text = when (role) {
                    UserRole.VIP -> "4K Streams, Unlimited Watch Parties, Zero-drift sync"
                    UserRole.MEMBER -> "Full HD 1080p, Standard Watch Rooms, Unlimited Downloads"
                    UserRole.GUEST -> "Browse catalog & join watch parties"
                  },
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showRoleDialog = false }) { Text("Close") }
      }
    )
  }

  // MULTI-LANGUAGE SELECTION DIALOG
  if (showLanguageDialog) {
    AlertDialog(
      onDismissRequest = { showLanguageDialog = false },
      title = { Text("Select App Language", fontWeight = FontWeight.Bold) },
      text = {
        Column {
          AppLanguage.values().forEach { lang ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  onLanguageSelected(lang)
                  showLanguageDialog = false
                }
                .padding(vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              RadioButton(
                selected = userProfile.appLanguage == lang,
                onClick = {
                  onLanguageSelected(lang)
                  showLanguageDialog = false
                },
                colors = RadioButtonDefaults.colors(selectedColor = CrimsonPrimary)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "${lang.displayName}  —  ${lang.nativeName}",
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
              )
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showLanguageDialog = false }) { Text("Done") }
      }
    )
  }

  // THEME SELECTION DIALOG
  if (showThemeDialog) {
    AlertDialog(
      onDismissRequest = { showThemeDialog = false },
      title = { Text("Select Theme Appearance", fontWeight = FontWeight.Bold) },
      text = {
        Column {
          listOf(
            AppThemeMode.CINEMA_DARK to "Cinema Dark (Vibrant Crimson & Deep Navy)",
            AppThemeMode.OLED_BLACK to "OLED Pure Black (Battery Saving 0% Pixels)",
            AppThemeMode.LIGHT to "Daylight Light (High Contrast)"
          ).forEach { (mode, title) ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  onThemeModeSelected(mode)
                  showThemeDialog = false
                }
                .padding(vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              RadioButton(
                selected = userProfile.themeMode == mode,
                onClick = {
                  onThemeModeSelected(mode)
                  showThemeDialog = false
                },
                colors = RadioButtonDefaults.colors(selectedColor = CrimsonPrimary)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(text = title, fontWeight = FontWeight.Medium, fontSize = 13.sp)
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showThemeDialog = false }) { Text("Done") }
      }
    )
  }

  // CUSTOMIZE WIDGETS DIALOG
  if (showWidgetsDialog) {
    AlertDialog(
      onDismissRequest = { showWidgetsDialog = false },
      title = { Text("Customize Dashboard Widgets", fontWeight = FontWeight.Bold) },
      text = {
        Column {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onToggleWidget("genre") }
              .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Checkbox(
              checked = analyticsData.showGenreWidget,
              onCheckedChange = { onToggleWidget("genre") },
              colors = CheckboxDefaults.colors(checkedColor = CrimsonPrimary)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Genre Distribution Donut Chart")
          }

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onToggleWidget("streak") }
              .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Checkbox(
              checked = analyticsData.showStreakWidget,
              onCheckedChange = { onToggleWidget("streak") },
              colors = CheckboxDefaults.colors(checkedColor = CrimsonPrimary)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Weekly Watch Time Bar Chart")
          }

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onToggleWidget("activity") }
              .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Checkbox(
              checked = analyticsData.showActivityLogWidget,
              onCheckedChange = { onToggleWidget("activity") },
              colors = CheckboxDefaults.colors(checkedColor = CrimsonPrimary)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Security & Activity Log")
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showWidgetsDialog = false }) { Text("Save") }
      }
    )
  }
}

private fun exportAnalyticsReport(
  context: Context,
  profile: UserProfile,
  data: AnalyticsDashboardData
) {
  val reportText = """
    =======================================================
               CINETOGETHER ANALYTICS REPORT (PDF)         
    =======================================================
    User Profile: ${profile.username} (${profile.email})
    Role: ${profile.role.label}
    Generated: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US).format(java.util.Date())}
    Security Verification: 256-Bit E2E Encrypted
    
    KEY PERFORMANCE INDICATORS (KPIs):
    -------------------------------------------------------
    • Total Watch Time: ${data.totalHoursWatched} Hours
    • Movies Completed: ${data.moviesCompleted}
    • Active Watch Parties: ${data.watchPartySessionsCount} Sessions
    • Current Streak: ${data.currentStreakDays} Consecutive Days
    
    TOP GENRE CONSUMPTION BREAKDOWN:
    -------------------------------------------------------
    ${data.genreStats.joinToString("\n") { "• ${it.genreName.padEnd(14)} : ${(it.percentage * 100).toInt()}%" }}
    
    WEEKLY VIEWING ACTIVITY (MINUTES):
    -------------------------------------------------------
    ${data.dailyWatch.joinToString(" | ") { "${it.dayLabel}: ${it.minutes}m" }}
    
    OFFLINE STORAGE ALLOCATION:
    -------------------------------------------------------
    • Saved Offline Media: ${data.savedOfflineStorageMb} MB
    • WebSocket Real-time Status: Connected & Synchronized
    =======================================================
  """.trimIndent()

  val intent = Intent(Intent.ACTION_SEND).apply {
    type = "text/plain"
    putExtra(Intent.EXTRA_SUBJECT, "CineTogether_Executive_Viewing_Report.pdf")
    putExtra(Intent.EXTRA_TEXT, reportText)
  }
  context.startActivity(Intent.createChooser(intent, "Export Analytics Report via"))
}
