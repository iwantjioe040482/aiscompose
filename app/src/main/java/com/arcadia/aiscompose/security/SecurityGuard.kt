package com.arcadia.aiscompose.security

import android.os.Debug
import java.io.File

object SecurityGuard {

    fun isDebuggerDetected(): Boolean {

        if (Debug.isDebuggerConnected()) {
            return true
        }

        if (Debug.waitingForDebugger()) {
            return true
        }

        return try {
            val status = File(
                "/proc/self/status"
            ).readText()

            val tracerPid = status
                .lineSequence()
                .firstOrNull {
                    it.startsWith("TracerPid:")
                }
                ?.substringAfter(":")
                ?.trim()
                ?.toIntOrNull() ?: 0

            tracerPid > 0

        } catch (e: Exception) {
            false
        }
    }

    fun isRootDetected(): Boolean {

        val rootPaths = listOf(
            "/system/app/Superuser.apk",
            "/system/bin/su",
            "/system/xbin/su",
            "/sbin/su",
            "/system/su",
            "/vendor/bin/su",
            "/data/adb/magisk",
            "/sbin/.magisk"
        )

        if (rootPaths.any { File(it).exists() }) {
            return true
        }

        val buildTags = android.os.Build.TAGS ?: ""

        if (buildTags.contains("test-keys")) {
            return true
        }

        return false
    }

}