package com.amalkphilip.scrollbane.blocker.engine

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amalkphilip.scrollbane.core.designsystem.component.FlipClock
import com.amalkphilip.scrollbane.core.designsystem.component.GradientHeader
import com.amalkphilip.scrollbane.core.designsystem.component.PrimaryButton3D
import com.amalkphilip.scrollbane.core.designsystem.component.ScrollbaneCard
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
        val blockedPkg = intent.getStringExtra(BlockerLauncher.EXTRA_BLOCKED_PACKAGE).orEmpty()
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
                    blockedPackage = blockedPkg,
                    blockedLabel = blockedLabel.ifEmpty { "This app" },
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
    blockedPackage: String,
    blockedLabel: String,
    remainingSeconds: Long,
    beastMode: Boolean,
    onGoHome: () -> Unit,
    onEmergencyUnlock: (String) -> Unit,
) {
    val colors = ScrollbaneTheme.colors
    var liveRemaining by remember(remainingSeconds) { mutableLongStateOf(remainingSeconds) }
    var showEmergencyDialog by remember { mutableStateOf(false) }

    LaunchedEffect(remainingSeconds) {
        liveRemaining = remainingSeconds
        while (liveRemaining > 0L) {
            delay(1_000L)
            liveRemaining = (liveRemaining - 1L).coerceAtLeast(0L)
        }
    }

    val iconBitmap = rememberBlockedAppIcon(blockedPackage)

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
                BlockedAppHero(iconBitmap = iconBitmap, blockedLabel = blockedLabel)
                Spacer(modifier = Modifier.height(24.dp))
                ScrollbaneCard {
                    if (beastMode) {
                        Box(
                            modifier =
                                Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .clip(CircleShape)
                                    .background(colors.dangerBg)
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = "BEAST MODE ACTIVE",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.danger,
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                    }
                    FlipClock(
                        totalSeconds = liveRemaining,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    )
                }
            }
        }

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PrimaryButton3D(
                text = "Go Home",
                leadingIcon = Icons.Rounded.Home,
                onClick = onGoHome,
            )
            if (beastMode) {
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = { showEmergencyDialog = true }) {
                    Text(
                        text = "Emergency Unlock",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                    )
                }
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
private fun BlockedAppHero(
    iconBitmap: ImageBitmap?,
    blockedLabel: String,
) {
    if (iconBitmap != null) {
        Image(
            bitmap = iconBitmap,
            contentDescription = blockedLabel,
            modifier =
                Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(18.dp)),
        )
    } else {
        Box(
            modifier =
                Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(36.dp),
            )
        }
    }
    Spacer(modifier = Modifier.height(16.dp))
    Text(
        text = "You’re focusing",
        style = MaterialTheme.typography.displayMedium,
        color = Color.White,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = "$blockedLabel is blocked right now. Defeat the scroll.",
        style = MaterialTheme.typography.bodyLarge,
        color = Color.White.copy(alpha = 0.9f),
        textAlign = TextAlign.Center,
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

@Composable
private fun rememberBlockedAppIcon(packageName: String): ImageBitmap? {
    val context = LocalContext.current
    return remember(packageName) {
        if (packageName.isBlank()) return@remember null
        runCatching {
            val drawable = context.packageManager.getApplicationIcon(packageName)
            drawable.toBitmapSafe().asImageBitmap()
        }.getOrNull()
    }
}

private fun Drawable.toBitmapSafe(): Bitmap {
    if (this is BitmapDrawable && bitmap != null) return bitmap
    val w = intrinsicWidth.takeIf { it > 0 } ?: 96
    val h = intrinsicHeight.takeIf { it > 0 } ?: 96
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    setBounds(0, 0, canvas.width, canvas.height)
    draw(canvas)
    return bmp
}
