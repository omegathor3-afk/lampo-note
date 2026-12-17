/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.security

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.fragment.app.FragmentActivity

class SecurityManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("space_ocean_security", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_VAULT_PIN = "vault_pin"
        private const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"
        private const val DEFAULT_PIN = "1234"
    }

    fun getVaultPin(): String {
        return prefs.getString(KEY_VAULT_PIN, DEFAULT_PIN) ?: DEFAULT_PIN
    }

    fun setVaultPin(pin: String) {
        prefs.edit().putString(KEY_VAULT_PIN, pin).apply()
    }

    fun isBiometricEnabled(): Boolean {
        return prefs.getBoolean(KEY_BIOMETRIC_ENABLED, true)
    }

    fun setBiometricEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BIOMETRIC_ENABLED, enabled).apply()
    }

    fun verifyPin(input: String): Boolean {
        return input == getVaultPin()
    }
}
