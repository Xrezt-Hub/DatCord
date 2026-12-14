package com.datcord.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Cyan = Color(0xFF00E5FF)
val DeepCyan = Color(0xFF006C99)
val Ink = Color(0xFF06364A)
val Ice = Color(0xFFE8FBFF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = DeepCyan)) {
                LoginScreen()
            }
        }
    }
}

@Composable
fun LoginScreen() {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    val pill = RoundedCornerShape(28.dp)
    val card = RoundedCornerShape(36.dp)
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Ice,
        unfocusedContainerColor = Ice,
        focusedBorderColor = DeepCyan,
        unfocusedBorderColor = Color(0xFF8EEBFA),
        focusedTextColor = Ink,
        unfocusedTextColor = Ink
    )

    Box(
        Modifier.fillMaxSize().background(
            Brush.linearGradient(listOf(Color(0xFF00F0FF), Color(0xFF0077C8)))
        )
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            fun wave(left: Float, right: Float, alpha: Float) {
                val path = Path().apply {
                    moveTo(0f, h * left)
                    cubicTo(w * 0.3f, h * (left + 0.1f), w * 0.65f, h * (right - 0.11f), w, h * right)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(path, Color.White.copy(alpha = alpha))
            }
            wave(0.30f, 0.25f, 0.22f)
            wave(0.35f, 0.33f, 0.35f)
            drawCircle(Color.White.copy(alpha = 0.12f), w * 0.35f, Offset(w, 0f))
        }

        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(56.dp))
            Text("DatCord", fontSize = 56.sp, fontWeight = FontWeight.Black, color = Color.White)
            Text("Jump in. It's all free.", fontSize = 16.sp, color = Color.White)
            Spacer(Modifier.height(80.dp))

            Column(
                Modifier
                    .fillMaxWidth()
                    .shadow(24.dp, card, spotColor = DeepCyan)
                    .background(Color.White, card)
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Welcome back",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    shape = pill,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    singleLine = true,
                    shape = pill,
                    colors = fieldColors,
                    visualTransformation = if (showPassword) VisualTransformation.None
                        else PasswordVisualTransformation(),
                    trailingIcon = {
                        TextButton(onClick = { showPassword = !showPassword }) {
                            Text(if (showPassword) "Hide" else "Show")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = { message = "Login coming next!" },
                    colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Ink),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .shadow(16.dp, CircleShape, spotColor = Cyan)
                ) {
                    Text("Log in", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(16.dp))
                TextButton(onClick = { message = "Sign up coming next!" }) {
                    Text("New here? Create account")
                }
                if (message.isNotEmpty()) Text(message, color = Ink)
            }
        }
    }
}
