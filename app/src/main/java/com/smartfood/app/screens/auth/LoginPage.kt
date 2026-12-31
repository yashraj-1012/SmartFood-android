package com.smartfood.app.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Forest = Color(0xFF173B2B)
private val Leaf = Color(0xFF7BAE65)
private val Canvas = Color(0xFFF6F4EC)
private val Muted = Color(0xFF788078)

@Composable
fun LoginPage(
    onContinueAsGuest: () -> Unit,
    onAuthNotConfigured: () -> Unit
) {
    var isSignUp by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Canvas)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 26.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(18.dp))
        Box(
            modifier = Modifier
                .size(66.dp)
                .background(Forest, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("S", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(14.dp))
        Text("SmartFood", color = Forest, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text(
            "Eat mindfully. Feel your best.",
            color = Muted,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(34.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Text(
                if (isSignUp) "Create your account" else "Welcome back",
                color = Forest,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                if (isSignUp) "Start building healthier habits with SmartFood."
                else "Sign in to continue your nutrition journey.",
                color = Muted,
                fontSize = 13.sp
            )

            if (isSignUp) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Full name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
            }
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Email address") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                shape = RoundedCornerShape(14.dp)
            )

            if (!isSignUp) {
                TextButton(
                    onClick = onAuthNotConfigured,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Forgot password?", color = Forest)
                }
            }

            Button(
                onClick = onAuthNotConfigured,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Forest)
            ) {
                Text(if (isSignUp) "Create account" else "Sign in", fontWeight = FontWeight.SemiBold)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Divider(Modifier.weight(1f), color = Color(0xFFDADFD5))
                Text("  or continue with  ", color = Muted, fontSize = 12.sp)
                Divider(Modifier.weight(1f), color = Color(0xFFDADFD5))
            }

            SocialAuthButton(
                label = "Continue with Google",
                symbol = "G",
                onClick = onAuthNotConfigured
            )
            SocialAuthButton(
                label = "Continue with Apple",
                symbol = "●",
                onClick = onAuthNotConfigured
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (isSignUp) "Already have an account? " else "New to SmartFood? ",
                    color = Muted,
                    fontSize = 13.sp
                )
                Text(
                    if (isSignUp) "Sign in" else "Create account",
                    color = Forest,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.clickable { isSignUp = !isSignUp }
                )
            }
        }

        Spacer(Modifier.height(18.dp))
        TextButton(onClick = onContinueAsGuest) {
            Text("Continue as guest", color = Forest, fontWeight = FontWeight.SemiBold)
        }
        Text(
            "Social and email authentication will be enabled in a future update.",
            color = Muted,
            fontSize = 11.sp
        )
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun SocialAuthButton(
    label: String,
    symbol: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().height(50.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E4DC))
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(symbol, color = Color(0xFF202820), fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text("  $label", color = Color(0xFF26342B), fontWeight = FontWeight.Medium, fontSize = 14.sp)
        }
    }
}
