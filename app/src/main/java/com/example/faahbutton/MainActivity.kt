package com.example.faahbutton

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF101322)) {
                    FaahScreen()
                }
            }
        }
    }
}

/** Represents one expanding ripple ring triggered by a tap. */
private data class Ripple(val id: Long, val progress: Animatable<Float, *>)

@Composable
fun FaahScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScopeCompat()
    val buttonScale = remember { Animatable(1f) }
    val ripples = remember { mutableStateListOf<Ripple>() }
    var rippleId by remember { mutableStateOf(0L) }

    Box(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Tap the button",
            color = Color(0xFF8A90B0),
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 64.dp)
        )

        Box(
            modifier = Modifier.align(Alignment.Center),
            contentAlignment = Alignment.Center
        ) {
            // Draw all active ripple rings behind the button.
            Canvas(modifier = Modifier.size(260.dp)) {
                ripples.forEach { ripple ->
                    val p = ripple.progress.value
                    val radius = (size.minDimension / 2f) * (0.5f + p * 0.9f)
                    val alpha = (1f - p).coerceIn(0f, 1f)
                    drawCircle(
                        color = Color(0xFFFF3B3B).copy(alpha = alpha * 0.55f),
                        radius = radius,
                        center = Offset(size.width / 2f, size.height / 2f),
                        style = Stroke(width = 6f)
                    )
                }
            }

            // The circular button itself.
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .scale(buttonScale.value)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFFFF8A8A), Color(0xFFE02121)),
                            radius = 220f
                        )
                    )
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                scope.launch {
                                    buttonScale.animateTo(0.88f, tween(90))
                                    buttonScale.animateTo(1.08f, tween(140, easing = EaseOutCubic))
                                    buttonScale.animateTo(1f, tween(140))
                                }
                            },
                            onTap = {
                                SoundPlayer.playFaah(context)

                                val id = rippleId++
                                val anim = Animatable(0f)
                                ripples.add(Ripple(id, anim))
                                scope.launch {
                                    anim.animateTo(1f, tween(600, easing = EaseOutCubic))
                                    ripples.removeAll { it.id == id }
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "FAAH",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/** Small helper so this file has no extra top-level import surprises. */
@Composable
private fun rememberCoroutineScopeCompat() = androidx.compose.runtime.rememberCoroutineScope()
