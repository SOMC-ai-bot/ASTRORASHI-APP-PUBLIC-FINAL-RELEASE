package com.astronex.app.ui.screens.profile

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astronex.app.data.ChatSessionDoc
import com.astronex.app.data.SavedCalculationDoc
import com.astronex.app.i18n.appT
import com.astronex.app.model.*
import com.astronex.app.ui.theme.*
import java.io.File
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ProfileAvatarView(
    name: String,
    avatarPathOrUrl: String?,
    sizeDp: Int = 62,
    isGuest: Boolean = false
) {
    val context = LocalContext.current
    var loadedBitmap by remember(avatarPathOrUrl) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(avatarPathOrUrl) {
        loadedBitmap = null
        val src = avatarPathOrUrl?.trim()?.takeIf { it.isNotEmpty() } ?: return@LaunchedEffect
        val bmp = withContext(Dispatchers.IO) {
            try {
                when {
                    src.startsWith("http://") || src.startsWith("https://") -> {
                        URL(src).openStream().use { stream ->
                            BitmapFactory.decodeStream(stream)?.asImageBitmap()
                        }
                    }
                    src.startsWith("content://") -> {
                        context.contentResolver.openInputStream(android.net.Uri.parse(src))?.use { stream ->
                            BitmapFactory.decodeStream(stream)?.asImageBitmap()
                        }
                    }
                    else -> {
                        val f = File(src)
                        if (f.exists()) BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap() else null
                    }
                }
            } catch (_: Throwable) {
                null
            }
        }
        loadedBitmap = bmp
    }

    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(
                if (isGuest) Color(0xFF1F2433)
                else AstroPrimary
            )
            .border(
                width = 1.5.dp,
                color = if (isGuest) Color.White.copy(alpha = 0.22f) else MysticGold.copy(alpha = 0.6f),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        val bmp = loadedBitmap
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = if (isGuest) "Account Avatar" else "Profile avatar for $name",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else if (isGuest) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Account",
                tint = Color(0xFFCBD5E1),
                modifier = Modifier.size((sizeDp / 2).dp)
            )
        } else {
            Text(
                text = name.trim().take(2).uppercase().ifBlank { "AS" },
                color = Color.White,
                fontSize = (sizeDp / 3).sp,
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
fun ProfileHeaderSection(
    user: UserProfile,
    accountState: AccountState,
    entitlementTier: EntitlementTier,
    isAuthenticated: Boolean,
    onOpenAuth: () -> Unit,
    onOpenSignIn: () -> Unit = onOpenAuth,
    onOpenCreateAccount: () -> Unit = onOpenAuth,
    onEditPersonalInfo: () -> Unit,
    onPickPhoto: () -> Unit
) {
    val tierBadgeText = when {
        entitlementTier == EntitlementTier.PREMIUM_ENTITLEMENT -> "Verified Premium"
        user.isAdFree -> "Ad-Free Plan"
        isAuthenticated -> "Free Account"
        else -> ""
    }
    val tierBadgeColor = when {
        entitlementTier == EntitlementTier.PREMIUM_ENTITLEMENT -> MysticGold
        user.isAdFree -> AstroSuccess
        isAuthenticated -> AstroPrimary
        else -> Color(0xFF94A3B8)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        if (isAuthenticated) AstroPrimary.copy(alpha = 0.16f) else Color(0xFF1A1D29),
                        if (isAuthenticated) MysticViolet.copy(alpha = 0.12f) else Color(0xFF12141C)
                    )
                )
            )
            .border(
                1.dp,
                if (isAuthenticated) AstroPrimary.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.12f),
                RoundedCornerShape(20.dp)
            )
            .padding(18.dp)
            .testTag("profile_header_card"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box {
                ProfileAvatarView(
                    name = if (isAuthenticated) user.name else "",
                    avatarPathOrUrl = if (isAuthenticated) user.avatar else null,
                    sizeDp = 64,
                    isGuest = !isAuthenticated
                )
                if (isAuthenticated) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(AstroSurface)
                            .border(1.dp, AstroPrimary, CircleShape)
                            .clickable(onClick = onPickPhoto)
                            .testTag("profile_avatar_pick_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoCamera,
                            contentDescription = "Change Profile Photo",
                            tint = AstroPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (isAuthenticated) user.name else appT("profile.account_title"),
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isAuthenticated) {
                        user.email.ifBlank { "Signed-in AstroRashi Member" }
                    } else {
                        appT("profile.signin_subtitle")
                    },
                    color = AstroTextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    maxLines = if (isAuthenticated) 1 else 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (isAuthenticated) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(tierBadgeColor.copy(alpha = 0.18f))
                                .border(1.dp, tierBadgeColor.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = tierBadgeText,
                                color = tierBadgeColor,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        val verColor = if (user.isEmailVerified) AstroSuccess else MysticGold
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(verColor.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = if (user.isEmailVerified) "Verified" else "Unverified",
                                color = verColor,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        if (isAuthenticated) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "AI Credits: ${user.aiCreditsRemaining} • State: ${accountState.name}",
                    color = AstroTextSecondary,
                    fontSize = 11.5.sp
                )
                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AstroPrimary.copy(alpha = 0.18f))
                        .border(1.dp, AstroPrimary.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .clickable(onClick = onEditPersonalInfo)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("edit_personal_profile_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, tint = AstroPrimary, modifier = Modifier.size(14.dp))
                    Text("Edit Info", color = AstroPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.04f))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = appT("profile.privacy_note"),
                    color = AstroTextSecondary,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenSignIn,
                    colors = ButtonDefaults.buttonColors(containerColor = AstroPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("profile_guest_signin_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = appT("common.sign_in"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onOpenCreateAccount,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("profile_guest_create_account_button")
                ) {
                    Text(
                        text = appT("common.create_account"),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun PersonalInformationSection(
    user: UserProfile,
    isAuthenticated: Boolean,
    emailVerificationFeedback: String?,
    onEditPersonalInfo: () -> Unit,
    onPickPhoto: () -> Unit,
    onSendVerificationEmail: () -> Unit,
    onRefreshVerificationStatus: () -> Unit,
    onOpenAuth: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF131418))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp))
            .padding(18.dp)
            .testTag("personal_information_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = appT("profile.personal_info"),
                color = MysticGold,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            if (isAuthenticated) {
                TextButton(
                    onClick = onEditPersonalInfo,
                    modifier = Modifier.testTag("personal_info_edit_link")
                ) {
                    Text("Edit", color = AstroPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (!isAuthenticated) {
            Text(
                text = "Personal details are empty in Guest Mode. Sign in or create a free account to manage your name, phone number, profile photo, and verified email.",
                color = AstroTextSecondary,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
            OutlinedButton(
                onClick = onOpenAuth,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Sign In to Manage Personal Info", color = AstroPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
            }
        } else {
            ProfileDetailRow(label = "Full Name", value = user.name)
            ProfileDetailRow(
                label = "Email",
                value = user.email.ifBlank { "Not linked" } + if (user.isEmailVerified) " (Verified)" else " (Unverified)"
            )
            ProfileDetailRow(label = "Phone", value = user.phone.ifBlank { "Not provided" })
            ProfileDetailRow(label = "Gender", value = user.gender.ifBlank { "Not specified" })

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0C0D10))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
                    .clickable(onClick = onPickPhoto)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("change_avatar_photo_row"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Image, contentDescription = null, tint = AstroPrimary, modifier = Modifier.size(16.dp))
                    Text("Profile Avatar Photo (System Photo Picker)", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                }
                Text("Choose", color = AstroPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            if (!user.isEmailVerified && user.email.isNotBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MysticGold.copy(alpha = 0.10f))
                        .border(1.dp, MysticGold.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                        .testTag("email_verification_banner"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Email verification recommended to secure password recovery and cloud account actions.",
                        color = MysticGold,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onSendVerificationEmail,
                            colors = ButtonDefaults.buttonColors(containerColor = MysticGold),
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 42.dp).testTag("send_verification_email_button")
                        ) {
                            Text("Verify Email", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onRefreshVerificationStatus,
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 42.dp).testTag("refresh_verification_status_button")
                        ) {
                            Text("Refresh Status", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            if (!emailVerificationFeedback.isNullOrBlank()) {
                Text(
                    text = emailVerificationFeedback,
                    color = AstroSuccess,
                    fontSize = 11.5.sp,
                    modifier = Modifier.testTag("email_verification_feedback")
                )
            }
        }
    }
}

@Composable
fun BirthProfileVedicSection(
    activeProfile: BirthProfile,
    isAuthenticated: Boolean,
    isFirebaseConnected: Boolean,
    onEditBirthDetails: () -> Unit,
    onSaveChartAction: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF131418))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp))
            .padding(18.dp)
            .testTag("birth_profile_vedic_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = appT("profile.birth_profile"),
                color = MysticGold,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            TextButton(
                onClick = onEditBirthDetails,
                modifier = Modifier.testTag("profile_edit_birth_button")
            ) {
                Text("Edit Birth Data", color = AstroPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
            }
        }

        ProfileDetailRow("Active Subject", "${activeProfile.name} (${activeProfile.relation})")
        ProfileDetailRow("Date & Time", "${activeProfile.birthDate} at ${activeProfile.birthTime}")
        ProfileDetailRow(
            "Birth Place",
            "${activeProfile.birthPlace} (${String.format(java.util.Locale.US, "%.2f°, %.2f°", activeProfile.latitude, activeProfile.longitude)})"
        )
        if (!activeProfile.gender.isNullOrBlank()) {
            ProfileDetailRow("Gender", activeProfile.gender)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF0C0D10))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isAuthenticated && isFirebaseConnected) {
                    "Cloud Sync: Active (Firestore)"
                } else if (isAuthenticated) {
                    "Local Authenticated Session"
                } else {
                    "Sign in to save your birth profile"
                },
                color = if (isAuthenticated && isFirebaseConnected) AstroSuccess else AstroTextSecondary,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f).testTag("profile_cloud_sync_status")
            )
            Text(
                text = if (isAuthenticated) "Sync Chart" else "Save to Profile",
                color = AstroPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable(onClick = onSaveChartAction)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .testTag("profile_save_birth_chart_cta")
            )
        }
    }
}

@Composable
fun AstrologyHubSection(
    user: UserProfile,
    isAuthenticated: Boolean,
    isFirebaseConnected: Boolean,
    savedCalculations: List<SavedCalculationDoc>,
    chatSessionsHistory: List<ChatSessionDoc>,
    isSavingCalc: Boolean,
    onOpenCharts: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenFamilyManager: () -> Unit,
    onOpenChatHistory: () -> Unit,
    onSaveCalculationSnapshot: () -> Unit,
    onDeleteCalculation: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF131418))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp))
            .padding(18.dp)
            .testTag("astrology_hub_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = appT("profile.astrology_hub"),
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )

        HubActionTile(
            icon = Icons.Default.PieChart,
            title = "My Birth Chart (D1 / D9)",
            subtitle = "View Lagna, Moon, Venus & Navamsa charts",
            tag = "hub_my_birth_chart",
            onClick = onOpenCharts
        )
        HubActionTile(
            icon = Icons.Default.Groups,
            title = "Saved Kundlis & Family Profiles (${user.savedProfiles.size})",
            subtitle = if (isAuthenticated) "Manage synced family birth charts" else "Sign in to save birth charts",
            tag = "hub_family_profiles",
            onClick = onOpenFamilyManager
        )
        HubActionTile(
            icon = Icons.Default.Description,
            title = "Life Reports & Master Dossiers",
            subtitle = "Detailed Vedic reports and PDF downloads",
            tag = "hub_reports_history",
            onClick = onOpenReports
        )
        HubActionTile(
            icon = Icons.Default.Forum,
            title = "Saved AI & Expert Chat History (${if (isAuthenticated) chatSessionsHistory.size else 0})",
            subtitle = if (isAuthenticated) "Inspect or delete synced consultation logs" else "Chats are temporary in Guest Mode",
            tag = "hub_chat_history",
            onClick = onOpenChatHistory
        )

        if (isAuthenticated && isFirebaseConnected) {
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Cloud Calculation History",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                TextButton(
                    enabled = !isSavingCalc,
                    onClick = onSaveCalculationSnapshot,
                    modifier = Modifier.testTag("save_calculation_cloud_button")
                ) {
                    Text(
                        text = if (isSavingCalc) "Saving..." else "Save Snapshot",
                        color = MysticGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            if (savedCalculations.isEmpty()) {
                Text(
                    text = "No cloud calculations archived yet. Tap Save Snapshot to save a chart snapshot.",
                    color = AstroTextSecondary,
                    fontSize = 12.sp
                )
            } else {
                savedCalculations.take(5).forEach { calc ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF0C0D10))
                            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(calc.title, color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            Text(calc.summary, color = AstroTextSecondary, fontSize = 11.sp)
                        }
                        IconButton(onClick = { onDeleteCalculation(calc.id) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete calculation", tint = Color(0xFFF87171))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SubscriptionServicesSection(
    user: UserProfile,
    entitlementTier: EntitlementTier,
    purchasedConsultantsCount: Int,
    onManageSubscription: () -> Unit,
    onRestorePurchases: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF131418))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp))
            .padding(18.dp)
            .testTag("subscription_services_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = appT("profile.subscription_services"),
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
        ProfileDetailRow(
            label = "Current Plan",
            value = when {
                entitlementTier == EntitlementTier.PREMIUM_ENTITLEMENT -> "AstroRashi VIP Premium"
                user.isAdFree -> "Ad-Free Pass"
                else -> "Free Plan (Verified Play Billing)"
            }
        )
        ProfileDetailRow(
            label = "Expert Consultations",
            value = if (purchasedConsultantsCount > 0) "$purchasedConsultantsCount active Play Billing pass(es)" else "Book per session or unlock with VIP"
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onManageSubscription,
                colors = ButtonDefaults.buttonColors(containerColor = MysticGold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 46.dp).testTag("profile_manage_plan_button")
            ) {
                Text(
                    text = appT("profile.manage_subscription"),
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            OutlinedButton(
                onClick = onRestorePurchases,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 46.dp).testTag("profile_restore_purchases_button")
            ) {
                Text(
                    text = appT("store.restore_purchases"),
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ProfileDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(text = label, color = AstroTextSecondary, fontSize = 12.sp, modifier = Modifier.padding(end = 12.dp))
        Text(text = value, color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun HubActionTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    tag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF0C0D10))
            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag(tag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f).padding(end = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = AstroPrimary, modifier = Modifier.size(18.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = AstroTextSecondary, fontSize = 11.sp)
            }
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = AstroTextSecondary, modifier = Modifier.size(18.dp))
    }
}
