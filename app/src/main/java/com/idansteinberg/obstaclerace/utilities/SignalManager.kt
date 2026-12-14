package com.idansteinberg.obstaclerace.utilities

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast

class SignalManager private constructor(context: Context) {

    private val context: Context = context.applicationContext

    private var currentToast: Toast? = null

    fun toast(text: String) {
        // replace the previous toast instead of queueing them:
        currentToast?.cancel()
        currentToast = Toast.makeText(context, text, Toast.LENGTH_SHORT).also { it.show() }
    }

    fun vibrate(duration: Long = Constants.Signals.VIBRATION_DURATION) {
        val vibrator: Vibrator =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
        vibrator.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    companion object {
        @Volatile
        private var instance: SignalManager? = null

        fun init(context: Context) {
            if (instance == null) {
                synchronized(this) {
                    if (instance == null)
                        instance = SignalManager(context)
                }
            }
        }

        fun getInstance(): SignalManager =
            instance ?: throw IllegalStateException("SignalManager must be initialized by calling init(context) first")
    }
}
