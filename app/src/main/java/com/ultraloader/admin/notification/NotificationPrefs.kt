package com.ultraloader.admin.notification

import android.content.Context
import android.content.SharedPreferences

object NotificationPrefs {
    private const val PREF_NAME = "ultraloader_notification_prefs"
    private const val KEY_ENABLED = "notif_enabled"
    const val KEY_TRANSACTIONS = "notif_transactions"
    const val KEY_TOPUPS = "notif_topups"
    const val KEY_BALANCE = "notif_balance"
    const val KEY_ADMIN_REG = "notif_admin_reg"
    const val KEY_SUBADMIN_REG = "notif_subadmin_reg"
    const val KEY_KEYS = "notif_keys"
    const val KEY_PAYMENTS = "notif_payments"
    const val KEY_SYSTEM = "notif_system"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun isEnabled(context: Context): Boolean = getPrefs(context).getBoolean(KEY_ENABLED, true)
    fun setEnabled(context: Context, value: Boolean) = getPrefs(context).edit().putBoolean(KEY_ENABLED, value).apply()

    fun isCategoryEnabled(context: Context, type: String?): Boolean {
        if (!isEnabled(context)) return false
        val prefs = getPrefs(context)
        return when (type) {
            "transaction" -> prefs.getBoolean(KEY_TRANSACTIONS, true)
            "topup" -> prefs.getBoolean(KEY_TOPUPS, true)
            "balance" -> prefs.getBoolean(KEY_BALANCE, true)
            "admin_reg" -> prefs.getBoolean(KEY_ADMIN_REG, true)
            "subadmin_reg" -> prefs.getBoolean(KEY_SUBADMIN_REG, true)
            "key" -> prefs.getBoolean(KEY_KEYS, true)
            "payment" -> prefs.getBoolean(KEY_PAYMENTS, true)
            "system", "update", "flash" -> prefs.getBoolean(KEY_SYSTEM, true)
            else -> true
        }
    }

    fun getCategoryPref(context: Context, key: String): Boolean = getPrefs(context).getBoolean(key, true)
    fun setCategoryPref(context: Context, key: String, value: Boolean) = getPrefs(context).edit().putBoolean(key, value).apply()

    val categories = mapOf(
        KEY_TRANSACTIONS to "Transaction Requests",
        KEY_TOPUPS to "Top-Up Requests",
        KEY_BALANCE to "Balance Additions",
        KEY_ADMIN_REG to "Admin Registrations",
        KEY_SUBADMIN_REG to "Subadmin Registrations",
        KEY_KEYS to "Activation Keys",
        KEY_PAYMENTS to "Payment Verifications",
        KEY_SYSTEM to "System Alerts & Updates"
    )
}
