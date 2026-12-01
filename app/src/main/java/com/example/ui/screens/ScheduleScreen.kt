package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.SectionHeader
import com.example.ui.components.TalentAvatar
import com.example.ui.theme.DeepSpaceBg
import com.example.ui.theme.IdolMagenta
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StarGold
import com.example.ui.theme.StudioCardBorder
import com.example.ui.theme.StudioCardElevated
import com.example.ui.theme.StudioSurface
import com.example.ui.viewmodel.GameUiState

@Composable
fun ScheduleScreen(
    uiState: GameUiState,
    onStartSchedule: (String, String) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onSendTestReminder: () -> Unit
) {
    val unlocked = uiState.unlockedTalents
    var assignedTalentId by remember(unlocked) {
        mutableStateOf(uiState.selectedTalent?.id ?: unlocked.firstOrNull()?.id.orEmpty())
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepSpaceBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Push Reminder Bar
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = StudioCardElevated),
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.NotificationsActive, null, tint = NeonCyan, modifier = Modifier.size(24.dp))
                            Column {
                                Text("Notifikasi Pengingat Jadwal", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Kirim pengingat push saat kegiatan selesai (${uiState.agency.speedMultiplier}x)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = uiState.agency.notificationsEnabled,
                            onCheckedChange = onToggleNotifications
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onSendTestReminder,
                        border = BorderStroke(1.dp, NeonCyan),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Kirim Pengingat Jadwal Sekarang", color = NeonCyan)
                    }
                }
            }
        }

        // 2. Choose Talent for Schedule Assignment
        item {
            SectionHeader(
                title = "Pilih Talent Penugasan",
                subtitle = "Talent yang dipilih akan menjalankan slot jadwal yang Anda mulai"
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(unlocked, key = { it.id }) { talent ->
                    val selected = talent.id == assignedTalentId
                    Surface(
                        modifier = Modifier
                            .clickable { assignedTalentId = talent.id }
                            .testTag("schedule_pick_${talent.id}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) NeonCyan.copy(alpha = 0.16f) else StudioSurface,
                        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) NeonCyan else StudioCardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TalentAvatar(talent = talent, size = 36.dp)
                            Column {
                                Text(talent.name, style = MaterialTheme.typography.titleSmall)
                                Text("Stamina ${talent.stamina}%", style = MaterialTheme.typography.labelSmall, color = MintSuccess)
                            }
                        }
                    }
                }
            }
        }

        // 3. Daily Schedule Slots
        item {
            SectionHeader(
                title = "Jadwal Kegiatan Harian",
                subtitle = "Hari ke-${uiState.agency.dayCount} • Gunakan kecepatan 2x atau 5x di atas untuk mempercepat durasi"
            )
        }

        items(uiState.schedules, key = { it.id }) { task ->
            val assignedTalent = uiState.talents.find { it.id == task.talentId }
            val progress = 1f - (task.remainingSeconds.toFloat() / task.durationSeconds.coerceAtLeast(1))
            val effectiveSeconds = (task.remainingSeconds.toFloat() / uiState.agency.speedMultiplier).toInt().coerceAtLeast(1)

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = StudioSurface),
                border = BorderStroke(
                    1.dp,
                    when {
                        task.isActive -> NeonCyan
                        task.isCompleted -> MintSuccess.copy(alpha = 0.5f)
                        else -> StudioCardBorder
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = IdolMagenta.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "${task.slotLabel} • ${task.activityType}",
                                style = MaterialTheme.typography.labelMedium,
                                color = IdolMagenta,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = if (task.isActive) "Sisa ~${effectiveSeconds}d (${uiState.agency.speedMultiplier}x)" else "Durasi ${task.durationSeconds}d",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (task.isActive) NeonCyan else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(task.title, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Hadiah: +${task.rewardCoins} Koin • +${task.rewardSubs} Subs • +${task.rewardExp} EXP • Biaya ${task.staminaCost} Stamina",
                        style = MaterialTheme.typography.bodySmall,
                        color = StarGold
                    )

                    if (task.isActive) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Dijalankan oleh ${assignedTalent?.name ?: "Talent"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { progress.coerceIn(0f, 1f) },
                            color = NeonCyan,
                            trackColor = StudioCardElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    } else {
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { onStartSchedule(task.id, assignedTalentId) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (task.isCompleted) MintSuccess else NeonCyan,
                                contentColor = DeepSpaceBg
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("start_schedule_${task.id}")
                        ) {
                            Icon(
                                imageVector = if (task.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (task.isCompleted) "Selesai Hari Ini (Ulangi)" else "Mulai Jadwal",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
