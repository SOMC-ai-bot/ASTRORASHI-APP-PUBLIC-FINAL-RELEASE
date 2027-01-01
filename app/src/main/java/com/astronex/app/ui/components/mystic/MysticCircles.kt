package com.astronex.app.ui.components.mystic

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astronex.app.i18n.LocalAppLanguage
import com.astronex.app.i18n.LocaleUtils
import com.astronex.app.i18n.appT
import com.astronex.app.i18n.localizedHighlight
import com.astronex.app.i18n.localizedReview
import com.astronex.app.i18n.localizedRole
import com.astronex.app.i18n.localizedService
import com.astronex.app.model.PlanTier
import com.astronex.app.model.UserProfile
import com.astronex.app.ui.theme.*

/**
 * Exact native Jetpack Compose implementation of components/mystic/MysticCircles.tsx
 * and components/mystic/TestimonialsSection.tsx (the 6 verbatim client testimonials).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MysticCircles(
    user: UserProfile,
    onOpenMembership: () -> Unit,
    onOpenMatching: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPaidMember = user.isPremium || user.planTier == PlanTier.BASIC || user.planTier == PlanTier.PREMIUM

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp)
            .testTag("mystic_circles"),
        contentAlignment = Alignment.Center
    ) {
        // Background Celtic Knotwork Wireframe Pattern (viewBox 0 0 440 260)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 340.dp)
                .height(220.dp)
        ) {
            val sx = size.width / 440f
            val sy = size.height / 260f
            val s = minOf(sx, sy)

            drawCircle(
                color = MysticVioletLight.copy(alpha = 0.18f),
                radius = 100f * s,
                center = Offset(160f * sx, 130f * sy),
                style = Stroke(
                    width = 1.5f * s,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f * s, 6f * s), 0f)
                )
            )
            drawCircle(
                color = MysticVioletLight.copy(alpha = 0.18f),
                radius = 100f * s,
                center = Offset(280f * sx, 130f * sy),
                style = Stroke(
                    width = 1.5f * s,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f * s, 6f * s), 0f)
                )
            )
            drawCircle(
                color = MysticViolet.copy(alpha = 0.18f),
                radius = 70f * s,
                center = Offset(220f * sx, 130f * sy),
                style = Stroke(width = 1f * s)
            )

            val knot1 = Path().apply {
                moveTo(120f * sx, 70f * sy)
                quadraticTo(220f * sx, 130f * sy, 320f * sx, 70f * sy)
                quadraticTo(220f * sx, 190f * sy, 120f * sx, 70f * sy)
                close()
            }
            drawPath(knot1, color = Color(0xFFE9D5FF).copy(alpha = 0.18f), style = Stroke(width = 1.2f * s))
        }

        // Responsive layout for the two 255dp circular portals
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isSideBySide = maxWidth >= 540.dp
            if (isSideBySide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MemberCirclePortal(isPaidMember = isPaidMember, planTier = user.planTier, onClick = onOpenMembership)
                    MatchingCirclePortal(onClick = onOpenMatching)
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    MemberCirclePortal(isPaidMember = isPaidMember, planTier = user.planTier, onClick = onOpenMembership)
                    MatchingCirclePortal(onClick = onOpenMatching)
                }
            }
        }
    }
}

@Composable
private fun MemberCirclePortal(
    isPaidMember: Boolean,
    planTier: PlanTier,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .size(255.dp)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xF2241444),
                        Color(0xFA0D0819)
                    )
                )
            )
            .border(1.5.dp, MysticViolet.copy(alpha = 0.45f), CircleShape)
            .clickable(onClick = onClick)
            .padding(24.dp)
            .testTag("mystic_circle_member"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(MysticViolet.copy(alpha = 0.2f))
                .border(1.dp, MysticVioletLight.copy(alpha = 0.4f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPaidMember) Icons.Default.CheckCircle else Icons.Default.WorkspacePremium,
                contentDescription = null,
                tint = if (isPaidMember) MysticEmerald else Color(0xFFFBBF24),
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = if (isPaidMember) "${planTier.id.uppercase()} ${appT("header.ProActive")}" else appT("home.mystic_member_title"),
            fontFamily = FontDisplay,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (isPaidMember) {
                appT("home.mystic_member_vip_desc")
            } else {
                appT("home.mystic_member_free_desc")
            },
            fontSize = 14.sp,
            color = MysticMutedViolet,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center,
            fontFamily = FontSans
        )

        Spacer(modifier = Modifier.height(14.dp))

        // .btn-mystic-outline from app/globals.css
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(Color.Transparent)
                .border(1.dp, AstroBorder, RoundedCornerShape(6.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 7.dp)
        ) {
            Text(
                text = if (isPaidMember) appT("home.mystic_view_benefits") else appT("home.mystic_join_membership"),
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontSans
            )
        }
    }
}

@Composable
private fun MatchingCirclePortal(
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .size(255.dp)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xF23C1414),
                        Color(0xFA140A0F)
                    )
                )
            )
            .border(1.5.dp, MysticOrange.copy(alpha = 0.55f), CircleShape)
            .clickable(onClick = onClick)
            .padding(24.dp)
            .testTag("mystic_circle_matching"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(MysticOrange.copy(alpha = 0.25f))
                .border(1.dp, Color(0xFFFB923C).copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = MysticOrange,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = appT("home.mystic_matching_title"),
            fontFamily = FontDisplay,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = appT("home.mystic_matching_desc"),
            fontSize = 14.sp,
            color = Color(0xFFFED7AA),
            lineHeight = 20.sp,
            textAlign = TextAlign.Center,
            fontFamily = FontSans
        )

        Spacer(modifier = Modifier.height(14.dp))

        // .btn-mystic-primary (#11A8EB cyan per app/globals.css & MysticCircles.tsx line 3156)
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(AstroPrimary)
                .border(1.dp, AstroPrimary, RoundedCornerShape(6.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 7.dp)
        ) {
            Text(
                text = appT("home.mystic_match_charts"),
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontSans
            )
        }
    }
}

data class ClientTestimonial(
    val id: String,
    val name: String,
    val role: String,
    val city: String,
    val service: String,
    val rating: Int,
    val avatarColorStart: Long,
    val avatarColorEnd: Long,
    val highlight: String,
    val review: String
)

// Exact 6 verbatim client reviews from components/mystic/TestimonialsSection.tsx lines 3501-3580
val ORIGINAL_TESTIMONIALS = listOf(
    ClientTestimonial(
        id = "rev-1",
        name = "Dr. Rohit Sharma",
        role = "Surgeon & Healthcare Director",
        city = "New Delhi",
        service = "Shani Sade Sati & Career Transit",
        rating = 5,
        avatarColorStart = 0xFFF5D061,
        avatarColorEnd = 0xFFD97706,
        highlight = "Pinpointed my hospital promotion window to the exact fortnight.",
        review = "I was skeptical until I saw the Lahiri Sidereal degrees and 10th-house Saturn transit analysis. The Vimshottari Dasha breakdown predicted my department head appointment between October and November—and the official letter arrived on November 4th. The Shani remedies were simple, dignified, and genuinely grounding."
    ),
    ClientTestimonial(
        id = "rev-2",
        name = "Ananya & Vikramaditya Verma",
        role = "Newly Married Couple",
        city = "Lucknow & Varanasi",
        service = "36 Guna Ashtakoot Milan & Navamsa D9",
        rating = 5,
        avatarColorStart = 0xFFC084FC,
        avatarColorEnd = 0xFF7C3AED,
        highlight = "Resolved our families' Manglik & Nadi Dosha worries with authentic shastra logic.",
        review = "Local pundits had frightened both our families over a partial Manglik placement. AstroRashi's Ashtakoot matrix and D9 Navamsa overlay clearly demonstrated the Mars cancellation (Kuja Dosha Parihara) and 29.5/36 Guna harmony. Both families felt immediate peace and we celebrated our wedding in an Abhijit Muhurat chosen right here."
    ),
    ClientTestimonial(
        id = "rev-3",
        name = "Amanpreet Kapoor",
        role = "Tech Founder & Investor",
        city = "Chandigarh / Bengaluru",
        service = "Dhana Yoga & Business Muhurat",
        rating = 5,
        avatarColorStart = 0xFF38BDF8,
        avatarColorEnd = 0xFF0284C7,
        highlight = "We scheduled our seed-round incorporation using the Calendar & Hora engine.",
        review = "Having real-time Swiss Ephemeris calculations, Choghadiya, and Jupiter Hora timings inside one clean interface is a game changer. The 2nd and 11th house Dhana Yoga report highlighted my Rahu-Jupiter period as a high-leverage expansion cycle. We closed our funding round smoothly and I still check the daily Tithi before every major board signing."
    ),
    ClientTestimonial(
        id = "rev-4",
        name = "Priya Malhotra",
        role = "Corporate HR Executive",
        city = "Jaipur, Rajasthan",
        service = "Vimshottari Dasha & Ishta Devata",
        rating = 5,
        avatarColorStart = 0xFFF472B6,
        avatarColorEnd = 0xFFDB2777,
        highlight = "Felt like sitting with a compassionate, learned Jyotish Acharya at midnight.",
        review = "During a painful Ketu Antardasha, I was experiencing unexplained anxiety and career stagnation. The Atmakaraka and Ishta Devata reading explained *why* my soul was detaching from old ambitions and guided me toward daily Aditya Hridaya Stotra recitation. Within weeks my sleep, clarity, and inner confidence returned."
    ),
    ClientTestimonial(
        id = "rev-5",
        name = "Rajeshwar Gupta",
        role = "Senior Chartered Accountant",
        city = "Kanpur, Uttar Pradesh",
        service = "Vedic Janam Kundli Master Dossier",
        rating = 5,
        avatarColorStart = 0xFF34D399,
        avatarColorEnd = 0xFF059669,
        highlight = "The 25-page printable Kundli PDF is more thorough than ₹5,000 manual reports.",
        review = "I generated birth dossiers for my son and daughter-in-law. From Avakhada Chakra, Shadbala planetary strength, and Bhava Chalit to 120-year Vimshottari timelines and gemstone cautions—every calculation matched traditional Banaras Calendar tables down to the arc-minute."
    ),
    ClientTestimonial(
        id = "rev-6",
        name = "Dr. Neha Tripathi",
        role = "Assistant Professor of Philosophy",
        city = "Varanasi, Uttar Pradesh",
        service = "Navamsa D9 & Relationship Alignment",
        rating = 5,
        avatarColorStart = 0xFFFBBF24,
        avatarColorEnd = 0xFFB45309,
        highlight = "Pure Parashari wisdom without fear-mongering or superstition.",
        review = "What sets this platform apart is its reverence for classical Jyotish combined with warm, empowering counsel. Instead of selling expensive rituals, it explains your karmic lessons clearly and offers practical Vedic mantras, charity (Daana), and lifestyle alignments that actually uplift your daily life."
    )
)

@Composable
fun TestimonialsSection(
    modifier: Modifier = Modifier
) {
    val language = LocalAppLanguage.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("testimonials_section"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(MysticGold.copy(alpha = 0.12f))
                    .border(1.dp, MysticGold.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 14.dp, vertical = 5.dp)
            ) {
                Text(
                    text = appT("home.testimonials_badge"),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MysticGold,
                    letterSpacing = 1.4.sp,
                    fontFamily = FontSans
                )
            }
            Text(
                text = appT("home.testimonials_title"),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontFamily = FontDisplay,
                textAlign = TextAlign.Center
            )
            Text(
                text = appT("home.testimonials_subtitle"),
                fontSize = 16.sp,
                color = Color(0xFFCBD5E1),
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                fontFamily = FontSans
            )
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val cols = when {
                maxWidth > 900.dp -> 3
                maxWidth > 580.dp -> 2
                else -> 1
            }
            val rows = ORIGINAL_TESTIMONIALS.chunked(cols)

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        rowItems.forEach { rev ->
                            val initials = rev.name
                                .split(" ")
                                .mapNotNull { it.firstOrNull()?.toString() }
                                .take(2)
                                .joinToString("")

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                Color(0xEB10152B),
                                                Color(0xF5090C19)
                                            )
                                        )
                                    )
                                    .border(1.dp, MysticGold.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
                                    .padding(22.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Top Star Row + Verified Seeker Pill
                                @OptIn(ExperimentalLayoutApi::class)
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "★★★★★",
                                            color = MysticGold,
                                            fontSize = 16.sp
                                        )
                                        Text(
                                            text = LocaleUtils.formatDecimal(5.0, 1, language),
                                            color = MysticGold,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(MysticEmerald.copy(alpha = 0.12f))
                                            .border(1.dp, MysticEmerald.copy(alpha = 0.3f), RoundedCornerShape(999.dp))
                                            .padding(horizontal = 9.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.VerifiedUser,
                                            contentDescription = null,
                                            tint = MysticEmeraldLight,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Text(
                                            text = appT("home.verified_seeker"),
                                            color = MysticEmeraldLight,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                // Highlight Quote Line
                                Text(
                                    text = "“${rev.localizedHighlight(language)}”",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFF8FAFC),
                                    lineHeight = 22.sp,
                                    fontFamily = FontSans
                                )

                                // Main Review Text
                                Text(
                                    text = rev.localizedReview(language),
                                    fontSize = 14.sp,
                                    color = Color(0xFFCBD5E1),
                                    lineHeight = 20.sp,
                                    fontFamily = FontSans
                                )

                                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                                // Reviewer Profile Footer + Service Badge
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(11.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(
                                                            Color(rev.avatarColorStart),
                                                            Color(rev.avatarColorEnd)
                                                        )
                                                    )
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = initials,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF06070E)
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = rev.name,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                fontFamily = FontSans
                                            )
                                            Text(
                                                text = "${rev.localizedRole(language)} • ${rev.city}",
                                                fontSize = 14.sp,
                                                color = Color(0xFF94A3B8),
                                                fontFamily = FontSans
                                            )
                                        }
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(MysticGold.copy(alpha = 0.1f))
                                        .border(1.dp, MysticGold.copy(alpha = 0.28f), RoundedCornerShape(999.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = rev.localizedService(language),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MysticGold,
                                        fontFamily = FontSans
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
