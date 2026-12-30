package com.softwarica.emojasoos.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
fun TriesHearts(
    triesRemaining: Int,
    maxTries: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = "$triesRemaining of $maxTries tries remaining"
        },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val activeColor = MaterialTheme.colorScheme.error
        val inactiveColor = MaterialTheme.colorScheme.outlineVariant

        repeat(maxTries) { index ->
            val isFilled = index < triesRemaining
            val heartColor by animateColorAsState(
                targetValue = if (isFilled) activeColor else inactiveColor,
                label = "heartColor"
            )

            // Drawn with Canvas to avoid adding material-icons-extended for one icon.
            Canvas(modifier = Modifier.size(22.dp)) {
                val w = size.width
                val h = size.height
                val path = Path().apply {
                    moveTo(w / 2f, h * 0.85f)
                    cubicTo(w * 0.1f, h * 0.58f, 0f, h * 0.30f, w * 0.25f, h * 0.18f)
                    cubicTo(w * 0.38f, h * 0.12f, w * 0.48f, h * 0.22f, w / 2f, h * 0.30f)
                    cubicTo(w * 0.52f, h * 0.22f, w * 0.62f, h * 0.12f, w * 0.75f, h * 0.18f)
                    cubicTo(w, h * 0.30f, w * 0.9f, h * 0.58f, w / 2f, h * 0.85f)
                    close()
                }
                if (isFilled) {
                    drawPath(path = path, color = heartColor, style = Fill)
                } else {
                    drawPath(
                        path = path,
                        color = heartColor,
                        style = Stroke(width = w * 0.10f)
                    )
                }
            }
        }
    }
}
