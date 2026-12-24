package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.ai.AiEngineMode
import com.example.data.ai.AppSettings
import com.example.data.local.MessageEntity
import com.example.ui.components.LumiAnimatedAvatar
import com.example.ui.theme.AuroraTeal
import com.example.ui.theme.CranberryDeep
import com.example.ui.theme.CranberryLight
import com.example.ui.theme.FrostCream
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.HollyEmerald
import com.example.ui.theme.InkDark
import com.example.ui.theme.LanternGold
import com.example.ui.theme.LanternGoldLight
import com.example.ui.theme.MidnightPine
import com.example.ui.theme.PineBorder
import com.example.ui.theme.PineSurfaceElevated
import com.example.ui.theme.PineSurfaceHigh
import com.example.ui.theme.SnowMist

@Composable
fun VoiceScreen(
    settings: AppSettings,
    lastLumiMessage: MessageEntity?,
    isListening: Boolean,
    isSpeaking: Boolean,
    isGenerating: Boolean,
    partialTranscript: String,
    audioLevel: Float,
    voiceError: String?,
    onBack: () -> Unit,
    onToggleMic: () -> Unit,
    onToggleMute: () -> Unit,
    onReplayLast: () -> Unit,
    onSwitchToChat: () -> Unit,
    onClearVoiceError: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var permissionDenied by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDenied = false
            onToggleMic()
        } else {
            permissionDenied = true
        }
    }

    val stateLabel = when {
        isListening -> "Je t’écoute…"
        isGenerating -> "LUMI réfléchit…"
        isSpeaking -> "LUMI te répond à voix haute"
        else -> "Appuie sur le micro pour parler"
    }

    val stateColor = when {
        isListening -> CranberryLight
        isGenerating -> LanternGoldLight
        isSpeaking -> AuroraTeal
        else -> LanternGold
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        stateColor.copy(alpha = 0.14f),
                        Color.Transparent
                    )
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Barre supérieure
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = FrostWhite
                    )
                }
                Text(
                    text = "Studio vocal",
                    style = MaterialTheme.typography.titleLarge,
                    color = FrostCream
                )
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier.testTag("voice_mute_button")
                ) {
                    Icon(
                        imageVector = if (settings.ttsEnabled) {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        },
                        contentDescription = stringResource(R.string.cd_mute),
                        tint = if (settings.ttsEnabled) LanternGoldLight else SnowMist
                    )
                }
            }

            if (settings.engineMode == AiEngineMode.DEMO) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = LanternGold.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, LanternGold.copy(alpha = 0.45f)),
                    modifier = Modifier.padding(top = 6.dp)
                ) {
                    Text(
                        text = "Mode démonstration · Réponses préprogrammées",
                        style = MaterialTheme.typography.labelSmall,
                        color = LanternGoldLight,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Grand portrait animé de LUMI réactif au son
            LumiAnimatedAvatar(
                size = 186.dp,
                isListening = isListening,
                isSpeaking = isSpeaking,
                isThinking = isGenerating,
                audioLevel = audioLevel
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "LUMI",
                style = MaterialTheme.typography.displayMedium,
                color = LanternGoldLight
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stateLabel,
                style = MaterialTheme.typography.titleMedium,
                color = stateColor,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Transcription vocale en direct
            AnimatedVisibility(visible = isListening || partialTranscript.isNotBlank()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = CranberryDeep.copy(alpha = 0.5f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CranberryLight.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = if (partialTranscript.isNotBlank()) {
                            "« $partialTranscript »"
                        } else {
                            "Parle naturellement en français…"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = FrostCream,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            // Dernière réponse de LUMI
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = PineSurfaceElevated.copy(alpha = 0.92f),
                border = androidx.compose.foundation.BorderStroke(1.dp, PineBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (lastLumiMessage != null && lastLumiMessage.content.isNotBlank()) {
                            lastLumiMessage.content
                        } else {
                            "Flinka ! Appuie sur le grand micro doré ci-dessous et parle-moi comme à un ami de l’atelier."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = FrostCream,
                        textAlign = TextAlign.Center
                    )
                    if (lastLumiMessage != null && lastLumiMessage.content.isNotBlank()) {
                        IconButton(
                            onClick = onReplayLast,
                            modifier = Modifier.testTag("voice_replay_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = "Réécouter la dernière réponse",
                                tint = LanternGold
                            )
                        }
                    }
                }
            }

            // Gestion claire des erreurs / permission micro
            AnimatedVisibility(visible = voiceError != null || permissionDenied) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = PineSurfaceHigh,
                    border = androidx.compose.foundation.BorderStroke(1.dp, CranberryLight.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (permissionDenied) {
                                "L’autorisation du microphone est nécessaire pour parler à LUMI. Vous pouvez l’activer dans les réglages Android ou écrire à LUMI."
                            } else {
                                voiceError.orEmpty()
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = FrostCream,
                            textAlign = TextAlign.Center
                        )
                        OutlinedButton(
                            onClick = {
                                permissionDenied = false
                                onClearVoiceError()
                            }
                        ) {
                            Text("Compris", color = LanternGoldLight)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Grand bouton microphone
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(CircleShape)
                    .background(if (isListening) CranberryLight else LanternGold)
                    .border(
                        width = 4.dp,
                        color = (if (isListening) CranberryLight else LanternGoldLight).copy(alpha = 0.45f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = {
                        if (isListening) {
                            onToggleMic()
                        } else {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                onToggleMic()
                            } else {
                                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("voice_main_mic_button")
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                        contentDescription = stringResource(
                            if (isListening) R.string.cd_mic_stop else R.string.cd_mic_start
                        ),
                        tint = if (isListening) MidnightPine else InkDark,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (isListening) "Toucher pour arrêter" else "Toucher pour parler",
                style = MaterialTheme.typography.labelLarge,
                color = SnowMist
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedButton(
                onClick = onSwitchToChat,
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(50.dp)
                    .testTag("voice_switch_chat_button"),
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, PineBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = PineSurfaceElevated,
                    contentColor = FrostCream
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChatBubble,
                    contentDescription = null,
                    tint = HollyEmerald,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Écrire à la place")
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
