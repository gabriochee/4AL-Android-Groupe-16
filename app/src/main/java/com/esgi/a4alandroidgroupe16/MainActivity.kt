package com.esgi.a4alandroidgroupe16

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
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
import com.esgi.a4alandroidgroupe16.ui.review.DemoReviewScreen
import com.esgi.a4alandroidgroupe16.ui.review.ReviewViewModel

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

                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        // Padding auto qui assure d'avoir du contenu hors des elements de l'appareil (tout le temps en dessous de la barre d'état par exemple)
                        .safeDrawingPadding()
                ) {
                    when {
                        userId != null && showDemoReview -> {
                            BackHandler {
                                if (!reviewViewModel.isSaving && !reviewViewModel.isLoading) showDemoReview = false
                            }
                            DemoReviewScreen(userId, reviewViewModel, onFinish = { showDemoReview = false })
                        }

                        userId != null -> {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                verticalArrangement =
                                    Arrangement.spacedBy(16.dp)
                            ) {
                                Text(stringResource(R.string.login_success))
                                Text(stringResource(R.string.account_id, userId))

                                Button(onClick = {
                                    reviewViewModel.startSession(userId)
                                    showDemoReview = true
                                }) {
                                    Text(stringResource(R.string.start_demo_review))
                                }

                                Button(
                                    onClick = {
                                        authViewModel.logout()
                                        showRegister = false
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
