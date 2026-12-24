package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MicNone
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ai.ConnectionStatus
import com.example.ui.AppDestination
import com.example.ui.theme.AuroraTeal
import com.example.ui.theme.CranberryLight
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.HollyEmerald
import com.example.ui.theme.LanternGold
import com.example.ui.theme.LanternGoldLight
import com.example.ui.theme.MidnightPine
import com.example.ui.theme.PineBorder
import com.example.ui.theme.PineSurface
import com.example.ui.theme.PineSurfaceElevated
import com.example.ui.theme.SlatePine
import com.example.ui.theme.SnowMist
import com.example.ui.theme.StatusDemo
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusOnline
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class Snowflake(
    val xFraction: Float,
    val startY: Float,
    val radiusDp: Float,
    val speed: Float,
    val drift: Float,
    val alpha: Float,
    val phase: Float
)

@Composable
fun SnowfallOverlay(
    enabled: Boolean,
    modifier: Modifier = Modifier,
    flakeCount: Int = 38
) {
    if (!enabled) return
    val flakes = remember(flakeCount) {
        val rng = Random(20261225)
        List(flakeCount) {
            Snowflake(
                xFraction = rng.nextFloat(),
                startY = rng.nextFloat(),
                radiusDp = 1.2f + rng.nextFloat() * 2.4f,
                speed = 0.06f + rng.nextFloat() * 0.14f,
                drift = 0.012f + rng.nextFloat() * 0.025f,
                alpha = 0.25f + rng.nextFloat() * 0.55f,
                phase = rng.nextFloat() * (2f * PI.toFloat())
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "snowfall")
    val tick by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "snow_tick"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        flakes.forEach { flake ->
            val yFrac = (flake.startY + tick * (flake.speed * 10f)) % 1f
            val xOffset = sin((tick * 2f * PI.toFloat()) + flake.phase) * flake.drift * w
            val cx = ((flake.xFraction * w + xOffset) % w + w) % w
            val cy = yFrac * h
            val r = flake.radiusDp.dp.toPx()
            drawCircle(
                color = FrostWhite.copy(alpha = flake.alpha),
                radius = r,
                center = Offset(cx, cy)
            )
        }
    }
}

@Composable
fun FairyLightsGarland(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "fairy_lights")
    val shimmer by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "garland_shimmer"
    )

    val bulbColors = remember {
        listOf(LanternGold, LanternGoldLight, CranberryLight, AuroraTeal, LanternGold)
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(26.dp)
    ) {
        val w = size.width
        val h = size.height
        val cordPath = Path().apply {
            moveTo(0f, h * 0.25f)
            val segments = 3
            val segW = w / segments
            for (i in 0 until segments) {
                val startX = i * segW
                val endX = (i + 1) * segW
                quadraticTo(
                    startX + segW / 2f,
                    h * 0.85f,
                    endX,
                    h * 0.25f
                )
            }
        }
        drawPath(
            path = cordPath,
            color = PineBorder.copy(alpha = 0.8f),
            style = Stroke(width = 1.5.dp.toPx())
        )

        val bulbCount = 12
        for (i in 1 until bulbCount) {
            val t = i.toFloat() / bulbCount
            val segT = (t * 3f) % 1f
            val x = t * w
            val sag = 4f * segT * (1f - segT)
            val y = h * 0.25f + sag * (h * 0.3f) + 3.dp.toPx()
            val color = bulbColors[i % bulbColors.size]
            val pulse = if (i % 2 == 0) 0.55f + 0.45f * shimmer else 1f - 0.4f * shimmer
            drawCircle(
                color = color.copy(alpha = 0.28f * pulse),
                radius = 9.dp.toPx(),
                center = Offset(x, y)
            )
            drawCircle(
                color = color.copy(alpha = 0.92f),
                radius = 3.dp.toPx(),
                center = Offset(x, y)
            )
        }
    }
}

@Composable
fun BrandAssetImage(
    @DrawableRes modelRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(modelRes)
    } else {
        null
    }
    AsyncImage(
        model = modelRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        modifier = modifier,
        contentScale = contentScale
    )
}

@Composable
fun LumiAnimatedAvatar(
    size: Dp,
    isListening: Boolean = false,
    isSpeaking: Boolean = false,
    isThinking: Boolean = false,
    audioLevel: Float = 0f,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "lumi_aura")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (isListening || isSpeaking) 900 else 2600,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura_pulse"
    )
    val orbit by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI.toFloat()),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sparkle_orbit"
    )

    val ringColor = when {
        isListening -> CranberryLight
        isSpeaking -> AuroraTeal
        isThinking -> LanternGoldLight
        else -> LanternGold
    }

    val containerSize = size + 28.dp
    Box(
        modifier = modifier.size(containerSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val baseRadius = (size.toPx() / 2f)
            val dynamicBoost = if (isListening) audioLevel * 12.dp.toPx() else 0f
            val outerGlowRadius = baseRadius + 9.dp.toPx() + pulse * 6.dp.toPx() + dynamicBoost

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ringColor.copy(alpha = 0.42f + 0.18f * pulse),
                        ringColor.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = outerGlowRadius + 6.dp.toPx()
                ),
                radius = outerGlowRadius + 6.dp.toPx(),
                center = center
            )

            drawCircle(
                color = ringColor.copy(alpha = 0.65f),
                radius = baseRadius + 4.dp.toPx() + pulse * 2.dp.toPx(),
                center = center,
                style = Stroke(width = (if (isListening || isSpeaking) 2.5.dp else 1.5.dp).toPx())
            )

            // Petites étincelles dorées en orbite
            val sparkleCount = if (isThinking || isSpeaking) 5 else 3
            for (i in 0 until sparkleCount) {
                val angle = orbit + (i * (2f * PI.toFloat() / sparkleCount))
                val r = baseRadius + 10.dp.toPx()
                val sx = center.x + cos(angle) * r
                val sy = center.y + sin(angle) * r
                drawCircle(
                    color = LanternGoldLight.copy(alpha = 0.85f),
                    radius = (1.8f + (i % 2)).dp.toPx(),
                    center = Offset(sx, sy)
                )
            }
        }

        BrandAssetImage(
            modelRes = R.drawable.img_lumi_avatar,
            contentDescription = "Portrait illustré de LUMI le lutin",
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .border(2.dp, ringColor.copy(alpha = 0.85f), CircleShape)
        )
    }
}

@Composable
fun ConnectionStatusPill(
    status: ConnectionStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (dotColor, label) = when (status) {
        ConnectionStatus.Idle -> SlatePine to "Inactif"
        ConnectionStatus.Checking -> LanternGoldLight to "Vérification…"
        is ConnectionStatus.Connected -> StatusOnline to status.label
        is ConnectionStatus.DemoActive -> StatusDemo to "Mode démo"
        is ConnectionStatus.Disconnected -> StatusError to status.reason
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(PineSurfaceElevated.copy(alpha = 0.92f))
            .border(1.dp, dotColor.copy(alpha = 0.45f), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("connection_status_pill"),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = FrostWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private data class NavItemSpec(
    val destination: AppDestination,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val primaryNavItems = listOf(
    NavItemSpec(AppDestination.HOME, "Accueil", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavItemSpec(AppDestination.CHAT, "Chat", Icons.Rounded.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_chat"),
    NavItemSpec(AppDestination.VOICE, "Voix", Icons.Rounded.Mic, Icons.Outlined.MicNone, "nav_voice"),
    NavItemSpec(AppDestination.VILLAGE, "Village", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_village"),
    NavItemSpec(AppDestination.SETTINGS, "Réglages", Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
)

@Composable
fun LutinBottomBar(
    currentDestination: AppDestination,
    onSelect: (AppDestination) -> Unit
) {
    NavigationBar(
        containerColor = PineSurface.copy(alpha = 0.97f),
        contentColor = FrostWhite,
        tonalElevation = 6.dp
    ) {
        primaryNavItems.forEach { item ->
            val selected = currentDestination == item.destination
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(item.destination) },
                modifier = Modifier.testTag(item.testTag),
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MidnightPine,
                    selectedTextColor = LanternGoldLight,
                    indicatorColor = LanternGold,
                    unselectedIconColor = SnowMist,
                    unselectedTextColor = SnowMist
                )
            )
        }
    }
}

@Composable
fun LutinNavRail(
    currentDestination: AppDestination,
    onSelect: (AppDestination) -> Unit
) {
    NavigationRail(
        containerColor = PineSurface.copy(alpha = 0.97f),
        contentColor = FrostWhite
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        BrandAssetImage(
            modelRes = R.drawable.img_lutin_crest,
            contentDescription = "Emblème Lutin Connect",
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .border(1.dp, LanternGold.copy(alpha = 0.6f), CircleShape)
        )
        Spacer(modifier = Modifier.height(20.dp))
        primaryNavItems.forEach { item ->
            val selected = currentDestination == item.destination
            NavigationRailItem(
                selected = selected,
                onClick = { onSelect(item.destination) },
                modifier = Modifier.testTag(item.testTag),
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        maxLines = 1
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MidnightPine,
                    selectedTextColor = LanternGoldLight,
                    indicatorColor = LanternGold,
                    unselectedIconColor = SnowMist,
                    unselectedTextColor = SnowMist
                )
            )
        }
    }
}
