package com.amalkphilip.scrollbane

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.amalkphilip.scrollbane.blocker.engine.BlockerLauncher
import com.amalkphilip.scrollbane.blocker.engine.SessionController
import com.amalkphilip.scrollbane.core.designsystem.catalog.DesignSystemCatalogScreen
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme
import com.amalkphilip.scrollbane.core.domain.model.BlockMode
import com.amalkphilip.scrollbane.core.domain.repository.ActiveSessionRepository
import com.amalkphilip.scrollbane.core.domain.repository.UserPreferencesRepository
import com.amalkphilip.scrollbane.feature.onboarding.OnboardingRoute
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import javax.inject.Inject

@Serializable
data object OnboardingNavRoute

@Serializable
data object DesignCatalogRoute

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository

    @Inject
    lateinit var activeSessionRepository: ActiveSessionRepository

    @Inject
    lateinit var sessionController: SessionController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val systemDark = isSystemInDarkTheme()
            var isDarkTheme by remember(systemDark) { mutableStateOf(systemDark) }
            val onboardingDone by remember {
                userPreferencesRepository.preferences.map { it.onboardingCompleted }
            }.collectAsStateWithLifecycle(initialValue = null)
            val activeSession by activeSessionRepository.activeSession
                .collectAsStateWithLifecycle(initialValue = null)
            val prefs by userPreferencesRepository.preferences
                .collectAsStateWithLifecycle(initialValue = null)
            val scope = rememberCoroutineScope()

            ScrollbaneTheme(darkTheme = isDarkTheme) {
                val done = onboardingDone ?: return@ScrollbaneTheme
                val navController = rememberNavController()
                val startRoute: Any = if (done) DesignCatalogRoute else OnboardingNavRoute

                NavHost(
                    navController = navController,
                    startDestination = startRoute,
                ) {
                    composable<OnboardingNavRoute> {
                        OnboardingRoute(
                            onFinished = {
                                navController.navigate(DesignCatalogRoute) {
                                    popUpTo(OnboardingNavRoute) { inclusive = true }
                                }
                            },
                        )
                    }
                    composable<DesignCatalogRoute> {
                        Column {
                            EngineStatusBar(
                                activeSessionId = activeSession?.id,
                                beastMode = activeSession?.strict == true,
                                onStartBeastTest = {
                                    scope.launch {
                                        val blocked = prefs?.blockedPackages.orEmpty()
                                        sessionController.startSession(
                                            durationMinutes = 15,
                                            mode = BlockMode.SPECIFIC_APPS,
                                            blockedPackages = blocked,
                                            strict = true,
                                        )
                                    }
                                },
                                onPreviewBlockScreen = {
                                    BlockerLauncher.launchBlockScreen(
                                        context = this@MainActivity,
                                        blockedPackage =
                                            prefs?.blockedPackages?.firstOrNull()
                                                ?: "com.instagram.android",
                                        blockedLabel = "Instagram",
                                        beastMode = activeSession?.strict == true,
                                    )
                                },
                                onEndSession = {
                                    val id = activeSession?.id ?: return@EngineStatusBar
                                    scope.launch { sessionController.endSessionEarly(id) }
                                },
                            )
                            DesignSystemCatalogScreen(
                                isDarkTheme = isDarkTheme,
                                onToggleTheme = { isDarkTheme = !isDarkTheme },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EngineStatusBar(
    activeSessionId: String?,
    beastMode: Boolean,
    onStartBeastTest: () -> Unit,
    onPreviewBlockScreen: () -> Unit,
    onEndSession: () -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(colors.card)
                .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (activeSessionId == null) {
            Button(onClick = onStartBeastTest) {
                Text("Start 15m Beast Test", style = MaterialTheme.typography.labelMedium)
            }
        } else {
            Button(onClick = onPreviewBlockScreen) {
                Text(
                    if (beastMode) "Test Block Screen (Beast)" else "Test Block Screen",
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            OutlinedButton(onClick = onEndSession) {
                Text("End", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
