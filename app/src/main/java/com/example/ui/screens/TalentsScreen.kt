package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Spa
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.TalentEntity
import com.example.ui.components.RarityPill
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
fun TalentsScreen(
    uiState: GameUiState,
    onSelectTalent: (String) -> Unit,
    onTrainTalent: (String) -> Unit,
    onRestTalent: (String) -> Unit,
    onSendFanReply: (String, String, String) -> Unit
) {
    val selectedTalent = uiState.selectedTalent ?: return
    val fanMessages = uiState.chats
        .filter { it.channel == "FAN_STREAM" && it.talentId == selectedTalent.id }
        .take(12)
        .reversed()
    var customReplyText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepSpaceBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Selectable Talent Roster Carousel
        item {
            SectionHeader(
                title = "Daftar Talent Agensi",
                subtitle = "${uiState.unlockedTalents.size}/${uiState.talents.size} Talent Terbuka (Buka lebih banyak lewat Gacha)"
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.talents, key = { it.id }) { talent ->
                    val isSelected = talent.id == selectedTalent.id
                    Card(
                        modifier = Modifier
                            .width(126.dp)
                            .alpha(if (talent.isUnlocked) 1f else 0.6f)
                            .clickable {
                                if (talent.isUnlocked) onSelectTalent(talent.id)
                            }
                            .testTag("talent_card_${talent.id}"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) StudioCardElevated else StudioSurface
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) NeonCyan else StudioCardBorder
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(contentAlignment = Alignment.BottomEnd) {
                                TalentAvatar(talent = talent, size = 54.dp)
                                if (!talent.isUnlocked) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = DeepSpaceBg
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Lock,
                                            contentDescription = "Terkunci",
                                            tint = StarGold,
                                            modifier = Modifier
                                                .padding(3.dp)
                                                .size(14.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = talent.name,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            RarityPill(rarity = talent.rarity)
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = if (talent.isUnlocked) "${formatNumberCompact(talent.subscribers)} Subs" else "Gacha",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (talent.isUnlocked) NeonCyan else StarGold
                            )
                        }
                    }
                }
            }
        }

        // 2. Talent Profile & Attributes
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = StudioSurface),
                border = BorderStroke(1.dp, StudioCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        TalentAvatar(talent = selectedTalent, size = 70.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(selectedTalent.name, style = MaterialTheme.typography.headlineSmall)
                                RarityPill(rarity = selectedTalent.rarity)
                            }
                            Text(
                                "${selectedTalent.title} • Lv.${selectedTalent.level} (Dupe +${selectedTalent.dupes})",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeonCyan
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                selectedTalent.bio,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    // Stamina & Mood
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Stamina: ${selectedTalent.stamina}/${selectedTalent.maxStamina}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MintSuccess
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { selectedTalent.stamina.toFloat() / selectedTalent.maxStamina },
                                color = MintSuccess,
                                trackColor = StudioCardElevated,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Mood: ${selectedTalent.mood}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = IdolMagenta
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { selectedTalent.mood / 100f },
                                color = IdolMagenta,
                                trackColor = StudioCardElevated,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    // 4 Attribute Bars
                    StatBarRow("Vokal", selectedTalent.voiceStat, NeonCyan)
                    StatBarRow("Gaming", selectedTalent.gamingStat, ElectricViolet)
                    StatBarRow("Karisma", selectedTalent.charismaStat, IdolMagenta)
                    StatBarRow("Varietas", selectedTalent.varietyStat, StarGold)

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onTrainTalent(selectedTalent.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSpaceBg),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("train_talent_btn")
                        ) {
                            Icon(Icons.Filled.FitnessCenter, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Latihan (${1200 * selectedTalent.level})", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { onRestTalent(selectedTalent.id) },
                            border = BorderStroke(1.dp, MintSuccess),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MintSuccess),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("rest_talent_btn")
                        ) {
                            Icon(Icons.Filled.Spa, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Spa (400)")
                        }
                    }
                }
            }
        }

        // 3. Popularity Stats & Trend Chart
        item {
            PopularityStatsCard(talent = selectedTalent)
        }

        // 4. Text-Based Fan Interaction Chat Simulation
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = StudioSurface),
                border = BorderStroke(1.dp, IdolMagenta.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Simulasi Interaksi Penggemar", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "Pilih respons teks untuk menaikkan Hype, Subs & Superchat",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = IdolMagenta.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "LIVE CHAT",
                                style = MaterialTheme.typography.labelMedium,
                                color = IdolMagenta,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    // Scrollable mini chat box
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = DeepSpaceBg,
                        border = BorderStroke(1.dp, StudioCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (fanMessages.isEmpty()) {
                                Text(
                                    "Kirim sapaan pembuka untuk memulai interaksi penggemar bersama ${selectedTalent.name}!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                fanMessages.takeLast(6).forEach { msg ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                when {
                                                    msg.superchatAmount > 0 -> StarGold.copy(alpha = 0.16f)
                                                    msg.isFromPlayer -> NeonCyan.copy(alpha = 0.14f)
                                                    else -> StudioCardElevated.copy(alpha = 0.7f)
                                                }
                                            )
                                            .padding(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "${msg.senderName} [${msg.senderBadge}]",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (msg.superchatAmount > 0) StarGold else if (msg.isFromPlayer) NeonCyan else IdolMagenta
                                            )
                                            if (msg.superchatAmount > 0) {
                                                Text(
                                                    text = "+${msg.superchatAmount} Koin",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = StarGold
                                                )
                                            }
                                        }
                                        Text(
                                            text = msg.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    // Quick Action Response Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickFanReplyChip(
                            label = "Q&A Fans",
                            onClick = {
                                onSendFanReply(
                                    selectedTalent.id,
                                    "Q&A",
                                    "Makasih semuanya sudah mampir! Ada pertanyaan seru buat aku hari ini?"
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                        QuickFanReplyChip(
                            label = "Nyanyi",
                            onClick = {
                                onSendFanReply(
                                    selectedTalent.id,
                                    "Nyanyi",
                                    "Yuk nyanyi bareng lagu pembuka konser kita malam ini~"
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                        QuickFanReplyChip(
                            label = "Hype Chat",
                            onClick = {
                                onSendFanReply(
                                    selectedTalent.id,
                                    "Hype",
                                    "Gas terus! Target kita hari ini tembus rekor penonton baru!"
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = customReplyText,
                            onValueChange = { customReplyText = it },
                            placeholder = { Text("Ketik balasan teks ke fans...") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("fan_reply_input")
                        )
                        IconButton(
                            onClick = {
                                if (customReplyText.isNotBlank()) {
                                    onSendFanReply(selectedTalent.id, "Custom", customReplyText.trim())
                                    customReplyText = ""
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(IdolMagenta)
                                .testTag("fan_reply_send_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Kirim Balasan", tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBarRow(label: String, value: Int, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(64.dp)
        )
        LinearProgressIndicator(
            progress = { (value / 100f).coerceIn(0f, 1f) },
            color = color,
            trackColor = StudioCardElevated,
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .clip(RoundedCornerShape(50))
        )
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.width(26.dp)
        )
    }
}

@Composable
private fun PopularityStatsCard(talent: TalentEntity) {
    val trendPoints = remember(talent.trendHistoryCsv) {
        talent.trendHistoryCsv.split(",").mapNotNull { it.toFloatOrNull() }.ifEmpty { listOf(1000f, 1200f) }
    }
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = StudioSurface),
        border = BorderStroke(1.dp, StudioCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Statistik Popularitas", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Subscriber", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatNumberCompact(talent.subscribers), style = MaterialTheme.typography.titleLarge, color = NeonCyan)
                }
                Column {
                    Text("Puncak Penonton", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${talent.peakCcv} CCV", style = MaterialTheme.typography.titleLarge, color = IdolMagenta)
                }
                Column {
                    Text("Total Pendapatan", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${formatNumberCompact(talent.totalRevenue)} Koin", style = MaterialTheme.typography.titleLarge, color = StarGold)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DeepSpaceBg)
                    .padding(10.dp)
            ) {
                val minVal = trendPoints.minOrNull() ?: 0f
                val maxVal = (trendPoints.maxOrNull() ?: 1f).coerceAtLeast(minVal + 1f)
                val stepX = if (trendPoints.size > 1) size.width / (trendPoints.size - 1) else size.width

                val path = Path()
                trendPoints.forEachIndexed { idx, v ->
                    val x = idx * stepX
                    val normY = (v - minVal) / (maxVal - minVal)
                    val y = size.height - (normY * size.height)
                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    drawCircle(
                        color = NeonCyan,
                        radius = 4.dp.toPx(),
                        center = Offset(x, y)
                    )
                }
                drawPath(
                    path = path,
                    brush = Brush.horizontalGradient(listOf(ElectricViolet, NeonCyan, IdolMagenta)),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
    }
}

@Composable
private fun QuickFanReplyChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = StudioCardElevated,
        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f))
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = NeonCyan)
        }
    }
}
