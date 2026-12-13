package com.amalkphilip.scrollbane.blocker.engine

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amalkphilip.scrollbane.core.designsystem.component.PrimaryButton3D
import com.amalkphilip.scrollbane.core.designsystem.component.Scrollbane3DBadge
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme
import com.amalkphilip.scrollbane.core.domain.model.AppIntention
import com.amalkphilip.scrollbane.core.domain.repository.IntentionRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@AndroidEntryPoint
class IntentionInterstitialActivity : ComponentActivity() {
    @Inject
    lateinit var intentionRepository: IntentionRepository

    @Inject
    lateinit var intentionGatekeeper: IntentionGatekeeper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val pkg = intent.getStringExtra(BlockerLauncher.EXTRA_BLOCKED_PACKAGE).orEmpty()

        setContent {
            var intention by remember { mutableStateOf<AppIntention?>(null) }
            val today = remember { LocalDate.now().toString() }
            val scope = rememberCoroutineScope()

            LaunchedEffect(pkg) {
                intention = intentionRepository.getIntentionForApp(pkg, today)
            }

            BackHandler {
                BlockerLauncher.goHome(this)
                finish()
            }

            ScrollbaneTheme {
                IntentionInterstitialContent(
                    pkg = pkg,
                    intention = intention,
                    onOpen = { current ->
                        scope.launch {
                            intentionRepository.recordOpen(pkg, today)
                            intentionGatekeeper.grantPassAndScheduleExpiry(
                                context = applicationContext,
                                packageName = pkg,
                                appLabel = current.appLabel,
                                minutes = current.minutesPerOpen,
                            )
                            finish()
                        }
                    },
                    onGoHome = {
                        BlockerLauncher.goHome(this)
                        finish()
                    },
                )
            }
        }
    }
}

@Composable
private fun IntentionInterstitialContent(
    pkg: String,
    intention: AppIntention?,
    onOpen: (AppIntention) -> Unit,
    onGoHome: () -> Unit,
) {
    val label = intention?.appLabel ?: pkg.substringAfterLast('.')
    val exhausted = intention?.isExhausted == true
    val canOpen = intention != null && !exhausted

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF0E298C), Color(0xFF040D36)),
                    ),
                )
                .statusBarsPadding()
                .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Scrollbane3DBadge(darkSlateStyle = true, size = 116.dp)
            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = if (exhausted) "$label Limit Reached" else "Open $label?",
                style = MaterialTheme.typography.displayMedium,
                color = Color.White,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(14.dp))

            val limitLine =
                if (intention != null) {
                    "Don't open this app more than ${intention.maxOpensPerDay} times today"
                } else {
                    "Checking your daily intention..."
                }
            Text(
                text = limitLine,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.88f),
                textAlign = TextAlign.Center,
            )

            if (intention != null) {
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "${intention.opensToday}/${intention.maxOpensPerDay} Opens Today",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                    color = if (exhausted) Color(0xFFFF8A80) else Color.White.copy(alpha = 0.90f),
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            PrimaryButton3D(
                text = "Nevermind",
                containerColor = Color(0xFF0A4DF5),
                edgeColor = Color(0xFF062C9E),
                contentColor = Color.White,
                onClick = onGoHome,
            )

            if (canOpen && intention != null) {
                Spacer(modifier = Modifier.height(10.dp))
                TextButton(onClick = { onOpen(intention) }) {
                    Text(
                        text = "Open $label for ${intention.minutesPerOpen} min",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                        color = Color.White.copy(alpha = 0.92f),
                    )
                }
            }
        }
    }
}
