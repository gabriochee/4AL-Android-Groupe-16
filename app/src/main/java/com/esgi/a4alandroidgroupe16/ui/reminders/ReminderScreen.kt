package com.esgi.a4alandroidgroupe16.ui.reminders

import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.esgi.a4alandroidgroupe16.R
import com.esgi.a4alandroidgroupe16.data.ReminderSettings

// Écran "Rappels" : sans état, il affiche les réglages et signale les changements
@Composable
internal fun ReminderScreen(
    settings: ReminderSettings,
    onEnabledChange: (Boolean) -> Unit,
    onTimeChange: (hour: Int, minute: Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) {
            Text(stringResource(R.string.reminder_back))
        }

        Text(
            text = stringResource(R.string.reminder_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(BorderStroke(1.dp, Color(0xFFE0E0E0)), RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.reminder_daily), fontWeight = FontWeight.Medium)
                    Text(stringResource(R.string.reminder_description), style = MaterialTheme.typography.bodySmall)
                }
                Switch(checked = settings.enabled, onCheckedChange = onEnabledChange)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.reminder_time), Modifier.weight(1f), fontWeight = FontWeight.Medium)
                OutlinedButton(
                    // Ouvre l'horloge d'Android, réglée sur l'heure actuelle du rappel (true = format 24 h)
                    onClick = {
                        TimePickerDialog(
                            context,
                            { _, hour, minute -> onTimeChange(hour, minute) },
                            settings.hour,
                            settings.minute,
                            true
                        ).show()
                    },
                    // Choisir l'heure n'a de sens que si le rappel est activé
                    enabled = settings.enabled
                ) {
                    Text(stringResource(R.string.reminder_time_value, settings.hour, settings.minute))
                }
            }
        }
    }
}

// Aperçu dans Android Studio
@Preview(showBackground = true)
@Composable
private fun ReminderScreenPreview() {
    ReminderScreen(
        settings = ReminderSettings(enabled = true),
        onEnabledChange = {},
        onTimeChange = { _, _ -> },
        onBack = {},
        modifier = Modifier.padding(24.dp)
    )
}
