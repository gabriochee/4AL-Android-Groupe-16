package com.esgi.a4alandroidgroupe16

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.esgi.a4alandroidgroupe16.ui.auth.AuthViewModel
import com.esgi.a4alandroidgroupe16.ui.auth.LoginScreen
import com.esgi.a4alandroidgroupe16.ui.auth.RegisterScreen
import com.esgi.a4alandroidgroupe16.ui.decks.DecksApp
import com.esgi.a4alandroidgroupe16.ui.home.HomeScreen
import com.esgi.a4alandroidgroupe16.ui.home.HomeViewModel
import com.esgi.a4alandroidgroupe16.ui.review.DemoReviewScreen
import com.esgi.a4alandroidgroupe16.ui.review.ReviewViewModel
import com.esgi.a4alandroidgroupe16.ui.review.DailyPhrasesDeck
import com.esgi.a4alandroidgroupe16.ui.reminders.ReminderScreen
import com.esgi.a4alandroidgroupe16.ui.reminders.ReminderViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                val authViewModel: AuthViewModel = viewModel()
                val reviewViewModel: ReviewViewModel = viewModel()
                val state by authViewModel.uiState
                    .collectAsStateWithLifecycle()
                val userId = authViewModel.currentUserId.collectAsStateWithLifecycle().value

                var showRegister by rememberSaveable {
                    mutableStateOf(false)
                }
                var showDemoReview by rememberSaveable(userId) { mutableStateOf(false) }
                var showDeckLibrary by rememberSaveable(userId) { mutableStateOf(false) }
                val deck = DailyPhrasesDeck
                val preferences = remember { getSharedPreferences("deck_languages", MODE_PRIVATE) }
                val deckKey = "$userId/${deck.id}"
                var languageCode by remember(deckKey) {
                    mutableStateOf(preferences.getString(deckKey, deck.variants.first().target.code))
                }
                val variant = deck.variants.find { it.target.code == languageCode } ?: deck.variants.first()
                var showReminders by rememberSaveable(userId) { mutableStateOf(false) }

                // QUand l'utilisateur veut revenir en arrière, sans ça, ça lui fait quitter l'app
                // au lieu de revenir proprement sur l'écran précédent
                BackHandler(
                    enabled = userId == null && showRegister
                ) {
                    if (!state.isLoading) {
                        authViewModel.clearError()
                        showRegister = false
                    }
                }
                BackHandler(enabled = userId != null && showDeckLibrary) {
                    showDeckLibrary = false
                }

                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        // Padding auto qui assure d'avoir du contenu hors des elements de l'appareil (tout le temps en dessous de la barre d'état par exemple)
                        .safeDrawingPadding()
                ) {
                    when {
                        userId != null && showReminders -> {
                            val reminderViewModel: ReminderViewModel = viewModel()
                            BackHandler { showReminders = false }

                            ReminderScreen(
                                settings = reminderViewModel.settings,
                                onEnabledChange = reminderViewModel::setEnabled,
                                onTimeChange = reminderViewModel::setTime,
                                onBack = { showReminders = false },
                                modifier = Modifier.padding(24.dp)
                            )
                        }

                        userId != null && showDemoReview -> {
                            BackHandler {
                                if (!reviewViewModel.isSaving && !reviewViewModel.isLoading) showDemoReview = false
                            }
                            DemoReviewScreen(userId, variant, reviewViewModel, onFinish = { showDemoReview = false })
                        }

                        userId != null && showDeckLibrary -> {
                            DecksApp(
                                userId = userId,
                                onClose = { showDeckLibrary = false },
                            )
                        }

                        userId != null -> {
                            val homeViewModel: HomeViewModel = viewModel()
                            // Recharge l'accueil à l'arrivée sur l'écran (donc aussi après une session)
                            // et quand on change la langue du deck de démo
                            LaunchedEffect(userId, variant) {
                                homeViewModel.load(userId, variant.cards.map { it.id })
                            }

                            Column(
                                
                                modifier = Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
                                verticalArrangement =
                                    Arrangement.spacedBy(16.dp)
                            ) {
                                HomeScreen(
                                    dueCount = homeViewModel.dueCount,
                                    // Un seul deck de démo tant que la bibliothèque n'existe pas
                                    deckCount = 1,
                                    xp = homeViewModel.xp,
                                    onStartReview = {
                                        reviewViewModel.startSession(userId, variant)
                                        showDemoReview = true
                                    }
                                )

                                Text(stringResource(R.string.demo_deck_language))
                                var choosingLanguage by remember { mutableStateOf(false) }
                                Box {
                                    OutlinedButton(onClick = { choosingLanguage = true }) {
                                        Text(stringResource(variant.target.label))
                                    }
                                    DropdownMenu(expanded = choosingLanguage, onDismissRequest = { choosingLanguage = false }) {
                                        for (option in deck.variants) {
                                            DropdownMenuItem(
                                                text = { Text(stringResource(option.target.label)) },
                                                onClick = {
                                                    languageCode = option.target.code
                                                    preferences.edit().putString(deckKey, option.target.code).apply()
                                                    choosingLanguage = false
                                                }
                                            )
                                        }
                                    }
                                }
                                
                                Button(onClick = { showDeckLibrary = true }) {
                                    Text(stringResource(R.string.open_deck_library))
                                }

                                Button(onClick = { showReminders = true }) {
                                    Text(stringResource(R.string.open_reminders))
                                }

                                Button(
                                    onClick = {
                                        authViewModel.logout()
                                        showRegister = false
                                        showDeckLibrary = false
                                    }
                                ) {
                                    Text(stringResource(R.string.sign_out))
                                }
                            }
                        }

                        showRegister -> {
                            RegisterScreen(
                                state = state,
                                onRegister = authViewModel::register,
                                onBackToLogin = {
                                    authViewModel.clearError()
                                    showRegister = false
                                }
                            )
                        }

                        else -> {
                            LoginScreen(
                                state = state,
                                onLogin = authViewModel::login,
                                onOpenRegister = {
                                    authViewModel.clearError()
                                    showRegister = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
