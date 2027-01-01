package br.com.eleoterio.dota2heroacademy.ui.opening

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.eleoterio.dota2heroacademy.R
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaCrimson
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaCrimsonGlow
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaDeepNight
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaGold
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaHeroAcademyTheme
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaTextPrimary
import kotlinx.coroutines.launch

private const val OPENING_ANIMATION_MS = 600

@Composable
fun OpeningScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentAlpha = remember { Animatable(0f) }
    val emblemScale = remember { Animatable(0.86f) }

    LaunchedEffect(Unit) {
        val alphaJob = launch {
            contentAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = OPENING_ANIMATION_MS,
                    easing = FastOutSlowInEasing
                )
            )
        }
        val scaleJob = launch {
            emblemScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = OPENING_ANIMATION_MS,
                    easing = FastOutSlowInEasing
                )
            )
        }
        alphaJob.join()
        scaleJob.join()
        onFinished()
    }

    OpeningContent(
        alpha = contentAlpha.value,
        emblemScale = emblemScale.value,
        modifier = modifier
    )
}

@Composable
private fun OpeningContent(
    alpha: Float,
    emblemScale: Float,
    modifier: Modifier = Modifier
) {
    val redGlowBrush = Brush.radialGradient(
        colors = listOf(
            DotaCrimson.copy(alpha = 0.48f),
            DotaCrimsonGlow.copy(alpha = 0.30f),
            Color.Transparent
        )
    )

    val heroFadeBrush = Brush.verticalGradient(
        colors = listOf(
            DotaDeepNight.copy(alpha = 0.45f),
            DotaDeepNight.copy(alpha = 0.72f),
            DotaDeepNight
        )
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DotaDeepNight)
    ) {
        // Retrato oficial do Invoker ao fundo (muito escurecido e desfocado)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(420.dp)
                .align(Alignment.TopCenter)
        ) {
            Image(
                painter = painterResource(id = R.drawable.invoker_oficial),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.32f)
                    .blur(18.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(heroFadeBrush)
            )
        }

        // Emblema Crimson + brilho vermelho + título
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .padding(horizontal = 32.dp)
                .graphicsLayer { this.alpha = alpha },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(280.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(270.dp)
                        .background(redGlowBrush)
                        .graphicsLayer {
                            scaleX = emblemScale
                            scaleY = emblemScale
                        }
                )
                Image(
                    painter = painterResource(id = R.drawable.emblema_crimson),
                    contentDescription = "Emblema Dota Hero Academy",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(220.dp)
                        .graphicsLayer {
                            scaleX = emblemScale
                            scaleY = emblemScale
                        }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "DOTA",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 42.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 10.sp
                ),
                color = DotaTextPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "HERO ACADEMY",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 5.sp
                ),
                color = DotaGold
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Divisor fino dourado com losango central
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.width(180.dp)
            ) {
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    thickness = 1.dp,
                    color = DotaGold.copy(alpha = 0.7f)
                )
                Box(
                    modifier = Modifier
                        .padding(horizontal = 10.dp)
                        .size(8.dp)
                        .rotate(45f)
                        .background(DotaGold)
                )
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    thickness = 1.dp,
                    color = DotaGold.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OpeningScreenPreview() {
    DotaHeroAcademyTheme {
        OpeningContent(alpha = 1f, emblemScale = 1f)
    }
}
