package app.lovecards.fiftytwo

import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class MuseGender { FEMALE, MALE }

enum class MuseEmotion { IDLE, HAPPY, SAD }

@Composable
fun InteractiveMuseCharacter(
    gender: MuseGender,
    emotion: MuseEmotion,
    modifier: Modifier = Modifier,
    size: Dp = 180.dp,
    @DrawableRes femaleHappyRes: Int = R.drawable.muse_female_happy,
    @DrawableRes femaleSadRes: Int = R.drawable.muse_female_sad,
    @DrawableRes maleHappyRes: Int = R.drawable.muse_male_happy,
    @DrawableRes maleSadRes: Int = R.drawable.muse_male_sad,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "muse_idle_sway")
    val idleTilt by infiniteTransition.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "idle_tilt",
    )

    val targetOffsetY = when (emotion) {
        MuseEmotion.HAPPY -> -24f
        MuseEmotion.SAD -> 16f
        MuseEmotion.IDLE -> 0f
    }
    val animatedOffsetY by animateFloatAsState(
        targetValue = targetOffsetY,
        animationSpec = spring(
            dampingRatio = if (emotion == MuseEmotion.HAPPY) Spring.DampingRatioMediumBouncy else Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "offset_y",
    )

    val targetScale = when (emotion) {
        MuseEmotion.HAPPY -> 1.08f
        MuseEmotion.SAD -> 0.95f
        MuseEmotion.IDLE -> 1.0f
    }
    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scale",
    )

    val emotionTiltBias by animateFloatAsState(
        targetValue = when (emotion) {
            MuseEmotion.HAPPY -> 4f
            MuseEmotion.SAD -> -6f
            MuseEmotion.IDLE -> 0f
        },
        animationSpec = tween(durationMillis = 400),
        label = "emotion_tilt",
    )

    val currentDrawable = when (gender) {
        MuseGender.FEMALE -> if (emotion == MuseEmotion.SAD) femaleSadRes else femaleHappyRes
        MuseGender.MALE -> if (emotion == MuseEmotion.SAD) maleSadRes else maleHappyRes
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Crossfade(
            targetState = currentDrawable,
            animationSpec = tween(durationMillis = 250),
            label = "expression_crossfade",
        ) { resId ->
            Image(
                painter = painterResource(id = resId),
                contentDescription = "Muse character",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationY = animatedOffsetY
                        scaleX = animatedScale
                        scaleY = animatedScale
                        rotationZ = idleTilt + emotionTiltBias
                        transformOrigin = TransformOrigin(0.5f, 0.9f)
                    },
            )
        }
    }
}

fun museGenderOf(raw: String?): MuseGender =
    if (raw.equals("male", ignoreCase = true)) MuseGender.MALE else MuseGender.FEMALE
