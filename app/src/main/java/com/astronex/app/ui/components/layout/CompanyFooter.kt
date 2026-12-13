package com.astronex.app.ui.components.layout

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.astronex.app.api.ApiClient
import com.astronex.app.api.ContactMessageRequest
import com.astronex.app.api.PrivacyDeleteRequest
import com.astronex.app.model.NavTab
import com.astronex.app.ui.components.brand.AstroRashiLogo
import com.astronex.app.ui.components.brand.LogoSize
import com.astronex.app.ui.theme.*
import kotlinx.coroutines.launch
import java.util.Calendar

enum class CompanyPolicyTab(val id: String, val title: String) {
    ABOUT("about", "About AstroRashi"),
    CONTACT("contact", "Contact & Support"),
    PRIVACY_REQUEST("privacy-request", "Your Data & Privacy Request"),
    PRIVACY_POLICY("privacy-policy", "Privacy Policy"),
    TERMS_OF_SERVICE("terms-of-service", "Terms of Service"),
    REFUND_POLICY("refund-policy", "Refund & Cancellation Policy"),
    DELIVERY_POLICY("delivery-policy", "Digital Delivery Policy")
}

/**
 * Exact native Jetpack Compose implementation of components/layout/CompanyFooter.tsx,
 * components/company/CompanyPolicyModal.tsx, and components/company/CookieConsentBanner.tsx.
 */
@Composable
fun CompanyFooter(
    onTabChange: (NavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    var activePolicyTab by remember { mutableStateOf<CompanyPolicyTab?>(null) }
    var showInstallHintDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(AstroFooterBg)
            .border(1.dp, Color.White.copy(alpha = 0.08f))
            .padding(horizontal = 20.dp, vertical = 40.dp)
            .testTag("company_footer"),
        verticalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        // Column 1: Brand Logo + About + Socials + Get The App
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            AstroRashiLogo(size = LogoSize.MD)

            Text(
                text = "AstroRashi is an advanced AI astrologer for Vedic and Western astrology. Ask about career, marriage, health or money and get answers from your own birth chart, in 15 languages.",
                fontSize = 13.sp,
                color = AstroTextMuted,
                lineHeight = 20.sp,
                fontFamily = FontSans
            )

            Text(
                text = "Free Panchang, kundli matching and 33+ astrology calculators, all built on precise astronomical calculations. Your birth details are never sold.",
                fontSize = 13.sp,
                color = AstroTextMuted,
                lineHeight = 20.sp,
                fontFamily = FontSans
            )

            // Social Icons Row (LinkedIn, Instagram, Facebook, X)
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("in", "IG", "f", "𝕏").forEach { socialLabel ->
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(6.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = socialLabel,
                            color = AstroTextMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // GET THE APP section with Google Play badge
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "GET THE APP",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 1.sp
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(Color.Black)
                        .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(7.dp))
                        .clickable { showInstallHintDialog = true }
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Canvas(modifier = Modifier.size(20.dp)) {
                        val w = size.width
                        val h = size.height
                        val p = Path().apply {
                            moveTo(w * 0.15f, h * 0.08f)
                            lineTo(w * 0.88f, h * 0.5f)
                            lineTo(w * 0.15f, h * 0.92f)
                            close()
                        }
                        drawPath(p, color = Color(0xFF4CAF50))
                    }
                    Column {
                        Text(
                            text = "GET IT ON",
                            fontSize = 9.sp,
                            color = AstroTextSecondary,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "Google Play",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
                Text(
                    text = "iPhone app coming soon",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B)
                )
            }
        }

        // Columns 2, 3, 4: PRODUCT, FREE TOOLS, COMPANY
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Column 2: PRODUCT
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "PRODUCT",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 1.2.sp
                )
                FooterLinkItem("AI Astrologers") { onTabChange(NavTab.AI) }
                FooterLinkItem("Reports") { onTabChange(NavTab.REPORTS) }
                FooterLinkItem("Pricing") { onTabChange(NavTab.SUBSCRIPTION) }
            }

            // Column 3: FREE TOOLS
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "FREE TOOLS",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 1.2.sp
                )
                FooterLinkItem("Panchang") { onTabChange(NavTab.PANCHANG) }
                FooterLinkItem("Calculators") { onTabChange(NavTab.TOOLS) }
                FooterLinkItem("Love Calculator") { onTabChange(NavTab.MATCHING) }
                FooterLinkItem("Shubh Muhurat") { onTabChange(NavTab.PANCHANG) }
                FooterLinkItem("Horoscope") { onTabChange(NavTab.CHARTS) }
            }
        }

        // Column 4: COMPANY
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "COMPANY",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                letterSpacing = 1.2.sp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FooterLinkItem("About") { activePolicyTab = CompanyPolicyTab.ABOUT }
                    FooterLinkItem("Contact") { activePolicyTab = CompanyPolicyTab.CONTACT }
                    FooterLinkItem("Your Data & Privacy") { activePolicyTab = CompanyPolicyTab.PRIVACY_REQUEST }
                    FooterLinkItem("Privacy Policy") { activePolicyTab = CompanyPolicyTab.PRIVACY_POLICY }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FooterLinkItem("Terms of Service") { activePolicyTab = CompanyPolicyTab.TERMS_OF_SERVICE }
                    FooterLinkItem("Refund Policy") { activePolicyTab = CompanyPolicyTab.REFUND_POLICY }
                    FooterLinkItem("Delivery Policy") { activePolicyTab = CompanyPolicyTab.DELIVERY_POLICY }
                }
            }
        }

        HorizontalDivider(color = Color.White.copy(alpha = 0.06f))

        // Bottom Copyright Line
        val currentYear = remember { Calendar.getInstance().get(Calendar.YEAR) }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "© $currentYear AstroRashi Technologies Pvt. Ltd. All rights reserved.",
                fontSize = 12.sp,
                color = Color(0xFF64748B)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "NASA JPL Ephemeris • Lahiri Sidereal & Tropical",
                    fontSize = 11.5.sp,
                    color = Color(0xFF64748B)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(MysticEmerald)
                    )
                    Text(
                        text = "Secure 256-Bit SSL",
                        fontSize = 11.5.sp,
                        color = MysticEmerald
                    )
                }
            }
        }
    }

    val openTab = activePolicyTab
    if (openTab != null) {
        CompanyPolicyModal(
            initialTab = openTab,
            onClose = { activePolicyTab = null }
        )
    }

    if (showInstallHintDialog) {
        Dialog(onDismissRequest = { showInstallHintDialog = false }) {
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(AstroSurface)
                    .border(1.dp, AstroPrimary, RoundedCornerShape(14.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "AstroRashi Native Android App",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "You are running the native Android edition of AstroRashi (com.astronex.app) with full Lahiri Sidereal Ephemeris and 15-language Vedic Intelligence.",
                    color = AstroTextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.End)
                        .clip(RoundedCornerShape(6.dp))
                        .background(AstroPrimary)
                        .clickable { showInstallHintDialog = false }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text("Got It", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun FooterLinkItem(
    label: String,
    onClick: () -> Unit
) {
    Text(
        text = label,
        color = AstroTextMuted,
        fontSize = 13.5.sp,
        fontWeight = FontWeight.Medium,
        fontFamily = FontSans,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp)
    )
}

@Composable
fun CompanyPolicyModal(
    initialTab: CompanyPolicyTab,
    onClose: () -> Unit
) {
    val selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
    val coroutineScope = rememberCoroutineScope()

    var contactName by remember { mutableStateOf("") }
    var contactEmail by remember { mutableStateOf("") }
    var contactSubject by remember { mutableStateOf("") }
    var contactCategory by remember { mutableStateOf("General Enquiries") }
    var contactMessage by remember { mutableStateOf("") }
    var privacyName by remember { mutableStateOf("") }
    var privacyEmail by remember { mutableStateOf("") }
    var privacyMessage by remember { mutableStateOf("") }
    var privacyRequestType by remember { mutableStateOf("delete_all_data") }
    var isSubmittingForm by remember { mutableStateOf(false) }
    var formFeedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.84f))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .fillMaxHeight(0.86f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(AstroSurface)
                    .border(1.dp, AstroBorder, RoundedCornerShape(16.dp))
                    .testTag("company_policy_modal")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AstroBackground)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedTab.title,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontDisplay
                    )
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(AstroCard)
                            .clickable(onClick = onClose)
                            .testTag("close_policy_modal_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }

                HorizontalDivider(color = AstroBorder)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val bodyText = when (selectedTab) {
                        CompanyPolicyTab.ABOUT ->
                            "AstroRashi Technologies Pvt. Ltd. combines classical Parashari & Jaimini Vedic Jyotish with NASA JPL ephemeris accuracy and 15-language AI consultation. Every birth chart, Ashtakoot Guna Milan, and Vimshottari Dasha timeline is computed directly from astronomical coordinates."
                        CompanyPolicyTab.CONTACT ->
                            "Support & Vedic Consultation Desk:\n• Email: support@astrorashi.app\n• Privacy & Data Protection Officer: privacy@astrorashi.app\n• Response SLA: Within 24 business hours."
                        CompanyPolicyTab.PRIVACY_REQUEST ->
                            "Under GDPR, CCPA, and India DPDP Act 2023, you retain full ownership of your birth profile data. Submit an export or deletion request below (routed to /api/privacy-request)."
                        CompanyPolicyTab.PRIVACY_POLICY ->
                            "AstroRashi Comprehensive Privacy Policy & Data Governance\n\n" +
                            "1. Scope & Commitment: AstroRashi Technologies Pvt. Ltd. ('AstroRashi', 'we', 'our') is deeply committed to safeguarding your personal information, birth charts, and spiritual consultation transcripts. This policy governs all native Android application services, AI astrologer interactions, and cloud synchronization.\n\n" +
                            "2. Information We Collect & Why:\n" +
                            "• Birth Profile Data: Date of birth, exact time of birth, and birthplace geographical coordinates are collected solely to compute precise sidereal/tropical ephemeris, natal D1/D9 Kundlis, and planetary transits.\n" +
                            "• Account & Authentication Data: If you register or sign in via Google Sign-In (Credential Manager) or secure email authentication, we collect your display name, verified email address, and profile photo URL.\n" +
                            "• AI & Consultation Transcripts: Chat transcripts between you and our AI Vedic Oracles or human expert consultants are encrypted and stored to maintain ongoing consultation threads.\n\n" +
                            "3. Zero-Persistence Guest Mode: Visitors browsing in Guest Mode can access all free astrological tools without creating a Firebase account. Guest chat sessions and temporary birth profiles are never persisted to disk or cloud servers.\n\n" +
                            "4. Data Security & Cloud Storage: When authenticated, your records are transmitted over TLS encryption and stored securely in Firebase Firestore under zero-trust security rules with strict per-user access control. We never sell, rent, or monetize your personal data with third-party data brokers.\n\n" +
                            "5. Third-Party Services & AdMob: We utilize Google Mobile Ads (AdMob) with User Messaging Platform (UMP) consent management for free-tier monetization. AI calculations interface with secure backend APIs without exposing plaintext user identifiers.\n\n" +
                            "6. Your Rights & Data Control: In compliance with GDPR, CCPA, and the India Digital Personal Data Protection (DPDP) Act 2023, you retain absolute ownership of your data. You may export your records or permanently delete your account and all associated Firestore documents at any time from Profile Settings or by emailing privacy@astrorashi.app."
                        CompanyPolicyTab.TERMS_OF_SERVICE ->
                            "Astrological consultations, Dasha forecasts, and Panchang timings are provided for spiritual, cultural, and educational guidance. They do not replace licensed medical, legal, or financial counsel."
                        CompanyPolicyTab.REFUND_POLICY ->
                            "Subscriptions managed through Google Play Billing can be cancelled anytime in your Google Play Store account settings. Unused subscription periods remain active until the end of the current billing cycle."
                        CompanyPolicyTab.DELIVERY_POLICY ->
                            "All digital astrological reports, 4-page Kundli PDF dossiers, and AI specialist consultations are delivered instantaneously inside the application upon verification."
                    }
                    Text(
                        text = bodyText,
                        color = AstroTextSecondary,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        fontFamily = FontSans
                    )

                    if (selectedTab == CompanyPolicyTab.CONTACT) {
                        OutlinedTextField(
                            value = contactName,
                            onValueChange = { contactName = it; formFeedback = null },
                            label = { Text("Your Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("support_name_input")
                        )
                        OutlinedTextField(
                            value = contactEmail,
                            onValueChange = { contactEmail = it; formFeedback = null },
                            label = { Text("Email Address") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("support_email_input")
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "General Enquiries",
                                "Technical Support",
                                "Subscription & Billing",
                                "Privacy & Data Requests"
                            ).forEach { cat ->
                                val selected = contactCategory == cat
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selected) AstroPrimary.copy(alpha = 0.2f) else AstroCard)
                                        .border(1.dp, if (selected) AstroPrimary else AstroBorder, RoundedCornerShape(8.dp))
                                        .clickable { contactCategory = cat; formFeedback = null }
                                        .padding(horizontal = 10.dp, vertical = 7.dp)
                                        .testTag("support_category_${cat.lowercase().replace(" ", "_")}")
                                ) {
                                    Text(cat, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                        OutlinedTextField(
                            value = contactSubject,
                            onValueChange = { contactSubject = it; formFeedback = null },
                            label = { Text("Subject") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("support_subject_input")
                        )
                        OutlinedTextField(
                            value = contactMessage,
                            onValueChange = { contactMessage = it; formFeedback = null },
                            label = { Text("How can we assist you? (min 10 chars)") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth().testTag("support_message_input")
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSubmittingForm) AstroPrimary.copy(alpha = 0.5f) else AstroPrimary)
                                .clickable(enabled = !isSubmittingForm) {
                                    if (contactName.trim().length < 2 || !contactEmail.contains("@") || contactMessage.trim().length < 10) {
                                        formFeedback = false to "Please enter your name, a valid email address, and at least 10 characters in your message."
                                        return@clickable
                                    }
                                    isSubmittingForm = true
                                    formFeedback = null
                                    coroutineScope.launch {
                                        try {
                                            val resp = ApiClient.apiService.sendContactMessage(
                                                ContactMessageRequest(
                                                    name = contactName.trim(),
                                                    email = contactEmail.trim(),
                                                    subject = contactSubject.trim().ifEmpty { "AstroRashi Support Inquiry" },
                                                    category = contactCategory,
                                                    message = contactMessage.trim()
                                                )
                                            )
                                            if (resp.isSuccessful) {
                                                formFeedback = true to (resp.body()?.message ?: "Support ticket submitted. Our desk will reply within 24 hours.")
                                                contactMessage = ""
                                            } else {
                                                formFeedback = false to "Server returned HTTP ${resp.code()}. Please email support@astrorashi.app directly."
                                            }
                                        } catch (e: Exception) {
                                            formFeedback = false to "Unable to reach hosted support endpoint (${e.localizedMessage ?: "offline"}). Email support@astrorashi.app directly."
                                        } finally {
                                            isSubmittingForm = false
                                        }
                                    }
                                }
                                .padding(vertical = 11.dp)
                                .testTag("support_submit_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isSubmittingForm) "Submitting..." else "Send Message to Support",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (selectedTab == CompanyPolicyTab.PRIVACY_REQUEST) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "delete_all_data" to "Delete My Data",
                                "export_my_data" to "Export Data Archive"
                            ).forEach { (reqType, label) ->
                                val active = privacyRequestType == reqType
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) AstroPrimary.copy(alpha = 0.2f) else AstroCard)
                                        .border(1.dp, if (active) AstroPrimary else AstroBorder, RoundedCornerShape(8.dp))
                                        .clickable { privacyRequestType = reqType }
                                        .padding(vertical = 9.dp)
                                        .testTag("privacy_type_$reqType"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        OutlinedTextField(
                            value = privacyName,
                            onValueChange = { privacyName = it; formFeedback = null },
                            label = { Text("Full Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("privacy_name_input")
                        )

                        OutlinedTextField(
                            value = privacyEmail,
                            onValueChange = { privacyEmail = it; formFeedback = null },
                            label = { Text("Account Email Address") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("privacy_email_input")
                        )

                        OutlinedTextField(
                            value = privacyMessage,
                            onValueChange = { privacyMessage = it; formFeedback = null },
                            label = { Text("Additional Request Details (optional)") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth().testTag("privacy_message_input")
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSubmittingForm) AstroPrimary.copy(alpha = 0.5f) else AstroPrimary)
                                .clickable(enabled = !isSubmittingForm) {
                                    if (privacyName.trim().length < 2 || !privacyEmail.contains("@")) {
                                        formFeedback = false to "Please enter your full name (min 2 characters) and a valid account email address."
                                        return@clickable
                                    }
                                    isSubmittingForm = true
                                    formFeedback = null
                                    coroutineScope.launch {
                                        try {
                                            val resp = ApiClient.apiService.submitPrivacyRequest(
                                                PrivacyDeleteRequest(
                                                    name = privacyName.trim(),
                                                    email = privacyEmail.trim(),
                                                    requestType = privacyRequestType,
                                                    message = privacyMessage.trim().ifBlank { null }
                                                )
                                            )
                                            if (resp.isSuccessful) {
                                                formFeedback = true to (resp.body()?.message ?: "Privacy request logged successfully.")
                                            } else {
                                                formFeedback = false to "Privacy service returned HTTP ${resp.code()}. Contact privacy@astrorashi.app."
                                            }
                                        } catch (e: Exception) {
                                            formFeedback = false to "Unable to reach /api/privacy-request (${e.localizedMessage ?: "offline"}). Email privacy@astrorashi.app directly."
                                        } finally {
                                            isSubmittingForm = false
                                        }
                                    }
                                }
                                .padding(vertical = 11.dp)
                                .testTag("privacy_submit_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isSubmittingForm) "Submitting..." else "Submit Privacy Request",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    formFeedback?.let { (ok, msg) ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (ok) AstroSuccess.copy(alpha = 0.14f) else AstroDanger.copy(alpha = 0.14f))
                                .border(1.dp, if (ok) AstroSuccess else AstroDanger, RoundedCornerShape(8.dp))
                                .padding(10.dp)
                                .testTag("company_form_feedback")
                        ) {
                            Text(
                                text = msg,
                                color = if (ok) AstroSuccess else AstroDanger,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                HorizontalDivider(color = AstroBorder)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(AstroPrimary)
                            .clickable(onClick = onClose)
                            .padding(horizontal = 18.dp, vertical = 8.dp)
                    ) {
                        Text("Close", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun CookieConsentBanner(
    visible: Boolean,
    onAcceptAll: () -> Unit,
    onRejectOptional: () -> Unit = onAcceptAll,
    onAcceptOrDismiss: () -> Unit = onAcceptAll
) {
    if (!visible) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xF50F1018))
            .border(1.5.dp, MysticOrange.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            .padding(18.dp)
            .testTag("cookie_consent_banner"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MysticOrange.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Cookie, contentDescription = null, tint = MysticOrange, modifier = Modifier.size(20.dp))
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Your Privacy. Your Choice.",
                        color = Color.White,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "AstroRashi uses local preferences to remember your language, birth profile, and consent choices. You can accept all or reject optional analytics anytime.",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            IconButton(
                onClick = onRejectOptional,
                modifier = Modifier.size(28.dp).testTag("cookie_dismiss_button")
            ) {
                Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = Color(0xFF64748B), modifier = Modifier.size(16.dp))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = 0.06f))
                    .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                    .clickable(onClick = onRejectOptional)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .testTag("cookie_reject_button")
            ) {
                Text("Reject Optional", color = Color(0xFFCBD5E1), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(MysticOrange)
                    .clickable(onClick = onAcceptAll)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("cookie_accept_button")
            ) {
                Text("Accept All", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
