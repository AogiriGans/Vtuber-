package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TalentEntity
import com.example.ui.theme.IdolMagenta
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.RarityR
import com.example.ui.theme.RaritySR
import com.example.ui.theme.RaritySSR
import com.example.ui.theme.RarityUR
import com.example.ui.theme.StarGold
import com.example.ui.theme.StudioCardBorder
import com.example.ui.theme.StudioCardElevated

fun rarityColor(rarity: String): Color = when (rarity) {
    "UR" -> RarityUR
    "SSR" -> RaritySSR
    "SR" -> RaritySR
    else -> RarityR
}

fun formatNumberCompact(value: Long): String {
    return when {
        value >= 1_000_000L -> String.format("%.1fM", value / 1_000_000.0)
        value >= 1_000L -> String.format("%.1fK", value / 1_000.0)
        else -> value.toString()
    }
}

fun formatGameClock(day: Int, minuteOfDay: Int): String {
    val hh = (minuteOfDay / 60).toString().padStart(2, '0')
    val mm = (minuteOfDay % 60).toString().padStart(2, '0')
    return "Hari $day • $hh:$mm"
}

@Composable
fun RarityPill(rarity: String, modifier: Modifier = Modifier) {
    val color = rarityColor(rarity)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = if (rarity == "UR" || rarity == "SSR") Icons.Filled.AutoAwesome else Icons.Filled.Star,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = rarity,
                style = MaterialTheme.typography.labelMedium,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun TalentAvatar(
    talent: TalentEntity,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val accent = Color(talent.accentHex)
    val borderColor = rarityColor(talent.rarity)

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(accent.copy(alpha = 0.35f), StudioCardElevated)
                )
            )
            .border(2.dp, borderColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        when (talent.portraitKey) {
            "kiana" -> Image(
                painter = painterResource(id = R.drawable.img_talent_kiana),
                contentDescription = talent.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            "sora" -> Image(
                painter = painterResource(id = R.drawable.img_talent_sora),
                contentDescription = talent.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            else -> {
                Text(
                    text = talent.name.take(2).uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun SpeedSelectorPill(
    currentSpeed: Int,
    onSelectSpeed: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val speeds = listOf(1, 2, 5)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = StudioCardElevated,
        border = BorderStroke(1.dp, StudioCardBorder)
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            speeds.forEach { spd ->
                val selected = currentSpeed == spd
                val bg = when {
                    selected && spd == 5 -> IdolMagenta
                    selected && spd == 2 -> StarGold
                    selected -> NeonCyan
                    else -> Color.Transparent
                }
                val fg = if (selected) Color(0xFF0B081A) else MaterialTheme.colorScheme.onSurfaceVariant

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(bg)
                        .clickable { onSelectSpeed(spd) }
                        .testTag("speed_btn_${spd}x")
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${spd}x",
                        style = MaterialTheme.typography.labelSmall,
                        color = fg,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}
