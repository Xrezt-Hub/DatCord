package com.datcord.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val TAU = (2 * PI).toFloat()

val NameFonts = mapOf(
    "Classic" to FontFamily.Default,
    "Street" to FontFamily(Font(R.font.anton)),
    "Comic" to FontFamily(Font(R.font.bangers)),
    "Script" to FontFamily(Font(R.font.pacifico))
)

class ProfileActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Cyan)) {
                ProfileScreen()
            }
        }
    }
}

@Composable
fun ProfileScreen() {
    var decoration by remember { mutableStateOf("Sky Wings") }
    var font by remember { mutableStateOf("Street") }
    var name by remember { mutableStateOf("PlayerOne") }

    Column(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF06364A), Color(0xFF020B14))))
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnimatedAvatar(decoration)
        StyledName(name, NameFonts.getValue(font), outlined = font == "Street")
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it.take(16) },
            label = { Text("Display name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))

        Picker("Name font", NameFonts.keys.toList(), font) { font = it }
        Picker("Decoration", listOf("Blue Inferno", "Sky Wings", "Galaxy"), decoration) { decoration = it }
    }
}

@Composable
fun StyledName(name: String, family: FontFamily, outlined: Boolean) {
    val style = TextStyle(fontFamily = family, fontSize = 40.sp)
    Box {
        if (outlined) {
            Text(name, style = style.copy(color = Color.Black, drawStyle = Stroke(width = 14f)))
        }
        Text(name, style = style.copy(color = Color.White, shadow = Shadow(Cyan, Offset(0f, 4f), 12f)))
    }
}

@Composable
fun Picker(title: String, options: List<String>, current: String, onPick: (String) -> Unit) {
    Text(title, color = Cyan, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
    options.chunked(2).forEach { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            row.forEach { option ->
                val selected = option == current
                Button(
                    onClick = { onPick(option) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selected) Cyan else Color.White.copy(alpha = 0.12f),
                        contentColor = if (selected) Ink else Color.White
                    ),
                    modifier = Modifier.weight(1f)
                ) { Text(option) }
            }
        }
    }
    Spacer(Modifier.height(16.dp))
}

@Composable
fun AnimatedAvatar(decoration: String) {
    val time by rememberInfiniteTransition(label = "avatar").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing)),
        label = "time"
    )

    Canvas(Modifier.size(300.dp)) {
        val r = size.width * 0.16f
        val c = center + Offset(0f, sin(time * TAU) * 5.dp.toPx())

        glow(Cyan, c, r * 2.8f, 0.35f + 0.15f * sin(time * TAU * 2))

        when (decoration) {
            "Blue Inferno" -> flames(c, r, time)
            "Sky Wings" -> wings(c, r, time)
            "Galaxy" -> galaxy(c, r, time, front = false)
        }

        face(c, r, time)

        if (decoration == "Galaxy") galaxy(c, r, time, front = true)
    }
}

fun DrawScope.glow(color: Color, at: Offset, radius: Float, alpha: Float) {
    drawCircle(
        Brush.radialGradient(listOf(color.copy(alpha = alpha), Color.Transparent), at, radius),
        radius, at
    )
}

fun DrawScope.face(c: Offset, r: Float, time: Float) {
    drawCircle(Color.White, r * 1.08f, c)
    drawCircle(Brush.linearGradient(listOf(Cyan, Color(0xFF005F99)), c - Offset(r, r), c + Offset(r, r)), r, c)

    val eye = if (time > 0.92f && time < 0.96f) r * 0.04f else r * 0.28f
    for (side in listOf(-1f, 1f)) {
        drawOval(Color.White, Offset(c.x + side * r * 0.35f - r * 0.1f, c.y - r * 0.1f - eye / 2), Size(r * 0.2f, eye))
    }
    drawArc(
        Color.White, 20f, 140f, false,
        Offset(c.x - r * 0.4f, c.y - r * 0.05f), Size(r * 0.8f, r * 0.55f),
        style = Stroke(4.dp.toPx(), cap = StrokeCap.Round)
    )
}

fun DrawScope.flames(c: Offset, r: Float, time: Float) {
    for (i in 0 until 70) {
        val life = (time * 3 + i * 0.137f) % 1f
        val angle = i * TAU / 70
        val start = c + Offset(cos(angle), sin(angle)) * r
        val sway = sin(life * TAU + i) * r * 0.15f
        val at = start + Offset(cos(angle) * r * 0.3f * life + sway, -r * 1.1f * life)
        val color = lerp(Color.White, Color(0xFF006BFF), life)
        drawCircle(color.copy(alpha = 1f - life), r * 0.2f * (1f - life), at, blendMode = BlendMode.Plus)
    }
}

fun DrawScope.feather(root: Offset, length: Float, width: Float, color: Color) {
    val tip = root + Offset(length, 0f)
    val shape = Path().apply {
        moveTo(root.x, root.y)
        quadraticBezierTo(root.x + length * 0.45f, root.y - width, tip.x, tip.y)
        quadraticBezierTo(root.x + length * 0.55f, root.y + width * 0.8f, root.x, root.y)
        close()
    }
    drawPath(shape, Brush.horizontalGradient(listOf(Color.White, color), root.x, tip.x))
    drawLine(Color.White.copy(alpha = 0.7f), root, root + Offset(length * 0.8f, 0f), 1.dp.toPx())
}

fun DrawScope.wings(c: Offset, r: Float, time: Float) {
    val colors = listOf(Color(0xFF1466FF), Cyan, Color(0xFFCFFAFF))
    val sizes = listOf(2.35f, 1.85f, 1.35f)

    for (side in listOf(-1f, 1f)) {
        scale(side, 1f, pivot = c) {
            val shoulder = c + Offset(r * 0.55f, -r * 0.1f)
            glow(Color(0xFF1466FF), shoulder + Offset(r * 1.1f, -r * 0.5f), r * 1.6f, 0.5f)

            for (layer in 0..2) {
                for (i in 0..7) {
                    val ripple = sin(time * TAU * 2 - i * 0.3f - layer * 0.2f) * 12f
                    val angle = -58f + i * 13f + ripple
                    val length = r * sizes[layer] * (1f - i * 0.065f)
                    rotate(angle, pivot = shoulder) {
                        feather(shoulder, length, r * 0.22f, colors[layer])
                    }
                }
            }
        }
    }

    for (i in 0 until 24) {
        val life = (time * 2 + i * 0.173f) % 1f
        val side = if (i % 2 == 0) -1f else 1f
        val x = c.x + side * r * (1.1f + (i % 6) * 0.24f)
        val y = c.y - r + life * r * 2.6f
        drawCircle(Color.White.copy(alpha = 1f - life), (1 + i % 3).dp.toPx(), Offset(x, y))
    }
}

fun DrawScope.galaxy(c: Offset, r: Float, time: Float, front: Boolean) {
    for (i in 0 until 90) {
        val angle = (time + i / 90f) * TAU
        if ((sin(angle) > 0) != front) continue
        val wide = r * (1.55f + (i % 5) * 0.09f)
        val spot = c + Offset(cos(angle) * wide, sin(angle) * wide * 0.35f)
        rotate(-18f, pivot = c) {
            val color = if (i % 3 == 0) Color.White else if (i % 3 == 1) Cyan else Color(0xFFB57BFF)
            glow(color, spot, r * 0.14f, 0.5f)
            drawCircle(color, (1 + i % 3).dp.toPx(), spot)
        }
    }
    if (!front) {
        for (i in 0 until 30) {
            val spot = c + Offset(cos(i * 2.4f), sin(i * 2.4f)) * (r * (1.3f + (i % 7) * 0.17f))
            val twinkle = (sin(time * TAU * 3 + i) + 1) / 2
            drawCircle(Color.White.copy(alpha = twinkle), 2.dp.toPx(), spot)
        }
    }
}
