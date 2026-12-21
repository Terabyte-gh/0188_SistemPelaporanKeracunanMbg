package com.example.sistempelaporankeracunanmbg.ui.motion

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.sistempelaporankeracunanmbg.ui.theme.MbgTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * transitions-dev 12-error-state-shake adapted to native Jetpack Compose.
 * Uses graphicsLayer translationX so layout bounds never shift.
 */
fun Modifier.errorStateShake(
    trigger: Int,
    reducedMotion: Boolean = false,
): Modifier = composed {
    val offsetX = remember { Animatable(0f) }
    val density = LocalDensity.current
    val distancePx = with(density) { MotionTokens.DistanceSmall.toPx() }
    val overshootPx = with(density) { MotionTokens.DistanceMicro.toPx() }

    LaunchedEffect(trigger, reducedMotion) {
        if (trigger <= 0 || reducedMotion) {
            offsetX.snapTo(0f)
            return@LaunchedEffect
        }
        offsetX.snapTo(0f)
        offsetX.animateTo(
            targetValue = distancePx,
            animationSpec = tween(MotionTokens.DURATION_MICRO_MS, easing = MotionTokens.EaseSmoothOut),
        )
        offsetX.animateTo(
            targetValue = -distancePx,
            animationSpec = tween(MotionTokens.DURATION_MICRO_MS, easing = MotionTokens.EaseSmoothOut),
        )
        offsetX.animateTo(
            targetValue = overshootPx,
            animationSpec = tween(MotionTokens.DURATION_SHAKE_RECOVERY_MS, easing = MotionTokens.EaseSmoothOut),
        )
        offsetX.animateTo(
            targetValue = 0f,
            animationSpec = tween(MotionTokens.DURATION_SHAKE_RECOVERY_MS, easing = MotionTokens.EaseSmoothOut),
        )
    }

    this.graphicsLayer {
        translationX = offsetX.value
    }
}

/**
 * transitions-dev 10-success-check adapted to native Jetpack Compose Canvas.
 * Combines fade + upright settle + Y-bob + stroke-draw path progression.
 */
@Composable
fun AnimatedSuccessCheck(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    circleContainerColor: Color = MbgTheme.extendedColors.successContainer,
    checkColor: Color = MbgTheme.extendedColors.success,
) {
    val reducedMotion = rememberReducedMotionEnabled()
    val alphaAnim = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val rotationAnim = remember { Animatable(if (reducedMotion) 0f else 28f) }
    val bobDpAnim = remember { Animatable(if (reducedMotion) 0f else MotionTokens.DistanceCheckBob.value) }
    val pathProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }

    LaunchedEffect(reducedMotion) {
        if (reducedMotion) {
            alphaAnim.snapTo(1f)
            rotationAnim.snapTo(0f)
            bobDpAnim.snapTo(0f)
            pathProgress.snapTo(1f)
            return@LaunchedEffect
        }
        launch {
            alphaAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(MotionTokens.DURATION_VERY_SLOW_MS, easing = MotionTokens.EaseSmoothOut),
            )
        }
        launch {
            rotationAnim.animateTo(
                targetValue = 0f,
                animationSpec = tween(MotionTokens.DURATION_VERY_SLOW_MS, easing = MotionTokens.EaseSmoothOut),
            )
        }
        launch {
            bobDpAnim.animateTo(
                targetValue = 0f,
                animationSpec = tween(MotionTokens.DURATION_VERY_SLOW_MS, easing = MotionTokens.EaseBounce),
            )
        }
        launch {
            delay(MotionTokens.DURATION_MICRO_MS.toLong())
            pathProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(MotionTokens.DURATION_VERY_SLOW_MS, easing = MotionTokens.EaseSmoothOut),
            )
        }
    }

    val density = LocalDensity.current
    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                alpha = alphaAnim.value
                rotationZ = rotationAnim.value
                translationY = with(density) { bobDpAnim.value.dp.toPx() }
            },
    ) {
        val radius = this.size.minDimension / 2f
        drawCircle(
            color = circleContainerColor,
            radius = radius,
        )
        drawCircle(
            color = checkColor.copy(alpha = 0.25f),
            radius = radius - 2.dp.toPx(),
            style = Stroke(width = 2.dp.toPx()),
        )

        val fullCheckPath = Path().apply {
            moveTo(this@Canvas.size.width * 0.28f, this@Canvas.size.height * 0.52f)
            lineTo(this@Canvas.size.width * 0.44f, this@Canvas.size.height * 0.67f)
            lineTo(this@Canvas.size.width * 0.73f, this@Canvas.size.height * 0.36f)
        }
        val pathMeasure = PathMeasure()
        pathMeasure.setPath(fullCheckPath, forceClosed = false)
        val animatedPath = Path()
        pathMeasure.getSegment(
            startDistance = 0f,
            stopDistance = pathMeasure.length * pathProgress.value,
            destination = animatedPath,
            startWithMoveTo = true,
        )

        drawPath(
            path = animatedPath,
            color = checkColor,
            style = Stroke(
                width = 4.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}

/**
 * transitions-dev 18-texts-reveal adapted to native Compose staggered section entrance.
 */
@Composable
fun StaggeredReveal(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val reducedMotion = rememberReducedMotionEnabled()
    val alphaAnim = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val offsetYDp = remember { Animatable(if (reducedMotion) 0f else MotionTokens.DistanceMedium.value) }

    LaunchedEffect(index, reducedMotion) {
        if (reducedMotion) {
            alphaAnim.snapTo(1f)
            offsetYDp.snapTo(0f)
            return@LaunchedEffect
        }
        delay((index * MotionTokens.DURATION_STAGGER_MS).toLong())
        launch {
            alphaAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(MotionTokens.DURATION_FAST_MS, easing = MotionTokens.EaseSmoothOut),
            )
        }
        launch {
            offsetYDp.animateTo(
                targetValue = 0f,
                animationSpec = tween(MotionTokens.DURATION_FAST_MS, easing = MotionTokens.EaseSmoothOut),
            )
        }
    }

    val density = LocalDensity.current
    Box(
        modifier = modifier.graphicsLayer {
            alpha = alphaAnim.value
            translationY = with(density) { offsetYDp.value.dp.toPx() }
        },
    ) {
        content()
    }
}

/**
 * transitions-dev 08-page-side-by-side adapted to Navigation Compose NavHost transitions.
 */
fun mbgEnterTransition(reducedMotion: Boolean): EnterTransition {
    if (reducedMotion) return EnterTransition.None
    return slideInHorizontally(
        initialOffsetX = { fullWidth -> (fullWidth * 0.08f).toInt() },
        animationSpec = tween(MotionTokens.DURATION_FAST_MS, easing = MotionTokens.EaseSmoothOut),
    ) + fadeIn(
        animationSpec = tween(MotionTokens.DURATION_FAST_MS, easing = MotionTokens.EaseSmoothOut),
    )
}

fun mbgExitTransition(reducedMotion: Boolean): ExitTransition {
    if (reducedMotion) return ExitTransition.None
    return slideOutHorizontally(
        targetOffsetX = { fullWidth -> -(fullWidth * 0.06f).toInt() },
        animationSpec = tween(MotionTokens.DURATION_QUICK_MS, easing = MotionTokens.EaseSmoothOut),
    ) + fadeOut(
        animationSpec = tween(MotionTokens.DURATION_QUICK_MS, easing = MotionTokens.EaseSmoothOut),
    )
}

fun mbgPopEnterTransition(reducedMotion: Boolean): EnterTransition {
    if (reducedMotion) return EnterTransition.None
    return slideInHorizontally(
        initialOffsetX = { fullWidth -> -(fullWidth * 0.08f).toInt() },
        animationSpec = tween(MotionTokens.DURATION_FAST_MS, easing = MotionTokens.EaseSmoothOut),
    ) + fadeIn(
        animationSpec = tween(MotionTokens.DURATION_FAST_MS, easing = MotionTokens.EaseSmoothOut),
    )
}

fun mbgPopExitTransition(reducedMotion: Boolean): ExitTransition {
    if (reducedMotion) return ExitTransition.None
    return slideOutHorizontally(
        targetOffsetX = { fullWidth -> (fullWidth * 0.08f).toInt() },
        animationSpec = tween(MotionTokens.DURATION_QUICK_MS, easing = MotionTokens.EaseSmoothOut),
    ) + fadeOut(
        animationSpec = tween(MotionTokens.DURATION_QUICK_MS, easing = MotionTokens.EaseSmoothOut),
    )
}
