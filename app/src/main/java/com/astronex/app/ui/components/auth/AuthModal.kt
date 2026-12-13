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
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.astronex.app.data.FirebaseRepository
import com.astronex.app.i18n.appT
import com.astronex.app.state.AuthActionResponse
import com.astronex.app.ui.theme.FontOutfit
import com.astronex.app.ui.theme.FontSans
import kotlinx.coroutines.launch

/**
 * AuthModal supporting both Email/Password (Login & Sign Up) and Google Sign-In,
 * styled after the user's dark purple blob reference designs.
 */
@Composable
fun AuthModal(
    isOpen: Boolean,
    onClose: () -> Unit,
    promptReason: String? = null,
    initialSignUpMode: Boolean = false,
    onGoogleSignInAsync: (suspend () -> AuthActionResponse)? = null,
    onEmailLoginAsync: (suspend (String, String) -> AuthActionResponse)? = null,
    onEmailRegisterAsync: (suspend (String, String, String, String) -> AuthActionResponse)? = null,
    onPasswordResetAsync: (suspend (String) -> AuthActionResponse)? = null
) {
    if (!isOpen) return

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var errorMsg by remember(isOpen) { mutableStateOf<String?>(null) }
    var successMsg by remember(isOpen) { mutableStateOf<String?>(null) }
    var isSubmitting by remember(isOpen) { mutableStateOf(false) }
    var isSignUpMode by remember(isOpen, initialSignUpMode) { mutableStateOf(initialSignUpMode) }
    var isForgotPasswordMode by remember(isOpen) { mutableStateOf(false) }

    // Form fields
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
                    if (res.success) {
                        onClose()
                    } else {
                        errorMsg = res.error ?: "Google sign-in was cancelled or failed."
                    }
                }
            } else {
                errorMsg = "Firebase is not configured for Google Sign-In."
            }
        }
    }

    val triggerEmailLogin: () -> Unit = {
        if (!isSubmitting) {
            errorMsg = null
            successMsg = null
            if (emailInput.isBlank() || passwordInput.isBlank()) {
                errorMsg = "Please enter both email and password."
            } else if (onEmailLoginAsync != null) {
                isSubmitting = true
                coroutineScope.launch {
                    val res = onEmailLoginAsync(emailInput, passwordInput)
                    isSubmitting = false
                    if (res.success) {
                        onClose()
                    } else {
                        errorMsg = res.error ?: "Login failed. Please check your credentials."
                    }
                }
            }
        }
    }

    val triggerEmailRegister: () -> Unit = {
        if (!isSubmitting) {
            errorMsg = null
            successMsg = null
            if (nameInput.isBlank()) {
                errorMsg = "Please enter your name."
            } else if (emailInput.isBlank() || !emailInput.contains("@")) {
                errorMsg = "Please enter a valid email address."
            } else if (passwordInput.length < 6) {
                errorMsg = "Password must be at least 6 characters long."
            } else if (passwordInput != confirmPasswordInput) {
                errorMsg = "Passwords do not match."
            } else if (onEmailRegisterAsync != null) {
                isSubmitting = true
                coroutineScope.launch {
                    val res = onEmailRegisterAsync(nameInput, emailInput, passwordInput, confirmPasswordInput)
                    isSubmitting = false
                    if (res.success) {
                        onClose()
                    } else {
                        errorMsg = res.error ?: "Registration failed."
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
                errorMsg = "Please enter your registered email address."
            } else if (onPasswordResetAsync != null) {
                isSubmitting = true
                coroutineScope.launch {
                    val res = onPasswordResetAsync(emailInput)
                    isSubmitting = false
                    if (res.success) {
                        successMsg = "Password reset instructions sent to $emailInput."
                    } else {
                        errorMsg = res.error ?: "Failed to send password reset email."
                    }
                }
            }
        }
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.82f))
                .padding(16.dp)
                .testTag("auth_modal"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xFF15141E))
                    .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(28.dp))
                    .verticalScroll(rememberScrollState())
            ) {
                // ══ TOP GRAPHIC HEADER — Organic purple blob & floating spheres ══
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF8378FF), Color(0xFF6B4BFF), Color(0xFF5D2CEB)),
                                start = Offset(0f, 0f),
                                end = Offset(size.width * 0.52f, size.height * 0.95f)
                            ),
                            radius = size.width * 0.44f,
                            center = Offset(size.width * 0.11f, -size.height * 0.06f)
                        )
                        drawCircle(color = Color(0xFF6F1DF8), radius = 26.dp.toPx(), center = Offset(size.width * 0.72f, size.height * 0.30f))
                        drawCircle(color = Color(0xFF6012EA), radius = 10.dp.toPx(), center = Offset(size.width * 0.88f, size.height * 0.22f))
                        drawCircle(color = Color(0xFF7267FF), radius = 14.dp.toPx(), center = Offset(size.width * 0.82f, size.height * 0.58f))
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onClose)
                            .testTag("auth_modal_close_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.32f))
                                .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Color.White.copy(alpha = 0.88f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // ══ FORM BODY ══
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 24.dp, top = 2.dp, bottom = 26.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (!promptReason.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF8378FF).copy(alpha = 0.14f))
                                .border(1.dp, Color(0xFF8378FF).copy(alpha = 0.38f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("auth_prompt_reason_banner")
                        ) {
                            Text(
                                text = promptReason,
                                color = Color(0xFFE0E7FF),
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                fontFamily = FontSans,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    if (isForgotPasswordMode) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = "Reset Password", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, fontFamily = FontOutfit)
                            Text(text = "Enter your email address to receive password reset instructions.", fontSize = 13.sp, color = Color.White.copy(alpha = 0.62f), fontFamily = FontSans)
                        }
                    } else if (!isSignUpMode) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(text = appT("auth.welcome_back"), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, fontFamily = FontOutfit)
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(text = appT("auth.create_free_account"), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, fontFamily = FontOutfit)
                            Text(text = appT("auth.continue_google"), fontSize = 13.sp, color = Color.White.copy(alpha = 0.62f), fontFamily = FontSans)
                        }
                    }

                    if (errorMsg != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFEF4444).copy(alpha = 0.14f))
                                .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.30f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                                .testTag("auth_error_banner"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.ErrorOutline, contentDescription = null, tint = Color(0xFFFCA5A5), modifier = Modifier.size(16.dp))
                            Text(text = errorMsg ?: "", color = Color(0xFFFCA5A5), fontSize = 12.sp, lineHeight = 16.sp, fontFamily = FontSans)
                        }
                    }

                    if (successMsg != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF10B981).copy(alpha = 0.14f))
                                .border(1.dp, Color(0xFF10B981).copy(alpha = 0.30f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                                .testTag("auth_success_banner"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = successMsg ?: "", color = Color(0xFF6EE7B7), fontSize = 12.sp, lineHeight = 16.sp, fontFamily = FontSans)
                        }
                    }

                    if (isForgotPasswordMode) {
                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            label = { Text(appT("auth.email_label"), color = Color.White.copy(alpha = 0.7f)) },
                            placeholder = { Text("example@gmail.com", color = Color.White.copy(alpha = 0.3f)) },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFF8378FF)) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF8378FF),
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("forgot_email_input")
                        )

                        Button(
                            onClick = triggerPasswordReset,
                            enabled = !isSubmitting,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6B4BFF)),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("send_reset_button")
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            } else {
                                Text("Send Reset Instructions", fontWeight = FontWeight.Bold, fontFamily = FontSans)
                            }
                        }

                        TextButton(
                            onClick = { isForgotPasswordMode = false; errorMsg = null; successMsg = null },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Back to Login", color = Color(0xFF8378FF), fontFamily = FontSans)
                        }
                    } else if (!isSignUpMode) {
                        // ── LOGIN VIEW (matching wireframe) ──
                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            label = { Text(appT("auth.email_label"), color = Color.White.copy(alpha = 0.7f)) },
                            placeholder = { Text("example123@example.com", color = Color.White.copy(alpha = 0.3f)) },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFF8378FF)) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF8378FF),
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("login_email_input")
                        )

                        OutlinedTextField(
                            value = passwordInput,
                            onValueChange = { passwordInput = it },
                            label = { Text(appT("auth.password_label"), color = Color.White.copy(alpha = 0.7f)) },
                            placeholder = { Text("••••••••", color = Color.White.copy(alpha = 0.3f)) },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF8378FF)) },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF8378FF),
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("login_password_input")
                        )

                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                            Text(
                                text = appT("auth.forgot_password"),
                                color = Color(0xFF8378FF),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = FontSans,
                                modifier = Modifier
                                    .clickable { isForgotPasswordMode = true; errorMsg = null; successMsg = null }
                                    .testTag("forgot_password_button")
                                    .padding(vertical = 4.dp)
                            )
                        }

                        // Two pill buttons: Sign Up (white) + Log In (gradient)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(Color.White)
                                    .clickable(enabled = !isSubmitting) {
                                        errorMsg = null
                                        successMsg = null
                                        isSignUpMode = true
                                    }
                                    .padding(vertical = 12.dp)
                                    .testTag("auth_switch_signup_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = appT("common.create_account"),
                                    color = Color(0xFF623CEA),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    fontFamily = FontSans
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(Brush.horizontalGradient(listOf(Color(0xFF7B61FF), Color(0xFF5D1BEB))))
                                    .clickable(enabled = !isSubmitting, onClick = triggerEmailLogin)
                                    .padding(vertical = 12.dp)
                                    .testTag("auth_login_pill_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSubmitting) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                } else {
                                    Text(
                                        text = appT("common.sign_in"),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        fontFamily = FontSans
                                    )
                                }
                            }
                        }
                    } else {
                        // ── SIGN UP VIEW (matching wireframe) ──
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text(appT("auth.name_label"), color = Color.White.copy(alpha = 0.7f)) },
                            placeholder = { Text("Enter your full name", color = Color.White.copy(alpha = 0.3f)) },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF8378FF)) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF8378FF),
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("signup_name_input")
                        )

                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            label = { Text(appT("auth.email_label"), color = Color.White.copy(alpha = 0.7f)) },
                            placeholder = { Text("example@gmail.com", color = Color.White.copy(alpha = 0.3f)) },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFF8378FF)) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF8378FF),
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("signup_email_input")
                        )

                        OutlinedTextField(
                            value = passwordInput,
                            onValueChange = { passwordInput = it },
                            label = { Text(appT("auth.password_label"), color = Color.White.copy(alpha = 0.7f)) },
                            placeholder = { Text("••••••••", color = Color.White.copy(alpha = 0.3f)) },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF8378FF)) },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF8378FF),
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("signup_password_input")
                        )

                        OutlinedTextField(
                            value = confirmPasswordInput,
                            onValueChange = { confirmPasswordInput = it },
                            label = { Text("Confirm Password", color = Color.White.copy(alpha = 0.7f)) },
                            placeholder = { Text("••••••••", color = Color.White.copy(alpha = 0.3f)) },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF8378FF)) },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF8378FF),
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("signup_confirm_password_input")
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.7f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(Brush.horizontalGradient(listOf(Color(0xFF7B61FF), Color(0xFF5D1BEB))))
                                    .clickable(enabled = !isSubmitting, onClick = triggerEmailRegister)
                                    .padding(vertical = 12.dp)
                                    .testTag("auth_signup_pill_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSubmitting) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                } else {
                                    Text(
                                        text = appT("common.create_account"),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        fontFamily = FontSans
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(enabled = !isSubmitting) {
                                        errorMsg = null
                                        successMsg = null
                                        isSignUpMode = false
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .testTag("auth_switch_login_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "I am already a member",
                                    color = Color(0xFF8378FF),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = FontSans
                                )
                            }
                        }
                    }

                    // Divider / "Or continue with"
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Divider(modifier = Modifier.weight(1f), color = Color.White.copy(alpha = 0.15f))
                        Text(text = "or", color = Color.White.copy(alpha = 0.4f), fontSize = 12.sp, fontFamily = FontSans)
                        Divider(modifier = Modifier.weight(1f), color = Color.White.copy(alpha = 0.15f))
                    }

                    // Google Sign-In / Sign-Up Button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .background(Color.White.copy(alpha = 0.07f))
                            .border(1.dp, Color(0xFF7B61FF).copy(alpha = 0.45f), RoundedCornerShape(26.dp))
                            .clickable(enabled = !isSubmitting, onClick = triggerGoogleSignIn)
                            .padding(horizontal = 18.dp, vertical = 12.dp)
                            .testTag("auth_google_button"),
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
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = appT("auth.continue_google"),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            fontFamily = FontSans
                        )
                    }

                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color.White.copy(alpha = 0.42f))) {
                                append("By continuing you agree to our ")
                            }
                            withStyle(
                                SpanStyle(
                                    color = Color(0xFF8378FF),
                                    textDecoration = TextDecoration.Underline
                                )
                            ) {
                                append("Terms and Conditions")
                            }
                        },
                        fontSize = 11.5.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                        fontFamily = FontSans
                    )
                }
            }
        }
    }
}
