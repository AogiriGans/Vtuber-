package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.SeedData
import com.example.ui.components.RarityPill
import com.example.ui.components.formatNumberCompact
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
fun PlayerProfileDialog(
    uiState: GameUiState,
    onUpdateNames: (String, String) -> Unit,
    onClaimAchievement: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val agency = uiState.agency
    val careerInfo = SeedData.careerRankFor(agency.reputationExp)
    var producerInput by remember(agency.producerName) { mutableStateOf(agency.producerName) }
    var agencyInput by remember(agency.agencyName) { mutableStateOf(agency.agencyName) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 680.dp),
            shape = RoundedCornerShape(24.dp),
            color = StudioSurface,
            border = BorderStroke(1.dp, StudioCardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(NeonCyan.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Person, null, tint = NeonCyan)
                        }
                        Column {
                            Text("Profil & Karier Pemain", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "Lv.${careerInfo.level} ${careerInfo.title} • ${agency.reputationExp} EXP",
                                style = MaterialTheme.typography.labelSmall,
                                color = StarGold
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Tutup")
                    }
                }

                Spacer(Modifier.height(10.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Identity edit
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = StudioCardElevated),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = producerInput,
                                    onValueChange = { producerInput = it },
                                    label = { Text("Nama Produser") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = agencyInput,
                                    onValueChange = { agencyInput = it },
                                    label = { Text("Nama Agensi") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = { onUpdateNames(producerInput, agencyInput) },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSpaceBg),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Simpan Identitas", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Career Stats Summary
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MiniStat("Total Subs", formatNumberCompact(uiState.totalSubscribers), Modifier.weight(1f))
                            MiniStat("Stream", agency.totalStreams.toString(), Modifier.weight(1f))
                            MiniStat("Gacha", agency.gachaPullCount.toString(), Modifier.weight(1f))
                        }
                    }

                    // Achievements
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.EmojiEvents, null, tint = StarGold, modifier = Modifier.size(18.dp))
                            Text("Pencapaian (Achievements)", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                    items(uiState.achievements, key = { it.id }) { ach ->
                        val pct = (ach.progress.toFloat() / ach.target.coerceAtLeast(1)).coerceIn(0f, 1f)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = StudioCardElevated,
                            border = BorderStroke(1.dp, StudioCardBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ach.title, style = MaterialTheme.typography.titleSmall)
                                    Text(ach.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.height(4.dp))
                                    LinearProgressIndicator(
                                        progress = { pct },
                                        color = StarGold,
                                        trackColor = StudioSurface,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(50))
                                    )
                                    Text("${ach.progress}/${ach.target} • +${ach.rewardGems} Gems", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                                }
                                Button(
                                    onClick = { onClaimAchievement(ach.id) },
                                    enabled = !ach.isClaimed && ach.progress >= ach.target,
                                    colors = ButtonDefaults.buttonColors(containerColor = StarGold, contentColor = DeepSpaceBg)
                                ) {
                                    Text(if (ach.isClaimed) "Selesai" else "Klaim", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Collection Items Showcase
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Inventory2, null, tint = IdolMagenta, modifier = Modifier.size(18.dp))
                            Text("Koleksi Item & Trofi Pribadi", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                    items(uiState.collectionItems, key = { it.id }) { item ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (item.isUnlocked) StudioCardElevated else DeepSpaceBg,
                            border = BorderStroke(1.dp, if (item.isUnlocked) IdolMagenta.copy(alpha = 0.5f) else StudioCardBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = if (item.isUnlocked) StarGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(item.name, style = MaterialTheme.typography.titleSmall)
                                        RarityPill(rarity = item.rarity)
                                    }
                                    Text(item.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    text = if (item.isUnlocked) "Hari ${item.unlockedAtDay}" else "Terkunci",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (item.isUnlocked) MintSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsDialog(
    uiState: GameUiState,
    hasPermission: Boolean,
    onToggleNotifications: (Boolean) -> Unit,
    onTriggerPushReminder: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var permissionGranted by remember { mutableStateOf(hasPermission) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionGranted = granted
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 640.dp),
            shape = RoundedCornerShape(24.dp),
            color = StudioSurface,
            border = BorderStroke(1.dp, StudioCardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Notifications, null, tint = NeonCyan)
                        Text("Pusat Notifikasi Push", style = MaterialTheme.typography.titleLarge)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Tutup")
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Notifikasi Otomatis (Jadwal, Event, Kru)", style = MaterialTheme.typography.bodySmall)
                    Switch(
                        checked = uiState.agency.notificationsEnabled,
                        onCheckedChange = onToggleNotifications
                    )
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !permissionGranted) {
                    Button(
                        onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                        colors = ButtonDefaults.buttonColors(containerColor = IdolMagenta),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        Text("Izinkan Notifikasi Push Sistem")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = { onTriggerPushReminder("JADWAL") },
                        border = BorderStroke(1.dp, NeonCyan),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("test_notif_jadwal")
                    ) {
                        Text("Uji Jadwal", style = MaterialTheme.typography.labelMedium, color = NeonCyan)
                    }
                    OutlinedButton(
                        onClick = { onTriggerPushReminder("EVENT") },
                        border = BorderStroke(1.dp, IdolMagenta),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("test_notif_event")
                    ) {
                        Text("Uji Event", style = MaterialTheme.typography.labelMedium, color = IdolMagenta)
                    }
                    OutlinedButton(
                        onClick = { onTriggerPushReminder("KRU") },
                        border = BorderStroke(1.dp, StarGold),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("test_notif_kru")
                    ) {
                        Text("Uji Kru", style = MaterialTheme.typography.labelMedium, color = StarGold)
                    }
                }

                Spacer(Modifier.height(10.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(uiState.notifications, key = { it.id }) { notif ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = StudioCardElevated,
                            border = BorderStroke(1.dp, StudioCardBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(notif.category, style = MaterialTheme.typography.labelMedium, color = NeonCyan)
                                    Text(notif.timeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(notif.title, style = MaterialTheme.typography.titleSmall)
                                Text(notif.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = StudioCardElevated
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, color = NeonCyan, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
