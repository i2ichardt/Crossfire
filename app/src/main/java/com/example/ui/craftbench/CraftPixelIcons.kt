package com.example.ui.craftbench

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.craftbench.CraftIconKind
import com.example.craftbench.CraftMaterial

@Composable
fun CraftMaterialIcon(
  material: CraftMaterial,
  modifier: Modifier = Modifier,
  alpha: Float = 1f,
) {
  Canvas(modifier = modifier) {
    drawCraftMaterial(material, alpha)
  }
}

@Composable
fun CraftedItemIcon(
  kind: CraftIconKind,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    drawCraftedItem(kind)
  }
}

private fun DrawScope.px(
  col: Int,
  row: Int,
  wCols: Int = 1,
  hRows: Int = 1,
  color: Color,
  grid: Int = 8,
) {
  val cw = size.width / grid
  val ch = size.height / grid
  drawRect(
    color = color,
    topLeft = Offset(col * cw, row * ch),
    size = Size(wCols * cw + 0.6f, hRows * ch + 0.6f),
  )
}

internal fun DrawScope.drawCraftMaterial(material: CraftMaterial, alpha: Float = 1f) {
  fun c(hex: Long) = Color(hex).copy(alpha = alpha)
  when (material) {
    CraftMaterial.PLANK -> {
      px(1, 1, 6, 6, c(0xFFC28E4E))
      px(1, 1, 6, 1, c(0xFFD9A663))
      px(1, 3, 6, 1, c(0xFF9C6B32))
      px(1, 5, 6, 1, c(0xFF9C6B32))
      px(4, 1, 1, 2, c(0xFF8C5D28))
      px(2, 4, 1, 2, c(0xFF8C5D28))
      px(1, 6, 6, 1, c(0xFF7B4F20))
    }
    CraftMaterial.STICK -> {
      for (i in 1..6) {
        px(7 - i, i, 1, 1, c(0xFF784E24))
        if (i < 6) px(6 - i, i, 1, 1, c(0xFFB58045))
      }
    }
    CraftMaterial.COBBLE -> {
      px(1, 1, 6, 6, c(0xFF7F7F7F))
      px(1, 1, 3, 2, c(0xFFA3A3A3))
      px(4, 2, 3, 2, c(0xFF919191))
      px(2, 4, 3, 2, c(0xFF636363))
      px(5, 4, 2, 3, c(0xFF9E9E9E))
      px(1, 5, 2, 2, c(0xFF525252))
    }
    CraftMaterial.IRON -> {
      px(1, 3, 6, 3, c(0xFFD4D4D8))
      px(2, 2, 5, 1, c(0xFFF4F4F5))
      px(1, 5, 6, 1, c(0xFF9CA3AF))
      px(2, 3, 2, 1, c(0xFFFFFFFF))
    }
    CraftMaterial.DIAMOND -> {
      px(3, 1, 2, 1, c(0xFF67E8F9))
      px(2, 2, 4, 4, c(0xFF22D3EE))
      px(1, 3, 6, 2, c(0xFF06B6D4))
      px(3, 6, 2, 1, c(0xFF0891B2))
      px(2, 2, 2, 2, c(0xFFCFFAFE))
    }
    CraftMaterial.COAL -> {
      px(2, 1, 4, 6, c(0xFF27272A))
      px(1, 2, 6, 4, c(0xFF18181B))
      px(2, 2, 2, 1, c(0xFF52525B))
      px(4, 4, 2, 1, c(0xFF3F3F46))
    }
    CraftMaterial.GOLD -> {
      px(1, 3, 6, 3, c(0xFFFACC15))
      px(2, 2, 5, 1, c(0xFFFEF08A))
      px(1, 5, 6, 1, c(0xFFCA8A04))
      px(2, 3, 2, 1, c(0xFFFFFFFF))
    }
    CraftMaterial.REDSTONE -> {
      px(3, 2, 2, 2, c(0xFFEF4444))
      px(2, 3, 4, 3, c(0xFFDC2626))
      px(1, 5, 6, 1, c(0xFF991B1B))
      px(3, 3, 1, 1, c(0xFFFCA5A5))
      px(5, 4, 1, 1, c(0xFFF87171))
    }
    CraftMaterial.STRING -> {
      px(2, 1, 4, 1, c(0xFFF8FAFC))
      px(1, 2, 1, 2, c(0xFFE2E8F0))
      px(2, 4, 4, 1, c(0xFFF8FAFC))
      px(6, 5, 1, 1, c(0xFFCBD5E1))
      px(2, 6, 4, 1, c(0xFFE2E8F0))
    }
    CraftMaterial.WOOL -> {
      px(1, 1, 6, 6, c(0xFFF1F5F9))
      px(1, 1, 6, 2, c(0xFFFFFFFF))
      px(2, 3, 2, 1, c(0xFFE2E8F0))
      px(4, 5, 2, 1, c(0xFFCBD5E1))
      px(1, 6, 6, 1, c(0xFFCBD5E1))
    }
  }
}

internal fun DrawScope.drawCraftedItem(kind: CraftIconKind) {
  fun drawDiagonalHandle(colStart: Int = 1, rowStart: Int = 6, len: Int = 4) {
    for (i in 0 until len) {
      px(colStart + i, rowStart - i, 1, 1, Color(0xFF8B5A2B))
    }
  }

  when (kind) {
    CraftIconKind.WOOD_PICKAXE -> {
      drawDiagonalHandle(1, 6, 5)
      px(2, 1, 4, 1, Color(0xFFC28E4E))
      px(5, 2, 2, 1, Color(0xFFD9A663))
      px(6, 3, 1, 3, Color(0xFF9C6B32))
    }
    CraftIconKind.IRON_PICKAXE -> {
      drawDiagonalHandle(1, 6, 5)
      px(2, 1, 4, 1, Color(0xFFE4E4E7))
      px(5, 2, 2, 1, Color(0xFFFFFFFF))
      px(6, 3, 1, 3, Color(0xFFA1A1AA))
    }
    CraftIconKind.DIAMOND_SWORD -> {
      px(1, 6, 1, 1, Color(0xFF8B5A2B))
      px(2, 5, 1, 1, Color(0xFF0E7490))
      px(1, 4, 1, 1, Color(0xFF06B6D4))
      px(3, 6, 1, 1, Color(0xFF06B6D4))
      for (i in 0..3) {
        px(3 + i, 4 - i, 1, 1, Color(0xFF22D3EE))
        px(4 + i, 4 - i, 1, 1, Color(0xFF67E8F9))
      }
      px(6, 1, 1, 1, Color(0xFFCFFAFE))
    }
    CraftIconKind.STONE_AXE -> {
      drawDiagonalHandle(1, 6, 5)
      px(3, 1, 3, 2, Color(0xFF9CA3AF))
      px(4, 3, 3, 2, Color(0xFF71717A))
      px(5, 1, 2, 2, Color(0xFFD4D4D8))
    }
    CraftIconKind.IRON_SHOVEL -> {
      drawDiagonalHandle(1, 6, 4)
      px(4, 1, 3, 3, Color(0xFFE4E4E7))
      px(5, 1, 2, 1, Color(0xFFFFFFFF))
      px(4, 3, 2, 1, Color(0xFF9CA3AF))
    }
    CraftIconKind.TORCH -> {
      px(3, 3, 2, 4, Color(0xFF8B5A2B))
      px(3, 2, 2, 1, Color(0xFFF97316))
      px(3, 1, 2, 1, Color(0xFFFACC15))
      px(4, 1, 1, 1, Color(0xFFFEF08A))
    }
    CraftIconKind.CHEST -> {
      px(1, 1, 6, 6, Color(0xFFB47B38))
      px(1, 1, 6, 1, Color(0xFF784E24))
      px(1, 3, 6, 1, Color(0xFF5C3A18))
      px(3, 3, 2, 2, Color(0xFFE2E8F0))
      drawRect(Color(0xFF451A03), Offset(size.width / 8f, size.height / 8f), Size(size.width * 6f / 8f, size.height * 6f / 8f), style = Stroke(width = 2f))
    }
    CraftIconKind.FURNACE -> {
      px(1, 1, 6, 6, Color(0xFF71717A))
      px(2, 2, 4, 2, Color(0xFF27272A))
      px(2, 5, 4, 2, Color(0xFF18181B))
      px(3, 5, 2, 1, Color(0xFFF97316))
      px(3, 6, 2, 1, Color(0xFFFACC15))
    }
    CraftIconKind.CRAFT_TABLE -> {
      px(1, 1, 6, 6, Color(0xFFB47B38))
      px(1, 1, 6, 2, Color(0xFFD9A663))
      // Mini 3x3 top grid
      px(2, 1, 1, 1, Color(0xFF784E24))
      px(4, 1, 1, 1, Color(0xFF784E24))
      px(3, 2, 1, 1, Color(0xFF784E24))
      px(5, 2, 1, 1, Color(0xFF784E24))
      px(2, 4, 1, 2, Color(0xFF94A3B8))
      px(5, 4, 1, 2, Color(0xFF475569))
    }
    CraftIconKind.IRON_HELMET -> {
      px(2, 1, 4, 2, Color(0xFFE4E4E7))
      px(1, 2, 6, 4, Color(0xFFD4D4D8))
      px(2, 4, 4, 2, Color(0xFF1E293B))
      px(3, 2, 2, 1, Color(0xFFFFFFFF))
    }
    CraftIconKind.IRON_BOOTS -> {
      px(1, 3, 2, 4, Color(0xFFD4D4D8))
      px(5, 3, 2, 4, Color(0xFFD4D4D8))
      px(1, 6, 3, 1, Color(0xFF9CA3AF))
      px(4, 6, 3, 1, Color(0xFF9CA3AF))
    }
    CraftIconKind.WOOD_DOOR -> {
      px(2, 1, 4, 6, Color(0xFFB47B38))
      px(3, 2, 2, 2, Color(0xFF5C3A18))
      px(5, 4, 1, 1, Color(0xFFFACC15))
    }
    CraftIconKind.BUCKET -> {
      px(1, 2, 6, 2, Color(0xFFE4E4E7))
      px(2, 4, 4, 2, Color(0xFFD4D4D8))
      px(3, 6, 2, 1, Color(0xFF9CA3AF))
      px(2, 2, 4, 1, Color(0xFF334155))
    }
    CraftIconKind.COMPASS -> {
      px(2, 1, 4, 6, Color(0xFFD4D4D8))
      px(1, 2, 6, 4, Color(0xFF9CA3AF))
      px(2, 2, 4, 4, Color(0xFF1E293B))
      px(4, 2, 1, 2, Color(0xFFEF4444))
      px(3, 4, 1, 2, Color(0xFFF8FAFC))
    }
    CraftIconKind.CLOCK -> {
      px(2, 1, 4, 6, Color(0xFFFACC15))
      px(1, 2, 6, 4, Color(0xFFCA8A04))
      px(2, 2, 4, 4, Color(0xFF0EA5E9))
      px(3, 2, 2, 2, Color(0xFFFEF08A))
      px(2, 4, 4, 2, Color(0xFF1E1B4B))
    }
    CraftIconKind.BOW -> {
      px(4, 1, 2, 1, Color(0xFF8B5A2B))
      px(5, 2, 1, 4, Color(0xFFB47B38))
      px(4, 6, 2, 1, Color(0xFF8B5A2B))
      px(3, 2, 1, 4, Color(0xFFF1F5F9))
      px(2, 3, 1, 2, Color(0xFFE2E8F0))
    }
    CraftIconKind.BED -> {
      px(1, 3, 6, 2, Color(0xFFEF4444))
      px(1, 3, 2, 2, Color(0xFFF8FAFC))
      px(1, 5, 6, 1, Color(0xFFB47B38))
      px(1, 6, 1, 1, Color(0xFF784E24))
      px(6, 6, 1, 1, Color(0xFF784E24))
    }
    CraftIconKind.LADDER -> {
      px(1, 1, 1, 6, Color(0xFFB47B38))
      px(6, 1, 1, 6, Color(0xFFB47B38))
      px(2, 2, 4, 1, Color(0xFFD9A663))
      px(2, 4, 4, 1, Color(0xFFD9A663))
      px(2, 6, 4, 1, Color(0xFFD9A663))
    }
    CraftIconKind.GOLD_HOE -> {
      drawDiagonalHandle(1, 6, 5)
      px(2, 1, 4, 1, Color(0xFFFACC15))
      px(5, 2, 2, 1, Color(0xFFFEF08A))
    }
    CraftIconKind.SHIELD_SIGN -> {
      px(1, 1, 6, 4, Color(0xFFC28E4E))
      px(2, 2, 4, 1, Color(0xFF784E24))
      px(2, 3, 3, 1, Color(0xFF784E24))
      px(3, 5, 2, 2, Color(0xFF8B5A2B))
    }
  }
}
