package com.idansteinberg.obstaclerace.logic

import com.idansteinberg.obstaclerace.utilities.Constants
import kotlin.random.Random

/**
 * Game logic only - no Android UI code here.
 * The road is a matrix of [rows] x [lanes] plus one more row at the bottom - the car row.
 * Every tick all obstacles move one row down. An obstacle that moves into the car row
 * in the car's lane hits the car. Moving the car into a lane with an obstacle is a hit too.
 */
class GameManager(
    private val rows: Int = Constants.GameLogic.ROWS,
    private val lanes: Int = Constants.GameLogic.LANES,
    private val lifeCount: Int = Constants.GameLogic.LIVES
) {

    enum class TickResult { NONE, CRASH, GAME_OVER }

    private val carRow: Int = rows

    private val obstacles: Array<BooleanArray> = Array(rows + 1) { BooleanArray(lanes) }

    private var ticksSinceSpawn: Int = 0

    var carLane: Int = lanes / 2
        private set

    var lives: Int = lifeCount
        private set

    /** The car was hit on this tick - the UI shows the crash until the next tick */
    var isCrashing: Boolean = false
        private set

    /** Flattened obstacles matrix - used for onSaveInstanceState */
    val obstaclesState: BooleanArray
        get() = obstacles.flatMap { it.toList() }.toBooleanArray()

    /** [row] can be 0..rows, the last row is the car row */
    fun isObstacle(row: Int, lane: Int): Boolean = obstacles[row][lane]

    fun moveLeft(): TickResult {
        if (carLane == 0)
            return TickResult.NONE
        carLane--
        return checkCrash()
    }

    fun moveRight(): TickResult {
        if (carLane == lanes - 1)
            return TickResult.NONE
        carLane++
        return checkCrash()
    }

    fun tick(): TickResult {
        isCrashing = false

        // move all obstacles one row down (the car row drops off the road):
        for (row in carRow downTo 1)
            obstacles[row - 1].copyInto(obstacles[row])
        obstacles[0].fill(false)

        spawnObstacle()

        return checkCrash()
    }

    private fun checkCrash(): TickResult {
        if (!obstacles[carRow][carLane])
            return TickResult.NONE

        obstacles[carRow][carLane] = false
        isCrashing = true
        lives--
        if (lives <= 0) {
            lives = lifeCount // endless game - 3 new lives after death
            return TickResult.GAME_OVER
        }
        return TickResult.CRASH
    }

    private fun spawnObstacle() {
        ticksSinceSpawn++
        if (ticksSinceSpawn < Constants.GameLogic.MIN_SPAWN_GAP)
            return
        if (ticksSinceSpawn >= Constants.GameLogic.MAX_SPAWN_GAP ||
            Random.nextFloat() < Constants.GameLogic.SPAWN_CHANCE
        ) {
            obstacles[0][Random.nextInt(lanes)] = true
            ticksSinceSpawn = 0
        }
    }

    fun restore(obstaclesState: BooleanArray, carLane: Int, lives: Int) {
        if (obstaclesState.size != (rows + 1) * lanes)
            return // board size has changed, keep new game data
        for (row in 0..carRow)
            for (lane in 0 until lanes)
                obstacles[row][lane] = obstaclesState[row * lanes + lane]
        this.carLane = carLane.coerceIn(0, lanes - 1)
        this.lives = lives.coerceIn(1, lifeCount)
    }
}
