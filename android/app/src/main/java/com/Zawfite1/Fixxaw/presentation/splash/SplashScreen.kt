package com.Zawfite1.Fixxaw.presentation.splash

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Zawfite1.Fixxaw.R
import com.Zawfite1.Fixxaw.core.di.appViewModelFactory
import com.Zawfite1.Fixxaw.core.theme.AccentCyan
import com.Zawfite1.Fixxaw.core.theme.AccentMagenta
import com.Zawfite1.Fixxaw.core.theme.AccentViolet
import com.Zawfite1.Fixxaw.core.theme.SplashGradient
import com.Zawfite1.Fixxaw.core.theme.SurfaceRaised
import com.Zawfite1.Fixxaw.core.theme.TextMuted
import com.Zawfite1.Fixxaw.core.theme.TextPrimary
import com.Zawfite1.Fixxaw.core.theme.TextSecondary

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val viewModel: SplashViewModel = viewModel(factory = appViewModelFactory)
    val finished by viewModel.finished.collectAsStateWithLifecycle()

    LaunchedEffect(finished) {
        if (finished) onFinished()
    }

    SplashContent()
}

@Composable
private fun SplashContent() {
    val transition = rememberInfiniteTransition()
    val ringOuter by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(durationMillis = 20000))
    )
    val ringMiddle by transition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(animation = tween(durationMillis = 14000))
    )
    val ringInner by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(durationMillis = 9000))
    )
    val beamSweep by transition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000),
            repeatMode = RepeatMode.Reverse
        )
    )
    val breathe by transition.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600),
            repeatMode = RepeatMode.Reverse
        )
    )
    val twinkle by transition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = SplashGradient),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().rotate(beamSweep)) {
            val originX = size.width / 2f
            for (index in 0 until 5) {
                val spread = (index - 2) * 7f
                val path = Path()
                path.moveTo(originX, -20f)
                path.lineTo(originX + spread * 18f - 42f, size.height)
                path.lineTo(originX + spread * 18f + 42f, size.height)
                path.close()
                val tint = when (index % 3) {
                    0 -> AccentMagenta
                    1 -> AccentViolet
                    else -> AccentCyan
                }
                drawPath(path = path, color = tint.copy(alpha = 0.07f))
            }
            for (index in 0 until 14) {
                val fx = ((index * 137) % 100) / 100f
                val fy = ((index * 61) % 100) / 100f
                val alpha = 0.18f + 0.5f * twinkle * ((index % 4) + 1) / 5f
                drawCircle(
                    color = Color.White.copy(alpha = alpha.coerceIn(0f, 0.7f)),
                    radius = 2f + (index % 3),
                    center = Offset(fx * size.width, fy * size.height)
                )
            }
        }

        Canvas(modifier = Modifier.size(400.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = AccentMagenta.copy(alpha = 0.30f),
                radius = size.minDimension * 0.46f,
                center = center,
                style = Stroke(width = 3f)
            )
            drawCircle(
                color = AccentViolet.copy(alpha = 0.24f),
                radius = size.minDimension * 0.36f,
                center = center,
                style = Stroke(width = 3f)
            )
            drawCircle(
                color = AccentCyan.copy(alpha = 0.30f),
                radius = size.minDimension * 0.27f,
                center = center,
                style = Stroke(width = 3f)
            )
        }

        Canvas(
            modifier = Modifier
                .size(360.dp)
                .rotate(ringOuter)
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            for (index in 0 until 6) {
                val angle = index * 60f
                val radians = angle * 0.017453292f
                drawCircle(
                    color = AccentCyan.copy(alpha = 0.45f),
                    radius = 3f,
                    center = Offset(
                        center.x + size.minDimension * 0.44f * kotlin.math.cos(radians),
                        center.y + size.minDimension * 0.44f * kotlin.math.sin(radians)
                    )
                )
            }
        }

        Canvas(
            modifier = Modifier
                .size(290.dp)
                .rotate(ringMiddle)
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            for (index in 0 until 4) {
                val radians = (index * 90f) * 0.017453292f
                drawCircle(
                    color = AccentMagenta.copy(alpha = 0.5f),
                    radius = 4f,
                    center = Offset(
                        center.x + size.minDimension * 0.44f * kotlin.math.cos(radians),
                        center.y + size.minDimension * 0.44f * kotlin.math.sin(radians)
                    )
                )
            }
        }

        Canvas(
            modifier = Modifier
                .size(215.dp)
                .rotate(ringInner)
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            drawArc(
                color = AccentViolet.copy(alpha = 0.55f),
                startAngle = 0f,
                sweepAngle = 70f,
                useCenter = false,
                style = Stroke(width = 4f)
            )
            drawCircle(
                color = AccentCyan.copy(alpha = 0.35f),
                radius = 3f,
                center = Offset(center.x, center.y - size.minDimension * 0.5f + 6f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.logo),
                contentDescription = stringResource(R.string.cd_logo),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(148.dp)
                    .scale(breathe)
            )
            Spacer(modifier = Modifier.height(26.dp))
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.title_app),
                    style = MaterialTheme.typography.displaySmall,
                    color = AccentMagenta.copy(alpha = 0.32f),
                    modifier = Modifier.scale(1.02f)
                )
                Text(
                    text = stringResource(R.string.title_app),
                    style = MaterialTheme.typography.displaySmall,
                    color = TextPrimary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.splash_tagline),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(34.dp))
            LinearProgressIndicator(
                color = AccentCyan,
                trackColor = SurfaceRaised,
                modifier = Modifier
                    .width(184.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.loading),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }
}
