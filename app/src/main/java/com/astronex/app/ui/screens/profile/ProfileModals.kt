package com.astronex.app.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.astronex.app.data.AstrologyCalculator
import com.astronex.app.data.ChatSessionDoc
import com.astronex.app.model.BirthProfile
import com.astronex.app.model.UserProfile
import com.astronex.app.ui.theme.*
import org.json.JSONArray

@Composable
fun EditPersonalProfileDialog(
    user: UserProfile,
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, gender: String) -> Unit
) {
    var name by remember(user.id) { mutableStateOf(user.name) }
    var phone by remember(user.id) { mutableStateOf(user.phone) }
    var gender by remember(user.id) { mutableStateOf(user.gender) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF13151E))
                .border(1.dp, AstroPrimary.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                .padding(18.dp)
                .testTag("edit_personal_profile_dialog"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Edit Personal Information", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            if (errorMsg != null) {
                Text(errorMsg!!, color = Color(0xFFFCA5A5), fontSize = 16.sp)
            }
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Display Name") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                modifier = Modifier.fillMaxWidth().testTag("edit_personal_name_input")
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone Number (optional)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                modifier = Modifier.fillMaxWidth().testTag("edit_personal_phone_input")
            )
            OutlinedTextField(
                value = gender,
                onValueChange = { gender = it },
                label = { Text("Gender (optional)") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                modifier = Modifier.fillMaxWidth().testTag("edit_personal_gender_input")
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = AstroTextSecondary)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (name.trim().isBlank()) {
                            errorMsg = "Display name cannot be empty."
                            return@Button
                        }
                        onSave(name.trim(), phone.trim(), gender.trim())
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AstroPrimary),
                    modifier = Modifier.testTag("save_personal_profile_button")
                ) {
                    Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun EditBirthProfileDialog(
    profile: BirthProfile,
    onDismiss: () -> Unit,
    onSave: (name: String, relation: String, birthDate: String, birthTime: String, birthPlace: String, lat: Double, lon: Double, tz: String, gender: String?) -> Unit
) {
    var name by remember(profile.id) { mutableStateOf(if (profile.name.equals("Guest Traveler", ignoreCase = true)) "" else profile.name) }
    var relation by remember(profile.id) { mutableStateOf(if (profile.birthDate.isBlank()) "" else profile.relation) }
    var birthDate by remember(profile.id) { mutableStateOf(profile.birthDate) }
    var birthTime by remember(profile.id) { mutableStateOf(profile.birthTime) }
    var birthPlace by remember(profile.id) { mutableStateOf(profile.birthPlace) }
    var gender by remember(profile.id) { mutableStateOf(profile.gender.orEmpty()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF13151E))
                .border(1.dp, MysticGold.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                .verticalScroll(rememberScrollState())
                .padding(18.dp)
                .testTag("profile_edit_birth_dialog"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Edit Birth Details", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            if (errorMsg != null) {
                Text(errorMsg!!, color = Color(0xFFFCA5A5), fontSize = 16.sp)
            }
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; errorMsg = null },
                label = { Text("Name") },
                placeholder = { Text("Enter your full name", color = Color(0xFF64748B)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                modifier = Modifier.fillMaxWidth().testTag("profile_birth_name_input")
            )
            OutlinedTextField(
                value = relation,
                onValueChange = { relation = it },
                label = { Text("Relation") },
                placeholder = { Text("Self, Partner, etc.", color = Color(0xFF64748B)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = birthDate,
                onValueChange = { birthDate = it; errorMsg = null },
                label = { Text("Birth Date (YYYY-MM-DD)") },
                placeholder = { Text("YYYY-MM-DD", color = Color(0xFF64748B)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                modifier = Modifier.fillMaxWidth().testTag("profile_birth_date_input")
            )
            OutlinedTextField(
                value = birthTime,
                onValueChange = { birthTime = it; errorMsg = null },
                label = { Text("Birth Time (HH:mm 24h)") },
                placeholder = { Text("HH:mm", color = Color(0xFF64748B)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                modifier = Modifier.fillMaxWidth().testTag("profile_birth_time_input")
            )
            OutlinedTextField(
                value = birthPlace,
                onValueChange = { birthPlace = it; errorMsg = null },
                label = { Text("Birth City, Country") },
                placeholder = { Text("Search your birth location", color = Color(0xFF64748B)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                modifier = Modifier.fillMaxWidth().testTag("profile_birth_place_input")
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AstrologyCalculator.POPULAR_CITIES.take(6).forEach { city ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1A1D28))
                            .clickable { birthPlace = city.displayLabel; errorMsg = null }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(city.name, color = AstroTextSecondary, fontSize = 14.sp)
                    }
                }
            }
            OutlinedTextField(
                value = gender,
                onValueChange = { gender = it },
                label = { Text("Gender (optional)") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = AstroTextSecondary)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        val cleanName = name.trim()
                        val d = birthDate.trim()
                        val t = birthTime.trim()
                        val p = birthPlace.trim()
                        if (cleanName.isEmpty()) {
                            errorMsg = "Please enter your full name."
                            return@Button
                        }
                        if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(d)) {
                            errorMsg = "Please enter date in YYYY-MM-DD format."
                            return@Button
                        }
                        if (!Regex("^([01]?\\d|2[0-3]):[0-5]\\d$").matches(t)) {
                            errorMsg = "Please enter time in HH:mm format."
                            return@Button
                        }
                        if (p.length < 2) {
                            errorMsg = "Please enter your birth location."
                            return@Button
                        }
                        val resolved = AstrologyCalculator.resolveCityFromPlaceName(p)
                        onSave(
                            cleanName,
                            relation.trim().ifBlank { "Self" },
                            d,
                            t,
                            p,
                            resolved.latitude,
                            resolved.longitude,
                            resolved.timezone,
                            gender.trim().takeIf { it.isNotBlank() }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MysticGold),
                    modifier = Modifier.testTag("save_profile_birth_button")
                ) {
                    Text("SAVE BIRTH DETAILS", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun FamilyProfilesManagerDialog(
    profiles: List<BirthProfile>,
    activeProfileId: String,
    isAuthenticated: Boolean,
    onDismiss: () -> Unit,
    onSwitchProfile: (String) -> Unit,
    onAddProfile: (name: String, relation: String, birthDate: String, birthTime: String, birthPlace: String, lat: Double, lon: Double, tz: String) -> Unit,
    onDeleteProfile: (String) -> Unit
) {
    var showAddForm by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newRelation by remember { mutableStateOf("") }
    var newDate by remember { mutableStateOf("") }
    var newTime by remember { mutableStateOf("") }
    var newPlace by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 500.dp)
                .heightIn(max = 620.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(AstroSurface)
                .border(1.dp, AstroPrimary.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                .padding(18.dp)
                .verticalScroll(rememberScrollState())
                .testTag("family_profiles_manager_dialog"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Saved Kundlis & Family Profiles", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = AstroTextSecondary)
                }
            }

            if (!isAuthenticated) {
                Text(
                    text = "Guest profiles live only in memory for this session. Sign in to sync family profiles across devices.",
                    color = MysticGold,
                    fontSize = 14.sp
                )
            }

            profiles.forEach { profile ->
                val isActive = profile.id == activeProfileId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isActive) AstroPrimary.copy(alpha = 0.14f) else Color(0xFF0C0D10))
                        .border(1.dp, if (isActive) AstroPrimary else Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                        .clickable {
                            onSwitchProfile(profile.id)
                            onDismiss()
                        }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("${profile.name} (${profile.relation})", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Text("${profile.birthDate} • ${profile.birthTime} • ${profile.birthPlace}", color = AstroTextSecondary, fontSize = 14.sp)
                    }
                    IconButton(
                        onClick = { onDeleteProfile(profile.id) },
                        modifier = Modifier.testTag("family_manager_delete_${profile.id}")
                    ) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete profile", tint = Color(0xFFF87171))
                    }
                }
            }

            if (!showAddForm) {
                Button(
                    onClick = { showAddForm = true },
                    colors = ButtonDefaults.buttonColors(containerColor = AstroPrimary),
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 46.dp).testTag("family_manager_add_button")
                ) {
                    Text("+ Add New Family Kundli", color = Color.White, fontWeight = FontWeight.Bold)
                }
            } else {
                HorizontalDivider(color = AstroBorder)
                if (formError != null) Text(formError!!, color = Color(0xFFFCA5A5), fontSize = 16.sp)
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newRelation,
                    onValueChange = { newRelation = it },
                    label = { Text("Relation") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newDate,
                    onValueChange = { newDate = it },
                    label = { Text("Date (YYYY-MM-DD)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newTime,
                    onValueChange = { newTime = it },
                    label = { Text("Time (HH:mm)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newPlace,
                    onValueChange = { newPlace = it },
                    label = { Text("Birth Place") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { showAddForm = false }) { Text("Cancel", color = AstroTextSecondary) }
                    Button(
                        onClick = {
                            val cleanName = newName.trim()
                            val d = newDate.trim()
                            val t = newTime.trim()
                            val p = newPlace.trim()
                            if (cleanName.isEmpty()) {
                                formError = "Please enter full name."
                                return@Button
                            }
                            if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(d)) {
                                formError = "Use YYYY-MM-DD date format."
                                return@Button
                            }
                            if (!Regex("^([01]?\\d|2[0-3]):[0-5]\\d$").matches(t)) {
                                formError = "Use HH:mm time format."
                                return@Button
                            }
                            if (p.length < 2) {
                                formError = "Please enter birth location."
                                return@Button
                            }
                            val resolved = AstrologyCalculator.resolveCityFromPlaceName(p)
                            onAddProfile(
                                cleanName,
                                newRelation.trim().ifBlank { "Other" },
                                d,
                                t,
                                p,
                                resolved.latitude,
                                resolved.longitude,
                                resolved.timezone
                            )
                            showAddForm = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AstroPrimary)
                    ) {
                        Text("Add Profile", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ChatHistoryManagerDialog(
    isAuthenticated: Boolean,
    sessions: List<ChatSessionDoc>,
    onDismiss: () -> Unit,
    onDeleteSession: (String) -> Unit
) {
    var expandedSessionId by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 520.dp)
                .heightIn(max = 620.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(AstroSurface)
                .border(1.dp, AstroPrimary.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                .padding(18.dp)
                .verticalScroll(rememberScrollState())
                .testTag("chat_history_manager_dialog"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Saved AI & Expert Chat History", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = AstroTextSecondary)
                }
            }

            if (!isAuthenticated) {
                Text(
                    text = "In Guest Mode, AI Astrologer and Expert consultation transcripts are kept strictly in memory and are never saved. Sign in to archive conversations in your private cloud account.",
                    color = AstroTextSecondary,
                    fontSize = 16.sp,
                    lineHeight = 22.sp
                )
            } else if (sessions.isEmpty()) {
                Text(
                    text = "No saved AI or Expert consultation chats yet. Conversations appear here once you ask a question while signed in.",
                    color = AstroTextSecondary,
                    fontSize = 16.sp,
                    lineHeight = 22.sp
                )
            } else {
                sessions.forEach { session ->
                    val isExpanded = expandedSessionId == session.id
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0C0D10))
                            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                            .clickable { expandedSessionId = if (isExpanded) null else session.id }
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = session.title.ifBlank { "Astrology Session" },
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val typeLabel = if (session.sessionType == "consultant_chat") "Expert Consultation" else "AI Oracle"
                                Text(
                                    text = "$typeLabel • ${session.messageCount} messages",
                                    color = AstroTextSecondary,
                                    fontSize = 14.sp
                                )
                            }
                            IconButton(onClick = { onDeleteSession(session.id) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete chat session", tint = Color(0xFFF87171))
                            }
                        }

                        if (isExpanded) {
                            val previewMessages = remember(session.messagesJson) {
                                try {
                                    val arr = JSONArray(session.messagesJson)
                                    buildList {
                                        for (i in 0 until minOf(arr.length(), 6)) {
                                            val obj = arr.getJSONObject(i)
                                            val sender = obj.optString("sender", "Oracle")
                                            val text = obj.optString("text", "")
                                            if (text.isNotBlank()) add("$sender: ${text.take(180)}")
                                        }
                                    }
                                } catch (_: Exception) {
                                    emptyList()
                                }
                            }
                            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                            previewMessages.forEach { line ->
                                Text(line, color = AstroTextSecondary, fontSize = 14.sp, lineHeight = 20.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReauthenticateDeleteDialog(
    providerIds: List<String>,
    isBusy: Boolean,
    errorText: String?,
    onDismiss: () -> Unit,
    onConfirmPassword: (String) -> Unit,
    onConfirmGoogle: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    val supportsPassword = providerIds.contains("password") || providerIds.isEmpty()
    val supportsGoogle = providerIds.contains("google.com")

    AlertDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        containerColor = AstroSurface,
        title = {
            Text(
                text = "Confirm Your Identity",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.testTag("reauth_delete_dialog")
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "For security, permanent account deletion requires recent sign-in verification.",
                    color = AstroTextSecondary,
                    fontSize = 16.sp
                )
                if (!errorText.isNullOrBlank()) {
                    Text(errorText, color = Color(0xFFFCA5A5), fontSize = 16.sp)
                }
                if (supportsPassword) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Enter Account Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                        modifier = Modifier.fillMaxWidth().testTag("reauth_password_input")
                    )
                }
                if (supportsGoogle) {
                    OutlinedButton(
                        enabled = !isBusy,
                        onClick = onConfirmGoogle,
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 46.dp).testTag("reauth_google_button")
                    ) {
                        Text("Verify with Google & Delete", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            if (supportsPassword) {
                Button(
                    enabled = !isBusy && password.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                    onClick = { onConfirmPassword(password) },
                    modifier = Modifier.testTag("reauth_password_confirm_button")
                ) {
                    Text(if (isBusy) "Verifying..." else "Verify & Delete", color = Color.White)
                }
            }
        },
        dismissButton = {
            TextButton(enabled = !isBusy, onClick = onDismiss) {
                Text("Cancel", color = AstroTextSecondary)
            }
        }
    )
}
