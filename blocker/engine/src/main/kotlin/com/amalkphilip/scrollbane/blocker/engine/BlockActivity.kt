package com.amalkphilip.scrollbane.blocker.engine

import android.os.Bundle
import android.os.SystemClock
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amalkphilip.scrollbane.core.designsystem.component.PrimaryButton3D
import com.amalkphilip.scrollbane.core.designsystem.component.Scrollbane3DBadge
import com.amalkphilip.scrollbane.core.designsystem.theme.ScrollbaneTheme
import com.amalkphilip.scrollbane.core.domain.repository.ActiveSessionRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BlockActivity : ComponentActivity() {
    @Inject
    lateinit var activeSessionRepository: ActiveSessionRepository

    @Inject
    lateinit var sessionController: SessionController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val blockedLabel = intent.getStringExtra(BlockerLauncher.EXTRA_BLOCKED_LABEL).orEmpty()

        setContent {
            val activeSession by activeSessionRepository.activeSession
                .collectAsStateWithLifecycle(initialValue = null)
            val scope = rememberCoroutineScope()

            BackHandler {
                BlockerLauncher.goHome(this)
                finish()
            }

            ScrollbaneTheme {
                BlockScreenContent(
                    blockedLabel = blockedLabel.ifEmpty { "this app" },
                    remainingSeconds =
                        activeSession?.let { session ->
                            (session.remainingMs(SystemClock.elapsedRealtime()) / 1000L).coerceAtLeast(0L)
                        } ?: 0L,
                    beastMode = activeSession?.strict == true,
                    onGoHome = {
                        BlockerLauncher.goHome(this)
                        finish()
                    },
                    onEmergencyUnlock = { phrase ->
                        val id = activeSession?.id ?: return@BlockScreenContent
                        scope.launch {
                            sessionController.emergencyUnlock(id, phrase)
                            finish()
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun BlockScreenContent(
    blockedLabel: String,
    remainingSeconds: Long,
    beastMode: Boolean,
    onGoHome: () -> Unit,
    onEmergencyUnlock: (String) -> Unit,
) {
    var liveRemaining by remember(remainingSeconds) { mutableLongStateOf(remainingSeconds) }
    var showHowToUnlock by remember { mutableStateOf(false) }
    var showEmergencyDialog by remember { mutableStateOf(false) }

    LaunchedEffect(remainingSeconds) {
        liveRemaining = remainingSeconds
        while (liveRemaining > 0L) {
            delay(1_000L)
            liveRemaining = (liveRemaining - 1L).coerceAtLeast(0L)
        }
    }

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF0E4DF7), Color(0xFF0028B5)),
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

            if (showHowToUnlock) {
                HowToUnlockContent(onAcknowledge = { showHowToUnlock = false })
            } else {
                StandardShieldContent(
                    blockedLabel = blockedLabel,
                    liveRemaining = liveRemaining,
                    beastMode = beastMode,
                    onGoHome = onGoHome,
                    onUnlockTap = {
                        if (beastMode) {
                            showEmergencyDialog = true
                        } else {
                            showHowToUnlock = true
                        }
                    },
                )
            }
        }
    }

    if (showEmergencyDialog) {
        EmergencyUnlockDialog(
            onDismiss = { showEmergencyDialog = false },
            onConfirm = { phrase ->
                showEmergencyDialog = false
                onEmergencyUnlock(phrase)
            },
        )
    }
}

@Composable
private fun StandardShieldContent(
    blockedLabel: String,
    liveRemaining: Long,
    beastMode: Boolean,
    onGoHome: () -> Unit,
    onUnlockTap: () -> Unit,
) {
    if (beastMode) {
        Box(
            modifier =
                Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
        ) {
            Text(
                text = "BEAST MODE • ${formatShieldRemaining(liveRemaining)} LEFT",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
    }

    Text(
        text = "Staying Focused",
        style = MaterialTheme.typography.displayMedium,
        color = Color.White,
        textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(12.dp))
    Text(
        text =
            "Complete your Focus Session\nbefore using $blockedLabel" +
                if (!beastMode && liveRemaining > 0L) " (${formatShieldRemaining(liveRemaining)} left)" else "",
        style = MaterialTheme.typography.bodyLarge,
        color = Color.White.copy(alpha = 0.90f),
        textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(28.dp))
    PrimaryButton3D(
        text = "Defeat the Scroll",
        containerColor = Color.White,
        edgeColor = Color(0xFFB5CCFF).copy(alpha = 0.45f),
        contentColor = Color(0xFF0033E6),
        onClick = onGoHome,
    )
    Spacer(modifier = Modifier.height(10.dp))
    TextButton(onClick = onUnlockTap) {
        Text(
            text = if (beastMode) "Emergency Unlock?" else "Unlock?",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
            color = Color.White.copy(alpha = 0.92f),
        )
    }
}

@Composable
private fun HowToUnlockContent(onAcknowledge: () -> Unit) {
    Text(
        text = "How to unlock 👇",
        style = MaterialTheme.typography.displayMedium,
        color = Color.White,
        textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(14.dp))
    Text(
        text = "Open Scrollbane and tap \"Give Up\"",
        style = MaterialTheme.typography.bodyLarge,
        color = Color.White.copy(alpha = 0.92f),
        textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(18.dp))
    Text(
        text =
            "DON'T delete Scrollbane while your apps are blocked — " +
                "ending from inside the app forfeits session XP cleanly.",
        style = MaterialTheme.typography.bodyLarge,
        color = Color.White.copy(alpha = 0.88f),
        textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(28.dp))
    PrimaryButton3D(
        text = "OK",
        containerColor = Color.White,
        edgeColor = Color(0xFFB5CCFF).copy(alpha = 0.45f),
        contentColor = Color(0xFF0033E6),
        onClick = onAcknowledge,
    )
}

@Composable
private fun EmergencyUnlockDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val targetPhrase =
        remember {
            listOf(
                "i forfeit my xp to exit beast mode early",
                "scrollbane protect my focus not my impulses",
                "ending beast mode forfeits all session xp",
            ).random()
        }
    var typed by remember { mutableStateOf("") }
    var waitSeconds by remember { mutableIntStateOf(60) }

    LaunchedEffect(Unit) {
        while (waitSeconds > 0) {
            delay(1_000L)
            waitSeconds -= 1
        }
    }

    val phraseMatches = typed.trim().equals(targetPhrase, ignoreCase = true)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Emergency Unlock") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text =
                        "Ending Beast Mode early forfeits all XP for this session and logs the unlock. " +
                            "Wait $waitSeconds seconds and type the phrase below:",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "\"$targetPhrase\"",
                    style = MaterialTheme.typography.labelLarge,
                    color = ScrollbaneTheme.colors.danger,
                )
                OutlinedTextField(
                    value = typed,
                    onValueChange = { typed = it },
                    placeholder = { Text("Type the exact phrase") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = phraseMatches && waitSeconds == 0,
                onClick = { onConfirm(typed.trim()) },
            ) {
                Text(if (waitSeconds > 0) "Wait (${waitSeconds}s)" else "Unlock & Forfeit XP")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Stay Focused")
            }
        },
    )
}

private fun formatShieldRemaining(totalSec: Long): String {
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return if (h > 0L) "${h}h ${m}m" else "%d:%02d".format(m, s)
}
