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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SeedData
import com.example.data.repository.GachaPullOutcome
import com.example.ui.components.RarityPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.TalentAvatar
import com.example.ui.components.formatNumberCompact
import com.example.ui.components.rarityColor
import com.example.ui.theme.DeepSpaceBg
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.IdolMagenta
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.RoseError
import com.example.ui.theme.StarGold
import com.example.ui.theme.StudioCardBorder
import com.example.ui.theme.StudioCardElevated
import com.example.ui.theme.StudioSurface
import com.example.ui.viewmodel.GameUiState

@Composable
fun AgencyHubScreen(
    uiState: GameUiState,
    selectedSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    onGachaPull: (Int) -> Unit,
    onDismissGacha: () -> Unit,
    onStartCollab: (String, String) -> Unit,
    onUpgradeFacility: (String) -> Unit
) {
    val subTabs = listOf("Audisi Gacha", "Collab Merek", "Ekonomi & Studio")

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
                    modifier = Modifier.testTag("agency_subtab_$idx"),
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
            0 -> GachaContent(uiState = uiState, onGachaPull = onGachaPull)
            1 -> BrandCollabContent(uiState = uiState, onStartCollab = onStartCollab)
            else -> EconomyStudioContent(uiState = uiState, onUpgradeFacility = onUpgradeFacility)
        }
    }

    if (uiState.gachaOutcomes != null) {
        GachaResultDialog(
            outcomes = uiState.gachaOutcomes,
            onDismiss = onDismissGacha
        )
    }
}

@Composable
private fun GachaContent(
    uiState: GameUiState,
    onGachaPull: (Int) -> Unit
) {
    val agency = uiState.agency
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, IdolMagenta.copy(alpha = 0.65f)),
                colors = CardDefaults.cardColors(containerColor = StudioSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_gacha_winter_event),
                            contentDescription = "Banner Audisi Musim Dingin",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, DeepSpaceBg.copy(alpha = 0.94f))
                                    )
                                )
                                .padding(16.dp),
                            contentAlignment = Alignment.BottomStart
                        ) {
                            Column {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = IdolMagenta.copy(alpha = 0.25f),
                                    border = BorderStroke(1.dp, IdolMagenta)
                                ) {
                                    Text(
                                        text = "RATE UP SPESIAL • UR CELESTE ASTRAL",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = IdolMagenta,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Audisi Bintang Cyber Idol",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White
                                )
                                Text(
                                    text = "Pity Terjamin SSR/UR: ${agency.gachaPityCounter} / 30 • Total Tarikan: ${agency.gachaPullCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StarGold
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.padding(16.dp)) {
                        LinearProgressIndicator(
                            progress = { (agency.gachaPityCounter / 30f).coerceIn(0f, 1f) },
                            color = StarGold,
                            trackColor = StudioCardElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Peluang: UR/SSR 4% • SR 20% • R 76%. Talent duplikat otomatis menambah Star-Up Stats & Refund Gems!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onGachaPull(1) },
                                border = BorderStroke(1.dp, NeonCyan),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("gacha_pull_1x")
                            ) {
                                Text("Audisi 1x (150 Gems)", color = NeonCyan, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { onGachaPull(10) },
                                colors = ButtonDefaults.buttonColors(containerColor = IdolMagenta),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("gacha_pull_10x")
                            ) {
                                Icon(Icons.Filled.AutoAwesome, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("10x (1.400 Gems)", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Katalog Talent Audisi",
                subtitle = "Karakter langka yang dapat direkrut ke agensi Anda"
            )
        }

        items(uiState.talents, key = { it.id }) { talent ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = StudioSurface),
                border = BorderStroke(1.dp, if (talent.isUnlocked) rarityColor(talent.rarity).copy(alpha = 0.5f) else StudioCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TalentAvatar(talent = talent, size = 50.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(talent.name, style = MaterialTheme.typography.titleSmall)
                            RarityPill(rarity = talent.rarity)
                        }
                        Text(
                            text = "${talent.archetype} • Vokal ${talent.voiceStat} • Gaming ${talent.gamingStat}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (talent.isUnlocked) MintSuccess.copy(alpha = 0.16f) else StudioCardElevated
                    ) {
                        Text(
                            text = if (talent.isUnlocked) "Dimiliki" else "Belum",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (talent.isUnlocked) MintSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BrandCollabContent(
    uiState: GameUiState,
    onStartCollab: (String, String) -> Unit
) {
    val unlocked = uiState.unlockedTalents
    var selectedTalentId by remember(unlocked) {
        mutableStateOf(uiState.selectedTalent?.id ?: unlocked.firstOrNull()?.id.orEmpty())
    }
    val chosenTalent = unlocked.find { it.id == selectedTalentId }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Collab Produk Ternama",
                subtitle = "Monetisasi agensi lewat kontrak pemasaran eksklusif bersama brand populer"
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(unlocked, key = { it.id }) { talent ->
                    val active = talent.id == selectedTalentId
                    Surface(
                        modifier = Modifier.clickable { selectedTalentId = talent.id },
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) StarGold.copy(alpha = 0.18f) else StudioSurface,
                        border = BorderStroke(1.dp, if (active) StarGold else StudioCardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TalentAvatar(talent = talent, size = 32.dp)
                            Column {
                                Text(talent.name, style = MaterialTheme.typography.labelLarge)
                                Text(
                                    "${formatNumberCompact(talent.subscribers)} Subs",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonCyan
                                )
                            }
                        }
                    }
                }
            }
        }

        items(uiState.brandCollabs, key = { it.id }) { collab ->
            val meetsSubs = (chosenTalent?.subscribers ?: 0L) >= collab.minSubsRequired
            val progress = 1f - (collab.remainingSeconds.toFloat() / collab.durationSeconds.coerceAtLeast(1))

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = StudioSurface),
                border = BorderStroke(
                    1.dp,
                    when (collab.status) {
                        "ACTIVE" -> StarGold
                        "COMPLETED" -> MintSuccess.copy(alpha = 0.5f)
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Handshake, null, tint = StarGold, modifier = Modifier.size(20.dp))
                            Text(collab.brandName, style = MaterialTheme.typography.titleMedium, color = StarGold)
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = StudioCardElevated
                        ) {
                            Text(
                                text = collab.category,
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonCyan,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(collab.productTitle, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = collab.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Syarat: Min. ${formatNumberCompact(collab.minSubsRequired)} Subs • Imbalan: +${collab.rewardCoins} Koin, +${collab.rewardGems} Gems, +${collab.rewardSubs} Subs",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (meetsSubs) MintSuccess else RoseError
                    )

                    Spacer(Modifier.height(10.dp))
                    when (collab.status) {
                        "ACTIVE" -> {
                            Text(
                                "Kampanye berjalan (${collab.remainingSeconds}d lagi)",
                                style = MaterialTheme.typography.labelSmall,
                                color = StarGold
                            )
                            Spacer(Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { progress.coerceIn(0f, 1f) },
                                color = StarGold,
                                trackColor = StudioCardElevated,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }
                        "COMPLETED" -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.CheckCircle, null, tint = MintSuccess, modifier = Modifier.size(18.dp))
                                Text("Kontrak Selesai & Royalti Dibayar", style = MaterialTheme.typography.labelLarge, color = MintSuccess)
                            }
                        }
                        else -> {
                            Button(
                                onClick = { onStartCollab(collab.id, selectedTalentId) },
                                enabled = meetsSubs,
                                colors = ButtonDefaults.buttonColors(containerColor = StarGold, contentColor = DeepSpaceBg),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("start_collab_${collab.id}")
                            ) {
                                Text(
                                    text = if (meetsSubs) "Tandatangani Kontrak (${chosenTalent?.name ?: ""})" else "Subscriber Talent Belum Cukup",
                                    fontWeight = FontWeight.Bold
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
private fun EconomyStudioContent(
    uiState: GameUiState,
    onUpgradeFacility: (String) -> Unit
) {
    val agency = uiState.agency
    val careerInfo = SeedData.careerRankFor(agency.reputationExp)
    val netProfit = agency.lastDailyRevenue - agency.lastDailyExpense

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = StudioSurface),
                border = BorderStroke(1.dp, StudioCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Laporan Ekonomi Bisnis Agensi", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Pemasukan/Hari", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("+${agency.lastDailyRevenue} Koin", style = MaterialTheme.typography.titleMedium, color = MintSuccess)
                        }
                        Column {
                            Text("Biaya Studio/Hari", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("-${agency.lastDailyExpense} Koin", style = MaterialTheme.typography.titleMedium, color = RoseError)
                        }
                        Column {
                            Text("Laba Bersih", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = "${if (netProfit >= 0) "+" else ""}$netProfit Koin",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (netProfit >= 0) NeonCyan else RoseError
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Bonus Karier ${careerInfo.title}: +${careerInfo.passiveBonusPercent}% pendapatan pasif • Total Superchat: ${agency.totalSuperchats} Koin",
                        style = MaterialTheme.typography.bodySmall,
                        color = StarGold
                    )
                }
            }
        }

        item {
            SectionHeader(
                title = "Upgrade Fasilitas Studio",
                subtitle = "Investasikan laba bisnis untuk melipatgandakan penghasilan agensi"
            )
        }

        item {
            FacilityUpgradeCard(
                title = "Mikrofon Studio Kondenser",
                level = agency.studioMicLevel,
                effectDesc = "+15% Koin dari setiap Jadwal Harian per level",
                icon = Icons.Filled.Mic,
                accent = NeonCyan,
                testTag = "upgrade_mic_btn",
                onUpgrade = { onUpgradeFacility("MIC") }
            )
        }
        item {
            FacilityUpgradeCard(
                title = "Panggung MoCap 3D Hologram",
                level = agency.studioStageLevel,
                effectDesc = "+15% Pemasukan Harian & +20 Bonus Subs per Interaksi Live",
                icon = Icons.Filled.Videocam,
                accent = IdolMagenta,
                testTag = "upgrade_stage_btn",
                onUpgrade = { onUpgradeFacility("STAGE") }
            )
        }
        item {
            FacilityUpgradeCard(
                title = "Tim Pemasaran & Klip Viral",
                level = agency.studioMarketingLevel,
                effectDesc = "+18% Pembayaran Kontrak Collab Merek & +12% AdSense Harian",
                icon = Icons.Filled.RocketLaunch,
                accent = ElectricViolet,
                testTag = "upgrade_marketing_btn",
                onUpgrade = { onUpgradeFacility("MARKETING") }
            )
        }
    }
}

@Composable
private fun FacilityUpgradeCard(
    title: String,
    level: Int,
    effectDesc: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    onUpgrade: () -> Unit
) {
    val cost = 2500L * level * level
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = StudioSurface),
        border = BorderStroke(1.dp, StudioCardBorder),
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
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = accent, modifier = Modifier.size(26.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("$title (Lv.$level)", style = MaterialTheme.typography.titleSmall)
                Text(effectDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(
                onClick = onUpgrade,
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = DeepSpaceBg),
                modifier = Modifier.testTag(testTag)
            ) {
                Icon(Icons.Filled.Upgrade, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(formatNumberCompact(cost), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun GachaResultDialog(
    outcomes: List<GachaPullOutcome>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioSurface,
        titleContentColor = NeonCyan,
        title = {
            Text(
                text = "Hasil Audisi Gacha (${outcomes.size}x)",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier.height(300.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(outcomes) { outcome ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = StudioCardElevated,
                        border = BorderStroke(1.dp, rarityColor(outcome.talent.rarity))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TalentAvatar(talent = outcome.talent, size = 42.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(outcome.talent.name, style = MaterialTheme.typography.titleSmall)
                                    RarityPill(rarity = outcome.talent.rarity)
                                }
                                Text(
                                    text = if (outcome.isNew) "BARU! Bergabung ke Agensi" else "Duplikat Star-Up (+Stats & Gems)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (outcome.isNew) MintSuccess else StarGold
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSpaceBg)
            ) {
                Text("Mantap!", fontWeight = FontWeight.Bold)
            }
        }
    )
}
