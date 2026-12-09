package com.example.harvest

import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.HarvestSettings
import com.example.model.HarvestVariant
import kotlin.math.max
import kotlin.random.Random

enum class HarvestSoundEvent {
  PLANT_SEED,
  WATER_POUR,
  SHOO_CROW,
  HARVEST_CROP,
  QUOTA_CLEARED,
}

enum class CropKind(
  val label: String,
  val shortTag: String,
  val growSec: Float,
  val basePoints: Int,
) {
  WHEAT("Wheat", "WHT", 4.2f, 35),
  CARROT("Carrot", "CAR", 5.6f, 50),
  CORN("Corn", "CRN", 7.0f, 70),
  PUMPKIN("Pumpkin", "PMP", 8.8f, 100),
}

enum class FarmTool {
  WATER,
  FERTILIZE,
}

data class FarmPlotSnapshot(
  val index: Int,
  val crop: CropKind?,
  val growth: Float,
  val moisture: Float,
  val fertilized: Boolean,
  val hasCrow: Boolean,
) {
  val isRipe: Boolean get() = crop != null && growth >= 1f
}

data class QuotaItemSnapshot(
  val crop: CropKind,
  val delivered: Int,
  val target: Int,
) {
  val met: Boolean get() = delivered >= target
}

data class HarvestSnapshot(
  val variant: HarvestVariant = HarvestVariant.SEASON_QUOTAS,
  val season: Int = 1,
  val targetSeasons: Int = 3,
  val quotasCleared: Int = 0,
  val score: Int = 0,
  val totalHarvested: Int = 0,
  val timeLeftSec: Float = 120f,
  val p1SelectedSeed: CropKind = CropKind.WHEAT,
  val p2Tool: FarmTool = FarmTool.WATER,
  val waterTank: Int = 6,
  val maxWaterTank: Int = 6,
  val fertilizerCharges: Int = 2,
  val maxFertilizerCharges: Int = 3,
  val plots: List<FarmPlotSnapshot> = emptyList(),
  val quotaItems: List<QuotaItemSnapshot> = emptyList(),
  val statusBanner: String = "PLANT & WATER TOGETHER TO MEET THE QUOTA!",
  val harvestCleared: Boolean? = null,
)

private class MutablePlot(val index: Int) {
  var crop: CropKind? = null
  var growth: Float = 0f
  var moisture: Float = 0.25f
  var fertilized: Boolean = false
  var hasCrow: Boolean = false
  val isRipe: Boolean get() = crop != null && growth >= 1f
}

class HarvestEngine {
  companion object {
    const val FIXED_DT = 1f / 90f
    const val PLOT_COUNT = 8
    const val TARGET_SEASONS = 3
    private const val MAX_WATER = 6
    private const val MAX_FERTILIZER = 3
  }

  private var settings = HarvestSettings()
  private var rng = Random(1L)

  private val plots = List(PLOT_COUNT) { MutablePlot(it) }
  private var season = 1
  private var quotasCleared = 0
  private var score = 0
  private var totalHarvested = 0
  private var timeLeftSec = 120f

  private var p1Seed = CropKind.WHEAT
  private var p2Tool = FarmTool.WATER
  private var waterTank = MAX_WATER
  private var fertilizerCharges = 2
  private var fertilizerRecharge = 0f

  private val quotaTargets = LinkedHashMap<CropKind, Int>()
  private val quotaDelivered = LinkedHashMap<CropKind, Int>()

  private var crowSpawnTimer = 9f
  private var cpuTimer = 0.65f
  private var statusBanner = "SOW SEEDS & WATER CROPS TOGETHER!"
  private var harvestCleared: Boolean? = null

  var snapshot: HarvestSnapshot = buildSnapshot()
    private set

  init {
    resetMatch(HarvestSettings(), seed = 1L)
  }

  fun resetMatch(newSettings: HarvestSettings, seed: Long = System.currentTimeMillis()) {
    settings = newSettings
    rng = Random(seed)
    season = 1
    quotasCleared = 0
    score = 0
    totalHarvested = 0
    timeLeftSec = newSettings.seasonTimeSec.toFloat()
    p1Seed = CropKind.WHEAT
    p2Tool = FarmTool.WATER
    waterTank = MAX_WATER
    fertilizerCharges = 2
    fertilizerRecharge = 0f
    crowSpawnTimer = 8.5f
    cpuTimer = computeCpuDelay()
    harvestCleared = null

    plots.forEach {
      it.crop = null
      it.growth = 0f
      it.moisture = 0.25f
      it.fertilized = false
      it.hasCrow = false
    }

    setupQuotaForSeason(1)
    statusBanner =
      if (newSettings.variant == HarvestVariant.SEASON_QUOTAS) {
        "SEASON 1 QUOTA: PLANT SEEDS & KEEP PLOTS WATERED!"
      } else {
        "HARVEST RUSH: CLEAR QUOTAS BEFORE TIME RUNS OUT!"
      }
    snapshot = buildSnapshot()
  }

  fun updateLiveSettings(newSettings: HarvestSettings) {
    val resetNeeded =
      newSettings.variant != settings.variant ||
        newSettings.seasonTimeSec != settings.seasonTimeSec
    settings = newSettings
    if (resetNeeded && harvestCleared == null) {
      resetMatch(newSettings)
    } else {
      snapshot = buildSnapshot()
    }
  }

  private fun setupQuotaForSeason(s: Int) {
    quotaTargets.clear()
    quotaDelivered.clear()
    when (s) {
      1 -> {
        quotaTargets[CropKind.WHEAT] = 3
        quotaTargets[CropKind.CARROT] = 2
      }
      2 -> {
        quotaTargets[CropKind.WHEAT] = 3
        quotaTargets[CropKind.CARROT] = 3
        quotaTargets[CropKind.CORN] = 2
      }
      3 -> {
        quotaTargets[CropKind.WHEAT] = 2
        quotaTargets[CropKind.CARROT] = 2
        quotaTargets[CropKind.CORN] = 2
        quotaTargets[CropKind.PUMPKIN] = 2
      }
      else -> {
        val extra = s - 3
        quotaTargets[CropKind.WHEAT] = 2 + extra
        quotaTargets[CropKind.CARROT] = 2 + extra
        quotaTargets[CropKind.CORN] = 2 + (extra / 2)
        quotaTargets[CropKind.PUMPKIN] = 2 + (extra / 2)
      }
    }
    quotaTargets.keys.forEach { quotaDelivered[it] = 0 }
  }

  fun selectP1Seed(crop: CropKind) {
    p1Seed = crop
    snapshot = buildSnapshot()
  }

  fun selectP2Tool(tool: FarmTool) {
    p2Tool = tool
    snapshot = buildSnapshot()
  }

  fun refillWaterTank(outEvents: MutableList<HarvestSoundEvent>) {
    if (harvestCleared != null) return
    waterTank = MAX_WATER
    outEvents.add(HarvestSoundEvent.WATER_POUR)
    statusBanner = "WATER TANK REFILLED ($waterTank/$MAX_WATER)!"
    snapshot = buildSnapshot()
  }

  fun p1TapPlot(index: Int, outEvents: MutableList<HarvestSoundEvent>): Boolean {
    if (harvestCleared != null || index !in 0 until PLOT_COUNT) return false
    val plot = plots[index]
    when {
      plot.hasCrow -> {
        plot.hasCrow = false
        outEvents.add(HarvestSoundEvent.SHOO_CROW)
        statusBanner = "SHOOED CROW FROM PLOT #${index + 1}!"
      }
      plot.crop == null -> {
        plot.crop = p1Seed
        plot.growth = 0f
        plot.moisture = 0.25f
        plot.fertilized = false
        plot.hasCrow = false
        outEvents.add(HarvestSoundEvent.PLANT_SEED)
        statusBanner = "PLANTED ${p1Seed.label.uppercase()} IN PLOT #${index + 1}"
      }
      plot.growth >= 1f -> {
        harvestPlot(plot, outEvents)
      }
      else -> return false
    }
    snapshot = buildSnapshot()
    return true
  }

  fun p2TapPlot(index: Int, outEvents: MutableList<HarvestSoundEvent>): Boolean {
    if (harvestCleared != null || index !in 0 until PLOT_COUNT) return false
    val plot = plots[index]
    when {
      plot.hasCrow -> {
        plot.hasCrow = false
        outEvents.add(HarvestSoundEvent.SHOO_CROW)
        statusBanner = "PARTNER CHASED CROW AWAY!"
      }
      plot.growth >= 1f -> {
        harvestPlot(plot, outEvents)
      }
      plot.crop != null -> {
        if (p2Tool == FarmTool.FERTILIZE && fertilizerCharges > 0 && !plot.fertilized) {
          plot.fertilized = true
          plot.growth = (plot.growth + 0.35f).coerceAtMost(1f)
          fertilizerCharges--
          outEvents.add(HarvestSoundEvent.PLANT_SEED)
          statusBanner = "FERTILIZED ${plot.crop!!.label.uppercase()} (+35%)!"
        } else if (waterTank > 0) {
          plot.moisture = 1f
          waterTank--
          outEvents.add(HarvestSoundEvent.WATER_POUR)
          statusBanner = "WATERED PLOT #${index + 1} ($waterTank LEFT)"
        } else {
          statusBanner = "WATER TANK EMPTY — TAP REFILL WELL!"
          snapshot = buildSnapshot()
          return false
        }
      }
      else -> return false
    }
    snapshot = buildSnapshot()
    return true
  }

  private fun harvestPlot(plot: MutablePlot, outEvents: MutableList<HarvestSoundEvent>) {
    val crop = plot.crop ?: return
    val bonus = if (plot.fertilized) 25 else 0
    val pts = crop.basePoints + bonus
    score += pts
    totalHarvested++

    if (quotaTargets.containsKey(crop)) {
      val cur = quotaDelivered[crop] ?: 0
      val target = quotaTargets[crop] ?: 0
      if (cur < target) {
        quotaDelivered[crop] = cur + 1
      }
    }

    plot.crop = null
    plot.growth = 0f
    plot.moisture = 0.25f
    plot.fertilized = false
    plot.hasCrow = false
    outEvents.add(HarvestSoundEvent.HARVEST_CROP)
    statusBanner = "HARVESTED ${crop.label.uppercase()} (+$pts PTS)!"

    if (quotaTargets.all { (c, t) -> (quotaDelivered[c] ?: 0) >= t }) {
      quotasCleared++
      val seasonBonus = season * 150
      score += seasonBonus
      outEvents.add(HarvestSoundEvent.QUOTA_CLEARED)

      if (settings.variant == HarvestVariant.SEASON_QUOTAS && quotasCleared >= TARGET_SEASONS) {
        harvestCleared = true
        statusBanner = "ALL $TARGET_SEASONS SEASON QUOTAS FULFILLED ($score PTS)!"
      } else {
        season++
        waterTank = MAX_WATER
        fertilizerCharges = MAX_FERTILIZER
        if (settings.variant == HarvestVariant.SEASON_QUOTAS) {
          timeLeftSec += 15f
        }
        setupQuotaForSeason(season)
        statusBanner = "QUOTA CLEARED (+$seasonBonus)! WELCOME TO SEASON $season!"
      }
    }
  }

  fun step(dt: Float, outEvents: MutableList<HarvestSoundEvent>): Boolean {
    if (harvestCleared != null) return true

    for (plot in plots) {
      val c = plot.crop ?: continue
      if (plot.growth >= 1f || plot.hasCrow) continue
      val wetMultiplier = if (plot.moisture > 0.35f) 2.15f else 0.48f
      val fertMultiplier = if (plot.fertilized) 1.40f else 1f
      plot.growth = (plot.growth + (dt / c.growSec) * wetMultiplier * fertMultiplier).coerceAtMost(1f)
      plot.moisture = max(0f, plot.moisture - dt * 0.14f)
    }

    if (fertilizerCharges < MAX_FERTILIZER) {
      fertilizerRecharge += dt
      if (fertilizerRecharge >= 6.5f) {
        fertilizerRecharge = 0f
        fertilizerCharges++
      }
    }

    crowSpawnTimer -= dt
    if (crowSpawnTimer <= 0f) {
      crowSpawnTimer = 9.5f + rng.nextFloat() * 4.5f
      val candidates = plots.filter { it.crop != null && it.growth in 0.18f..0.90f && !it.hasCrow }
      if (candidates.isNotEmpty()) {
        val victim = candidates[rng.nextInt(candidates.size)]
        victim.hasCrow = true
        statusBanner = "CROW ON PLOT #${victim.index + 1} — TAP TO SHOO!"
      }
    }

    timeLeftSec = max(0f, timeLeftSec - dt)
    if (timeLeftSec <= 0f) {
      harvestCleared =
        if (settings.variant == HarvestVariant.SEASON_QUOTAS) {
          false
        } else {
          quotasCleared >= 1 || score >= 250
        }
      statusBanner =
        if (harvestCleared == true) {
          "HARVEST RUSH COMPLETE — $quotasCleared QUOTAS ($score PTS)!"
        } else {
          "SEASON CLOCK EXPIRED — $quotasCleared QUOTAS ($score PTS)"
        }
      snapshot = buildSnapshot()
      return true
    }

    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      cpuTimer -= dt
      if (cpuTimer <= 0f) {
        cpuTimer = computeCpuDelay()
        stepFarmhandCpu(outEvents)
      }
    }

    snapshot = buildSnapshot()
    return harvestCleared != null
  }

  private fun computeCpuDelay(): Float =
    when (settings.cpuDifficulty) {
      CpuDifficulty.ROOKIE -> 1.35f
      CpuDifficulty.CHALLENGER -> 0.80f
      CpuDifficulty.ACE -> 0.45f
    }

  private fun stepFarmhandCpu(outEvents: MutableList<HarvestSoundEvent>) {
    // 1. Shoo any crow
    val crowPlot = plots.firstOrNull { it.hasCrow }
    if (crowPlot != null) {
      p2Tool = FarmTool.WATER
      p2TapPlot(crowPlot.index, outEvents)
      return
    }

    // 2. Refill water tank if empty
    if (waterTank <= 0) {
      refillWaterTank(outEvents)
      return
    }

    // 3. Water thirstiest growing crop
    val dryPlot = plots.filter { it.crop != null && !it.isRipe && it.moisture < 0.45f }.minByOrNull { it.moisture }
    if (dryPlot != null) {
      p2Tool = FarmTool.WATER
      p2TapPlot(dryPlot.index, outEvents)
      return
    }

    // 4. Fertilize slow high-value crop if available
    if (fertilizerCharges > 0) {
      val slowPlot = plots.filter { it.crop != null && !it.isRipe && !it.fertilized && it.growth < 0.7f }.maxByOrNull { it.crop!!.growSec }
      if (slowPlot != null) {
        p2Tool = FarmTool.FERTILIZE
        p2TapPlot(slowPlot.index, outEvents)
        return
      }
    }

    // 5. Help harvest ripe crops on Challenger / Ace
    if (settings.cpuDifficulty != CpuDifficulty.ROOKIE) {
      val ripe = plots.firstOrNull { it.isRipe }
      if (ripe != null) {
        p2TapPlot(ripe.index, outEvents)
      }
    }
  }

  private fun buildSnapshot(): HarvestSnapshot =
    HarvestSnapshot(
      variant = settings.variant,
      season = season,
      targetSeasons = TARGET_SEASONS,
      quotasCleared = quotasCleared,
      score = score,
      totalHarvested = totalHarvested,
      timeLeftSec = timeLeftSec,
      p1SelectedSeed = p1Seed,
      p2Tool = p2Tool,
      waterTank = waterTank,
      maxWaterTank = MAX_WATER,
      fertilizerCharges = fertilizerCharges,
      maxFertilizerCharges = MAX_FERTILIZER,
      plots = plots.map {
        FarmPlotSnapshot(
          index = it.index,
          crop = it.crop,
          growth = it.growth,
          moisture = it.moisture,
          fertilized = it.fertilized,
          hasCrow = it.hasCrow,
        )
      },
      quotaItems = quotaTargets.entries.map { (crop, target) ->
        QuotaItemSnapshot(crop = crop, delivered = quotaDelivered[crop] ?: 0, target = target)
      },
      statusBanner = statusBanner,
      harvestCleared = harvestCleared,
    )
}
