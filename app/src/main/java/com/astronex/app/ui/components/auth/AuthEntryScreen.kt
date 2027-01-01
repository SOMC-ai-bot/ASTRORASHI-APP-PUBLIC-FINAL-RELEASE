package com.astronex.app.ui.components.auth

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astronex.app.data.FirebaseRepository
import com.astronex.app.i18n.appT
import com.astronex.app.state.AuthActionResponse
import com.astronex.app.ui.components.brand.AstroRashiLogo
import com.astronex.app.ui.components.brand.LogoSize
import com.astronex.app.ui.theme.AstroPrimary
import com.astronex.app.ui.theme.AstroShellBg
import com.astronex.app.ui.theme.AstroTextSecondary
import com.astronex.app.ui.theme.FontInter
import kotlinx.coroutines.launch

/**
 * Full-screen login-first entry point displayed immediately after splash loading
 * for new and signed-out users. Reuses the existing Firebase Authentication callbacks.
 */
@Composable
fun AuthEntryScreen(
    onContinueAsGuest: () -> Unit,
    onGoogleSignInAsync: (suspend () -> AuthActionResponse)? = null,
    onEmailLoginAsync: (suspend (String, String) -> AuthActionResponse)? = null,
    onEmailRegisterAsync: (suspend (String, String, String, String) -> AuthActionResponse)? = null,
    onPasswordResetAsync: (suspend (String) -> AuthActionResponse)? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var isSignUpMode by remember { mutableStateOf(false) }
    var isForgotPasswordMode by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var successMsg by remember { mutableStateOf<String?>(null) }

    var nameInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var confirmPasswordInput by remember { mutableStateOf("") }

    val triggerGoogleSignIn: () -> Unit = {
        if (!isSubmitting) {
            errorMsg = null
            successMsg = null
            if (FirebaseRepository.isFirebaseConfigured(context) && onGoogleSignInAsync != null) {
                isSubmitting = true
                coroutineScope.launch {
                    val res = onGoogleSignInAsync()
                    isSubmitting = false
                    if (!res.success) {
                        errorMsg = res.error ?: "Google sign-in was cancelled or failed."
                    }
                }
            } else {
                errorMsg = "Google Sign-In is unavailable on this build. Please use email or continue as guest."
            }
        }
    }

    val triggerEmailLogin: () -> Unit = {
        if (!isSubmitting) {
            errorMsg = null
            successMsg = null
            when {
                emailInput.isBlank() || passwordInput.isBlank() -> {
                    errorMsg = "Please enter both email and password."
                }
                !emailInput.contains("@") -> {
                    errorMsg = "Please enter a valid email address."
                }
                onEmailLoginAsync != null -> {
                    isSubmitting = true
                    coroutineScope.launch {
                        val res = onEmailLoginAsync(emailInput.trim(), passwordInput)
                        isSubmitting = false
                        if (!res.success) {
                            errorMsg = res.error ?: "Login failed. Please check your credentials."
                        }
                    }
                }
            }
        }
    }

    val triggerEmailRegister: () -> Unit = {
        if (!isSubmitting) {
            errorMsg = null
            successMsg = null
            when {
                nameInput.isBlank() -> errorMsg = "Please enter your name."
                emailInput.isBlank() || !emailInput.contains("@") -> errorMsg = "Please enter a valid email address."
                passwordInput.length < 6 -> errorMsg = "Password must be at least 6 characters long."
                passwordInput != confirmPasswordInput -> errorMsg = "Passwords do not match."
                onEmailRegisterAsync != null -> {
                    isSubmitting = true
                    coroutineScope.launch {
                        val res = onEmailRegisterAsync(
                            nameInput.trim(),
                            emailInput.trim(),
                            passwordInput,
                            confirmPasswordInput
                        )
                        isSubmitting = false
                        if (!res.success) {
                            errorMsg = res.error ?: "Registration failed. Please try again."
                        }
                    }
                }
            }
        }
    }

    val triggerPasswordReset: () -> Unit = {
        if (!isSubmitting) {
            errorMsg = null
            successMsg = null
            if (emailInput.isBlank() || !emailInput.contains("@")) {
                errorMsg = "Please enter a valid email address."
            } else if (onPasswordResetAsync != null) {
                isSubmitting = true
                coroutineScope.launch {
                    val res = onPasswordResetAsync(emailInput.trim())
                    isSubmitting = false
                    if (res.success) {
                        successMsg = "Password reset instructions sent to ${emailInput.trim()}."
                    } else {
                        errorMsg = res.error ?: "Unable to send password reset email."
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AstroShellBg)
            .systemBarsPadding()
            .imePadding()
            .testTag("auth_entry_screen")
    ) {
        // Ambient cosmic glow matching AstroRashi's dark identity
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF6B4BFF).copy(alpha = 0.22f), Color.Transparent)
                ),
                radius = size.minDimension * 0.65f,
                center = Offset(size.width * 0.2f, size.height * 0.1f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(AstroPrimary.copy(alpha = 0.14f), Color.Transparent)
                ),
                radius = size.minDimension * 0.55f,
                center = Offset(size.width * 0.85f, size.height * 0.88f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF12131C))
                    .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(24.dp))
                    .padding(horizontal = 22.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AstroRashiLogo(size = LogoSize.LG, showSubtitle = false)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = when {
                            isForgotPasswordMode -> "Reset Your Password"
                            isSignUpMode -> "Create Free Account"
                            else -> "Welcome to AstroRashi"
                        },
                        color = Color.White,
                        fontSize = 24.sp,
                        lineHeight = 30.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontInter,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = when {
                            isForgotPasswordMode -> "Enter your account email and we will send you a password reset link."
                            else -> "Explore your birth chart, understand your daily calendar, and discover insights about your life."
                        },
                        color = AstroTextSecondary,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontInter,
                        textAlign = TextAlign.Center
                    )
                }

                if (errorMsg != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFEF4444).copy(alpha = 0.14f))
                            .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("auth_entry_error_banner"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = "Authentication error",
                            tint = Color(0xFFFCA5A5),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = errorMsg.orEmpty(),
                            color = Color(0xFFFCA5A5),
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontInter
                        )
                    }
                }

                if (successMsg != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF10B981).copy(alpha = 0.14f))
                            .border(1.dp, Color(0xFF10B981).copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("auth_entry_success_banner")
                    ) {
                        Text(
                            text = successMsg.orEmpty(),
                            color = Color(0xFF6EE7B7),
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontInter
                        )
                    }
                }

                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF8378FF),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.22f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Color(0xFF8378FF)
                )

                if (isForgotPasswordMode) {
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text(appT("auth.email_label"), color = Color.White.copy(alpha = 0.72f)) },
                        placeholder = { Text("you@example.com", color = Color.White.copy(alpha = 0.3f)) },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFF8378FF)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth().testTag("auth_entry_email_input")
                    )

                    Button(
                        onClick = triggerPasswordReset,
                        enabled = !isSubmitting,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6B4BFF)),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("auth_entry_send_reset_button")
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Text(
                                text = "Send Reset Link",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontInter
                            )
                        }
                    }

                    TextButton(
                        onClick = {
                            isForgotPasswordMode = false
                            errorMsg = null
                            successMsg = null
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = "Back to Sign In",
                            color = Color(0xFF9C93FF),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontInter
                        )
                    }
                } else {
                    if (isSignUpMode) {
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text(appT("auth.name_label"), color = Color.White.copy(alpha = 0.72f)) },
                            placeholder = { Text("Your full name", color = Color.White.copy(alpha = 0.3f)) },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF8378FF)) },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth().testTag("auth_entry_name_input")
                        )
                    }

                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text(appT("auth.email_label"), color = Color.White.copy(alpha = 0.72f)) },
                        placeholder = { Text("you@example.com", color = Color.White.copy(alpha = 0.3f)) },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFF8378FF)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth().testTag("auth_entry_email_input")
                    )

                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text(appT("auth.password_label"), color = Color.White.copy(alpha = 0.72f)) },
                        placeholder = { Text("••••••••", color = Color.White.copy(alpha = 0.3f)) },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF8378FF)) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth().testTag("auth_entry_password_input")
                    )

                    if (isSignUpMode) {
                        OutlinedTextField(
                            value = confirmPasswordInput,
                            onValueChange = { confirmPasswordInput = it },
                            label = { Text(appT("auth.confirm_password_label"), color = Color.White.copy(alpha = 0.72f)) },
                            placeholder = { Text("••••••••", color = Color.White.copy(alpha = 0.3f)) },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF8378FF)) },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth().testTag("auth_entry_confirm_password_input")
                        )
                    } else {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                            Text(
                                text = "Forgot Password?",
                                color = Color(0xFF9C93FF),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontInter,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        isForgotPasswordMode = true
                                        errorMsg = null
                                        successMsg = null
                                    }
                                    .padding(horizontal = 4.dp, vertical = 6.dp)
                                    .testTag("auth_entry_forgot_password_button")
                            )
                        }
                    }

                    // Primary button: Sign In (or Create Free Account when in registration mode)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 50.dp)
                            .clip(RoundedCornerShape(25.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF7B61FF), Color(0xFF5D1BEB))))
                            .clickable(enabled = !isSubmitting) {
                                if (isSignUpMode) triggerEmailRegister() else triggerEmailLogin()
                            }
                            .padding(vertical = 12.dp, horizontal = 16.dp)
                            .testTag(if (isSignUpMode) "auth_entry_register_submit_button" else "auth_entry_sign_in_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Text(
                                text = if (isSignUpMode) "Create Free Account" else "Sign In",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontInter
                            )
                        }
                    }

                    // Secondary toggle button: Create Free Account <-> Back to Sign In
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(24.dp))
                            .clickable(enabled = !isSubmitting) {
                                errorMsg = null
                                successMsg = null
                                isSignUpMode = !isSignUpMode
                            }
                            .padding(vertical = 11.dp, horizontal = 16.dp)
                            .testTag("auth_entry_create_account_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isSignUpMode) "Already have an account? Sign In" else "Create Free Account",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontInter,
                            textAlign = TextAlign.Center
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = Color.White.copy(alpha = 0.14f))
                        Text(
                            text = "OR",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontInter
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f), color = Color.White.copy(alpha = 0.14f))
                    }

                    // Google Sign-In Button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 50.dp)
                            .clip(RoundedCornerShape(25.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .border(1.dp, Color(0xFF7B61FF).copy(alpha = 0.45f), RoundedCornerShape(25.dp))
                            .clickable(enabled = !isSubmitting, onClick = triggerGoogleSignIn)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("auth_entry_google_button"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "G",
                                color = Color(0xFF4285F4),
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = appT("auth.continue_google"),
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontInter
                        )
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                // Continue as Guest Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = !isSubmitting, onClick = onContinueAsGuest)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("auth_entry_continue_guest_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Continue as Guest",
                        color = AstroPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontInter
                    )
                }
            }
        }
    }
}
