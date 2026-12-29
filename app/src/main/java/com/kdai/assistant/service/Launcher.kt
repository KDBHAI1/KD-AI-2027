package com.kdai.assistant.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.core.app.NotificationCompat
import com.kdai.assistant.core.AssistantBus

/**
 * Starts other apps. Android blocks opening apps from the background, so:
 * - app on screen, or "Display over other apps" allowed: opens directly
 * - otherwise: posts a notification you tap (the honest fallback)
 */
object Launcher {
    enum class Result { STARTED, NEEDS_TAP, NOT_FOUND }

    private const val CHANNEL = "kdai_actions"

    fun launch(ctx: Context, intent: Intent, label: String): Result {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val canOpenNow = AssistantBus.appVisible || Settings.canDrawOverlays(ctx)
        if (!canOpenNow) {
            return if (tapNotification(ctx, intent, label)) Result.NEEDS_TAP else Result.NOT_FOUND
        }
        return try {
            ctx.startActivity(intent)
            Result.STARTED
        } catch (e: ActivityNotFoundException) {
            Result.NOT_FOUND
        } catch (e: SecurityException) {
            Result.NOT_FOUND
        }
    }

    private fun tapNotification(ctx: Context, intent: Intent, label: String): Boolean {
        return try {
            val nm = ctx.getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL, "KD AI actions", NotificationManager.IMPORTANCE_HIGH)
            )
            val pi = PendingIntent.getActivity(
                ctx, (System.nanoTime() % 100000).toInt(), intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            val n = NotificationCompat.Builder(ctx, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_btn_speak_now)
                .setContentTitle("KD AI")
                .setContentText("Tap to open $label")
                .setContentIntent(pi)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build()
            nm.notify(2001, n)
            true
        } catch (e: Exception) {
            false
        }
    }
}
