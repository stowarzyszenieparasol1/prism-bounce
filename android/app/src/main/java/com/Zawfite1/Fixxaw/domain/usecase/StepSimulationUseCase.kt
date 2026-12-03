package com.Zawfite1.Fixxaw.domain.usecase

import com.Zawfite1.Fixxaw.core.config.GameConfig
import com.Zawfite1.Fixxaw.domain.model.BoardSpec
import com.Zawfite1.Fixxaw.domain.model.GravityWell
import com.Zawfite1.Fixxaw.domain.model.Orb
import com.Zawfite1.Fixxaw.domain.model.Polarity
import com.Zawfite1.Fixxaw.domain.model.SimulationStep
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sqrt
import kotlin.random.Random

class StepSimulationUseCase {

    operator fun invoke(
        orb: Orb,
        board: BoardSpec,
        wells: List<GravityWell>,
        dt: Float,
        jitter: Float,
        random: Random?
    ): SimulationStep {
        var vx = orb.vx
        var vy = orb.vy

        for (well in wells) {
            val dx = well.x - orb.x
            val dy = well.y - orb.y
            val distance = sqrt(dx * dx + dy * dy)
            if (distance > well.radius || distance < 0.0001f) continue
            val clamped = max(distance, GameConfig.WELL_MIN_DISTANCE)
            val strength = GameConfig.WELL_STRENGTH / (clamped * clamped)
            val falloff = 1f - distance / well.radius
            val sign = if (well.polarity == Polarity.ATTRACT) 1f else -1f
            vx += sign * strength * falloff * (dx / distance) * dt
            vy += sign * strength * falloff * (dy / distance) * dt *
                GameConfig.WELL_VERTICAL_DAMPING
        }

        vy += GameConfig.GRAVITY * dt

        var x = orb.x + vx * dt
        var y = orb.y + vy * dt

        val radius = GameConfig.ORB_RADIUS
        if (x < radius) {
            x = radius
            vx = abs(vx) * GameConfig.WALL_RESTITUTION
        } else if (x > GameConfig.SIM_WIDTH - radius) {
            x = GameConfig.SIM_WIDTH - radius
            vx = -abs(vx) * GameConfig.WALL_RESTITUTION
        }

        var hitPeg = -1
        val contact = GameConfig.ORB_RADIUS + GameConfig.PEG_RADIUS
        for (index in board.pegs.indices) {
            val peg = board.pegs[index]
            val dx = x - peg.x
            val dy = y - peg.y
            val distanceSq = dx * dx + dy * dy
            if (distanceSq >= contact * contact) continue
            val distance = max(sqrt(distanceSq), 0.0001f)
            val nx = dx / distance
            val ny = dy / distance
            x = peg.x + nx * contact
            y = peg.y + ny * contact
            val dot = vx * nx + vy * ny
            vx = (vx - 2f * dot * nx) * GameConfig.RESTITUTION
            vy = (vy - 2f * dot * ny) * GameConfig.RESTITUTION
            if (jitter > 0f && random != null) {
                val spread = 1f + (random.nextFloat() * 2f - 1f) * jitter
                vx *= spread
                vy *= 1f / spread
            }
            if (vy < GameConfig.MIN_BOUNCE_FALL) vy = GameConfig.MIN_BOUNCE_FALL
            hitPeg = index
            break
        }

        var settled = -1
        if (y >= GameConfig.SETTLE_Y) {
            val slot = GameConfig.SIM_WIDTH / board.receivers.size
            settled = (x / slot).toInt().coerceIn(0, board.receivers.size - 1)
        }

        return SimulationStep(Orb(x, y, vx, vy), hitPeg, settled)
    }
}
