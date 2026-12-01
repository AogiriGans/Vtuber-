package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SeedData
import com.example.ui.components.SectionHeader
import com.example.ui.components.TalentAvatar
import com.example.ui.components.formatNumberCompact
import com.example.ui.theme.DeepSpaceBg
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.IdolMagenta
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StarGold
import com.example.ui.theme.StudioCardBorder
import com.example.ui.theme.StudioCardElevated
import com.example.ui.theme.StudioSurface
import com.example.ui.viewmodel.GameUiState

@Composable
fun DashboardScreen(
    uiState: GameUiState,
    onNavigateTab: (String) -> Unit,
    onNavigateAgencySubTab: (Int) -> Unit,
    onNavigateSocialSubTab: (Int) -> Unit,
    onOpenProfile: () -> Unit,
    onClaimEventReward: () -> Unit
) {
    val agency = uiState.agency
    val careerInfo = SeedData.careerRankFor(agency.reputationExp)
    val expRange = (careerInfo.nextExp - careerInfo.minExp).coerceAtLeast(1)
    val expProgress = ((agency.reputationExp - careerInfo.minExp).toFloat() / expRange).coerceIn(0f, 1f)
    val activeSchedules = uiState.schedules.filter { it.isActive }
    val activeCollabs = uiState.brandCollabs.filter { it.status == "ACTIVE" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepSpaceBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Hero Agency Stage Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, StudioCardBorder),
                colors = CardDefaults.cardColors(containerColor = StudioSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_agency_stage_banner),
                        contentDescription = "Panggung Agensi VStar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(172.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(172.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        DeepSpaceBg.copy(alpha = 0.25f),
                                        DeepSpaceBg.copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MintSuccess.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, MintSuccess.copy(alpha = 0.6f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.OfflineBolt,
                                        contentDescription = null,
                                        tint = MintSuccess,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Mode Offline • ${agency.speedMultiplier}x",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MintSuccess
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = StarGold.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, StarGold.copy(alpha = 0.65f))
                            ) {
                                Text(
                                    text = "Lv.${careerInfo.level} ${careerInfo.title}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = StarGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(34.dp))
                        Text(
                            text = agency.agencyName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Text(
                            text = "${agency.producerName} • ${uiState.unlockedTalents.size} Talent Aktif • ${formatNumberCompact(uiState.totalSubscribers)} Total Subs",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { expProgress },
                            color = NeonCyan,
                            trackColor = StudioCardElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Reputasi Karier: ${agency.reputationExp} / ${careerInfo.nextExp} EXP (+${careerInfo.passiveBonusPercent}% Bonus Pasif)",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan
                        )
                    }
                }
            }
        }

        // 2. KPI Metrics Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    label = "Total Penggemar",
                    value = formatNumberCompact(uiState.totalSubscribers),
                    accent = NeonCyan,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "Laba Bersih/Hari",
                    value = "+${formatNumberCompact((agency.lastDailyRevenue - agency.lastDailyExpense).coerceAtLeast(0L))}",
                    accent = MintSuccess,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "Total Stream",
                    value = agency.totalStreams.toString(),
                    accent = IdolMagenta,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 3. Seasonal Event Card
        item {
            val nextTarget = (agency.eventMissionClaimedTier + 1) * 150
            val eventProgress = (agency.eventTokens.toFloat() / nextTarget).coerceIn(0f, 1f)
            Card(
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, IdolMagenta.copy(alpha = 0.55f)),
                colors = CardDefaults.cardColors(containerColor = StudioCardElevated),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(104.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_gacha_winter_event),
                            contentDescription = "Banner Event Musim Dingin",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            DeepSpaceBg.copy(alpha = 0.88f),
                                            DeepSpaceBg.copy(alpha = 0.3f)
                                        )
                                    )
                                )
                                .padding(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.Center) {
                                Text(
                                    text = "EVENT MUSIMAN TERBATAS",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = StarGold
                                )
                                Text(
                                    text = "Festival Bintang Musim Dingin",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = "Token Event: ${agency.eventTokens} / $nextTarget",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonCyan
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            LinearProgressIndicator(
                                progress = { eventProgress },
                                color = IdolMagenta,
                                trackColor = StudioSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Hadiah Tingkat ${agency.eventMissionClaimedTier + 1}: 250 Gems & 4.500 Koin",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = onClaimEventReward,
                            enabled = agency.eventTokens >= nextTarget,
                            colors = ButtonDefaults.buttonColors(containerColor = IdolMagenta),
                            modifier = Modifier.testTag("claim_seasonal_event_btn")
                        ) {
                            Text("Klaim", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 4. Quick Access Hub Grid
        item {
            SectionHeader(
                title = "Pusat Kendali Agensi",
                subtitle = "Akses cepat ke seluruh modul bisnis & hiburan"
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = "Audisi Gacha",
                        subtitle = "Pity ${agency.gachaPityCounter}/30",
                        icon = Icons.Filled.AutoAwesome,
                        accent = IdolMagenta,
                        testTag = "quick_gacha_btn",
                        onClick = { onNavigateAgencySubTab(0) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        title = "Collab Merek",
                        subtitle = "${activeCollabs.size} Aktif",
                        icon = Icons.Filled.Handshake,
                        accent = StarGold,
                        testTag = "quick_collab_btn",
                        onClick = { onNavigateAgencySubTab(1) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = "Kru & Strategi",
                        subtitle = agency.crewName,
                        icon = Icons.Filled.Groups,
                        accent = NeonCyan,
                        testTag = "quick_crew_btn",
                        onClick = { onNavigateSocialSubTab(0) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        title = "Leaderboard",
                        subtitle = "Global & Kru",
                        icon = Icons.Filled.EmojiEvents,
                        accent = MintSuccess,
                        testTag = "quick_leaderboard_btn",
                        onClick = { onNavigateSocialSubTab(2) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = "Ekonomi Studio",
                        subtitle = "Upgrade Fasilitas",
                        icon = Icons.Filled.Storefront,
                        accent = ElectricViolet,
                        testTag = "quick_economy_btn",
                        onClick = { onNavigateAgencySubTab(2) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        title = "Profil & Koleksi",
                        subtitle = "${uiState.collectionItems.count { it.isUnlocked }} Item",
                        icon = Icons.Filled.Person,
                        accent = NeonCyan,
                        testTag = "quick_profile_btn",
                        onClick = onOpenProfile,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 5. Active Operations Monitor
        item {
            SectionHeader(
                title = "Aktivitas Berlangsung",
                subtitle = "Dipercepat otomatis pada mode 1x, 2x, atau 5x",
                trailing = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = StudioCardElevated,
                        modifier = Modifier
                            .clickable { onNavigateTab("schedule") }
                            .padding(2.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.CalendarMonth, null, tint = NeonCyan, modifier = Modifier.size(14.dp))
                            Text("Kelola Jadwal", style = MaterialTheme.typography.labelMedium, color = NeonCyan)
                        }
                    }
                }
            )
            Spacer(modifier = Modifier.height(6.dp))
            if (activeSchedules.isEmpty() && activeCollabs.isEmpty()) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = StudioSurface),
                    border = BorderStroke(1.dp, StudioCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Belum ada jadwal aktif", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Buka tab Jadwal atau Collab Merek untuk mulai menghasilkan Koin & Subscriber!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    activeSchedules.forEach { task ->
                        val talent = uiState.talents.find { it.id == task.talentId }
                        val progress = 1f - (task.remainingSeconds.toFloat() / task.durationSeconds.coerceAtLeast(1))
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = StudioSurface),
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (talent != null) {
                                    TalentAvatar(talent = talent, size = 44.dp)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${task.slotLabel} • ${task.title}",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "${talent?.name ?: "Talent"} • Sisa ${task.remainingSeconds}d",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonCyan
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    LinearProgressIndicator(
                                        progress = { progress.coerceIn(0f, 1f) },
                                        color = NeonCyan,
                                        trackColor = StudioCardElevated,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(50))
                                    )
                                }
                            }
                        }
                    }
                    activeCollabs.forEach { collab ->
                        val progress = 1f - (collab.remainingSeconds.toFloat() / collab.durationSeconds.coerceAtLeast(1))
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = StudioSurface),
                            border = BorderStroke(1.dp, StarGold.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Collab: ${collab.brandName}", style = MaterialTheme.typography.titleSmall, color = StarGold)
                                    Text("Sisa ${collab.remainingSeconds}d", style = MaterialTheme.typography.labelSmall, color = StarGold)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { progress.coerceIn(0f, 1f) },
                                    color = StarGold,
                                    trackColor = StudioCardElevated,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50))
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
private fun MetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = StudioSurface),
        border = BorderStroke(1.dp, StudioCardBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = StudioSurface),
        border = BorderStroke(1.dp, StudioCardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}
