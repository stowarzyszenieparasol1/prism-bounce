package com.Zawfite1.Fixxaw.core.config

object GameConfig {

    const val LOADER_DURATION_MS = 8000L

    const val SIM_WIDTH = 100f
    const val SIM_HEIGHT = 132f
    const val BOARD_ASPECT = 1.32f

    const val ORB_RADIUS = 2.4f
    const val PEG_RADIUS = 1.8f
    const val GRAVITY = 150f
    const val RESTITUTION = 0.62f
    const val WALL_RESTITUTION = 0.58f
    const val TANGENT_JITTER = 0.08f
    const val MIN_BOUNCE_FALL = 25f

    const val WELL_RADIUS = 22f
    const val WELL_RADIUS_WIDE = 28f
    const val WELL_STRENGTH = 9000f
    const val WELL_MIN_DISTANCE = 6f
    const val WELL_CORE = 7f
    const val WELL_REMOVE_RADIUS = 5.5f

    const val FUNNEL_Y = 8f
    const val PEG_TOP = 26f
    const val ROW_GAP = 11f
    const val RECEIVER_ZONE = 16f
    const val SETTLE_Y = SIM_HEIGHT - RECEIVER_ZONE + 4f
    const val PEG_JITTER = 0.7f
    const val PEG_MARGIN = 7f
    const val DROP_SPREAD = 7f
    const val DROP_SPEED = 12f

    const val STEP_MS = 16L
    const val STEP_SECONDS = 0.016f
    const val SUB_STEPS = 4
    const val MAX_FLIGHT_TICKS = 300
    const val WELL_VERTICAL_DAMPING = 0.4f
    const val CALM_FACTOR = 0.75f

    const val INTEGRITY = 3
    const val SCORE_PER_CATCH = 120
    const val STAR_BONUS = 200
    const val TOKENS_BASE = 60
    const val TOKENS_PER_STAGE = 25
    const val TOKEN_BOOST = 1.1f

    const val RESOLVE_DELAY_MS = 650L
    const val SEAL_DELAY_MS = 900L
    const val IDLE_BACKSTOP_MS = 35000L
    const val HINT_VISIBLE_MS = 6000L

    const val TOTAL_STAGES = 12
    const val TOTAL_SHARDS = 12
    const val TRAIL_LENGTH = 10
    const val PREVIEW_POINTS = 18
    const val SOLVABILITY_SAMPLES = 9
    const val SOLVABILITY_WELLS = 4
    const val MAX_BOARD_ATTEMPTS = 20
}
