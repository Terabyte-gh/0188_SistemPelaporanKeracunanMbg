package com.example.sistempelaporankeracunanmbg.ui.motion

import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/**
 * Shared motion scale adapted from transitions-dev to native Android Jetpack Compose.
 */
object MotionTokens {
    const val DURATION_STAGGER_MS = 40
    const val DURATION_MICRO_MS = 80
    const val DURATION_SHAKE_RECOVERY_MS = 60
    const val DURATION_QUICK_MS = 150
    const val DURATION_FAST_MS = 250
    const val DURATION_MEDIUM_MS = 350
    const val DURATION_SLOW_MS = 400
    const val DURATION_VERY_SLOW_MS = 500

    val EaseSmoothOut: Easing = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)
    val EaseBounce: Easing = CubicBezierEasing(0.34f, 1.36f, 0.64f, 1.0f)
    val EaseInOut: Easing = FastOutSlowInEasing

    val DistanceMicro = 4.dp
    val DistanceSmall = 6.dp
    val DistanceBase = 8.dp
    val DistanceMedium = 12.dp
    val DistanceCheckBob = 24.dp
}

/**
 * Respects Android OS reduced-motion accessibility setting (Settings.Global.ANIMATOR_DURATION_SCALE).
 */
@Composable
fun rememberReducedMotionEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        try {
            val scale = Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            )
            scale == 0f
        } catch (_: Exception) {
            false
        }
    }
}
