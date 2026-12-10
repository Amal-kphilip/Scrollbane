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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amalkphilip.scrollbane.core.designsystem.component.GradientHeader
import com.amalkphilip.scrollbane.core.designsystem.component.PrimaryButton3D
import com.amalkphilip.scrollbane.core.designsystem.component.ScrollbaneCard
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
    val colors = ScrollbaneTheme.colors
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(colors.surface)
                .navigationBarsPadding(),
    ) {
        GradientHeader(modifier = Modifier.weight(1f)) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(36.dp),
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
                ScrollbaneCard {
                    val label = intention?.appLabel ?: pkg
                    val exhausted = intention?.isExhausted == true
                    Text(
                        text = if (exhausted) "$label limit reached" else "Open $label?",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    val subtitle =
                        when {
                            intention == null -> "Checking your daily intention..."
                            exhausted ->
                                "You’ve used ${intention.opensToday}/${intention.maxOpensPerDay} opens today."
                            else ->
                                "${intention.remainingOpens}/${intention.maxOpensPerDay} left today • " +
                                    "${intention.minutesPerOpen} min per open"
                        }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (exhausted) colors.danger else colors.textSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val canOpen = intention != null && !intention.isExhausted
            PrimaryButton3D(
                text = if (canOpen) "Open (${intention!!.minutesPerOpen} min)" else "Go Home",
                onClick = {
                    if (canOpen && intention != null) {
                        onOpen(intention)
                    } else {
                        onGoHome()
                    }
                },
            )
            if (canOpen) {
                OutlinedButton(
                    onClick = onGoHome,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Cancel")
                }
            }
        }
    }
}
