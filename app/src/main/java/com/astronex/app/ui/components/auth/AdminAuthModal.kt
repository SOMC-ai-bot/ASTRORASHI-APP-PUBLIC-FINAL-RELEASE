package com.astronex.app.ui.components.auth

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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.astronex.app.i18n.appT
import com.astronex.app.state.AdminManager
import com.astronex.app.ui.theme.*

@Composable
fun AdminAuthModal(
    isOpen: Boolean,
    onClose: () -> Unit,
    onSuccessAdminLogin: () -> Unit
) {
    if (!isOpen) return

    var nameInput by remember { mutableStateOf(AdminManager.AUTHORIZED_ADMIN_NAME) }
    var emailInput by remember { mutableStateOf(AdminManager.AUTHORIZED_ADMIN_EMAIL) }
    var codeInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isVerifying by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.85f))
                .padding(16.dp)
                .testTag("admin_auth_modal"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF131418))
                    .border(1.5.dp, MysticGold.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MysticGold.copy(alpha = 0.2f))
                                .border(1.dp, MysticGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = MysticGold, modifier = Modifier.size(18.dp))
                        }
                        Column {
                            Text(appT("profile.admin_console"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = FontSerif)
                            Text(appT("admin.title"), color = MysticGold, fontSize = 14.sp)
                        }
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_admin_auth_modal")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = appT("common.close"), tint = AstroTextSecondary)
                    }
                }

                HorizontalDivider(color = AstroBorder)

                if (errorMsg != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x33EF4444))
                            .border(1.dp, Color(0xFFEF4444), RoundedCornerShape(10.dp))
                            .padding(12.dp)
                            .testTag("admin_auth_error_banner")
                    ) {
                        Text(errorMsg!!, color = Color(0xFFFCA5A5), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text(appT("auth.name_label")) },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = AstroPrimary) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AstroPrimary,
                        unfocusedBorderColor = AstroBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("admin_name_input")
                )

                OutlinedTextField(
                    value = emailInput,
                    onValueChange = { emailInput = it },
                    label = { Text(appT("auth.email_label")) },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = AstroPrimary) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AstroPrimary,
                        unfocusedBorderColor = AstroBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("admin_email_input")
                )

                OutlinedTextField(
                    value = codeInput,
                    onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) codeInput = it },
                    label = { Text(appT("admin.code_label")) },
                    placeholder = { Text("••••••") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = MysticGold) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MysticGold,
                        unfocusedBorderColor = AstroBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("admin_access_code_input")
                )

                Button(
                    onClick = {
                        isVerifying = true
                        errorMsg = null
                        val (success, msg) = AdminManager.verifyAdminCredentials(nameInput, emailInput, codeInput)
                        isVerifying = false
                        if (success) {
                            onClose()
                            onSuccessAdminLogin()
                        } else {
                            errorMsg = msg
                        }
                    },
                    enabled = !isVerifying && codeInput.length == 6,
                    colors = ButtonDefaults.buttonColors(containerColor = MysticGold, contentColor = Color.Black),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("verify_admin_button")
                ) {
                    if (isVerifying) {
                        CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text(appT("common.submit"), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}
