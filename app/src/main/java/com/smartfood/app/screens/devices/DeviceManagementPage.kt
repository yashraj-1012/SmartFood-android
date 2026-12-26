package com.smartfood.app.screens.devices

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private object DevicePalette {
    val BgTop = Color(0xFFFBF7F0)
    val BgBottom = Color(0xFFF3ECE0)
    val Card = Color(0xFFFFFDF9)
    val Forest = Color(0xFF143327)
    val ForestLight = Color(0xFF1F4D3B)
    val Green = Color(0xFF2B5B46)
    val Lime = Color(0xFFB4EC6B)
    val Muted = Color(0xFF6B7268)
    val Border = Color(0xFFE7DFCE)
    val Sage = Color(0xFFE6F0E7)
    val Amber = Color(0xFFD97B29)
    val AmberTint = Color(0xFFFCF0E0)
}

@Composable
fun DeviceManagementPage() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DevicePalette.BgTop, DevicePalette.BgBottom)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(22.dp))
        Text("SMARTFOOD HARDWARE", color = DevicePalette.Green, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp)
        Text("Devices", style = MaterialTheme.typography.headlineLarge, color = DevicePalette.Forest, fontWeight = FontWeight.ExtraBold)
        Text("Manage hardware used to capture meals.", color = DevicePalette.Muted, fontSize = 13.sp)
        Spacer(Modifier.height(18.dp))

        // Hero Device Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(DevicePalette.Forest, DevicePalette.ForestLight)))
                .padding(20.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.CameraAlt, contentDescription = null, tint = DevicePalette.Lime, modifier = Modifier.size(26.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("SmartFood Camera", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text("Primary capture unit", color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp)
                    }
                    StatusPill("Offline", DevicePalette.Amber, DevicePalette.AmberTint)
                }
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    HeroMeta("MODE", "Photo / Video")
                    HeroMeta("LINK", "Unpaired")
                    HeroMeta("FIRMWARE", "Pending")
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Text("Connection options", color = DevicePalette.Forest, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(10.dp))

        ConnectionTile(Icons.Outlined.Wifi, "Wi-Fi", "Same local network sync", "Pending")
        Spacer(Modifier.height(8.dp))
        ConnectionTile(Icons.Outlined.Bluetooth, "Bluetooth", "Direct pairing & discovery", "Pending")

        Spacer(Modifier.height(18.dp))
        Text("Specs & status", color = DevicePalette.Forest, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(10.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DevicePalette.Card),
            border = BorderStroke(1.dp, DevicePalette.Border),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                InfoRow("Hardware", "Overhead camera")
                InfoRow("Transport", "Not configured")
                InfoRow("Capture", "Planned")
                InfoRow("State", "Awaiting setup", last = true)
            }
        }

        Spacer(Modifier.height(14.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = DevicePalette.Sage,
            border = BorderStroke(1.dp, DevicePalette.Green.copy(alpha = 0.15f))
        ) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(32.dp).background(DevicePalette.Forest, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Tune, contentDescription = null, tint = DevicePalette.Lime, modifier = Modifier.size(16.dp))
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "UI scaffold ready — connect discovery, permissions, and stream controls in hardware integration.",
                    color = DevicePalette.Green,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }
        Spacer(Modifier.height(22.dp))
    }
}

@Composable
private fun HeroMeta(label: String, value: String) {
    Column {
        Text(label, color = Color.White.copy(alpha = 0.58f), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
        Text(value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun StatusPill(text: String, fg: Color, bg: Color) {
    Surface(shape = RoundedCornerShape(50), color = bg) {
        Text(text, color = fg, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
    }
}

@Composable
private fun ConnectionTile(icon: ImageVector, title: String, subtitle: String, status: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = DevicePalette.Card,
        border = BorderStroke(1.dp, DevicePalette.Border)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).background(DevicePalette.Sage, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = DevicePalette.Green, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = DevicePalette.Forest, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(subtitle, color = DevicePalette.Muted, fontSize = 11.sp)
            }
            StatusPill(status, DevicePalette.Amber, DevicePalette.AmberTint)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String, last: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = DevicePalette.Muted, fontSize = 12.sp)
        Text(value, color = DevicePalette.Forest, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
    if (!last) HorizontalDivider(color = DevicePalette.Border, thickness = 1.dp)
}