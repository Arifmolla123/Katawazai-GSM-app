package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.AuthHelper
import com.example.ui.components.IconBadge
import com.example.ui.components.KatawazaiBrandBanner
import com.example.ui.components.ResponsiveScreenContainer
import com.example.ui.components.SectionCard
import com.example.ui.components.ShopTopBar
import com.example.ui.components.StatusPill
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.material3.ButtonDefaults
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun WelcomeScreen(
    isCheckingSession: Boolean = false,
    onAuthSuccess: () -> Unit,
    onNavigateResetPassword: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var revealContent by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        revealContent = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070506))
    ) {
        TechAnimatedLoginBackground()

        ResponsiveScreenContainer(
            modifier = Modifier
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            AnimatedVisibility(
                visible = revealContent,
                enter = fadeIn(tween(380)) + slideInVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    initialOffsetY = { -it / 4 }
                )
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    HeavyTechLogoHero()

                    Spacer(modifier = Modifier.height(14.dp))

                    StatusPill(
                        text = "KATAWAZAI GSM • EXECUTIVE SUITE",
                        containerColor = Color(0xFFEF4444).copy(alpha = 0.20f),
                        contentColor = Color(0xFFFCA5A5)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "KATAWAZAI GSM",
                        style = MaterialTheme.typography.displaySmall.copy(
                            letterSpacing = 1.4.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Mobile Store • Buy • Repair • Upgrade",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFFECACA),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "YOUR TRUSTED MOBILE PARTNER • AFN",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            letterSpacing = 1.1.sp
                        ),
                        color = Color.White.copy(alpha = 0.62f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            AnimatedVisibility(
                visible = revealContent,
                enter = fadeIn(tween(420, delayMillis = 90)) + slideInVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    initialOffsetY = { it / 4 }
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = Color(0xFF140B0D).copy(alpha = 0.94f),
                    border = BorderStroke(
                        1.2.dp,
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFEF4444).copy(alpha = 0.72f),
                                Color(0xFF7F1D1D).copy(alpha = 0.35f),
                                Color(0xFFEF4444).copy(alpha = 0.58f)
                            )
                        )
                    ),
                    shadowElevation = 14.dp
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            IconBadge(
                                icon = Icons.Filled.VerifiedUser,
                                tint = Color(0xFFEF4444),
                                containerColor = Color(0xFFEF4444).copy(alpha = 0.18f),
                                size = 46.dp,
                                iconSize = 24.dp,
                                contentDescription = "Partner Login"
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Shop Partner Login",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Cloud Inventory, AFN Sales & Repair Lab",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFD6B9BC),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Sign in with your authorized Google account to unlock your store dashboard, IMEI scanner, and cloud backups.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.78f)
                        )

                        if (!errorMsg.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                color = Color(0xFF450A0A),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.65f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = errorMsg!!,
                                    color = Color(0xFFFECACA),
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        val busy = isLoading || isCheckingSession
                        Button(
                            onClick = {
                                errorMsg = null
                                isLoading = true
                                AuthHelper.onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isLoading = false
                                        onAuthSuccess()
                                    },
                                    onAuthError = { msg ->
                                        isLoading = false
                                        errorMsg = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = { isLoading = false }
                                )
                            },
                            enabled = !busy,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFDC2626),
                                contentColor = Color.White,
                                disabledContainerColor = Color(0xFF7F1D1D).copy(alpha = 0.7f),
                                disabledContentColor = Color.White.copy(alpha = 0.8f)
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 6.dp,
                                pressedElevation = 2.dp
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp)
                                .testTag("google_sign_in_button")
                        ) {
                            if (busy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.2.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = if (isCheckingSession) "Checking saved login..." else "Signing in...",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Security,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stringResource(R.string.action_sign_in_google),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = onNavigateResetPassword,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.35f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFFFCA5A5)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("welcome_reset_password_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LockReset,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.action_reset_password))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FeatureHighlightMini(
                    icon = Icons.Filled.Inventory2,
                    label = "IMEI Stock",
                    tint = StatusInfo,
                    modifier = Modifier.weight(1f)
                )
                FeatureHighlightMini(
                    icon = Icons.Filled.PointOfSale,
                    label = "AFN Sales",
                    tint = StatusSuccess,
                    modifier = Modifier.weight(1f)
                )
                FeatureHighlightMini(
                    icon = Icons.Filled.Build,
                    label = "Repairs",
                    tint = StatusWarning,
                    modifier = Modifier.weight(1f)
                )
                FeatureHighlightMini(
                    icon = Icons.Filled.QrCodeScanner,
                    label = "Live Scan",
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun TechAnimatedLoginBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "login_tech_bg")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.14f,
        targetValue = 0.34f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val scanLine by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scanLine"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF060405),
                    Color(0xFF1A0508),
                    Color(0xFF28070C),
                    Color(0xFF090607)
                )
            )
        )

        val gridStep = 36.dp.toPx()
        val gridColor = Color(0xFFEF4444).copy(alpha = 0.065f)
        var x = 0f
        while (x <= size.width) {
            drawLine(
                color = gridColor,
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 0.8.dp.toPx()
            )
            x += gridStep
        }
        var y = 0f
        while (y <= size.height) {
            drawLine(
                color = gridColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 0.8.dp.toPx()
            )
            y += gridStep
        }

        val auraCenter = Offset(size.width * 0.5f, size.height * 0.20f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFEF4444).copy(alpha = pulse),
                    Color(0xFF991B1B).copy(alpha = pulse * 0.45f),
                    Color.Transparent
                ),
                center = auraCenter,
                radius = size.width * 0.68f
            ),
            radius = size.width * 0.68f,
            center = auraCenter
        )

        val scanY = size.height * scanLine
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0xFFEF4444).copy(alpha = 0.09f),
                    Color(0xFFFCA5A5).copy(alpha = 0.16f),
                    Color.Transparent
                ),
                startY = (scanY - 48.dp.toPx()).coerceAtLeast(0f),
                endY = (scanY + 48.dp.toPx()).coerceAtMost(size.height)
            ),
            topLeft = Offset(0f, (scanY - 48.dp.toPx()).coerceAtLeast(0f)),
            size = Size(size.width, 96.dp.toPx())
        )

        val nodePoints = listOf(
            Offset(size.width * 0.14f, size.height * 0.14f),
            Offset(size.width * 0.86f, size.height * 0.18f),
            Offset(size.width * 0.22f, size.height * 0.46f),
            Offset(size.width * 0.82f, size.height * 0.60f),
            Offset(size.width * 0.12f, size.height * 0.82f),
            Offset(size.width * 0.88f, size.height * 0.88f)
        )
        nodePoints.forEachIndexed { idx, pt ->
            val nodeAlpha = if (idx % 2 == 0) pulse * 1.4f else (0.48f - pulse)
            drawCircle(
                color = Color(0xFFEF4444).copy(alpha = nodeAlpha.coerceIn(0.10f, 0.45f)),
                radius = 3.2.dp.toPx(),
                center = pt
            )
            drawCircle(
                color = Color(0xFFFCA5A5).copy(alpha = (nodeAlpha * 0.55f).coerceIn(0.06f, 0.28f)),
                radius = 9.dp.toPx(),
                center = pt,
                style = Stroke(width = 1.dp.toPx())
            )
        }
    }
}

@Composable
private fun HeavyTechLogoHero() {
    val infiniteTransition = rememberInfiniteTransition(label = "logo_orbit")
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbitAngle"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )

    Box(
        modifier = Modifier.size(164.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val inset = 8.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            drawArc(
                color = Color(0xFFEF4444).copy(alpha = 0.22f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawArc(
                color = Color(0xFFEF4444).copy(alpha = glowPulse),
                startAngle = orbitAngle,
                sweepAngle = 92f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                color = Color(0xFFFCA5A5).copy(alpha = glowPulse * 0.8f),
                startAngle = orbitAngle + 180f,
                sweepAngle = 64f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Surface(
            shape = CircleShape,
            color = Color.Black,
            border = BorderStroke(
                2.4.dp,
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFEF4444),
                        Color(0xFF7F1D1D),
                        Color(0xFFFCA5A5)
                    )
                )
            ),
            shadowElevation = 18.dp
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_katawazai_logo),
                contentDescription = stringResource(R.string.app_name),
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(128.dp)
            )
        }
    }
}

@Composable
private fun FeatureHighlightMini(
    icon: ImageVector,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = Color(0xFF170D10).copy(alpha = 0.92f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(0.9.dp, Color(0xFFEF4444).copy(alpha = 0.28f)),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            IconBadge(
                icon = icon,
                tint = tint,
                size = 36.dp,
                iconSize = 18.dp,
                contentDescription = label
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.92f),
                maxLines = 1
            )
        }
    }
}

@Composable
fun ResetPasswordScreen(
    initialEmail: String = "",
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val uriHandler = LocalUriHandler.current
    var emailInput by remember { mutableStateOf(initialEmail) }
    var submittedMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            ShopTopBar(
                title = "Reset Password",
                subtitle = "Katawazai GSM Account Recovery",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        ResponsiveScreenContainer(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(
                        icon = Icons.Filled.LockReset,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Account & Password Recovery",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Katawazai GSM uses Google Sign-In for passwordless shop authentication. If you lost access to your Google account or partner login, verify your email below.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = emailInput,
                    onValueChange = { emailInput = it },
                    label = { Text("Shop Account Email") },
                    placeholder = { Text("partner@example.com") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reset_password_email_input")
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        val target = emailInput.trim()
                        submittedMessage = if (target.contains("@")) {
                            "Verified Google account format for $target. Continue with Google Account Recovery below."
                        } else {
                            "Please enter a valid email address associated with your Google Sign-In."
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("verify_recovery_email_button")
                ) {
                    Text("Check Recovery Steps")
                }

                if (!submittedMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = submittedMessage!!,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { uriHandler.openUri("https://accounts.google.com/signin/recovery") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("open_google_recovery_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open Google Account Recovery")
                }
            }
        }
    }
}
