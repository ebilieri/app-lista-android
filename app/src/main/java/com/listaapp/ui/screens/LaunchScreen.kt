package com.listaapp.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.listaapp.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LaunchScreen(
    onFinished: () -> Unit
) {
    val badgeScale = remember { Animatable(0.76f) }
    val badgeAlpha = remember { Animatable(0f) }
    val haloScale = remember { Animatable(0.65f) }
    val leafScale = remember { Animatable(0.84f) }
    val checkProgress = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val titleOffsetY = remember { Animatable(24f) }
    val subtitleAlpha = remember { Animatable(0f) }
    val progressBar = remember { Animatable(0f) }
    val latestOnFinished by rememberUpdatedState(onFinished)

    LaunchedEffect(Unit) {
        launch {
            badgeAlpha.animateTo(1f, animationSpec = tween(320, easing = FastOutSlowInEasing))
        }
        launch {
            badgeScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.68f,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            haloScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(550, easing = FastOutSlowInEasing)
            )
        }
        launch {
            delay(100)
            leafScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.72f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            delay(200)
            checkProgress.animateTo(1f, animationSpec = tween(420, easing = FastOutSlowInEasing))
        }
        launch {
            delay(240)
            launch {
                titleAlpha.animateTo(1f, animationSpec = tween(360, easing = FastOutSlowInEasing))
            }
            launch {
                titleOffsetY.animateTo(0f, animationSpec = tween(380, easing = FastOutSlowInEasing))
            }
        }
        launch {
            delay(360)
            subtitleAlpha.animateTo(1f, animationSpec = tween(380, easing = FastOutSlowInEasing))
        }
        launch {
            progressBar.animateTo(1f, animationSpec = tween(1050, easing = FastOutSlowInEasing))
        }

        delay(1150)
        latestOnFinished()
    }

    val backgroundColor = MaterialTheme.colorScheme.background
    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val tertiaryContainer = MaterialTheme.colorScheme.tertiaryContainer

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        // Fundo sutil com luzes orgânicas em verde sálvia e areia suave
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryContainer.copy(alpha = 0.5f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.18f, size.height * 0.18f),
                    radius = size.minDimension * 0.7f
                ),
                radius = size.minDimension * 0.7f,
                center = Offset(size.width * 0.18f, size.height * 0.18f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        tertiaryContainer.copy(alpha = 0.35f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.86f, size.height * 0.82f),
                    radius = size.minDimension * 0.65f
                ),
                radius = size.minDimension * 0.65f,
                center = Offset(size.width * 0.86f, size.height * 0.82f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(152.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(144.dp)
                        .graphicsLayer {
                            scaleX = haloScale.value
                            scaleY = haloScale.value
                            alpha = badgeAlpha.value
                        }
                        .clip(CircleShape)
                        .background(primaryContainer.copy(alpha = 0.42f))
                )

                Surface(
                    modifier = Modifier
                        .size(100.dp)
                        .graphicsLayer {
                            scaleX = badgeScale.value
                            scaleY = badgeScale.value
                            alpha = badgeAlpha.value
                        },
                    shape = RoundedCornerShape(28.dp),
                    color = Color.Transparent,
                    shadowElevation = 10.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF3A6B54),
                                        Color(0xFF1F4031)
                                    )
                                )
                            )
                    ) {
                        AnimatedLeafCheckEmblem(
                            checkProgress = checkProgress.value,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = leafScale.value
                                    scaleY = leafScale.value
                                }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(id = R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer {
                    alpha = titleAlpha.value
                    translationY = titleOffsetY.value
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Organize seu dia com calma",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer {
                    alpha = subtitleAlpha.value
                }
            )
        }

        // Indicador minimalista de progresso no rodapé
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 44.dp)
                .width(64.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(primaryContainer.copy(alpha = 0.7f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progressBar.value)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(primaryColor)
            )
        }
    }
}

@Composable
private fun AnimatedLeafCheckEmblem(
    checkProgress: Float,
    modifier: Modifier = Modifier
) {
    val leafPath = remember { Path() }
    val shadowPath = remember { Path() }
    val checkPath = remember { Path() }
    val drawnCheckPath = remember { Path() }
    val pathMeasure = remember { PathMeasure() }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Halo suave interno (igual ao ícone Folha Check)
        drawCircle(
            color = Color(0x1EC7E8D6),
            radius = w * 0.36f,
            center = Offset(w * 0.5f, h * 0.5f)
        )

        // Sombra suave sob a folha
        shadowPath.reset()
        shadowPath.moveTo(w * 0.25f, h * 0.775f)
        shadowPath.cubicTo(
            w * 0.18f, h * 0.395f,
            w * 0.44f, h * 0.235f,
            w * 0.77f, h * 0.255f
        )
        shadowPath.cubicTo(
            w * 0.78f, h * 0.595f,
            w * 0.62f, h * 0.815f,
            w * 0.25f, h * 0.775f
        )
        shadowPath.close()
        drawPath(path = shadowPath, color = Color(0x360A2016))

        // Folha botânica branco -> menta suave
        leafPath.reset()
        leafPath.moveTo(w * 0.25f, h * 0.75f)
        leafPath.cubicTo(
            w * 0.18f, h * 0.37f,
            w * 0.44f, h * 0.21f,
            w * 0.77f, h * 0.23f
        )
        leafPath.cubicTo(
            w * 0.78f, h * 0.57f,
            w * 0.62f, h * 0.79f,
            w * 0.25f, h * 0.75f
        )
        leafPath.close()
        drawPath(
            path = leafPath,
            brush = Brush.linearGradient(
                colors = listOf(Color.White, Color(0xFFD6EEE0)),
                start = Offset(w * 0.22f, h * 0.22f),
                end = Offset(w * 0.78f, h * 0.78f)
            )
        )

        // Checkmark animado em verde sálvia escuro
        if (checkProgress > 0f) {
            checkPath.reset()
            checkPath.moveTo(w * 0.37f, h * 0.54f)
            checkPath.lineTo(w * 0.48f, h * 0.64f)
            checkPath.lineTo(w * 0.66f, h * 0.40f)

            drawnCheckPath.reset()
            pathMeasure.setPath(checkPath, false)
            pathMeasure.getSegment(
                startDistance = 0f,
                stopDistance = pathMeasure.length * checkProgress,
                destination = drawnCheckPath,
                startWithMoveTo = true
            )

            drawPath(
                path = drawnCheckPath,
                color = Color(0xFF2C5844),
                style = Stroke(
                    width = w * 0.072f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }
}
