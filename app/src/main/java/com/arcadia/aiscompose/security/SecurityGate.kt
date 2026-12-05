package com.arcadia.aiscompose.security

import android.content.Context


object SecurityGate {

    fun isAppTrusted(context: Context): Boolean {

        // 1. Validate release signature
        if (!SignatureVerifier.verify(context)) {
            return false
        }

        // 2. Block active debugger
        if (SecurityGuard.isDebuggerDetected()) {
            return false
        }

        return true
    }

    fun isDeviceRooted(): Boolean {
        return SecurityGuard.isRootDetected()
    }
}
