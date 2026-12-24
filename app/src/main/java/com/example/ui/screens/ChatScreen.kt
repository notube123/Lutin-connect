package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.ai.AiEngineMode
import com.example.data.ai.AppSettings
import com.example.data.local.MessageEntity
import com.example.ui.components.BrandAssetImage
import com.example.ui.theme.CranberryDeep
import com.example.ui.theme.CranberryLight
import com.example.ui.theme.FrostCream
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.HollyEmerald
import com.example.ui.theme.HollyEmeraldSoft
import com.example.ui.theme.InkDark
import com.example.ui.theme.LanternGold
import com.example.ui.theme.LanternGoldLight
import com.example.ui.theme.MidnightPine
import com.example.ui.theme.PineBorder
import com.example.ui.theme.PineBorderSoft
import com.example.ui.theme.PineSurface
import com.example.ui.theme.PineSurfaceElevated
import com.example.ui.theme.PineSurfaceHigh
import com.example.ui.theme.SnowMist
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChatScreen(
    settings: AppSettings,
    messages: List<MessageEntity>,
    isGenerating: Boolean,
    isListening: Boolean,
    isSpeaking: Boolean,
    partialTranscript: String,
    voiceError: String?,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onStopGeneration: () -> Unit,
    onNewChat: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleMic: () -> Unit,
    onSpeakMessage: (String) -> Unit,
    onClearVoiceError: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val context = LocalContext.current
    var permDeniedHint by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permDeniedHint = false
            onToggleMic()
        } else {
            permDeniedHint = true
        }
    }

    LaunchedEffect(messages.size, messages.lastOrNull()?.content?.length) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.FRENCH) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            // Barre supérieure du chat
            Surface(
                color = PineSurface.copy(alpha = 0.96f),
                tonalElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = FrostWhite
                        )
                    }
                    BrandAssetImage(
                        modelRes = R.drawable.img_lumi_avatar,
                        contentDescription = stringResource(R.string.cd_lumi_avatar),
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .border(
                                1.5.dp,
                                if (isSpeaking) HollyEmerald else LanternGold,
                                CircleShape
                            )
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "LUMI",
                            style = MaterialTheme.typography.titleLarge,
                            color = LanternGoldLight
                        )
                        val modeLabel = when (settings.engineMode) {
                            AiEngineMode.LOCAL_OLLAMA -> "Ollama · ${settings.ollamaModel}"
                            AiEngineMode.ONLINE_API -> "${settings.apiProvider.displayName} · ${settings.apiModel}"
                            AiEngineMode.DEMO -> "Mode démo (préprogrammé)"
                        }
                        Text(
                            text = when {
                                isListening -> "Écoute en cours…"
                                isSpeaking -> "Parle à voix haute…"
                                isGenerating -> "Réfléchit près des lanternes…"
                                else -> modeLabel
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = when {
                                isListening -> CranberryLight
                                isSpeaking -> HollyEmerald
                                settings.engineMode == AiEngineMode.DEMO -> LanternGold
                                else -> SnowMist
                            },
                            maxLines = 1
                        )
                    }
                    IconButton(
                        onClick = onToggleMute,
                        modifier = Modifier.testTag("chat_mute_button")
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
                    IconButton(
                        onClick = onNewChat,
                        modifier = Modifier.testTag("chat_new_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddComment,
                            contentDescription = stringResource(R.string.cd_new_chat),
                            tint = FrostWhite
                        )
                    }
                }
            }

            // Bandeau transparent lorsque le mode démo est actif
            AnimatedVisibility(visible = settings.engineMode == AiEngineMode.DEMO) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenSettings),
                    color = LanternGold.copy(alpha = 0.12f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Mode démonstration : réponses préprogrammées.",
                            style = MaterialTheme.typography.labelSmall,
                            color = LanternGoldLight,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = null,
                            tint = LanternGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Connecter IA",
                            style = MaterialTheme.typography.labelSmall,
                            color = LanternGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Liste des messages
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        EmptyAtelierWelcome(
                            visitorName = settings.visitorName,
                            onSelectPrompt = onSendMessage
                        )
                    }
                } else {
                    items(messages, key = { it.id }) { msg ->
                        ChatBubble(
                            message = msg,
                            isThinkingPlaceholder = msg.isFromLumi && msg.content.isEmpty() && isGenerating,
                            timeLabel = timeFormat.format(Date(msg.timestamp)),
                            onSpeak = { onSpeakMessage(msg.content) }
                        )
                    }
                }
            }

            // Erreur micro / transcript en cours
            AnimatedVisibility(visible = isListening || voiceError != null || permDeniedHint) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = if (isListening) CranberryDeep.copy(alpha = 0.85f) else PineSurfaceHigh,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isListening) CranberryLight else LanternGold.copy(alpha = 0.5f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = when {
                                isListening -> if (partialTranscript.isNotBlank()) "« $partialTranscript »" else "LUMI t’écoute… parle en français."
                                permDeniedHint -> "Autorisation microphone refusée. Active-la dans les paramètres Android pour parler."
                                else -> voiceError.orEmpty()
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = FrostCream,
                            modifier = Modifier.weight(1f)
                        )
                        if (!isListening) {
                            Text(
                                text = "OK",
                                style = MaterialTheme.typography.labelMedium,
                                color = LanternGold,
                                modifier = Modifier
                                    .clickable {
                                        permDeniedHint = false
                                        onClearVoiceError()
                                    }
                                    .padding(6.dp)
                            )
                        }
                    }
                }
            }

            // Raccourcis magiques au-dessus de la saisie
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val chips = listOf(
                    "Raconte-moi une histoire",
                    "Que se passe-t-il au village ?",
                    "Un mot de Flink-Lutin",
                    "Parle-moi de Cléotte"
                )
                chips.forEach { prompt ->
                    AssistChip(
                        onClick = { onSendMessage(prompt) },
                        enabled = !isGenerating,
                        label = {
                            Text(
                                text = prompt,
                                style = MaterialTheme.typography.labelMedium,
                                color = FrostCream
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = PineSurfaceElevated.copy(alpha = 0.9f)
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            PineBorder.copy(alpha = 0.8f)
                        ),
                        shape = RoundedCornerShape(50)
                    )
                }
            }

            // Zone de saisie moderne
            Surface(
                color = PineSurface.copy(alpha = 0.98f),
                tonalElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isListening) CranberryLight else PineSurfaceHigh)
                            .testTag("chat_mic_button")
                    ) {
                        Icon(
                            imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = stringResource(
                                if (isListening) R.string.cd_mic_stop else R.string.cd_mic_start
                            ),
                            tint = if (isListening) MidnightPine else LanternGoldLight
                        )
                    }

                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_message_input"),
                        placeholder = {
                            Text(
                                text = "Écris à LUMI…",
                                color = SnowMist.copy(alpha = 0.75f)
                            )
                        },
                        shape = RoundedCornerShape(24.dp),
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (draft.isNotBlank() && !isGenerating) {
                                    onSendMessage(draft)
                                    draft = ""
                                }
                            }
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LanternGold,
                            unfocusedBorderColor = PineBorder,
                            focusedContainerColor = PineSurfaceElevated,
                            unfocusedContainerColor = PineSurfaceElevated,
                            focusedTextColor = FrostWhite,
                            unfocusedTextColor = FrostWhite,
                            cursorColor = LanternGold
                        )
                    )

                    if (isGenerating) {
                        IconButton(
                            onClick = onStopGeneration,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(CranberryLight)
                                .testTag("chat_stop_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = "Arrêter la réponse",
                                tint = MidnightPine
                            )
                        }
                    } else {
                        IconButton(
                            onClick = {
                                if (draft.isNotBlank()) {
                                    onSendMessage(draft)
                                    draft = ""
                                }
                            },
                            enabled = draft.isNotBlank(),
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (draft.isNotBlank()) LanternGold else PineSurfaceHigh)
                                .testTag("chat_send_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = stringResource(R.string.cd_send),
                                tint = if (draft.isNotBlank()) InkDark else SnowMist.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyAtelierWelcome(
    visitorName: String,
    onSelectPrompt: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, PineBorder, RoundedCornerShape(24.dp))
        ) {
            BrandAssetImage(
                modelRes = R.drawable.img_atelier_banner,
                contentDescription = stringResource(R.string.cd_atelier_banner),
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, MidnightPine.copy(alpha = 0.85f))
                        )
                    )
            )
            Text(
                text = if (visitorName.isNotBlank()) {
                    "Bienvenue dans l’atelier, $visitorName !"
                } else {
                    "Bienvenue dans l’atelier de LUMI !"
                },
                style = MaterialTheme.typography.headlineMedium,
                color = FrostCream,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            )
        }
        Text(
            text = "Pose-moi une question, raconte ta journée ou lance une histoire au coin du feu.",
            style = MaterialTheme.typography.bodyMedium,
            color = SnowMist,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable { onSelectPrompt("Flinka LUMI ! Comment vas-tu aujourd’hui ?") },
            shape = RoundedCornerShape(18.dp),
            color = PineSurfaceElevated,
            border = androidx.compose.foundation.BorderStroke(1.dp, LanternGold.copy(alpha = 0.45f))
        ) {
            Text(
                text = "Dire « Flinka LUMI ! » pour commencer →",
                style = MaterialTheme.typography.labelLarge,
                color = LanternGoldLight,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(14.dp)
            )
        }
    }
}

@Composable
private fun ChatBubble(
    message: MessageEntity,
    isThinkingPlaceholder: Boolean,
    timeLabel: String,
    onSpeak: () -> Unit
) {
    val isLumi = message.isFromLumi
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isLumi) Arrangement.Start else Arrangement.End,
        verticalAlignment = Alignment.Bottom
    ) {
        if (isLumi) {
            BrandAssetImage(
                modelRes = R.drawable.img_lumi_avatar,
                contentDescription = null,
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .border(1.dp, LanternGold.copy(alpha = 0.6f), CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(
            modifier = Modifier.widthIn(max = 310.dp),
            horizontalAlignment = if (isLumi) Alignment.Start else Alignment.End
        ) {
            Surface(
                shape = RoundedCornerShape(
                    topStart = 20.dp,
                    topEnd = 20.dp,
                    bottomStart = if (isLumi) 6.dp else 20.dp,
                    bottomEnd = if (isLumi) 20.dp else 6.dp
                ),
                color = when {
                    message.isError -> CranberryDeep
                    isLumi -> PineSurfaceElevated
                    else -> HollyEmeraldSoft
                },
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    when {
                        message.isError -> CranberryLight.copy(alpha = 0.7f)
                        isLumi -> LanternGold.copy(alpha = 0.35f)
                        else -> HollyEmerald.copy(alpha = 0.6f)
                    }
                )
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)) {
                    if (message.isError) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(bottom = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = CranberryLight,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Problème de connexion",
                                style = MaterialTheme.typography.labelSmall,
                                color = CranberryLight,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (isThinkingPlaceholder) {
                        ThinkingDots()
                    } else {
                        Text(
                            text = message.content,
                            style = MaterialTheme.typography.bodyLarge,
                            color = FrostCream
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(3.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (isLumi && !isThinkingPlaceholder) {
                    val badgeLabel = when (message.engineBadge) {
                        "LOCAL" -> "Ollama"
                        "API" -> "API"
                        else -> "Démo"
                    }
                    Text(
                        text = "$badgeLabel · $timeLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = SnowMist.copy(alpha = 0.8f)
                    )
                    if (!message.isError && message.content.isNotBlank()) {
                        IconButton(
                            onClick = onSpeak
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Écouter ce message",
                                tint = LanternGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                } else {
                    Text(
                        text = timeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = SnowMist.copy(alpha = 0.75f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ThinkingDots() {
    val transition = rememberInfiniteTransition(label = "thinking")
    val a1 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse),
        label = "d1"
    )
    val a2 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(500, delayMillis = 150), RepeatMode.Reverse),
        label = "d2"
    )
    val a3 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(500, delayMillis = 300), RepeatMode.Reverse),
        label = "d3"
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Text(
            text = "LUMI réfléchit",
            style = MaterialTheme.typography.bodySmall,
            color = LanternGoldLight
        )
        listOf(a1, a2, a3).forEach { alpha ->
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .alpha(alpha)
                    .clip(CircleShape)
                    .background(LanternGold)
            )
        }
    }
}
