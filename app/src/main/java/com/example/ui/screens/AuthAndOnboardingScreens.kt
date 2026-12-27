package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.data.model.UserProfile
import com.example.data.repository.attemptAutoSignIn
import com.example.data.repository.onGoogleSignInClicked
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanVerified
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.VioletElectric
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletPrimaryLight
import com.example.ui.theme.VioletVibrant
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.material.icons.filled.Email
import com.example.data.repository.AuthValidation
import com.example.data.repository.createAccountWithEmail
import com.example.data.repository.onAppleSignInClicked
import com.example.data.repository.reloadAndCheckEmailVerified
import com.example.data.repository.resendEmailVerification
import com.example.data.repository.sendPasswordReset
import com.example.data.repository.signInWithEmail
import com.example.ui.components.BondAnimatedPasswordEye
import com.example.ui.components.BondDualBubbleIcon
import com.example.ui.components.BondLoginPhotoFanBanner
import com.example.ui.components.BondSlidingAuthTabBar
import com.example.ui.theme.CoralDanger
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onOpenTour: () -> Unit = {},
    onReplaySplash: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var activeProvider by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showForgotDialog by remember { mutableStateOf(false) }
    var authTabIndex by remember { mutableStateOf(0) }
    var nameInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var confirmPasswordInput by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }
    var infoMessage by remember { mutableStateOf<String?>(null) }
    val focusManager = LocalFocusManager.current
    val isSignUp = authTabIndex == 1
    val isLoading = activeProvider != null
    val submitEmailAuth: () -> Unit = {
        focusManager.clearFocus()
        errorMessage = null
        infoMessage = null
        activeProvider = "EMAIL"
        if (isSignUp) {
            createAccountWithEmail(
                displayName = nameInput,
                email = emailInput,
                password = passwordInput,
                confirmPassword = confirmPasswordInput,
                scope = scope,
                onAuthSuccess = { verificationSent ->
                    activeProvider = null
                    if (verificationSent) {
                        infoMessage = "Account created! Verification email sent."
                    }
                    onAuthSuccess()
                },
                onAuthError = { msg ->
                    activeProvider = null
                    errorMessage = msg
                }
            )
        } else {
            signInWithEmail(
                email = emailInput,
                password = passwordInput,
                scope = scope,
                onAuthSuccess = {
                    activeProvider = null
                    onAuthSuccess()
                },
                onAuthError = { msg ->
                    activeProvider = null
                    errorMessage = msg
                }
            )
        }
    }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    val isDark = bondIsDark()
    val headerBg = if (isDark) Color(0xFF09090B) else Color(0xFF0B0B0D)
    val sheetBg = if (isDark) Color(0xFF141418) else Color.White

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(headerBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Black Top Header with Fanned Banner & Brand Mark
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BondLoginPhotoFanBanner(
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isSignUp) "Join BondChat" else "Welcome to BondChat",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (isSignUp) {
                                "Create your private account in seconds"
                            } else {
                                "Private chats  •  Match  •  Companion"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(Color.White)
                            .border(1.dp, Color(0xFF27272A), RoundedCornerShape(15.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        BondDualBubbleIcon(
                            tint = Color(0xFF09090B),
                            strokeWidthDp = 3.2.dp,
                            modifier = Modifier.size(width = 34.dp, height = 26.dp)
                        )
                    }
                }
            }

            // Rounded-Top White Bottom Sheet
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(sheetBg)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(bondBorderColor())
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth().widthIn(max = 460.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BondSlidingAuthTabBar(
                            selectedIndex = authTabIndex,
                            onSelect = {
                                authTabIndex = it
                                errorMessage = null
                                infoMessage = null
                            }
                        )
                        if (infoMessage != null) {
                            Surface(
                                color = if (bondIsDark()) Color(0xFF064E3B).copy(alpha = 0.55f) else Color(0xFFECFDF5),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .semantics { liveRegion = LiveRegionMode.Polite }
                                    .border(
                                        1.dp,
                                        if (bondIsDark()) Color(0xFF10B981) else Color(0xFF059669),
                                        RoundedCornerShape(14.dp)
                                    )
                            ) {
                                Text(
                                    text = infoMessage.orEmpty(),
                                    color = if (bondIsDark()) Color(0xFFA7F3D0) else Color(0xFF065F46),
                                    fontWeight = FontWeight.Medium,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                        if (errorMessage != null) {
                            Surface(
                                color = if (bondIsDark()) Color(0xFF450A0A) else Color(0xFFFEE2E2),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .semantics { liveRegion = LiveRegionMode.Polite }
                                    .border(
                                        1.dp,
                                        if (bondIsDark()) Color(0xFFDC2626) else Color(0xFFEF4444),
                                        RoundedCornerShape(14.dp)
                                    )
                            ) {
                                Text(
                                    text = errorMessage.orEmpty(),
                                    color = if (bondIsDark()) Color(0xFFFCA5A5) else Color(0xFF991B1B),
                                    fontWeight = FontWeight.SemiBold,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        // Email & Password Auth Form with animated password eye toggle
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (isSignUp) {
                                OutlinedTextField(
                                    value = nameInput,
                                    onValueChange = { nameInput = it },
                                    label = { Text("Full Name") },
                                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(19.dp)) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = bondTextPrimary(),
                                        unfocusedBorderColor = bondBorderColor(),
                                        focusedContainerColor = bondSoftSurface(0.06f, 0.96f),
                                        unfocusedContainerColor = bondSoftSurface(0.04f, 0.92f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_name_input")
                                )
                            }
                            OutlinedTextField(
                                value = emailInput,
                                onValueChange = { emailInput = it },
                                label = { Text("Email Address") },
                                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(19.dp)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Email,
                                    imeAction = ImeAction.Next
                                ),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = bondTextPrimary(),
                                    unfocusedBorderColor = bondBorderColor(),
                                    focusedContainerColor = bondSoftSurface(0.06f, 0.96f),
                                    unfocusedContainerColor = bondSoftSurface(0.04f, 0.92f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_email_input")
                            )
                            OutlinedTextField(
                                value = passwordInput,
                                onValueChange = { passwordInput = it },
                                label = { Text("Password") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(19.dp)) },
                                trailingIcon = {
                                    BondAnimatedPasswordEye(
                                        showing = showPassword,
                                        onToggle = { showPassword = !showPassword }
                                    )
                                },
                                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = if (isSignUp) ImeAction.Next else ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = { if (!isSignUp && !isLoading) submitEmailAuth() }
                                ),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = bondTextPrimary(),
                                    unfocusedBorderColor = bondBorderColor(),
                                    focusedContainerColor = bondSoftSurface(0.06f, 0.96f),
                                    unfocusedContainerColor = bondSoftSurface(0.04f, 0.92f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_password_input")
                            )
                            if (isSignUp) {
                                val strength = AuthValidation.passwordStrengthLabel(passwordInput)
                                if (strength.isNotEmpty()) {
                                    val strengthColor = when (strength) {
                                        "Strong" -> if (bondIsDark()) Color(0xFF34D399) else Color(0xFF047857)
                                        "Good" -> if (bondIsDark()) Color(0xFFFBBF24) else Color(0xFFB45309)
                                        else -> if (bondIsDark()) Color(0xFFF87171) else Color(0xFFB91C1C)
                                    }
                                    Text(
                                        text = "Password strength: $strength",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium,
                                        color = strengthColor,
                                        modifier = Modifier.padding(start = 4.dp)
                                    )
                                }
                                OutlinedTextField(
                                    value = confirmPasswordInput,
                                    onValueChange = { confirmPasswordInput = it },
                                    label = { Text("Confirm Password") },
                                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(19.dp)) },
                                    trailingIcon = {
                                        BondAnimatedPasswordEye(
                                            showing = showConfirmPassword,
                                            onToggle = { showConfirmPassword = !showConfirmPassword }
                                        )
                                    },
                                    visualTransformation = if (showConfirmPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                    singleLine = true,
                                    isError = confirmPasswordInput.isNotEmpty() && confirmPasswordInput != passwordInput,
                                    supportingText = if (confirmPasswordInput.isNotEmpty() && confirmPasswordInput != passwordInput) {
                                        { Text("Passwords do not match") }
                                    } else null,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Password,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = { if (!isLoading) submitEmailAuth() }
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = bondTextPrimary(),
                                        unfocusedBorderColor = bondBorderColor(),
                                        focusedContainerColor = bondSoftSurface(0.06f, 0.96f),
                                        unfocusedContainerColor = bondSoftSurface(0.04f, 0.92f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_confirm_password_input")
                                )
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(
                                        onClick = {
                                            errorMessage = null
                                            infoMessage = null
                                            showForgotDialog = true
                                        },
                                        modifier = Modifier.testTag("forgot_password_button")
                                    ) {
                                        Text(
                                            text = "Forgot Password?",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = bondTextPrimary()
                                        )
                                    }
                                }
                            }
                            Button(
                                onClick = submitEmailAuth,
                                enabled = !isLoading,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (bondIsDark()) Color.White else Color(0xFF09090B),
                                    contentColor = if (bondIsDark()) Color(0xFF09090B) else Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("email_auth_submit_button")
                            ) {
                                if (activeProvider == "EMAIL") {
                                    CircularProgressIndicator(
                                        color = if (bondIsDark()) Color(0xFF09090B) else Color.White,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(if (isSignUp) "Creating Account..." else "Signing in...")
                                } else {
                                    Text(
                                        text = if (isSignUp) "Create Account" else "Sign In",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                        ) {
                            HorizontalDivider(modifier = Modifier.weight(1f), color = bondBorderColor())
                            Text(
                                text = "or continue with",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            )
                            HorizontalDivider(modifier = Modifier.weight(1f), color = bondBorderColor())
                        }

                        // 1. Google Sign-In (Primary white button with crisp 4-color Google G mark)
                        Button(
                            onClick = {
                                errorMessage = null
                                activeProvider = "GOOGLE"
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        activeProvider = null
                                        onAuthSuccess()
                                    },
                                    onAuthError = { msg ->
                                        activeProvider = null
                                        errorMessage = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = { activeProvider = null }
                                )
                            },
                            enabled = !isLoading,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color(0xFF09090B),
                                disabledContainerColor = Color.White.copy(alpha = 0.65f),
                                disabledContentColor = Color(0xFF09090B)
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .border(1.dp, bondBorderColor(), RoundedCornerShape(16.dp))
                                .testTag("google_sign_in_button")
                        ) {
                            if (activeProvider == "GOOGLE") {
                                CircularProgressIndicator(color = Color(0xFF09090B), strokeWidth = 2.5.dp, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(10.dp))
                                Text("Signing in...", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            } else {
                                GoogleGMark(modifier = Modifier.size(21.dp))
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    if (isSignUp) "Sign up with Google" else "Continue with Google",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        // 2. Apple Sign-In (Sleek dark button with vector Apple logo)
                        Button(
                            onClick = {
                                errorMessage = null
                                activeProvider = "APPLE"
                                onAppleSignInClicked(
                                    context = context,
                                    onAuthSuccess = {
                                        activeProvider = null
                                        onAuthSuccess()
                                    },
                                    onAuthError = { msg ->
                                        activeProvider = null
                                        errorMessage = msg
                                    },
                                    onAuthCancelled = { activeProvider = null }
                                )
                            },
                            enabled = !isLoading,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF0A0A0C),
                                contentColor = Color.White,
                                disabledContainerColor = Color(0xFF0A0A0C).copy(alpha = 0.6f),
                                disabledContentColor = Color.White.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(16.dp))
                                .testTag("apple_sign_in_button")
                        ) {
                            if (activeProvider == "APPLE") {
                                CircularProgressIndicator(color = Color.White, strokeWidth = 2.5.dp, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(10.dp))
                                Text("Connecting Apple...", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            } else {
                                AppleLogoMark(modifier = Modifier.size(20.dp), tint = Color.White)
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    if (isSignUp) "Sign up with Apple" else "Continue with Apple",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(Modifier.height(2.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Secured by Firebase Auth • Encrypted in transit",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                        Text(
                            text = "By continuing you agree to Terms & Privacy",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                }
            }
        }
    }

    if (showForgotDialog) {
        ForgotPasswordEmailDialog(
            initialEmail = emailInput,
            onDismiss = { showForgotDialog = false },
            onResetSent = { sentEmail ->
                showForgotDialog = false
                infoMessage = "Password reset link sent to $sentEmail. Check your inbox and spam folder."
            }
        )
    }
}

@Composable
private fun ForgotPasswordEmailDialog(
    initialEmail: String,
    onDismiss: () -> Unit,
    onResetSent: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var resetEmail by remember { mutableStateOf(initialEmail) }
    var isBusy by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val submitReset: () -> Unit = {
        localError = null
        isBusy = true
        sendPasswordReset(
            email = resetEmail,
            scope = scope,
            onSent = {
                isBusy = false
                onResetSent(resetEmail.trim())
            },
            onError = { msg ->
                isBusy = false
                localError = msg
            }
        )
    }

    AlertDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        modifier = Modifier.imePadding(),
        containerColor = if (bondIsDark()) Color(0xFF141418) else Color.White,
        title = {
            Text(
                "Reset Password",
                color = bondTextPrimary(),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Enter your email address and we'll send a secure password reset link directly to your inbox.",
                    color = bondTextSecondary(),
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = resetEmail,
                    onValueChange = { resetEmail = it },
                    label = { Text("Email Address") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { if (!isBusy) submitReset() }
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("forgot_password_email_input")
                )
                if (localError != null) {
                    Surface(
                        color = if (bondIsDark()) Color(0xFF450A0A) else Color(0xFFFEE2E2),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { liveRegion = LiveRegionMode.Polite }
                            .border(
                                1.dp,
                                if (bondIsDark()) Color(0xFFDC2626) else Color(0xFFEF4444),
                                RoundedCornerShape(12.dp)
                            )
                    ) {
                        Text(
                            text = localError.orEmpty(),
                            color = if (bondIsDark()) Color(0xFFFCA5A5) else Color(0xFF991B1B),
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = submitReset,
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (bondIsDark()) Color.White else Color(0xFF09090B),
                    contentColor = if (bondIsDark()) Color(0xFF09090B) else Color.White
                ),
                modifier = Modifier.testTag("send_reset_email_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        color = if (bondIsDark()) Color(0xFF09090B) else Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Text("Send Reset Link", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isBusy) {
                Text("Cancel", color = bondTextSecondary())
            }
        }
    )
}

@Composable
fun EmailVerificationBanner(
    email: String,
    onVerified: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var statusText by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    Surface(
        color = if (bondIsDark()) Color(0xFF27210D) else Color(0xFFFFFBEB),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .semantics { liveRegion = LiveRegionMode.Polite }
            .border(
                1.dp,
                if (bondIsDark()) Color(0xFFF59E0B).copy(alpha = 0.5f) else Color(0xFFD97706).copy(alpha = 0.45f),
                RoundedCornerShape(14.dp)
            )
            .testTag("email_verification_banner")
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = null,
                    tint = if (bondIsDark()) Color(0xFFFBBF24) else Color(0xFFB45309),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Verify your email ($email) to secure account recovery.",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = if (bondIsDark()) Color(0xFFFEF3C7) else Color(0xFF78350F),
                    modifier = Modifier.weight(1f)
                )
            }
            if (statusText != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = statusText.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isError) {
                        if (bondIsDark()) Color(0xFFFCA5A5) else Color(0xFF991B1B)
                    } else {
                        if (bondIsDark()) Color(0xFF6EE7B7) else Color(0xFF065F46)
                    }
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onDismiss,
                    enabled = !busy,
                    modifier = Modifier.testTag("verify_email_later_button")
                ) {
                    Text("Later", style = MaterialTheme.typography.labelMedium)
                }
                TextButton(
                    onClick = {
                        busy = true
                        statusText = null
                        resendEmailVerification(
                            scope = scope,
                            onSent = {
                                busy = false
                                isError = false
                                statusText = "Verification link sent. Check your inbox and spam."
                            },
                            onError = { msg ->
                                busy = false
                                isError = true
                                statusText = msg
                            }
                        )
                    },
                    enabled = !busy,
                    modifier = Modifier.testTag("verify_email_resend_button")
                ) {
                    Text("Resend", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                }
                TextButton(
                    onClick = {
                        busy = true
                        statusText = null
                        reloadAndCheckEmailVerified(
                            scope = scope,
                            onResult = { verified ->
                                busy = false
                                if (verified) {
                                    onVerified()
                                } else {
                                    isError = true
                                    statusText = "Not verified yet. Tap the link in your email first."
                                }
                            },
                            onError = { msg ->
                                busy = false
                                isError = true
                                statusText = msg
                            }
                        )
                    },
                    enabled = !busy,
                    modifier = Modifier.testTag("verify_email_check_button")
                ) {
                    Text("I've Verified", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun AppleLogoMark(modifier: Modifier = Modifier, tint: Color = Color.White) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val leaf = Path().apply {
            moveTo(w * 0.56f, h * 0.22f)
            cubicTo(w * 0.56f, h * 0.10f, w * 0.65f, h * 0.02f, w * 0.74f, h * 0.02f)
            cubicTo(w * 0.74f, h * 0.14f, w * 0.66f, h * 0.23f, w * 0.56f, h * 0.22f)
            close()
        }
        drawPath(leaf, color = tint)

        val body = Path().apply {
            moveTo(w * 0.50f, h * 0.30f)
            cubicTo(w * 0.43f, h * 0.24f, w * 0.28f, h * 0.23f, w * 0.19f, h * 0.34f)
            cubicTo(w * 0.08f, h * 0.48f, w * 0.12f, h * 0.74f, w * 0.24f, h * 0.90f)
            cubicTo(w * 0.30f, h * 0.98f, w * 0.38f, h * 0.99f, w * 0.45f, h * 0.95f)
            cubicTo(w * 0.49f, h * 0.93f, w * 0.54f, h * 0.93f, w * 0.59f, h * 0.95f)
            cubicTo(w * 0.67f, h * 0.99f, w * 0.74f, h * 0.96f, w * 0.80f, h * 0.88f)
            cubicTo(w * 0.85f, h * 0.81f, w * 0.88f, h * 0.74f, w * 0.89f, h * 0.70f)
            cubicTo(w * 0.74f, h * 0.64f, w * 0.72f, h * 0.44f, w * 0.85f, h * 0.36f)
            cubicTo(w * 0.78f, h * 0.25f, w * 0.64f, h * 0.24f, w * 0.50f, h * 0.30f)
            close()
        }
        drawPath(body, color = tint)
    }
}

@Composable
private fun GoogleGMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = size.width * 0.22f, cap = StrokeCap.Butt)
        val inset = size.width * 0.14f
        val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
        val tl = Offset(inset, inset)
        drawArc(Color(0xFFEA4335), startAngle = 215f, sweepAngle = 95f, useCenter = false, topLeft = tl, size = arcSize, style = stroke)
        drawArc(Color(0xFFFBBC05), startAngle = 140f, sweepAngle = 75f, useCenter = false, topLeft = tl, size = arcSize, style = stroke)
        drawArc(Color(0xFF34A853), startAngle = 45f, sweepAngle = 95f, useCenter = false, topLeft = tl, size = arcSize, style = stroke)
        drawArc(Color(0xFF4285F4), startAngle = -15f, sweepAngle = 60f, useCenter = false, topLeft = tl, size = arcSize, style = stroke)
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.52f, size.height * 0.50f),
            end = Offset(size.width * 0.90f, size.height * 0.50f),
            strokeWidth = size.width * 0.20f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun OnboardingFlowScreen(
    onFinish: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(10.dp))
            // Step indicators matching screenshots 2, 3, 4
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) { index ->
                    val active = pagerState.currentPage == index
                    val width by animateDpAsState(if (active) 30.dp else 8.dp, label = "dot_w")
                    val color by animateColorAsState(
                        if (active) VioletVibrant else Color.White.copy(alpha = 0.22f),
                        label = "dot_c"
                    )
                    Box(
                        modifier = Modifier
                            .height(7.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                OnboardingSlideContent(page = page)
            }

            val isLast = pagerState.currentPage == 2
            BondGlowButton(
                text = if (isLast) "Get Started" else "Continue",
                onClick = {
                    if (isLast) {
                        onFinish()
                    } else {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .testTag("onboarding_continue_button")
            )
            Spacer(Modifier.height(6.dp))
            TextButton(
                onClick = onFinish,
                modifier = Modifier.testTag("onboarding_skip_button")
            ) {
                Text(
                    text = "Skip",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}

@Composable
private fun OnboardingSlideContent(page: Int) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when (page) {
            0 -> {
                // Private & Secure Chats Illustration
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(270.dp),
                    contentAlignment = Alignment.Center
                ) {
                    BondGlassCard(
                        cornerRadius = 20.dp,
                        modifier = Modifier
                            .offset(x = (-32).dp, y = (-58).dp)
                            .rotate(-6f)
                            .width(170.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(Modifier.fillMaxWidth(0.85f).height(8.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f)))
                            Box(Modifier.fillMaxWidth(0.55f).height(8.dp).clip(CircleShape).background(VioletPrimaryLight.copy(alpha = 0.35f)))
                        }
                    }

                    BondGlassCard(
                        cornerRadius = 20.dp,
                        modifier = Modifier
                            .offset(x = (-42).dp, y = 16.dp)
                            .rotate(-5f)
                            .width(185.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                                listOf(10, 22, 16, 26, 14, 24, 18, 12, 20, 14).forEach { h ->
                                    Box(
                                        Modifier
                                            .width(3.dp)
                                            .height(h.dp)
                                            .clip(CircleShape)
                                            .background(Brush.verticalGradient(listOf(VioletPrimaryLight, RoseAccent)))
                                    )
                                }
                            }
                        }
                    }

                    BondGlassCard(
                        cornerRadius = 24.dp,
                        glowAlpha = 0.55f,
                        modifier = Modifier
                            .offset(x = 58.dp, y = 42.dp)
                            .size(96.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.linearGradient(listOf(VioletPrimaryLight.copy(alpha = 0.28f), VioletPrimary.copy(alpha = 0.45f)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(44.dp))
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Private & Secure Chats",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Chat lock, voice notes, image sharing, disappearing messages aur WhatsApp jaisa real-time experience.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
            1 -> {
                // Find Your Match Illustration
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(270.dp),
                    contentAlignment = Alignment.Center
                ) {
                    BondGlassCard(
                        cornerRadius = 22.dp,
                        modifier = Modifier
                            .offset(x = (-58).dp, y = (-12).dp)
                            .rotate(-7f)
                            .size(width = 148.dp, height = 188.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(70.dp)
                                    .clip(CircleShape)
                                    .background(RoseAccent.copy(alpha = 0.16f))
                                    .border(2.dp, RoseAccent, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = RoseAccentLightOrWhite(), modifier = Modifier.size(38.dp))
                            }
                            Spacer(Modifier.height(16.dp))
                            Box(Modifier.fillMaxWidth(0.7f).height(8.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f)))
                        }
                    }

                    BondGlassCard(
                        cornerRadius = 22.dp,
                        modifier = Modifier
                            .offset(x = 58.dp, y = 12.dp)
                            .rotate(7f)
                            .size(width = 148.dp, height = 188.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(70.dp)
                                    .clip(CircleShape)
                                    .background(CyanVerified.copy(alpha = 0.16f))
                                    .border(2.dp, CyanVerified, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = CyanVerified, modifier = Modifier.size(38.dp))
                            }
                            Spacer(Modifier.height(16.dp))
                            Box(Modifier.fillMaxWidth(0.7f).height(8.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f)))
                        }
                    }

                    Box(
                        modifier = Modifier
                            .offset(y = (-14).dp)
                            .size(58.dp)
                            .shadow(16.dp, CircleShape, ambientColor = VioletVibrant, spotColor = RoseAccent)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(VioletVibrant, RoseAccent))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }

                    Surface(
                        color = VioletPrimary,
                        shape = RoundedCornerShape(14.dp),
                        shadowElevation = 10.dp,
                        modifier = Modifier.offset(y = 34.dp)
                    ) {
                        Text(
                            text = "Match",
                            color = bondTextPrimary(),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp)
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Find Your Match",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Jo log Single status lagayenge woh Match Zone mein aayenge. Like karo, private message bhejo, date ke liye poochho.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
            else -> {
                // Companion Rent & More Illustration
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(270.dp),
                    contentAlignment = Alignment.Center
                ) {
                    BondGlassCard(
                        cornerRadius = 20.dp,
                        modifier = Modifier
                            .offset(x = (-54).dp, y = (-12).dp)
                            .rotate(-6f)
                            .width(172.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(28.dp).clip(CircleShape).background(VioletPrimary.copy(alpha = 0.25f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                                Spacer(Modifier.width(8.dp))
                                Text("Rental Avatar", style = MaterialTheme.typography.labelMedium, color = bondTextPrimary())
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.EventAvailable, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Book Slot • 1 hr", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("₹500 / hr", style = MaterialTheme.typography.titleSmall, color = bondTextPrimary(), fontWeight = FontWeight.Bold)
                                Surface(color = VioletPrimary, shape = RoundedCornerShape(50)) {
                                    Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Star, contentDescription = null, tint = AmberGold, modifier = Modifier.size(12.dp))
                                        Spacer(Modifier.width(2.dp))
                                        Text("4.9", style = MaterialTheme.typography.labelSmall, color = bondTextPrimary())
                                    }
                                }
                            }
                        }
                    }

                    BondGlassCard(
                        cornerRadius = 20.dp,
                        modifier = Modifier
                            .offset(x = 64.dp, y = (-54).dp)
                            .rotate(6f)
                            .width(156.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.GraphicEq, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(18.dp))
                                Icon(Icons.Default.Call, contentDescription = null, tint = RoseAccent, modifier = Modifier.size(18.dp))
                            }
                            Text("Audio Call", style = MaterialTheme.typography.labelLarge, color = bondTextPrimary())
                            Text("Connected • 24 min", style = MaterialTheme.typography.labelSmall, color = EmeraldOnline)
                        }
                    }

                    BondGlassCard(
                        cornerRadius = 20.dp,
                        modifier = Modifier
                            .offset(x = 46.dp, y = 62.dp)
                            .rotate(-6f)
                            .width(172.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("₹", style = MaterialTheme.typography.titleLarge, color = bondTextPrimary(), fontWeight = FontWeight.Bold)
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Companion Booking", style = MaterialTheme.typography.labelMedium, color = bondTextPrimary())
                                Text("UPI / Razorpay Ready", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                            }
                            Icon(Icons.Default.Check, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Companion Rent\n& More",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Girlfriend/Boyfriend experience, emotional companion, audio calls, status stories — sab ek jagah.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun RoseAccentLightOrWhite(): Color = Color(0xFFF9A8D4)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileSetupSheetContent(
    initialProfile: UserProfile?,
    defaultName: String,
    onSave: (UserProfile, String) -> Unit,
    onDismiss: (() -> Unit)? = null
) {
    var displayName by remember(initialProfile) {
        mutableStateOf(initialProfile?.displayName?.ifBlank { defaultName } ?: defaultName)
    }
    var bio by remember(initialProfile) { mutableStateOf(initialProfile?.bio ?: "") }
    var city by remember(initialProfile) { mutableStateOf(initialProfile?.city ?: "Mumbai") }
    var ageText by remember(initialProfile) { mutableStateOf((initialProfile?.age ?: 24).toString()) }
    var gender by remember(initialProfile) { mutableStateOf(initialProfile?.gender ?: "Prefer not to say") }
    var relationshipStatus by remember(initialProfile) {
        mutableStateOf(initialProfile?.relationshipStatus ?: "Single")
    }
    var phone by remember { mutableStateOf("") }
    var photoUri by remember(initialProfile) {
        mutableStateOf(initialProfile?.photoUrl?.takeIf { it.isNotBlank() }?.let { Uri.parse(it) })
    }
    val allInterests = listOf("Coffee", "Music", "Travel", "Cinema", "Fitness", "Books", "Food Walks", "Art", "Gaming", "Chai")
    var selectedInterests by remember(initialProfile) {
        mutableStateOf(initialProfile?.interests?.toSet() ?: setOf("Coffee", "Music"))
    }
    var avatarHex by remember(initialProfile) { mutableStateOf(initialProfile?.avatarColorHex ?: "#7C3AED") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) photoUri = uri
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = bondSoftSurface(0.05f, 0.88f),
        unfocusedContainerColor = bondSoftSurface(0.04f, 0.88f),
        focusedBorderColor = VioletVibrant,
        unfocusedBorderColor = bondBorderColor()
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + Progress bar matching screenshot 6
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onDismiss != null) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(bondSoftSurface(0.06f, 0.88f))
                            .border(1.dp, bondBorderColor(), RoundedCornerShape(14.dp))
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = MaterialTheme.colorScheme.onSurface)
                    }
                    Spacer(Modifier.width(12.dp))
                }
                Text(
                    text = if (initialProfile == null) "Complete Your Profile" else "Edit Profile",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = if (initialProfile == null) "Step 1 of 2" else "Updated",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Glowing step progress track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.1f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(if (bio.isNotBlank() && displayName.isNotBlank()) 0.85f else 0.52f)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(VioletVibrant, VioletElectric)))
            )
        }

        // Centered glowing avatar ring + camera badge matching screenshot 6
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(modifier = Modifier.size(104.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .shadow(18.dp, CircleShape, ambientColor = VioletVibrant, spotColor = VioletPrimary)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(VioletPrimary.copy(alpha = 0.35f), Color(0xFF1A1030))))
                        .border(2.5.dp, Brush.linearGradient(listOf(VioletPrimary, VioletElectric)), CircleShape)
                        .clickable {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (photoUri != null) {
                        AsyncImage(
                            model = photoUri,
                            contentDescription = "Profile photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Pick photo",
                            tint = bondAccentText(),
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(VioletVibrant, VioletPrimary)))
                        .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }

        OutlinedTextField(
            value = displayName,
            onValueChange = { displayName = it },
            label = { Text("Full Name") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
        )

        OutlinedTextField(
            value = bio,
            onValueChange = { bio = it.take(200) },
            label = { Text("Bio (hobbies, interests, etc.)") },
            supportingText = { Text("${bio.length}/200", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End) },
            minLines = 2,
            maxLines = 3,
            shape = RoundedCornerShape(16.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        Text("Gender", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Woman", "Man", "Non-Binary", "Prefer not to say").forEach { option ->
                BondChoicePill(
                    label = option,
                    selected = gender == option,
                    onClick = { gender = option }
                )
            }
        }

        Text("Relationship Status", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Single", "In Relationship", "Prefer not to say").forEach { status ->
                BondChoicePill(
                    label = status,
                    selected = relationshipStatus == status,
                    onClick = { relationshipStatus = status }
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = ageText,
                onValueChange = { ageText = it.filter { ch -> ch.isDigit() }.take(2) },
                label = { Text("Age (18+)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = fieldColors,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = city,
                onValueChange = { city = it },
                label = { Text("City") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = fieldColors,
                modifier = Modifier.weight(1.4f)
            )
        }

        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it.take(15) },
            label = { Text("Phone (Private, optional)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        Text("Interests (Pick up to 6)", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            allInterests.forEach { tag ->
                val selected = tag in selectedInterests
                BondChoicePill(
                    label = tag,
                    selected = selected,
                    onClick = {
                        selectedInterests = if (selected) {
                            selectedInterests - tag
                        } else if (selectedInterests.size < 6) {
                            selectedInterests + tag
                        } else selectedInterests
                    }
                )
            }
        }

        Text("Accent Color", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("#7C3AED", "#EC4899", "#0EA5E9", "#10B981", "#F59E0B").forEach { hex ->
                val c = Color(android.graphics.Color.parseColor(hex))
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(c)
                        .border(
                            width = if (avatarHex == hex) 3.dp else 0.dp,
                            color = MaterialTheme.colorScheme.onBackground,
                            shape = CircleShape
                        )
                        .clickable { avatarHex = hex },
                    contentAlignment = Alignment.Center
                ) {
                    if (avatarHex == hex) {
                        Icon(Icons.Default.Check, contentDescription = "Selected", tint = Color.White)
                    }
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        BondGlowButton(
            text = "Continue",
            trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            onClick = {
                val age = (ageText.toIntOrNull() ?: 24).coerceIn(18, 99)
                onSave(
                    UserProfile(
                        displayName = displayName.ifBlank { defaultName },
                        bio = bio,
                        gender = gender,
                        age = age,
                        city = city.ifBlank { "Mumbai" },
                        relationshipStatus = relationshipStatus,
                        interests = selectedInterests.toList(),
                        avatarColorHex = avatarHex,
                        photoUrl = photoUri?.toString().orEmpty(),
                        onlineStatus = "Online"
                    ),
                    phone
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("save_profile_button")
        )
        if (onDismiss != null) {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Skip for now", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
fun BondChoicePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(shape)
            .then(
                if (selected) {
                    Modifier
                        .shadow(10.dp, shape, ambientColor = VioletVibrant, spotColor = VioletPrimary)
                        .background(Brush.horizontalGradient(listOf(VioletVibrant, VioletPrimary)))
                } else {
                    Modifier
                        .background(bondSoftSurface(0.06f, 0.88f))
                        .border(1.dp, bondBorderColor(), shape)
                }
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else bondTextSecondary(),
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
        )
    }
}
