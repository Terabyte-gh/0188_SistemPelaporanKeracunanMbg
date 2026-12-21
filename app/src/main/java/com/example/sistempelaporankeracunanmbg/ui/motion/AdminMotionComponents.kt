package com.example.sistempelaporankeracunanmbg.ui.motion

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp

/**
 * transitions-dev 14-skeleton-reveal pulse placeholder adapted to native Jetpack Compose.
 * Respects Android reduced-motion settings.
 */
@Composable
fun AdminSkeletonList(
    itemCount: Int = 3,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = rememberReducedMotionEnabled()
    val pulseAlpha = if (reducedMotion) {
        0.7f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "admin_skeleton_pulse")
        val animated by infiniteTransition.animateFloat(
            initialValue = 1.0f,
            targetValue = 0.45f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1000, easing = MotionTokens.EaseInOut),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "skeleton_alpha",
        )
        animated
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        repeat(itemCount) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .graphicsLayer { alpha = pulseAlpha },
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        SkeletonBar(modifier = Modifier.fillMaxWidth(0.32f).height(18.dp))
                        SkeletonBar(modifier = Modifier.fillMaxWidth(0.28f).height(24.dp))
                    }
                    SkeletonBar(modifier = Modifier.fillMaxWidth(0.75f).height(16.dp))
                    SkeletonBar(modifier = Modifier.fillMaxWidth(0.55f).height(14.dp))
                    SkeletonBar(modifier = Modifier.fillMaxWidth(0.88f).height(14.dp))
                }
            }
        }
    }
}

@Composable
private fun SkeletonBar(modifier: Modifier) {
    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceVariant),
    )
}

/**
 * transitions-dev 36-number-subtle-change adapted to Jetpack Compose AnimatedContent.
 * Slides slightly upward when count rises and downward when count drops.
 */
@Composable
fun AnimatedSubtleCounter(
    count: Int,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = rememberReducedMotionEnabled()

    AnimatedContent(
        targetState = count,
        modifier = modifier,
        transitionSpec = {
            if (reducedMotion) {
                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
            } else {
                val rising = targetState >= initialState
                val dur = MotionTokens.DURATION_SLOW_MS
                val enter = slideInVertically(
                    animationSpec = tween(dur, easing = MotionTokens.EaseSmoothOut),
                    initialOffsetY = { fullHeight -> if (rising) fullHeight / 3 else -fullHeight / 3 },
                ) + fadeIn(tween(dur, easing = MotionTokens.EaseSmoothOut))
                val exit = slideOutVertically(
                    animationSpec = tween(dur, easing = MotionTokens.EaseSmoothOut),
                    targetOffsetY = { fullHeight -> if (rising) -fullHeight / 3 else fullHeight / 3 },
                ) + fadeOut(tween(MotionTokens.DURATION_QUICK_MS, easing = MotionTokens.EaseSmoothOut))
                enter togetherWith exit
            }
        },
        label = "subtle_counter_transition",
    ) { targetCount ->
        Text(
            text = targetCount.toString(),
            style = style.copy(fontFeatureSettings = "tnum"),
            color = color,
        )
    }
}
