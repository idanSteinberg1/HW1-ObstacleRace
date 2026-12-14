package com.idansteinberg.obstaclerace.utilities

object Constants {
    object GameLogic {
        const val LANES: Int = 3
        const val ROWS: Int = 7 // obstacle rows above the car
        const val LIVES: Int = 3
        const val MIN_SPAWN_GAP: Int = 2 // at least one empty row between obstacles
        const val MAX_SPAWN_GAP: Int = 4
        const val SPAWN_CHANCE: Float = 0.6f
    }

    object Timer {
        const val DELAY: Long = 600L // constant driving speed
    }

    object Signals {
        const val VIBRATION_DURATION: Long = 400L
    }

    object Logging {
        const val LIFECYCLE_TAG: String = "Lifecycle"
        const val GAME_STATUS: String = "Game Status"
    }

    object StateKeys {
        const val OBSTACLES: String = "OBSTACLES"
        const val CAR_LANE: String = "CAR_LANE"
        const val LIVES: String = "LIVES"
    }
}
