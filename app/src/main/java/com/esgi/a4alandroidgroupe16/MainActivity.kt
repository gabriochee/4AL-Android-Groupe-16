package com.esgi.a4alandroidgroupe16

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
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
import com.esgi.a4alandroidgroupe16.ui.progression.ProgressionScreen
import com.esgi.a4alandroidgroupe16.ui.progression.ProgressionViewModel
import com.esgi.a4alandroidgroupe16.ui.review.ReviewScreen
import com.esgi.a4alandroidgroupe16.ui.review.ReviewViewModel
import com.esgi.a4alandroidgroupe16.ui.theme.AppTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AppTheme {
                val authViewModel: AuthViewModel = viewModel()
                val reviewViewModel: ReviewViewModel = viewModel()
                val state by authViewModel.uiState
                    .collectAsStateWithLifecycle()
                val userId = authViewModel.currentUserId.collectAsStateWithLifecycle().value

                var showRegister by rememberSaveable {
                    mutableStateOf(false)
                }
                var showDailyReview by rememberSaveable(userId) { mutableStateOf(false) }
                var showProgression by rememberSaveable(userId) { mutableStateOf(false) }
                var showDeckLibrary by rememberSaveable(userId) { mutableStateOf(false) }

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
                        userId != null && showDailyReview -> {
                            BackHandler {
                                if (!reviewViewModel.isSaving && !reviewViewModel.isLoading) showDailyReview = false
                            }
                            ReviewScreen(
                                userId = userId,
                                reviewViewModel = reviewViewModel,
                                onStart = { reviewViewModel.startSession(userId) },
                                onFinish = { showDailyReview = false }
                            )
                        }

                        userId != null && showDeckLibrary -> {
                            DecksApp(
                                userId = userId,
                                onClose = { showDeckLibrary = false },
                            )
                        }

                        userId != null && showProgression -> {
                            val progressionViewModel: ProgressionViewModel = viewModel(key = "progression-$userId")
                            LaunchedEffect(userId) { progressionViewModel.load(userId) }
                            BackHandler { showProgression = false }

                            ProgressionScreen(
                                xp = progressionViewModel.xp,
                                streak = progressionViewModel.streak,
                                onBack = { showProgression = false },
                                modifier = Modifier.padding(24.dp)
                            )
                        }

                        userId != null -> {
                            val homeViewModel: HomeViewModel = viewModel(key = "home-$userId")
                            LaunchedEffect(userId) {
                                homeViewModel.load(userId)
                            }

                            Column(
                                modifier = Modifier.padding(24.dp),
                                verticalArrangement =
                                    Arrangement.spacedBy(16.dp)
                            ) {
                                if (homeViewModel.loadFailed) {
                                    Text(stringResource(R.string.deck_load_error))
                                    TextButton(onClick = { homeViewModel.load(userId) }) {
                                        Text(stringResource(R.string.retry_review))
                                    }
                                } else {
                                    HomeScreen(
                                        dueCount = homeViewModel.dueCount,
                                        deckCount = homeViewModel.deckCount,
                                        xp = homeViewModel.xp,
                                        onOpenProgression = { showProgression = true },
                                        onStartReview = {
                                            reviewViewModel.startSession(userId)
                                            showDailyReview = true
                                        }
                                    )
                                }
                                
                                Button(onClick = { showDeckLibrary = true }) {
                                    Text(stringResource(R.string.open_deck_library))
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
