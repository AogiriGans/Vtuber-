package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.NotificationsActive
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.LeaderboardEntry
import com.example.data.local.SeedData
import com.example.ui.components.SectionHeader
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
fun SocialCrewScreen(
    uiState: GameUiState,
    selectedSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    onUpdateCrewStrategy: (String, String, Int, Int, Int) -> Unit,
    onClaimWeeklyChallenge: () -> Unit,
    onSendSocialChat: (String, String) -> Unit,
    onTriggerCrewPushNotification: () -> Unit
) {
    val subTabs = listOf("Kru & Strategi", "Chat Real-Time", "Leaderboard")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepSpaceBg)
    ) {
        TabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = StudioSurface,
            contentColor = NeonCyan
        ) {
            subTabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedSubTab == idx,
                    onClick = { onSelectSubTab(idx) },
                    modifier = Modifier.testTag("social_subtab_$idx"),
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }
                )
            }
        }

        when (selectedSubTab) {
            0 -> CrewManagementContent(
                uiState = uiState,
                onUpdateCrewStrategy = onUpdateCrewStrategy,
                onClaimWeeklyChallenge = onClaimWeeklyChallenge,
                onTriggerCrewPushNotification = onTriggerCrewPushNotification
            )
            1 -> RealTimeChatContent(
                uiState = uiState,
                onSendSocialChat = onSendSocialChat
            )
            else -> LeaderboardContent(uiState = uiState)
        }
    }
}

@Composable
private fun CrewManagementContent(
    uiState: GameUiState,
    onUpdateCrewStrategy: (String, String, Int, Int, Int) -> Unit,
    onClaimWeeklyChallenge: () -> Unit,
    onTriggerCrewPushNotification: () -> Unit
) {
    val agency = uiState.agency
    var selectedStrategy by remember(agency.crewStrategy) { mutableStateOf(agency.crewStrategy) }
    var promoSlider by remember(agency.crewAllocPromo) { mutableFloatStateOf(agency.crewAllocPromo.toFloat()) }
    var staminaSlider by remember(agency.crewAllocStamina) { mutableFloatStateOf(agency.crewAllocStamina.toFloat()) }
    val trainingShare = (100 - promoSlider.toInt() - staminaSlider.toInt()).coerceAtLeast(0)

    val strategies = listOf("Ekspansi Agresif", "Fokus Konten Kualitas", "Monetisasi Maksimal")
    val weeklyProgress = (agency.weeklyChallengeProgress.toFloat() / agency.weeklyChallengeTarget.coerceAtLeast(1)).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Weekly Crew Challenge & Auto Push Notification
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = StudioCardElevated),
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Tantangan Mingguan Kru", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "Kru ${agency.crewName} • Progres ${agency.weeklyChallengeProgress}/${agency.weeklyChallengeTarget} Aktivitas",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeonCyan
                            )
                        }
                        IconButton(onClick = onTriggerCrewPushNotification) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = "Notifikasi Kru", tint = StarGold)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { weeklyProgress },
                        color = MintSuccess,
                        trackColor = StudioSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Hadiah: 300 Gems + 6.000 Koin + Trofi Kru",
                            style = MaterialTheme.typography.labelSmall,
                            color = StarGold
                        )
                        Button(
                            onClick = onClaimWeeklyChallenge,
                            enabled = agency.weeklyChallengeProgress >= agency.weeklyChallengeTarget && !agency.weeklyChallengeClaimed,
                            colors = ButtonDefaults.buttonColors(containerColor = MintSuccess, contentColor = DeepSpaceBg),
                            modifier = Modifier.testTag("claim_weekly_crew_btn")
                        ) {
                            Text(if (agency.weeklyChallengeClaimed) "Diklaim" else "Klaim", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 2. Crew Strategy & Resource Allocation
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = StudioSurface),
                border = BorderStroke(1.dp, StudioCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Strategi & Pembagian Sumber Daya Kru", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        strategies.forEach { strat ->
                            val active = strat == selectedStrategy
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedStrategy = strat },
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) IdolMagenta.copy(alpha = 0.22f) else StudioCardElevated,
                                border = BorderStroke(1.dp, if (active) IdolMagenta else StudioCardBorder)
                            ) {
                                Text(
                                    text = strat,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) IdolMagenta else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Text("Alokasi Promo Viral: ${promoSlider.toInt()}%", style = MaterialTheme.typography.labelMedium, color = NeonCyan)
                    Slider(
                        value = promoSlider,
                        onValueChange = { newVal ->
                            val clamped = newVal.coerceIn(10f, 80f)
                            promoSlider = clamped
                            if (clamped + staminaSlider > 95f) {
                                staminaSlider = 95f - clamped
                            }
                        },
                        valueRange = 10f..80f,
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                    )

                    Text("Alokasi Pemulihan Stamina: ${staminaSlider.toInt()}%", style = MaterialTheme.typography.labelMedium, color = MintSuccess)
                    Slider(
                        value = staminaSlider,
                        onValueChange = { newVal ->
                            val maxStam = (95f - promoSlider).coerceAtLeast(5f)
                            staminaSlider = newVal.coerceIn(5f, maxStam)
                        },
                        valueRange = 5f..80f,
                        colors = SliderDefaults.colors(thumbColor = MintSuccess, activeTrackColor = MintSuccess)
                    )

                    Text(
                        "Alokasi Kit Latihan Talent: $trainingShare% (Otomatis)",
                        style = MaterialTheme.typography.labelMedium,
                        color = StarGold
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            onUpdateCrewStrategy(
                                agency.crewName,
                                selectedStrategy,
                                promoSlider.toInt(),
                                staminaSlider.toInt(),
                                trainingShare
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSpaceBg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_crew_strategy_btn")
                    ) {
                        Text("Terapkan Strategi Kru", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 3. Crew Members
        item {
            SectionHeader(
                title = "Anggota Tim Kru",
                subtitle = "Spesialis yang mendukung operasional dan pembagian sumber daya"
            )
        }

        items(uiState.crewMembers, key = { it.id }) { member ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = StudioSurface),
                border = BorderStroke(1.dp, StudioCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(ElectricViolet.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Groups, null, tint = NeonCyan)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${member.name} • ${member.role}", style = MaterialTheme.typography.titleSmall)
                        Text(member.specialty, style = MaterialTheme.typography.bodySmall, color = MintSuccess)
                        Text(
                            "Sumber Daya: ${member.allocatedResource} • Daya ${member.powerScore}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RealTimeChatContent(
    uiState: GameUiState,
    onSendSocialChat: (String, String) -> Unit
) {
    var activeChannel by remember { mutableStateOf("GLOBAL_LOUNGE") }
    var messageInput by remember { mutableStateOf("") }
    val messages = uiState.chats
        .filter { it.channel == activeChannel }
        .take(30)
        .reversed()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { activeChannel = "GLOBAL_LOUNGE" },
                border = BorderStroke(1.dp, if (activeChannel == "GLOBAL_LOUNGE") NeonCyan else StudioCardBorder),
                modifier = Modifier.weight(1f)
            ) {
                Text("Global Lounge", color = if (activeChannel == "GLOBAL_LOUNGE") NeonCyan else MaterialTheme.colorScheme.onSurfaceVariant)
            }
            OutlinedButton(
                onClick = { activeChannel = "CREW_CHAT" },
                border = BorderStroke(1.dp, if (activeChannel == "CREW_CHAT") IdolMagenta else StudioCardBorder),
                modifier = Modifier.weight(1f)
            ) {
                Text("Chat Kru", color = if (activeChannel == "CREW_CHAT") IdolMagenta else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Text(
            text = "Simulasi Chat Real-Time Offline • Pemain & anggota kru merespons langsung",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(StudioSurface)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (msg.isFromPlayer) Alignment.End else Alignment.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (msg.isFromPlayer) NeonCyan.copy(alpha = 0.16f) else StudioCardElevated,
                        border = BorderStroke(1.dp, if (msg.isFromPlayer) NeonCyan.copy(alpha = 0.5f) else StudioCardBorder)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = msg.senderName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (msg.isFromPlayer) NeonCyan else IdolMagenta
                                )
                                Text(
                                    text = "[${msg.senderBadge}] • ${msg.timeLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(msg.message, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = messageInput,
                onValueChange = { messageInput = it },
                placeholder = { Text("Tulis pesan ke pemain / kru...") },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("social_chat_input")
            )
            IconButton(
                onClick = {
                    if (messageInput.isNotBlank()) {
                        onSendSocialChat(activeChannel, messageInput)
                        messageInput = ""
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(NeonCyan)
                    .testTag("social_chat_send_btn")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Kirim Pesan", tint = DeepSpaceBg)
            }
        }
    }
}

@Composable
private fun LeaderboardContent(uiState: GameUiState) {
    var mode by remember { mutableIntStateOf(0) } // 0 = Top Agensi, 1 = Top Kru
    val agency = uiState.agency

    val agencyScore = uiState.totalSubscribers + (agency.reputationExp * 15L) + (agency.coins / 10L)
    val agencyEntries = remember(agencyScore, agency.agencyName, uiState.unlockedTalents.size) {
        val raw = SeedData.simulatedRivalAgencies.map {
            LeaderboardEntry(0, it.first, it.second, it.third, false)
        } + LeaderboardEntry(
            0,
            agency.agencyName,
            "${uiState.unlockedTalents.size} Talent • ${SeedData.careerRankFor(agency.reputationExp).title}",
            agencyScore,
            true
        )
        raw.sortedByDescending { it.score }.mapIndexed { idx, e -> e.copy(rank = idx + 1) }
    }

    val crewScore = agencyScore + (agency.weeklyChallengeProgress * 12000L) + (uiState.crewMembers.sumOf { it.powerScore } * 200L)
    val crewEntries = remember(crewScore, agency.crewName, agency.crewStrategy) {
        val raw = SeedData.simulatedRivalCrews.map {
            LeaderboardEntry(0, it.first, it.second, it.third, false)
        } + LeaderboardEntry(
            0,
            agency.crewName,
            "Strategi: ${agency.crewStrategy} • Kru Anda",
            crewScore,
            true
        )
        raw.sortedByDescending { it.score }.mapIndexed { idx, e -> e.copy(rank = idx + 1) }
    }

    val displayed = if (mode == 0) agencyEntries else crewEntries

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { mode = 0 },
                    border = BorderStroke(1.dp, if (mode == 0) StarGold else StudioCardBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Top Agensi Global", color = if (mode == 0) StarGold else MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OutlinedButton(
                    onClick = { mode = 1 },
                    border = BorderStroke(1.dp, if (mode == 1) NeonCyan else StudioCardBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Top Kru Global", color = if (mode == 1) NeonCyan else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        items(displayed, key = { "${mode}_${it.name}" }) { entry ->
            val rankColor = when (entry.rank) {
                1 -> StarGold
                2 -> Color(0xFFE2E8F0)
                3 -> Color(0xFFF59E0B)
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (entry.isPlayer) NeonCyan.copy(alpha = 0.14f) else StudioSurface
                ),
                border = BorderStroke(
                    width = if (entry.isPlayer) 2.dp else 1.dp,
                    color = if (entry.isPlayer) NeonCyan else StudioCardBorder
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(rankColor.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (entry.rank <= 3) {
                            Icon(Icons.Filled.EmojiEvents, null, tint = rankColor, modifier = Modifier.size(20.dp))
                        } else {
                            Text("#${entry.rank}", style = MaterialTheme.typography.titleSmall, color = rankColor)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (entry.isPlayer) "${entry.name} (Anda)" else entry.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (entry.isPlayer) NeonCyan else MaterialTheme.colorScheme.onBackground
                        )
                        Text(entry.subLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        text = formatNumberCompact(entry.score),
                        style = MaterialTheme.typography.titleMedium,
                        color = StarGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
