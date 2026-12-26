package com.smartfood.app.screens.devices

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private object DevicePalette {
    val Background = Color(0xFFF5EFE6)
    val Card = Color(0xFFFFFCF7)
    val Forest = Color(0xFF17382B)
    val Green = Color(0xFF2B5B46)
    val Lime = Color(0xFFA8E063)
    val Muted = Color(0xFF6B7066)
    val Border = Color(0xFFE7DEC9)
    val Sage = Color(0xFFE4EFE6)
    val Amber = Color(0xFFD9822B)
    val AmberTint = Color(0xFFFCF0DF)
}

@Composable
fun DeviceManagementPage() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFF9F4EC), DevicePalette.Background)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(22.dp))
        Text("SMARTFOOD HARDWARE", color = DevicePalette.Green, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
        Spacer(Modifier.height(5.dp))
        Text("Devices", style = MaterialTheme.typography.headlineMedium, color = DevicePalette.Forest, fontWeight = FontWeight.ExtraBold)
        Text("Manage the devices used to capture your meals.", color = DevicePalette.Muted, fontSize = 13.sp)
        Spacer(Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = DevicePalette.Forest),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(15.dp), color = Color.White.copy(alpha = 0.12f)) {
                        Box(Modifier.size(52.dp), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.CameraAlt, contentDescription = null, tint = DevicePalette.Lime, modifier = Modifier.size(28.dp))
                        }
                    }
                    Spacer(Modifier.width(13.dp))
                    Column(Modifier.weight(1f)) {
                        Text("SmartFood Camera", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text("Primary food capture device", color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp)
                    }
                    Surface(shape = RoundedCornerShape(50), color = DevicePalette.AmberTint) {
                        Text("Not connected", color = DevicePalette.Amber, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp))
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text("Your camera has not been paired yet.", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(5.dp))
                Text("Connection controls will be available when camera communication is implemented.", color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp, lineHeight = 16.sp)
            }
        }

        Spacer(Modifier.height(18.dp))
        Text("Connection options", color = DevicePalette.Forest, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        Text("Supported connection methods can be configured here.", color = DevicePalette.Muted, fontSize = 11.sp)
        Spacer(Modifier.height(10.dp))
        ConnectionMethodCard(
            icon = { Icon(Icons.Outlined.Wifi, contentDescription = null, tint = DevicePalette.Green) },
            title = "Wi-Fi",
            description = "Connect the camera and phone to the same network.",
            status = "Setup pending"
        )
        Spacer(Modifier.height(9.dp))
        ConnectionMethodCard(
            icon = { Icon(Icons.Outlined.Bluetooth, contentDescription = null, tint = DevicePalette.Green) },
            title = "Bluetooth",
            description = "Discover and pair nearby supported hardware.",
            status = "Setup pending"
        )

        Spacer(Modifier.height(18.dp))
        Text("Device information", color = DevicePalette.Forest, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(10.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = DevicePalette.Card),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                InfoRow("Device", "SmartFood overhead camera")
                InfoRow("Connection", "Not configured")
                InfoRow("Capture mode", "Photo / video — planned")
                InfoRow("Device status", "Waiting for setup", last = true)
            }
        }

        Spacer(Modifier.height(18.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = DevicePalette.Sage)
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Outlined.Tune, contentDescription = null, tint = DevicePalette.Green, modifier = Modifier.size(21.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Hardware integration is next", color = DevicePalette.Forest, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("This screen is a UI foundation. Camera discovery, permissions, live preview and capture controls need to be connected to the actual hardware in a later integration step.", color = DevicePalette.Green, fontSize = 11.sp, lineHeight = 17.sp)
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun ConnectionMethodCard(
    icon: @Composable () -> Unit,
    title: String,
    description: String,
    status: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = DevicePalette.Card,
        border = androidx.compose.foundation.BorderStroke(1.dp, DevicePalette.Border)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).background(DevicePalette.Sage, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                icon()
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = DevicePalette.Forest, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(description, color = DevicePalette.Muted, fontSize = 10.sp, lineHeight = 14.sp)
            }
            Text(status, color = DevicePalette.Amber, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String, last: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = DevicePalette.Muted, fontSize = 11.sp)
        Text(value, color = DevicePalette.Forest, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
    if (!last) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(DevicePalette.Border))
    }
}
