package com.smartfood.app.screens.devices

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private object DeviceTokens {
    val CanvasTop = Color(0xFFFBF8F1)
    val CanvasBottom = Color(0xFFF3ECE0)
    val Surface = Color(0xFFFFFDF9)
    val SurfaceSubtle = Color(0xFFF6F1E6)
    val Hairline = Color(0xFFE6DEC9)

    val ForestDeep = Color(0xFF102A20)
    val ForestMid = Color(0xFF1B4333)
    val ForestText = Color(0xFF143327)
    val SageText = Color(0xFF2B5B46)
    val MutedText = Color(0xFF6B7369)

    val Lime = Color(0xFFB7EE6F)
    val SageTint = Color(0xFFE5F0E6)

    val Amber = Color(0xFFB86117)
    val AmberDot = Color(0xFFD67828)
    val AmberTint = Color(0xFFFCF0E1)
    val AmberBorder = Color(0xFFF2D3B0)

    val Sky = Color(0xFF225B84)
    val SkyDot = Color(0xFF2B6E9E)
    val SkyTint = Color(0xFFE6F1F8)
    val SkyBorder = Color(0xFFC6DFEE)

    val OfflineText = Color(0xFF5B6359)
    val OfflineDot = Color(0xFF7A8278)
    val OfflineTint = Color(0xFFF3ECE0)
    val OfflineBorder = Color(0xFFE2D9C6)
}

private enum class SubsystemStatus(val label: String) {
    OFFLINE("Offline"),
    STANDBY("Standby"),
    DEMO("Demo")
}

private data class DeviceComponentStatus(
    val id: String,
    val name: String,
    val model: String,
    val role: String,
    val spec: String,
    val lastPing: String,
    val calibrationNote: String,
    val status: SubsystemStatus,
    val icon: ImageVector
)

private val sampleComponents = listOf(
    DeviceComponentStatus(
        id = "comp-hub",
        name = "Edge Compute Hub",
        model = "Raspberry Pi 5 · 4GB",
        role = "Runs local segmentation, weight fusion, and meal sync API.",
        spec = "ARM Cortex-A76 · Wi-Fi 5",
        lastPing = "No host paired",
        calibrationNote = "Awaiting local endpoint configuration",
        status = SubsystemStatus.OFFLINE,
        icon = Icons.Outlined.Tune
    ),
    DeviceComponentStatus(
        id = "comp-cam",
        name = "Overhead Camera",
        model = "CSI Camera Module 3",
        role = "Captures top-down plate frames for portion segmentation.",
        spec = "12MP · Autofocus",
        lastPing = "Stream inactive",
        calibrationNote = "Mount 35cm above scale surface",
        status = SubsystemStatus.OFFLINE,
        icon = Icons.Outlined.CameraAlt
    ),
    DeviceComponentStatus(
        id = "comp-scale",
        name = "Precision Load Cell",
        model = "5kg Strain Gauge + HX711",
        role = "Measures incremental plating weight with 1g resolution.",
        spec = "24-bit ADC · ±1g",
        lastPing = "Disabled in demo",
        calibrationNote = "Tare required before each session",
        status = SubsystemStatus.STANDBY,
        icon = Icons.Outlined.Tune
    ),
    DeviceComponentStatus(
        id = "comp-wifi",
        name = "Local Sync Bridge",
        model = "WLAN / mDNS Discovery",
        role = "Transfers meal captures and telemetry on local network.",
        spec = "2.4 / 5 GHz · TLS",
        lastPing = "Unpaired",
        calibrationNote = "Connect phone and station to same Wi-Fi",
        status = SubsystemStatus.OFFLINE,
        icon = Icons.Outlined.Wifi
    ),
    DeviceComponentStatus(
        id = "comp-led",
        name = "Ring Illumination",
        model = "CRI 95+ Diffused LED",
        role = "Provides consistent neutral lighting for food recognition.",
        spec = "5000K · PWM Dimming",
        lastPing = "Demo preset",
        calibrationNote = "Auto-triggers during plate capture",
        status = SubsystemStatus.DEMO,
        icon = Icons.Outlined.Info
    ),
    DeviceComponentStatus(
        id = "comp-storage",
        name = "Local Cache Buffer",
        model = "On-Device SQLite / JSON",
        role = "Queues meal captures when network connectivity drops.",
        spec = "Offline-first queue",
        lastPing = "Local demo data",
        calibrationNote = "Zero pending uploads",
        status = SubsystemStatus.DEMO,
        icon = Icons.Outlined.Info
    )
)

@Composable
fun DeviceManagementPage(
    onToast: (String) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    var checking by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf<String?>(null) }
    var subsystemFilter by remember { mutableStateOf<SubsystemStatus?>(null) }
    var selectedSubsystemId by remember { mutableStateOf(sampleComponents.first().id) }

    val visibleComponents = remember(subsystemFilter) {
        if (subsystemFilter == null) sampleComponents
        else sampleComponents.filter { it.status == subsystemFilter }
    }

    val selectedSubsystem = remember(selectedSubsystemId, visibleComponents) {
        visibleComponents.firstOrNull { it.id == selectedSubsystemId }
            ?: visibleComponents.firstOrNull()
    }

    fun triggerConnectionCheck() {
        if (checking) return
        checking = true
        statusBanner = null
        scope.launch {
            delay(850)
            checking = false
            val msg = "No hardware detected. Staying in Demo / Offline mode."
            statusBanner = msg
            onToast(msg)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(DeviceTokens.CanvasTop, DeviceTokens.CanvasBottom)
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(22.dp))

        // Editorial Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SMARTFOOD HARDWARE",
                    color = DeviceTokens.SageText,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.6.sp
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Devices",
                    color = DeviceTokens.ForestText,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.8).sp
                )
            }
            StatusChip(
                label = "${sampleComponents.size} Subsystems",
                tone = ChipTone.OFFLINE
            )
        }

        Spacer(Modifier.height(16.dp))

        // Offline Disclaimer Rail
        OfflineNoticeRail()

        if (statusBanner != null) {
            Spacer(Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = DeviceTokens.ForestDeep
            ) {
                Text(
                    text = statusBanner.orEmpty(),
                    color = DeviceTokens.Lime,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Deep Forest Hardware Console
        HardwareConsole(
            checking = checking,
            onTestConnection = { triggerConnectionCheck() }
        )

        Spacer(Modifier.height(24.dp))

        // Filterable 2x3 Hardware Subsystems Grid
        Text(
            text = "Hardware subsystems",
            color = DeviceTokens.ForestText,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = "Tap any module to inspect its role and calibration note",
            color = DeviceTokens.MutedText,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterPill(
                label = "All",
                selected = subsystemFilter == null,
                onClick = { subsystemFilter = null }
            )
            SubsystemStatus.entries.forEach { status ->
                FilterPill(
                    label = status.label,
                    selected = subsystemFilter == status,
                    onClick = { subsystemFilter = status }
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            visibleComponents.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { comp ->
                        SubsystemGridTile(
                            comp = comp,
                            selected = comp.id == selectedSubsystem?.id,
                            onClick = { selectedSubsystemId = comp.id },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        if (selectedSubsystem != null) {
            Spacer(Modifier.height(12.dp))
            SelectedSubsystemDetail(comp = selectedSubsystem)
        }

        Spacer(Modifier.height(28.dp))
    }
}

private enum class ChipTone { OFFLINE, AMBER, SKY, FOREST }

@Composable
private fun StatusChip(label: String, tone: ChipTone) {
    val bg = when (tone) {
        ChipTone.OFFLINE -> DeviceTokens.OfflineTint
        ChipTone.AMBER -> DeviceTokens.AmberTint
        ChipTone.SKY -> DeviceTokens.SkyTint
        ChipTone.FOREST -> DeviceTokens.Lime.copy(alpha = 0.16f)
    }
    val fg = when (tone) {
        ChipTone.OFFLINE -> DeviceTokens.OfflineText
        ChipTone.AMBER -> DeviceTokens.Amber
        ChipTone.SKY -> DeviceTokens.Sky
        ChipTone.FOREST -> DeviceTokens.Lime
    }
    val border = when (tone) {
        ChipTone.OFFLINE -> DeviceTokens.OfflineBorder
        ChipTone.AMBER -> DeviceTokens.AmberBorder
        ChipTone.SKY -> DeviceTokens.SkyBorder
        ChipTone.FOREST -> DeviceTokens.Lime.copy(alpha = 0.30f)
    }
    val dot = when (tone) {
        ChipTone.OFFLINE -> DeviceTokens.OfflineDot
        ChipTone.AMBER -> DeviceTokens.AmberDot
        ChipTone.SKY -> DeviceTokens.SkyDot
        ChipTone.FOREST -> DeviceTokens.Lime
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(5.5.dp)
                    .background(dot, CircleShape)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                color = fg,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun OfflineNoticeRail() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = DeviceTokens.AmberTint,
        border = BorderStroke(1.dp, DeviceTokens.AmberBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(DeviceTokens.AmberDot)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "DEMO / OFFLINE VIEW",
                    color = DeviceTokens.Amber,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.1.sp
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "Hardware integration is disabled. Statuses and specs below represent a simulated offline station.",
                    color = Color(0xFF7A5635),
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
private fun HardwareConsole(
    checking: Boolean,
    onTestConnection: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "console_anim")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val spin by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing)
        ),
        label = "spin"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(DeviceTokens.ForestDeep, DeviceTokens.ForestMid),
                    start = Offset(0f, 0f),
                    end = Offset(900f, 700f)
                )
            )
            .padding(20.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(58.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = if (checking) DeviceTokens.Lime.copy(alpha = 0.45f * pulse)
                            else Color.White.copy(alpha = 0.14f),
                            radius = size.minDimension / 2f,
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.10f),
                            radius = size.minDimension * 0.38f
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.CameraAlt,
                        contentDescription = null,
                        tint = DeviceTokens.Lime,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "PRIMARY EDGE NODE",
                            color = DeviceTokens.Lime.copy(alpha = 0.85f),
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                        Spacer(Modifier.width(8.dp))
                        StatusChip(
                            label = if (checking) "Checking…" else "Offline",
                            tone = ChipTone.FOREST
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "SF-Node-01 · Scale Station",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Raspberry Pi 5 · CSI Camera · 5kg Load Cell",
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = !checking, onClick = onTestConnection),
                shape = RoundedCornerShape(14.dp),
                color = if (checking) Color.White.copy(alpha = 0.14f) else DeviceTokens.Lime
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = null,
                        tint = if (checking) DeviceTokens.Lime else DeviceTokens.ForestDeep,
                        modifier = Modifier
                            .size(16.dp)
                            .rotate(if (checking) spin else 0f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (checking) "Checking Station…" else "Test Connection Status",
                        color = if (checking) Color.White else DeviceTokens.ForestDeep,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.12f), thickness = 1.dp)
            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TelemetryTile("CONNECTION", if (checking) "Probing" else "Offline", Modifier.weight(1f))
                TelemetryTile("CAMERA", "Inactive", Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TelemetryTile("LOAD CELL", "—", Modifier.weight(1f))
                TelemetryTile("DATA SOURCE", "Local JSON", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun TelemetryTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.09f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = label,
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.9.sp
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = value,
                color = Color.White,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    val bg by animateColorAsState(
        targetValue = if (selected) DeviceTokens.ForestDeep else DeviceTokens.Surface,
        animationSpec = tween(180),
        label = "pill_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) DeviceTokens.Lime else DeviceTokens.MutedText,
        animationSpec = tween(180),
        label = "pill_fg"
    )

    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, if (selected) DeviceTokens.ForestDeep else DeviceTokens.Hairline)
    ) {
        Text(
            text = label,
            color = fg,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun SubsystemGridTile(
    comp: DeviceComponentStatus,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor by animateColorAsState(
        targetValue = if (selected) DeviceTokens.ForestMid else DeviceTokens.Hairline,
        animationSpec = tween(200),
        label = "tile_border"
    )
    val iconBg by animateColorAsState(
        targetValue = if (selected) DeviceTokens.ForestDeep else DeviceTokens.SageTint,
        animationSpec = tween(200),
        label = "tile_icon_bg"
    )
    val iconTint by animateColorAsState(
        targetValue = if (selected) DeviceTokens.Lime else DeviceTokens.SageText,
        animationSpec = tween(200),
        label = "tile_icon_tint"
    )

    val chipTone = when (comp.status) {
        SubsystemStatus.STANDBY -> ChipTone.AMBER
        SubsystemStatus.DEMO -> ChipTone.SKY
        SubsystemStatus.OFFLINE -> ChipTone.OFFLINE
    }

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(20.dp),
        color = DeviceTokens.Surface,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(iconBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = comp.icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    StatusChip(label = comp.status.label, tone = chipTone)
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = comp.name,
                    color = DeviceTokens.ForestText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = comp.model,
                    color = DeviceTokens.SageText,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(10.dp))

            Column {
                HorizontalDivider(
                    color = DeviceTokens.Hairline.copy(alpha = 0.7f),
                    thickness = 1.dp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = comp.spec,
                    color = DeviceTokens.ForestText,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = comp.lastPing,
                    color = DeviceTokens.MutedText,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SelectedSubsystemDetail(comp: DeviceComponentStatus) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = DeviceTokens.SurfaceSubtle,
        border = BorderStroke(1.dp, DeviceTokens.Hairline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "${comp.name.uppercase()} · DETAILS",
                color = DeviceTokens.SageText,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.1.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = comp.role,
                color = DeviceTokens.ForestText,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Note: ${comp.calibrationNote}",
                color = DeviceTokens.MutedText,
                fontSize = 11.sp
            )
        }
    }
}