package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CpuDifficulty
import com.example.ui.theme.MonoTabularStyle
import kotlin.math.roundToInt

/**
 * Shared 1..10 Material 3 difficulty slider used across all game lobbies so players
 * can smoothly dial computer skill down or up.
 */
@Composable
fun CpuDifficultySlider(
  difficulty: CpuDifficulty,
  onSelectDifficulty: (CpuDifficulty) -> Unit,
  accentColor: Color,
  modifier: Modifier = Modifier,
  title: String = "CPU DIFFICULTY",
  labelColor: Color = Color(0xFF94A3B8),
  testTagPrefix: String = "cpu",
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = title,
        style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
        color = labelColor,
      )
      Box(
        modifier =
          Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(accentColor.copy(alpha = 0.20f))
            .border(1.dp, accentColor.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
      ) {
        Text(
          text = "LV ${difficulty.level}/10 · ${difficulty.displayName.uppercase()}",
          style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
          color = accentColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      IconButton(
        onClick = { onSelectDifficulty(CpuDifficulty.fromLevel(difficulty.level - 1)) },
        enabled = difficulty.level > 1,
        modifier =
          Modifier
            .minimumInteractiveComponentSize()
            .size(36.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.08f))
            .testTag("${testTagPrefix}_diff_minus"),
      ) {
        Icon(
          imageVector = Icons.Filled.Remove,
          contentDescription = "Decrease CPU difficulty",
          tint = if (difficulty.level > 1) Color.White else Color.White.copy(alpha = 0.35f),
          modifier = Modifier.size(18.dp),
        )
      }

      Slider(
        value = difficulty.level.toFloat(),
        onValueChange = { raw ->
          val next = CpuDifficulty.fromLevel(raw.roundToInt())
          if (next != difficulty) onSelectDifficulty(next)
        },
        valueRange = 1f..10f,
        steps = 8,
        colors =
          SliderDefaults.colors(
            thumbColor = accentColor,
            activeTrackColor = accentColor,
            inactiveTrackColor = Color.White.copy(alpha = 0.22f),
            activeTickColor = Color.Black.copy(alpha = 0.45f),
            inactiveTickColor = Color.White.copy(alpha = 0.45f),
          ),
        modifier =
          Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .testTag("${testTagPrefix}_difficulty_slider"),
      )

      IconButton(
        onClick = { onSelectDifficulty(CpuDifficulty.fromLevel(difficulty.level + 1)) },
        enabled = difficulty.level < 10,
        modifier =
          Modifier
            .minimumInteractiveComponentSize()
            .size(36.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.08f))
            .testTag("${testTagPrefix}_diff_plus"),
      ) {
        Icon(
          imageVector = Icons.Filled.Add,
          contentDescription = "Increase CPU difficulty",
          tint = if (difficulty.level < 10) Color.White else Color.White.copy(alpha = 0.35f),
          modifier = Modifier.size(18.dp),
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text("1 CASUAL", style = MonoTabularStyle.copy(fontSize = 9.sp), color = Color(0xFF94A3B8))
      Text("5 BALANCED", style = MonoTabularStyle.copy(fontSize = 9.sp), color = Color(0xFF94A3B8))
      Text("10 ACE", style = MonoTabularStyle.copy(fontSize = 9.sp), color = Color(0xFF94A3B8))
    }

    Text(
      text = difficulty.description,
      style = MaterialTheme.typography.bodySmall,
      color = Color(0xFFCBD5E1),
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
