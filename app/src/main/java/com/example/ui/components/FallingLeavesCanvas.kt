package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.sin
import kotlin.random.Random

private class LeafParam(
    val initialX: Float,
    val initialProgressOffset: Float,
    val sizePx: Float,
    val speed: Float,
    val swayAmplitude: Float,
    val swayFrequency: Float,
    val swayPhase: Float,
    val rotationSpeed: Float,
    val initialRotation: Float,
    val color: Color,
    val alpha: Float
)

@Composable
fun FallingLeavesCanvas(
    modifier: Modifier = Modifier,
    leafCount: Int = 26
) {
    val leafColors = remember {
        listOf(
            Color(0xFFE65100), // Terracotta Orange
            Color(0xFFFFB300), // Gold
            Color(0xFFBF360C), // Deep Crimson
            Color(0xFFF57C00), // Amber
            Color(0xFFD84315), // Rust Red
            Color(0xFFE53935)  // Scarlet
        )
    }

    val leaves = remember {
        List(leafCount) { index ->
            val random = Random(index * 7919 + 42)
            LeafParam(
                initialX = random.nextFloat() * 0.90f + 0.05f,
                initialProgressOffset = random.nextFloat() * 1.3f,
                sizePx = random.nextFloat() * 14f + 12f,
                speed = random.nextFloat() * 0.4f + 0.8f,
                swayAmplitude = random.nextFloat() * 0.06f + 0.03f,
                swayFrequency = random.nextFloat() * 3.5f + 1.5f,
                swayPhase = random.nextFloat() * 6.28f,
                rotationSpeed = random.nextFloat() * 120f - 60f,
                initialRotation = random.nextFloat() * 360f,
                color = leafColors[index % leafColors.size],
                alpha = random.nextFloat() * 0.45f + 0.45f
            )
        }
    }

    // Continuous 30-second loop animation that never stalls or pauses
    val infiniteTransition = rememberInfiniteTransition(label = "FallingLeavesTransition")
    val animationTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 30f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 30000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "AnimationTime"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        if (width <= 0f || height <= 0f) return@Canvas

        leaves.forEach { leaf ->
            // Compute vertical fall progress smoothly
            val totalDistance = (animationTime * leaf.speed * 0.08f + leaf.initialProgressOffset)
            val normalizedY = (totalDistance % 1.30f) - 0.15f // From -0.15 (above) to 1.15 (below)

            // Compute horizontal swaying oscillation
            val swayTime = animationTime * leaf.swayFrequency + leaf.swayPhase
            val swayX = sin(swayTime) * leaf.swayAmplitude
            val normalizedX = (leaf.initialX + swayX).coerceIn(0.01f, 0.99f)

            val xPx = normalizedX * width
            val yPx = normalizedY * height
            val currentRot = leaf.initialRotation + animationTime * leaf.rotationSpeed

            rotate(degrees = currentRot, pivot = Offset(xPx, yPx)) {
                drawMomijiLeaf(
                    center = Offset(xPx, yPx),
                    size = leaf.sizePx,
                    color = leaf.color.copy(alpha = leaf.alpha)
                )
            }
        }
    }
}

private fun DrawScope.drawMomijiLeaf(
    center: Offset,
    size: Float,
    color: Color
) {
    val path = Path().apply {
        val cx = center.x
        val cy = center.y
        val r = size

        moveTo(cx, cy - r)
        quadraticTo(cx + r * 0.35f, cy - r * 0.65f, cx + r * 0.85f, cy - r * 0.5f)
        quadraticTo(cx + r * 0.45f, cy - r * 0.1f, cx + r, cy)
        quadraticTo(cx + r * 0.45f, cy + r * 0.35f, cx + r * 0.65f, cy + r * 0.75f)
        quadraticTo(cx + r * 0.15f, cy + r * 0.45f, cx, cy + r * 0.95f)
        quadraticTo(cx - r * 0.15f, cy + r * 0.45f, cx - r * 0.65f, cy + r * 0.75f)
        quadraticTo(cx - r * 0.45f, cy + r * 0.35f, cx - r, cy)
        quadraticTo(cx - r * 0.45f, cy - r * 0.1f, cx - r * 0.85f, cy - r * 0.5f)
        quadraticTo(cx - r * 0.35f, cy - r * 0.65f, cx, cy - r)
        close()
    }
    drawPath(path = path, color = color)
}

