package com.arcadia.aiscompose.security

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import java.security.MessageDigest

object SignatureVerifier {

    // Ganti dengan SHA-256 sertifikat RELEASE Anda.
    private const val EXPECTED_SHA256 =
        "0FA45BE2AE0E7DCC26B34CF6F176214CD71381CC4DCD1CD4DA6012FFC66062DE"

    fun verify(context: Context): Boolean {

        return try {

            val packageInfo =
                if (Build.VERSION.SDK_INT >= 28) {
                    context.packageManager.getPackageInfo(
                        context.packageName,
                        PackageManager.GET_SIGNING_CERTIFICATES
                    )
                } else {
                    @Suppress("DEPRECATION")
                    context.packageManager.getPackageInfo(
                        context.packageName,
                        PackageManager.GET_SIGNATURES
                    )
                }

            val signatures =
                if (Build.VERSION.SDK_INT >= 28) {
                    val signingInfo =
                        packageInfo.signingInfo ?: return false

                    if (signingInfo.hasMultipleSigners()) {
                        signingInfo.apkContentsSigners
                    } else {
                        signingInfo.signingCertificateHistory
                    }
                } else {
                    @Suppress("DEPRECATION")
                    packageInfo.signatures ?: return false
                }

            signatures.any { signature ->

                val digest = MessageDigest
                    .getInstance("SHA-256")
                    .digest(signature.toByteArray())

                val fingerprint = digest.joinToString("") {
                    "%02X".format(it)
                }

                fingerprint.equals(
                    EXPECTED_SHA256,
                    ignoreCase = true
                )
            }

        } catch (e: Exception) {
            false
        }
    }
}
