package com.example.model

import androidx.compose.ui.graphics.Color

enum class GuitarTrackId(
  val displayName: String,
  val bpm: Int,
  val durationSec: Float,
  val subtitle: String,
) {
  NEON_OVERDRIVE("Neon Overdrive", bpm = 118, durationSec = 38f, subtitle = "Driving synth-rock anthem in E minor with catchy chorus hooks."),
  BLUES_THUNDER("Blues Thunder", bpm = 102, durationSec = 40f, subtitle = "Heavy arena shuffle featuring sustain bends and power chords."),
  DRAGON_SHRED("Dragon Shred", bpm = 140, durationSec = 36f, subtitle = "High-tempo 140 BPM shred showdown with rapid solo runs!"),
}

enum class GuitarChartDifficulty(
  val displayName: String,
  val stepBeats: Float,
  val allowChords: Boolean,
  val subtitle: String,
) {
  WARMUP("Warmup", stepBeats = 1.0f, allowChords = false, subtitle = "Clean single-note grooves — ideal for smooth rhythm timing."),
  ROCKER("Rocker", stepBeats = 0.5f, allowChords = true, subtitle = "Full arcade riffs with sustains and dual power chords."),
  SHRED("Shredder", stepBeats = 0.5f, allowChords = true, subtitle = "Dense solos, syncopated rhythms & relentless double chords!"),
}

enum class GuitarDuelPaletteId(
  val displayName: String,
  val stageTop: Color,
  val stageBot: Color,
  val neckWood: Color,
  val fretMetal: Color,
  val goldAccent: Color,
  val p1Color: Color,
  val p2Color: Color,
) {
  ARENA_STAGE(
    displayName = "Rock Arena",
    stageTop = Color(0xFF0A0D18),
    stageBot = Color(0xFF1E1B2E),
    neckWood = Color(0xFF3F2312),
    fretMetal = Color(0xFF94A3B8),
    goldAccent = Color(0xFFFACC15),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFFB7185),
  ),
  SUNBURST_STAGE(
    displayName = "Sunburst",
    stageTop = Color(0xFF1F0D05),
    stageBot = Color(0xFF3A180B),
    neckWood = Color(0xFF5C2D16),
    fretMetal = Color(0xFFD6D3D1),
    goldAccent = Color(0xFFFDE047),
    p1Color = Color(0xFFF97316),
    p2Color = Color(0xFF34D399),
  ),
  CYBER_SYNTH(
    displayName = "Synthwave",
    stageTop = Color(0xFF120624),
    stageBot = Color(0xFF240B47),
    neckWood = Color(0xFF1E1B4B),
    fretMetal = Color(0xFFA78BFA),
    goldAccent = Color(0xFF22D3EE),
    p1Color = Color(0xFF00E5FF),
    p2Color = Color(0xFFFF2A85),
  ),
  CHROME_METAL(
    displayName = "Heavy Metal",
    stageTop = Color(0xFF0F172A),
    stageBot = Color(0xFF1E293B),
    neckWood = Color(0xFF27272A),
    fretMetal = Color(0xFFE2E8F0),
    goldAccent = Color(0xFFF59E0B),
    p1Color = Color(0xFF60A5FA),
    p2Color = Color(0xFFEF4444),
  ),
}

data class GuitarDuelSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val trackId: GuitarTrackId = GuitarTrackId.NEON_OVERDRIVE,
  val chartDifficulty: GuitarChartDifficulty = GuitarChartDifficulty.ROCKER,
  val paletteId: GuitarDuelPaletteId = GuitarDuelPaletteId.ARENA_STAGE,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class GuitarDuelStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val highScore: Int = 0,
  val bestStreak: Int = 0,
)
