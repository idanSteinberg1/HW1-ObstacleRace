package com.idansteinberg.obstaclerace

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.LinearLayoutCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.idansteinberg.obstaclerace.logic.GameManager
import com.idansteinberg.obstaclerace.utilities.Constants
import com.idansteinberg.obstaclerace.utilities.SignalManager

class MainActivity : AppCompatActivity() {

    private lateinit var gameManager: GameManager

    private lateinit var main_LL_road: LinearLayoutCompat

    private lateinit var main_FAB_left: FloatingActionButton

    private lateinit var main_FAB_right: FloatingActionButton

    private lateinit var main_IMG_hearts: Array<AppCompatImageView>

    // Road grid - regular ImageViews (no Canvas):
    private lateinit var main_IMG_obstacles: Array<Array<AppCompatImageView>>

    private lateinit var main_IMG_cars: Array<AppCompatImageView>

    private val handler: Handler = Handler(Looper.getMainLooper())

    private val runnable = object : Runnable {
        override fun run() {
            gameTick()
            // Reschedule:
            handler.postDelayed(this, Constants.Timer.DELAY)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        Log.d(Constants.Logging.LIFECYCLE_TAG, "onCreate")

        SignalManager.init(this)

        findViews()
        gameManager = GameManager(lifeCount = main_IMG_hearts.size)
        savedInstanceState?.let { restoreInstanceState(it) }
        initViews()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        Log.d(Constants.Logging.LIFECYCLE_TAG, "onSaveInstanceState")
        outState.putBooleanArray(Constants.StateKeys.OBSTACLES, gameManager.obstaclesState)
        outState.putInt(Constants.StateKeys.CAR_LANE, gameManager.carLane)
        outState.putInt(Constants.StateKeys.LIVES, gameManager.lives)
    }

    private fun restoreInstanceState(savedInstanceState: Bundle) {
        val obstacles = savedInstanceState.getBooleanArray(Constants.StateKeys.OBSTACLES) ?: return
        gameManager.restore(
            obstaclesState = obstacles,
            carLane = savedInstanceState.getInt(Constants.StateKeys.CAR_LANE),
            lives = savedInstanceState.getInt(Constants.StateKeys.LIVES)
        )
    }

    override fun onStart() {
        super.onStart()
        Log.d(Constants.Logging.LIFECYCLE_TAG, "onStart")
        startTicking()
    }

    override fun onStop() {
        super.onStop()
        Log.d(Constants.Logging.LIFECYCLE_TAG, "onStop")
        stopTicking()
    }

    private fun findViews() {
        main_LL_road = findViewById(R.id.main_LL_road)
        main_FAB_left = findViewById(R.id.main_FAB_left)
        main_FAB_right = findViewById(R.id.main_FAB_right)
        main_IMG_hearts = arrayOf(
            findViewById(R.id.main_IMG_heart0),
            findViewById(R.id.main_IMG_heart1),
            findViewById(R.id.main_IMG_heart2)
        )
    }

    private fun initViews() {
        buildRoad()
        main_FAB_left.setOnClickListener { moveCar(left = true) }
        main_FAB_right.setOnClickListener { moveCar(left = false) }
        refreshUI()
    }

    /** Builds the lanes: each lane is a vertical column of ImageViews, the car cell is the last one. */
    private fun buildRoad() {
        main_IMG_obstacles = Array(Constants.GameLogic.ROWS) {
            Array(Constants.GameLogic.LANES) { createCell(R.drawable.ic_rock) }
        }
        main_IMG_cars = Array(Constants.GameLogic.LANES) { createCell(R.drawable.ic_car) }

        for (lane in 0 until Constants.GameLogic.LANES) {
            if (lane > 0)
                main_LL_road.addView(createLaneDivider())

            val column = LinearLayoutCompat(this).apply {
                orientation = LinearLayoutCompat.VERTICAL
                layoutParams = LinearLayoutCompat.LayoutParams(0, LinearLayoutCompat.LayoutParams.MATCH_PARENT, 1f)
            }
            for (row in 0 until Constants.GameLogic.ROWS)
                column.addView(main_IMG_obstacles[row][lane])
            column.addView(main_IMG_cars[lane])
            main_LL_road.addView(column)
        }
    }

    private fun createCell(drawableRes: Int): AppCompatImageView =
        AppCompatImageView(this).apply {
            layoutParams = LinearLayoutCompat.LayoutParams(LinearLayoutCompat.LayoutParams.MATCH_PARENT, 0, 1f)
            val padding = resources.getDimensionPixelSize(R.dimen.cell_padding)
            setPadding(padding, padding, padding, padding)
            scaleType = ImageView.ScaleType.FIT_CENTER
            setImageResource(drawableRes)
            visibility = View.INVISIBLE
        }

    private fun createLaneDivider(): View =
        View(this).apply {
            layoutParams = LinearLayoutCompat.LayoutParams(
                resources.getDimensionPixelSize(R.dimen.lane_divider_width),
                LinearLayoutCompat.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(ContextCompat.getColor(this@MainActivity, R.color.lane_divider))
        }

    private fun moveCar(left: Boolean) {
        val result =
            if (left)
                gameManager.moveLeft()
            else
                gameManager.moveRight()
        handleResult(result)
    }

    private fun gameTick() {
        handleResult(gameManager.tick())
    }

    private fun handleResult(result: GameManager.TickResult) {
        when (result) {
            GameManager.TickResult.CRASH -> {
                Log.d(Constants.Logging.GAME_STATUS, "Crash! lives left: ${gameManager.lives}")
                crashSignal(getString(R.string.crash))
            }

            GameManager.TickResult.GAME_OVER -> {
                Log.d(Constants.Logging.GAME_STATUS, "Game Over! starting again")
                crashSignal(getString(R.string.game_over))
            }

            GameManager.TickResult.NONE -> Unit
        }
        refreshUI()
    }

    private fun crashSignal(message: String) {
        SignalManager.getInstance().toast(message)
        SignalManager.getInstance().vibrate()
    }

    private fun refreshUI() {
        // obstacles:
        for (row in 0 until Constants.GameLogic.ROWS) {
            for (lane in 0 until Constants.GameLogic.LANES) {
                main_IMG_obstacles[row][lane].visibility =
                    if (gameManager.isObstacle(row, lane))
                        View.VISIBLE
                    else
                        View.INVISIBLE
            }
        }
        // car row - the car, a crash, or a rock passing next to the car:
        main_IMG_cars.forEachIndexed { lane, cell ->
            when {
                lane == gameManager.carLane -> {
                    cell.setImageResource(if (gameManager.isCrashing) R.drawable.ic_boom else R.drawable.ic_car)
                    cell.visibility = View.VISIBLE
                }

                gameManager.isObstacle(Constants.GameLogic.ROWS, lane) -> {
                    cell.setImageResource(R.drawable.ic_rock)
                    cell.visibility = View.VISIBLE
                }

                else -> cell.visibility = View.INVISIBLE
            }
        }
        // hearts:
        main_IMG_hearts.forEachIndexed { index, heart ->
            heart.visibility = if (index < gameManager.lives)
                View.VISIBLE
            else
                View.INVISIBLE
        }
    }

    private fun startTicking() {
        // never schedule the same Runnable twice
        handler.removeCallbacks(runnable)
        handler.postDelayed(runnable, Constants.Timer.DELAY)
    }

    private fun stopTicking() {
        handler.removeCallbacks(runnable)
    }
}
