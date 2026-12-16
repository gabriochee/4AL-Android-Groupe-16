package com.esgi.a4alandroidgroupe16.data

import android.content.Context

// Réglages du rappel quotidien : désactivé par défaut, à 19 h 00
internal data class ReminderSettings(
    val enabled: Boolean = false,
    val hour: Int = 19,
    val minute: Int = 0
)

// Sauvegarde les réglages sur le téléphone, ils sont conservés quand on ferme l'app
internal class ReminderPreferences(context: Context) {
    private val preferences = context.getSharedPreferences("reminders", Context.MODE_PRIVATE)

    fun load(): ReminderSettings {
        // Si rien n'a encore été enregistré, on prend les valeurs par défaut
        val default = ReminderSettings()
        return ReminderSettings(
            enabled = preferences.getBoolean("enabled", default.enabled),
            hour = preferences.getInt("hour", default.hour),
            minute = preferences.getInt("minute", default.minute)
        )
    }

    fun save(settings: ReminderSettings) {
        preferences.edit()
            .putBoolean("enabled", settings.enabled)
            .putInt("hour", settings.hour)
            .putInt("minute", settings.minute)
            .apply()
    }
}
