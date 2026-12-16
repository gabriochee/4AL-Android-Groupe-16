package com.esgi.a4alandroidgroupe16.ui.reminders

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.esgi.a4alandroidgroupe16.data.ReminderPreferences
import com.esgi.a4alandroidgroupe16.data.ReminderSettings

class ReminderViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = ReminderPreferences(application)

    internal var settings by mutableStateOf(preferences.load())
        private set

    fun setEnabled(enabled: Boolean) {
        update(settings.copy(enabled = enabled))
    }

    fun setTime(hour: Int, minute: Int) {
        update(settings.copy(hour = hour, minute = minute))
    }

    // Chaque changement est affiché et sauvegardé tout de suite, sans bouton "Enregistrer"
    private fun update(newSettings: ReminderSettings) {
        settings = newSettings
        preferences.save(newSettings)
    }
}
