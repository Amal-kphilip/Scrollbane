package com.amalkphilip.scrollbane

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.amalkphilip.scrollbane.core.designsystem.catalog.DesignSystemCatalogScreen
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme
import com.amalkphilip.scrollbane.core.domain.repository.UserPreferencesRepository
import com.amalkphilip.scrollbane.feature.onboarding.OnboardingRoute
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.map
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val systemDark = isSystemInDarkTheme()
            var isDarkTheme by remember(systemDark) { mutableStateOf(systemDark) }
            val onboardingDone by remember {
                userPreferencesRepository.preferences.map { it.onboardingCompleted }
            }.collectAsStateWithLifecycle(initialValue = null)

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
