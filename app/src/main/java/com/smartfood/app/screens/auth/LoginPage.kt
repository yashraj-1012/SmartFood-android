package com.smartfood.app.screens.auth
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
private object SmartFoodPalette {
    val PaperCanvas = Color(0xFFF6F3EB)
    val CardSurface = Color(0xFFFFFFFF)
    val RecessedTrack = Color(0xFFEDE9DD)
    val GuestSurface = Color(0xFFE7EFE3)
    val ForestDeep = Color(0xFF143326)
    val SageAccent = Color(0xFF6B9E5B)
    val SageGlow = Color(0xFFDCE9D5)
    val InkPrimary = Color(0xFF18241E)
    val InkMuted = Color(0xFF66736B)
    val BorderHairline = Color(0xFFE2DFD5)
    val FieldFill = Color(0xFFFAF8F3)
}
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
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SmartFoodPalette.PaperCanvas)
    ) {
        BotanicalBackdrop(modifier = Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 460.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(12.dp))
                BrandHeader()
                Spacer(Modifier.height(26.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ),
                    shape = RoundedCornerShape(24.dp),
                    color = SmartFoodPalette.CardSurface,
                    border = BorderStroke(1.dp, SmartFoodPalette.BorderHairline),
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 24.dp)
                    ) {
                        AuthModeSwitcher(
                            isSignUp = isSignUp,
                            onModeChange = { isSignUp = it }
                        )
                        Spacer(Modifier.height(22.dp))
                        AnimatedContent(
                            targetState = isSignUp,
                            transitionSpec = {
                                fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                            },
                            label = "AuthHeaderTransition"
                        ) { signUp ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (signUp) "Create your account" else "Welcome back",
                                    color = SmartFoodPalette.InkPrimary,
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.4).sp
                                )
                                Text(
                                    text = if (signUp) {
                                        "Start building mindful, sustainable nutrition habits."
                                    } else {
                                        "Sign in to pick up where you left off."
                                    },
                                    color = SmartFoodPalette.InkMuted,
                                    fontSize = 13.5.sp,
                                    lineHeight = 19.sp
                                )
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                        AnimatedVisibility(
                            visible = isSignUp,
                            enter = expandVertically(tween(220)) + fadeIn(tween(220)),
                            exit = shrinkVertically(tween(180)) + fadeOut(tween(140))
                        ) {
                            Column {
                                SmartFoodTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = "Full name",
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Words,
                                        imeAction = ImeAction.Next
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                    )
                                )
                                Spacer(Modifier.height(14.dp))
                            }
                        }
                        SmartFoodTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = "Email address",
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            )
                        )
                        Spacer(Modifier.height(14.dp))
                        SmartFoodTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = "Password",
                            visualTransformation = if (passwordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    focusManager.clearFocus()
                                    onAuthNotConfigured()
                                }
                            ),
                            trailingContent = {
                                Text(
                                    text = if (passwordVisible) "HIDE" else "SHOW",
                                    color = SmartFoodPalette.ForestDeep,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(
                                            role = Role.Button,
                                            onClick = { passwordVisible = !passwordVisible }
                                        )
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        )
                        AnimatedVisibility(
                            visible = !isSignUp,
                            enter = expandVertically(tween(200)) + fadeIn(tween(200)),
                            exit = shrinkVertically(tween(160)) + fadeOut(tween(120))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                TextButton(
                                    onClick = onAuthNotConfigured,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Forgot password?",
                                        color = SmartFoodPalette.ForestDeep,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(if (isSignUp) 20.dp else 10.dp))
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                onAuthNotConfigured()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SmartFoodPalette.ForestDeep,
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 0.dp,
                                pressedElevation = 0.dp
                            )
                        ) {
                            AnimatedContent(
                                targetState = isSignUp,
                                transitionSpec = {
                                    fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                                },
                                label = "PrimaryCtaText"
                            ) { signUp ->
                                Text(
                                    text = if (signUp) "Create account" else "Sign in",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.2.sp
                                )
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(1.dp)
                                    .background(SmartFoodPalette.BorderHairline)
                            )
                            Text(
                                text = "OR CONTINUE WITH",
                                color = SmartFoodPalette.InkMuted,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(1.dp)
                                    .background(SmartFoodPalette.BorderHairline)
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SocialAuthTile(
                                label = "Google",
                                badge = "G",
                                onClick = onAuthNotConfigured,
                                modifier = Modifier.weight(1f)
                            )
                            SocialAuthTile(
                                label = "Apple",
                                badge = "",
                                onClick = onAuthNotConfigured,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                GuestAccessButton(onClick = onContinueAsGuest)
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Email and social sign-in will be enabled in a future update.",
                    color = SmartFoodPalette.InkMuted,
                    fontSize = 11.5.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
@Composable
private fun BrandHeader() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(SmartFoodPalette.ForestDeep),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(28.dp)) {
                val w = size.width
                val h = size.height
                val leafPath = Path().apply {
                    moveTo(w * 0.20f, h * 0.80f)
                    cubicTo(
                        w * 0.16f, h * 0.36f,
                        w * 0.44f, h * 0.14f,
                        w * 0.84f, h * 0.16f
                    )
                    cubicTo(
                        w * 0.84f, h * 0.56f,
                        w * 0.62f, h * 0.84f,
                        w * 0.20f, h * 0.80f
                    )
                    close()
                }
                drawPath(path = leafPath, color = SmartFoodPalette.SageAccent)
                drawLine(
                    color = SmartFoodPalette.ForestDeep,
                    start = Offset(w * 0.24f, h * 0.76f),
                    end = Offset(w * 0.70f, h * 0.30f),
                    strokeWidth = 2.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
        Column {
            Text(
                text = "SmartFood",
                color = SmartFoodPalette.ForestDeep,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp
            )
            Text(
                text = "Eat mindfully. Feel your best.",
                color = SmartFoodPalette.InkMuted,
                fontSize = 13.sp,
                letterSpacing = 0.1.sp
            )
        }
    }
}
@Composable
private fun AuthModeSwitcher(
    isSignUp: Boolean,
    onModeChange: (Boolean) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(SmartFoodPalette.RecessedTrack)
            .padding(4.dp)
    ) {
        val segmentWidth = maxWidth / 2
        val indicatorOffset by animateDpAsState(
            targetValue = if (isSignUp) segmentWidth else 0.dp,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMedium
            ),
            label = "SegmentOffset"
        )
        Surface(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(segmentWidth)
                .fillMaxHeight(),
            shape = RoundedCornerShape(10.dp),
            color = SmartFoodPalette.CardSurface,
            shadowElevation = 1.dp
        ) {}
        Row(modifier = Modifier.fillMaxSize()) {
            SegmentLabel(
                text = "Sign in",
                selected = !isSignUp,
                onClick = { onModeChange(false) },
                modifier = Modifier.weight(1f)
            )
            SegmentLabel(
                text = "Create account",
                selected = isSignUp,
                onClick = { onModeChange(true) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}
@Composable
private fun SegmentLabel(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textColor by animateColorAsState(
        targetValue = if (selected) SmartFoodPalette.ForestDeep else SmartFoodPalette.InkMuted,
        animationSpec = tween(180),
        label = "SegmentTextColor"
    )
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 13.5.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
        )
    }
}
@Composable
private fun SmartFoodTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailingContent: (@Composable () -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label, fontSize = 13.5.sp) },
        singleLine = true,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        trailingIcon = trailingContent,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = SmartFoodPalette.InkPrimary,
            unfocusedTextColor = SmartFoodPalette.InkPrimary,
            focusedContainerColor = SmartFoodPalette.CardSurface,
            unfocusedContainerColor = SmartFoodPalette.FieldFill,
            focusedBorderColor = SmartFoodPalette.ForestDeep,
            unfocusedBorderColor = SmartFoodPalette.BorderHairline,
            focusedLabelColor = SmartFoodPalette.ForestDeep,
            unfocusedLabelColor = SmartFoodPalette.InkMuted,
            cursorColor = SmartFoodPalette.ForestDeep
        )
    )
}
@Composable
private fun SocialAuthTile(
    label: String,
    badge: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(14.dp),
        color = SmartFoodPalette.FieldFill,
        border = BorderStroke(1.dp, SmartFoodPalette.BorderHairline)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = badge,
                color = SmartFoodPalette.InkPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                color = SmartFoodPalette.InkPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
@Composable
private fun GuestAccessButton(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = CircleShape,
        color = SmartFoodPalette.CardSurface.copy(alpha = 0.65f),
        border = BorderStroke(1.2.dp, SmartFoodPalette.ForestDeep.copy(alpha = 0.24f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Continue as guest",
                color = SmartFoodPalette.ForestDeep,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.1.sp
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "→",
                color = SmartFoodPalette.SageAccent,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
@Composable
private fun BotanicalBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawCircle(
            color = SmartFoodPalette.SageGlow.copy(alpha = 0.55f),
            radius = size.width * 0.42f,
            center = Offset(x = size.width * 0.94f, y = size.height * 0.04f)
        )
        drawCircle(
            color = SmartFoodPalette.SageAccent.copy(alpha = 0.14f),
            radius = size.width * 0.52f,
            center = Offset(x = size.width * 0.94f, y = size.height * 0.04f),
            style = Stroke(width = 1.2.dp.toPx())
        )
        drawCircle(
            color = SmartFoodPalette.RecessedTrack.copy(alpha = 0.7f),
            radius = size.width * 0.36f,
            center = Offset(x = size.width * 0.04f, y = size.height * 0.96f)
        )
    }
}
