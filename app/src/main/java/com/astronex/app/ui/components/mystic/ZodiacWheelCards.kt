package com.astronex.app.ui.components.mystic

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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.astronex.app.i18n.LocalAppLanguage
import com.astronex.app.i18n.MysticUiTranslations
import com.astronex.app.i18n.appT
import com.astronex.app.i18n.localizedBodyPart
import com.astronex.app.i18n.localizedCareerPaths
import com.astronex.app.i18n.localizedChallenges
import com.astronex.app.i18n.localizedCompatibleSigns
import com.astronex.app.i18n.localizedCoreTrait
import com.astronex.app.i18n.localizedDates
import com.astronex.app.i18n.localizedDeepArticle
import com.astronex.app.i18n.localizedElement
import com.astronex.app.i18n.localizedGemstone
import com.astronex.app.i18n.localizedKarmicGift
import com.astronex.app.i18n.localizedLord
import com.astronex.app.i18n.localizedLuckyColor
import com.astronex.app.i18n.localizedModality
import com.astronex.app.i18n.localizedMonth
import com.astronex.app.i18n.localizedName
import com.astronex.app.i18n.localizedStrengths
import com.astronex.app.ui.theme.*

data class ZodiacSignData(
    val id: String,
    val name: String,
    val sanskrit: String,
    val month: String,
    val dates: String,
    val element: String,
    val modality: String,
    val lord: String,
    val symbol: String,
    val nakshatras: String,
    val bodyPart: String,
    val coreTrait: String,
    val karmicGift: String,
    val strengths: List<String>,
    val challenges: List<String>,
    val careerPaths: List<String>,
    val compatibleSigns: List<String>,
    val luckyColor: String,
    val luckyNumber: String,
    val gemstone: String,
    val mantra: String,
    val deepArticle: String
)

/**
 * Exact native Jetpack Compose implementation of components/mystic/ZodiacWheelCards.tsx
 * Contains all 12 Sidereal Zodiac signs (Aries..Pisces) with their complete original Sanskrit metadata,
 * Nakshatras, mantras, deep articles, custom SVG icon paths, highlight banner, and full Masterclass Modal.
 */
object ZodiacCatalog {
    val SIGNS = listOf(
        ZodiacSignData(
            id = "aries",
            name = "Aries",
            sanskrit = "Mesha",
            month = "Month 1 (March - April)",
            dates = "Mar 21 - Apr 19",
            element = "Fire",
            modality = "Movable (Chara)",
            lord = "Mars (Mangal)",
            symbol = "♈",
            nakshatras = "Ashwini (4 padas), Bharani (4 padas), Krittika (1 pada)",
            bodyPart = "Head, Cranium, Brain & Cerebral Circulation",
            coreTrait = "Fearless pioneering spirit, decisive action, and unstoppable dharmic courage.",
            karmicGift = "Initiating new cycles of creation and defending truth with unshakeable warrior vitality.",
            strengths = listOf("Heroic leadership", "Rapid decision-making", "Unfiltered honesty", "Boundless physical stamina"),
            challenges = listOf("Impulsive reactions", "Restlessness with routine", "Tendency to burn out quickly"),
            careerPaths = listOf("Entrepreneurship", "Defense & Athletics", "Surgery & Emergency Medicine", "Engineering", "Executive Leadership"),
            compatibleSigns = listOf("Leo", "Sagittarius", "Gemini", "Aquarius"),
            luckyColor = "Crimson Red & Saffron Gold",
            luckyNumber = "1 & 9",
            gemstone = "Red Coral (Moonga)",
            mantra = "Om Kram Kreem Kroum Sah Bhaumaya Namaha",
            deepArticle = """Aries (Mesha) stands at 0° to 30° of the Vedic Sidereal Zodiac as the cosmic spark of creation. Ruled by Mars (Mangal), the commander-in-chief of the planetary cabinet, Mesha represents the primal sunrise of consciousness where the soul takes its very first breath of individualized courage.

In the Kalapurusha (Cosmic Time-Body), Aries governs the head and brain—making these natives natural visionaries, first-movers, and trailblazers who thrive under high stakes. The Sun reaches its supreme exaltation (Uchcha) at 10° of Aries in Ashwini Nakshatra, bestowing royal dignity, healing power, and self-sovereignty.

Your karmic evolutionary lesson is channeling raw Martian fire into patient, sustained dharmic purpose—transforming reactive impulse into conscious spiritual leadership."""
        ),
        ZodiacSignData(
            id = "taurus",
            name = "Taurus",
            sanskrit = "Vrishabha",
            month = "Month 2 (April - May)",
            dates = "Apr 20 - May 20",
            element = "Earth",
            modality = "Fixed (Sthira)",
            lord = "Venus (Shukra)",
            symbol = "♉",
            nakshatras = "Krittika (padas 2-4), Rohini (4 padas), Mrigashira (padas 1-2)",
            bodyPart = "Face, Throat, Vocal Cords, Neck & Thyroid",
            coreTrait = "Enduring wealth builder, aesthetic refinement, and unshakeable loyalty.",
            karmicGift = "Anchoring divine beauty, material prosperity, and emotional peace into the earthly realm.",
            strengths = listOf("Financial wisdom", "Artistic & musical mastery", "Steadfast reliability", "Sensory mindfulness"),
            challenges = listOf("Resistance to sudden change", "Possessiveness", "Comfort-zone inertia"),
            careerPaths = listOf("Wealth Management & Banking", "Luxury Architecture", "Culinary & Fine Arts", "Music & Vocal Performance", "Real Estate"),
            compatibleSigns = listOf("Virgo", "Capricorn", "Cancer", "Pisces"),
            luckyColor = "Emerald White, Rose Pink & Cream",
            luckyNumber = "6 & 2",
            gemstone = "Diamond (Heera) or White Sapphire",
            mantra = "Om Dram Dreem Droum Sah Shukraya Namaha",
            deepArticle = """Taurus (Vrishabha) spans 30° to 60° of the sidereal zodiac, governed by Venus (Shukra)—the preceptor of beauty, wealth, diplomacy, and sacred regeneration. Where Aries ignites the spark, Taurus builds the sanctuary that preserves and nourishes life.

The Moon attains its highest exaltation at 3° of Taurus within Rohini Nakshatra, giving Vrishabha an extraordinary magnetic charm, fertile creativity, and emotional steadiness. Governing the throat and voice, Taurus natives often possess soothing, persuasive speech (Vak Siddhi).

The higher spiritual calling of Taurus is mastering non-attachment within abundance: enjoying the finest blessings of Prakriti (nature) as a steward of grace rather than a prisoner of possession."""
        ),
        ZodiacSignData(
            id = "gemini",
            name = "Gemini",
            sanskrit = "Mithuna",
            month = "Month 3 (May - June)",
            dates = "May 21 - Jun 20",
            element = "Air",
            modality = "Dual (Dwiswabhava)",
            lord = "Mercury (Budha)",
            symbol = "♊",
            nakshatras = "Mrigashira (padas 3-4), Ardra (4 padas), Punarvasu (padas 1-3)",
            bodyPart = "Shoulders, Arms, Hands, Lungs & Nervous System",
            coreTrait = "Polymath intellect, articulate diplomacy, and rapid synthesis of knowledge.",
            karmicGift = "Bridging diverse worlds, translating complex truths, and connecting humanity through dialogue.",
            strengths = listOf("Brilliant communication", "Adaptability", "Analytical speed", "Witty social magnetism"),
            challenges = listOf("Scattered focus", "Over-intellectualizing emotions", "Nervous restlessness"),
            careerPaths = listOf("Media & Journalism", "Software & AI Architecture", "Commerce & Trading", "Literature & Publishing", "Diplomacy"),
            compatibleSigns = listOf("Libra", "Aquarius", "Aries", "Leo"),
            luckyColor = "Leaf Green & Sky Blue",
            luckyNumber = "5 & 3",
            gemstone = "Natural Emerald (Panna)",
            mantra = "Om Bram Breem Broum Sah Budhaya Namaha",
            deepArticle = """Gemini (Mithuna) occupies 60° to 90° of the zodiac under the rulership of Mercury (Budha), the prince of intellect, logic, commerce, and sacred speech. Symbolized by the cosmic couple holding a lute (veena) and a mace, Mithuna represents the dynamic interplay of duality—mind and heart, logic and intuition.

Containing the transformative storm of Ardra Nakshatra and the renewing grace of Punarvasu, Gemini natives are lifelong students of the universe capable of mastering multiple disciplines simultaneously.

The spiritual mastery of Gemini lies in unifying the twin currents of the mind into single-pointed wisdom (Buddhi), turning information into liberating insight."""
        ),
        ZodiacSignData(
            id = "cancer",
            name = "Cancer",
            sanskrit = "Karka",
            month = "Month 4 (June - July)",
            dates = "Jun 21 - Jul 22",
            element = "Water",
            modality = "Movable (Chara)",
            lord = "Moon (Chandra)",
            symbol = "♋",
            nakshatras = "Punarvasu (pada 4), Pushya (4 padas), Ashlesha (4 padas)",
            bodyPart = "Chest, Heart Chakra, Lungs & Stomach",
            coreTrait = "Deep emotional intelligence, protective nurturing, and psychic intuition.",
            karmicGift = "Healing collective hearts and creating sacred spaces of unconditional belonging.",
            strengths = listOf("Profound empathy", "Tenacious loyalty", "Psychic sensitivity", "Nurturing leadership"),
            challenges = listOf("Emotional fluctuations with lunar tides", "Holding onto past hurts", "Over-protectiveness"),
            careerPaths = listOf("Psychology & Healing Arts", "Hospitality & Nutrition", "Education", "Public Service", "Marine & Environmental Sciences"),
            compatibleSigns = listOf("Scorpio", "Pisces", "Taurus", "Virgo"),
            luckyColor = "Pearl White & Silver",
            luckyNumber = "2 & 7",
            gemstone = "Natural Pearl (Moti)",
            mantra = "Om Shram Shreem Shroum Sah Chandraya Namaha",
            deepArticle = """Cancer (Karka) rules the fourth sign (90° to 120°), the sacred seat of the Moon (Chandra). In Vedic astrology, the fourth house represents Sukha Bhava—the inner sanctuary of the heart, motherly devotion, ancestral roots, and emotional peace.

Jupiter (Brihaspati), the planet of divine grace and wisdom, reaches its supreme exaltation at 5° of Cancer in Pushya Nakshatra—the most nourishing star in the heavens. This reveals a profound Vedic truth: true spiritual wisdom blossoms only in a compassionate, devoted heart.

Cancer's evolutionary path is learning that vulnerability is strength, and that self-care is the foundation for nurturing the world."""
        ),
        ZodiacSignData(
            id = "leo",
            name = "Leo",
            sanskrit = "Simha",
            month = "Month 5 (July - August)",
            dates = "Jul 23 - Aug 22",
            element = "Fire",
            modality = "Fixed (Sthira)",
            lord = "Sun (Surya)",
            symbol = "♌",
            nakshatras = "Magha (4 padas), Purva Phalguni (4 padas), Uttara Phalguni (pada 1)",
            bodyPart = "Heart, Spine, Upper Back & Solar Plexus",
            coreTrait = "Sovereign radiance, noble generosity, and creative self-expression.",
            karmicGift = "Inspiring others to shine by leading with dharma, integrity, and solar warmth.",
            strengths = listOf("Charismatic authority", "Creative brilliance", "Magnanimous heart", "Unwavering courage"),
            challenges = listOf("Sensitivity to pride/ego", "Reluctance to delegate", "Need for recognition"),
            careerPaths = listOf("Government & Administration", "CEO / Board Leadership", "Cinema & Performing Arts", "Cardiology", "Royal/Luxury Branding"),
            compatibleSigns = listOf("Aries", "Sagittarius", "Gemini", "Libra"),
            luckyColor = "Royal Gold, Ruby & Sun Orange",
            luckyNumber = "1 & 4",
            gemstone = "Natural Ruby (Manikya)",
            mantra = "Om Hram Hreem Hroum Sah Suryaya Namaha",
            deepArticle = """Leo (Simha) blazes from 120° to 150° as the royal throne of the Sun (Surya)—the Atmakaraka or soul-giver of the solar system. Anchored by Magha Nakshatra (ruled by the Pitris, the exalted ancestors), Simha carries an innate sense of nobility, heritage, and dharmic responsibility.

Governing the fifth house of Purva Punya (past-life merit), intelligence, and progeny, Leo natives naturally command respect and illuminate every room they enter.

The highest realization of Simha is leading like the Sun itself: radiating light, warmth, and life to all beings equally without demanding applause."""
        ),
        ZodiacSignData(
            id = "virgo",
            name = "Virgo",
            sanskrit = "Kanya",
            month = "Month 6 (August - September)",
            dates = "Aug 23 - Sep 22",
            element = "Earth",
            modality = "Dual (Dwiswabhava)",
            lord = "Mercury (Budha)",
            symbol = "♍",
            nakshatras = "Uttara Phalguni (padas 2-4), Hasta (4 padas), Chitra (padas 1-2)",
            bodyPart = "Digestive Tract, Intestines & Solar Nervous Plexus",
            coreTrait = "Razor-sharp discernment, healing craftsmanship, and sacred service.",
            karmicGift = "Purifying chaos into order and healing the world through precision and devotion.",
            strengths = listOf("Masterful problem-solving", "Diagnostic precision", "Ethical work ethic", "Craftsmanship"),
            challenges = listOf("Perfectionist self-criticism", "Over-worry", "Difficulty resting"),
            careerPaths = listOf("Medicine & Ayurveda", "Data Science & Auditing", "Research & Pharmacology", "Editorial & Legal Analysis", "Precision Design"),
            compatibleSigns = listOf("Taurus", "Capricorn", "Cancer", "Scorpio"),
            luckyColor = "Olive Green, Navy & Earth Brown",
            luckyNumber = "5 & 6",
            gemstone = "Natural Emerald (Panna)",
            mantra = "Om Bram Breem Broum Sah Budhaya Namaha",
            deepArticle = """Virgo (Kanya) spans 150° to 180° and holds the unique distinction of being the only sign where its own ruling planet, Mercury (Budha), attains supreme exaltation at 15°. Symbolized by a maiden holding a sheaf of grain and a lamp of wisdom, Kanya represents purity, harvest, and sacred discernment.

Through Hasta Nakshatra (symbolized by the skillful open hand), Virgo possesses the alchemical ability to manifest mental blueprints into tangible, healing reality.

Kanya's spiritual liberation comes from embracing grace alongside perfection—recognizing that human wholeness includes compassionate acceptance."""
        ),
        ZodiacSignData(
            id = "libra",
            name = "Libra",
            sanskrit = "Tula",
            month = "Month 7 (September - October)",
            dates = "Sep 23 - Oct 22",
            element = "Air",
            modality = "Movable (Chara)",
            lord = "Venus (Shukra)",
            symbol = "♎",
            nakshatras = "Chitra (padas 3-4), Swati (4 padas), Vishakha (padas 1-3)",
            bodyPart = "Kidneys, Lower Back, Adrenals & Lumbar Balance",
            coreTrait = "Harmonic justice, relational grace, and strategic statesmanship.",
            karmicGift = "Creating sacred equilibrium between self and other, beauty and truth.",
            strengths = listOf("Diplomatic genius", "Aesthetic refinement", "Fair-minded justice", "Partnership synergy"),
            challenges = listOf("Indecision when weighing options", "People-pleasing", "Avoiding necessary conflict"),
            careerPaths = listOf("Law & Judiciary", "International Diplomacy", "Fashion & Interior Design", "Public Relations", "Venture Partnerships"),
            compatibleSigns = listOf("Gemini", "Aquarius", "Leo", "Sagittarius"),
            luckyColor = "Opalescent White, Royal Blue & Pastel Rose",
            luckyNumber = "6 & 9",
            gemstone = "Diamond (Heera) or White Opal",
            mantra = "Om Dram Dreem Droum Sah Shukraya Namaha",
            deepArticle = """Libra (Tula) initiates the second half of the zodiac (180° to 210°), shifting consciousness from individual selfhood toward sacred partnership and societal harmony. Ruled by Venus (Shukra), Tula is the sign of the cosmic scales.

Remarkably, Saturn (Shani)—the lord of karma, justice, and time—attains its supreme exaltation at 20° of Libra in Swati Nakshatra. This teaches that true relationship and social harmony require fairness, ethical accountability, and respect for cosmic law.

Libra's dharma is discovering an unshakeable inner center of peace that cannot be tipped by external approval."""
        ),
        ZodiacSignData(
            id = "scorpio",
            name = "Scorpio",
            sanskrit = "Vrishchika",
            month = "Month 8 (October - November)",
            dates = "Oct 23 - Nov 21",
            element = "Water",
            modality = "Fixed (Sthira)",
            lord = "Mars (Mangal) & Ketu",
            symbol = "♏",
            nakshatras = "Vishakha (pada 4), Anuradha (4 padas), Jyeshtha (4 padas)",
            bodyPart = "Reproductive System, Pelvic Chakra & Kundalini Base",
            coreTrait = "Alchemical transformation, fearless depth, and occult intuition.",
            karmicGift = "Transmuting shadow into light and uncovering hidden universal truths.",
            strengths = listOf("Laser-like focus", "Psychological depth", "Unbreakable resilience", "Fierce loyalty"),
            challenges = listOf("Secrecy or distrust", "Emotional intensity", "Holding grudges"),
            careerPaths = listOf("Deep Research & Forensics", "Surgery & Oncology", "Occult & Astrological Sciences", "Cybersecurity & Intelligence", "Depth Psychology"),
            compatibleSigns = listOf("Cancer", "Pisces", "Virgo", "Capricorn"),
            luckyColor = "Deep Maroon, Rust Red & Obsidian",
            luckyNumber = "9 & 8",
            gemstone = "Red Coral (Moonga)",
            mantra = "Om Kram Kreem Kroum Sah Bhaumaya Namaha",
            deepArticle = """Scorpio (Vrishchika) rules the eighth house of the zodiac (210° to 240°)—the mystical chamber of Kundalini awakening, longevity, regeneration, and hidden knowledge (Gupta Vidya). Co-ruled by Mars and the spiritual node Ketu, Scorpio sees straight through superficial masks to the soul's core.

Anchored by the devotional lotus of Anuradha Nakshatra and the sovereign mastery of Jyeshtha, Vrishchika natives are the phoenixes of the zodiac—rising stronger from every life crisis.

Your highest spiritual destiny is alchemical surrender: using your immense power to heal, uplift, and liberate rather than control."""
        ),
        ZodiacSignData(
            id = "sagittarius",
            name = "Sagittarius",
            sanskrit = "Dhanu",
            month = "Month 9 (November - December)",
            dates = "Nov 22 - Dec 21",
            element = "Fire",
            modality = "Dual (Dwiswabhava)",
            lord = "Jupiter (Brihaspati)",
            symbol = "♐",
            nakshatras = "Mula (4 padas), Purva Ashadha (4 padas), Uttara Ashadha (pada 1)",
            bodyPart = "Thighs, Hips, Femur, Sciatic Nerve & Arterial System",
            coreTrait = "Philosophical wisdom, dharmic optimism, and visionary exploration.",
            karmicGift = "Aiming the arrow of human consciousness toward higher truth and universal grace.",
            strengths = listOf("Inspiring mentorship", "Visionary optimism", "Philosophical integrity", "Fearless truth-seeking"),
            challenges = listOf("Blunt speech", "Over-promising", "Impatience with mundane details"),
            careerPaths = listOf("Higher Education & Philosophy", "Law & Constitutional Policy", "Global Aviation & Travel", "Publishing & Spiritual Teaching", "Philanthropy"),
            compatibleSigns = listOf("Aries", "Leo", "Libra", "Aquarius"),
            luckyColor = "Turmeric Yellow, Saffron & Royal Purple",
            luckyNumber = "3 & 9",
            gemstone = "Yellow Sapphire (Pukhraj)",
            mantra = "Om Gram Greem Groum Sah Gurave Namaha",
            deepArticle = """Sagittarius (Dhanu) spans 240° to 270° as the Moolatrikona (root power) sanctuary of Jupiter (Brihaspati), the Guru of the Gods. Symbolized by the royal archer drawing a bow toward the heavens, Dhanu governs the ninth house of Dharma, higher wisdom, divine grace (Bhagya), and sacred pilgrimage.

Beginning with Mula Nakshatra—which sits directly at the Galactic Center—Sagittarius digs to the absolute root of truth and shoots its arrow toward cosmic illumination.

Dhanu's evolutionary mastery is embodying living wisdom: walking one's talk with humility, compassion, and unshakeable faith."""
        ),
        ZodiacSignData(
            id = "capricorn",
            name = "Capricorn",
            sanskrit = "Makara",
            month = "Month 10 (December - January)",
            dates = "Dec 22 - Jan 19",
            element = "Earth",
            modality = "Movable (Chara)",
            lord = "Saturn (Shani)",
            symbol = "♑",
            nakshatras = "Uttara Ashadha (padas 2-4), Shravana (4 padas), Dhanishta (padas 1-2)",
            bodyPart = "Knees, Joints, Skeletal Structure & Teeth",
            coreTrait = "Master builder of empires, patient endurance, and karmic authority.",
            karmicGift = "Turning lofty spiritual visions into enduring institutions that serve generations.",
            strengths = listOf("Unmatched discipline", "Strategic long-term vision", "Executive reliability", "Mastery over time"),
            challenges = listOf("Workaholism", "Emotional reserve", "Carrying excessive responsibility alone"),
            careerPaths = listOf("Corporate Executive / Founder", "Civil Engineering & Infrastructure", "Governance & Statecraft", "Mining & Manufacturing", "Institutional Finance"),
            compatibleSigns = listOf("Taurus", "Virgo", "Scorpio", "Pisces"),
            luckyColor = "Midnight Blue, Charcoal & Indigo",
            luckyNumber = "8 & 4",
            gemstone = "Blue Sapphire (Neelam) or Amethyst",
            mantra = "Om Pram Preem Proum Sah Shanaischaraya Namaha",
            deepArticle = """Capricorn (Makara) rules the tenth sign (270° to 300°)—the zenith of the zodiac known as Karma Bhava, governing career, public legacy, and societal contribution. Ruled by Saturn (Shani), Makara is symbolized by the mythical sea-crocodile/mountain goat capable of navigating both deep waters and the highest Himalayan peaks.

Mars attains its supreme exaltation at 28° of Capricorn in Dhanishta Nakshatra, proving that disciplined, structured effort is the true secret of invincible achievement.

Capricorn's spiritual crown is Karma Yoga: performing great works in the world with inner serenity and compassion."""
        ),
        ZodiacSignData(
            id = "aquarius",
            name = "Aquarius",
            sanskrit = "Kumbha",
            month = "Month 11 (January - February)",
            dates = "Jan 20 - Feb 18",
            element = "Air",
            modality = "Fixed (Sthira)",
            lord = "Saturn (Shani) & Rahu",
            symbol = "♒",
            nakshatras = "Dhanishta (padas 3-4), Shatabhisha (4 padas), Purva Bhadrapada (padas 1-3)",
            bodyPart = "Calves, Ankles, Circulatory Network & Bio-Electrical Aura",
            coreTrait = "Humanitarian visionary, scientific originality, and collective awakening.",
            karmicGift = "Pouring the sacred nectar of higher consciousness and innovation onto humanity.",
            strengths = listOf("Futuristic innovation", "Egalitarian compassion", "Intellectual independence", "Systems thinking"),
            challenges = listOf("Emotional detachment", "Rebelliousness for its own sake", "Aloofness in intimacy"),
            careerPaths = listOf("Aerospace & Quantum Tech", "Social Reform & NGOs", "Astrology & Metaphysics", "Network Engineering", "Scientific Research"),
            compatibleSigns = listOf("Gemini", "Libra", "Aries", "Sagittarius"),
            luckyColor = "Electric Violet, Cyan & Deep Navy",
            luckyNumber = "8 & 7",
            gemstone = "Blue Sapphire (Neelam) or Gomed",
            mantra = "Om Pram Preem Proum Sah Shanaischaraya Namaha",
            deepArticle = """Aquarius (Kumbha) spans 300° to 330° as the Moolatrikona sign of Saturn (Shani) and co-domain of Rahu. Symbolized by the Kumbha—the sacred pitcher pouring forth the waters of immortal wisdom (Amrita)—Aquarius governs the eleventh house of collective aspirations, networks, and highest gains.

Containing Shatabhisha Nakshatra (the Star of a Hundred Healers/Physicians), Aquarius possesses deep capacity for scientific discovery, technological liberation, and holistic healing.

The sacred purpose of Aquarius is realizing universal brotherhood: understanding that true individuality shines brightest when serving the collective evolution of humanity."""
        ),
        ZodiacSignData(
            id = "pisces",
            name = "Pisces",
            sanskrit = "Meena",
            month = "Month 12 (February - March)",
            dates = "Feb 19 - Mar 20",
            element = "Water",
            modality = "Dual (Dwiswabhava)",
            lord = "Jupiter (Brihaspati) & Ketu",
            symbol = "♓",
            nakshatras = "Purva Bhadrapada (pada 4), Uttara Bhadrapada (4 padas), Revati (4 padas)",
            bodyPart = "Feet, Toes, Lymphatic fluids, Immune T-cells",
            coreTrait = "Universal compassion, transcendent mysticism, and poetic imagination.",
            karmicGift = "Dissolving ego boundaries to experience the unconditioned oneness of all existence.",
            strengths = listOf("Boundless empathy", "Mystical insight", "Artistic sensitivity", "Spiritual devotion"),
            challenges = listOf("Escapist tendencies", "Savior complex", "Lack of practical boundaries"),
            careerPaths = listOf("Spiritual Ministry / Yoga", "Music Composition", "Cinematography", "Philanthropy / Hospice", "Oceanography"),
            compatibleSigns = listOf("Cancer", "Scorpio", "Taurus", "Capricorn"),
            luckyColor = "Sea Foam Green, Saffron & Pure Aqua",
            luckyNumber = "3 & 7",
            gemstone = "Yellow Sapphire (Pukhraj) or Natural Pearl",
            mantra = "Om Gram Greem Groum Sah Gurave Namaha",
            deepArticle = """Pisces (Meena) represents the oceanic dissolution of the individual ego back into the supreme source of Brahman. Co-ruled by Jupiter and Ketu, it rules the twelfth house of spiritual liberation (Moksha), dreams, deep meditation, and transcendental surrender.

Venus attains its supreme exaltation at 27° of Pisces in Revati Nakshatra, demonstrating that unconditional divine love (Prema) transcends worldly calculations and achieves immortality.

The ultimate destination of Pisces is pure self-realization: navigating earthly existence as a conscious vessel of divine grace, recognizing all beings as mirrors of the singular divine consciousness."""
        )
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ZodiacWheelCards(
    onSelectSign: ((String) -> Unit)? = null,
    onAskAI: ((String) -> Unit)? = null,
    onOpenChart: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val language = LocalAppLanguage.current
    var activeSignId by remember { mutableStateOf("aries") }
    var modalSign by remember { mutableStateOf<ZodiacSignData?>(null) }

    val currentSelectedSign = remember(activeSignId) {
        ZodiacCatalog.SIGNS.find { it.id == activeSignId } ?: ZodiacCatalog.SIGNS.first()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("zodiac_wheel_cards"),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Header Information
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = MysticUiTranslations.zodiacHeaderBadge(language),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MysticGold,
                letterSpacing = 1.4.sp,
                fontFamily = FontSans
            )
            Text(
                text = MysticUiTranslations.zodiacHeaderTitle(language),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontFamily = FontDisplay
            )
            Text(
                text = MysticUiTranslations.zodiacHeaderDesc(language),
                fontSize = 16.sp,
                color = Color(0xFFCBD5E1),
                fontFamily = FontSans
            )
        }

        // 2. Responsive 12 Signs Grid (2 columns on mobile per screenshot astrorashi.ai.studio_(iPhone 16) (5).jpg, 3 on medium, 6 on desktop)
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val cols = when {
                maxWidth > 900.dp -> 6
                maxWidth > 600.dp -> 3
                else -> 2
            }
            val rows = ZodiacCatalog.SIGNS.chunked(cols)

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                rows.forEach { rowSigns ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowSigns.forEach { sign ->
                            val isSelected = activeSignId == sign.id
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) {
                                            Brush.linearGradient(
                                                colors = listOf(
                                                    MysticGold.copy(alpha = 0.25f),
                                                    Color(0xFF8B5CF6).copy(alpha = 0.25f)
                                                )
                                            )
                                        } else {
                                            Brush.linearGradient(
                                                colors = listOf(
                                                    Color(0xBF0E1224),
                                                    Color(0xBF0E1224)
                                                )
                                            )
                                        }
                                    )
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) MysticGold else MysticGold.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        activeSignId = sign.id
                                        modalSign = sign
                                        onSelectSign?.invoke(sign.id)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 14.dp)
                                    .testTag("zodiac_card_${sign.id}"),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                ZodiacSignSvgIcon(signId = sign.id)

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = sign.localizedName(language),
                                    fontFamily = FontDisplay,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else Color(0xFFF1F5F9),
                                    textAlign = TextAlign.Center
                                )

                                Text(
                                    text = "${sign.sanskrit} • ${sign.symbol}",
                                    fontSize = 16.sp,
                                    color = MysticGold,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )

                                Text(
                                    text = sign.localizedDates(language),
                                    fontSize = 14.sp,
                                    color = Color(0xFF94A3B8),
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = MysticUiTranslations.viewChartArrow(language),
                                    fontSize = 14.sp,
                                    color = MysticSky,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Selected Sign Highlight Banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xF210162C),
                            Color(0xFA090C18)
                        )
                    )
                )
                .border(1.5.dp, MysticGold.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                .padding(20.dp)
                .testTag("zodiac_highlight_banner"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = currentSelectedSign.symbol,
                    fontSize = 29.sp,
                    color = MysticGold
                )
                Column {
                    Text(
                        text = "${currentSelectedSign.localizedName(language)} (${currentSelectedSign.sanskrit})",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontFamily = FontDisplay
                    )
                    Text(
                        text = "${currentSelectedSign.localizedMonth(language)} • ${currentSelectedSign.localizedDates(language)}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MysticGold,
                        fontFamily = FontSans
                    )
                }
            }

            Text(
                text = currentSelectedSign.localizedCoreTrait(language),
                fontSize = 16.sp,
                color = Color(0xFFE2E8F0),
                lineHeight = 22.sp,
                fontFamily = FontSans
            )

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Brush.linearGradient(listOf(MysticGold, MysticGoldDark)))
                    .clickable { modalSign = currentSelectedSign }
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("open_zodiac_guide_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MenuBook,
                    contentDescription = null,
                    tint = Color(0xFF06070E),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = MysticUiTranslations.openZodiacGuideLabel(language, currentSelectedSign.localizedName(language)),
                    color = Color(0xFF06070E),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    fontFamily = FontSans
                )
            }

            HorizontalDivider(color = MysticGold.copy(alpha = 0.2f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column {
                        Text(MysticUiTranslations.labelElement(language), fontSize = 14.sp, color = Color(0xFF94A3B8))
                        Text(currentSelectedSign.localizedElement(language), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                    }
                    Column {
                        Text(MysticUiTranslations.labelModality(language), fontSize = 14.sp, color = Color(0xFF94A3B8))
                        Text(currentSelectedSign.localizedModality(language), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column {
                        Text(MysticUiTranslations.labelRulingLord(language), fontSize = 14.sp, color = Color(0xFF94A3B8))
                        Text(currentSelectedSign.localizedLord(language), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MysticGold)
                    }
                    Column {
                        Text(MysticUiTranslations.labelBodyAnatomy(language), fontSize = 14.sp, color = Color(0xFF94A3B8))
                        Text(currentSelectedSign.localizedBodyPart(language), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MysticSky)
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = MysticUiTranslations.labelKarmicSuperpower(language),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MysticEmerald
                )
                Text(
                    text = currentSelectedSign.localizedKarmicGift(language),
                    fontSize = 16.sp,
                    color = Color(0xFFCBD5E1),
                    lineHeight = 22.sp
                )
            }
        }
    }

    // 4. EXPANSIVE SIGN MASTERCLASS & CHART MODAL
    val activeModalSign = modalSign
    if (activeModalSign != null) {
        Dialog(
            onDismissRequest = { modalSign = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xE006070E))
                    .systemBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 20.dp)
                    .testTag("zodiac_masterclass_modal"),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 820.dp)
                        .fillMaxHeight(0.86f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF0A0D1B))
                        .border(1.5.dp, MysticGold.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                ) {
                    // Modal Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        MysticGold.copy(alpha = 0.14f),
                                        Color(0xFF8B5CF6).copy(alpha = 0.08f)
                                    )
                                )
                            )
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        ) {
                            Text(
                                text = activeModalSign.symbol,
                                fontSize = 30.sp,
                                color = MysticGold
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                val modalLocalizedName = activeModalSign.localizedName(language)
                                Text(
                                    text = "$modalLocalizedName (${activeModalSign.sanskrit})",
                                    fontSize = 20.sp,
                                    lineHeight = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontFamily = FontDisplay
                                )
                                Text(
                                    text = "${activeModalSign.localizedMonth(language)} • ${activeModalSign.localizedDates(language)} • ${appT("charts.lord")}: ${activeModalSign.localizedLord(language)}",
                                    fontSize = 14.sp,
                                    lineHeight = 19.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MysticGold
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                                .clickable { modalSign = null }
                                .testTag("close_zodiac_modal_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Close, contentDescription = appT("common.close"), tint = Color(0xFFCBD5E1), modifier = Modifier.size(18.dp))
                        }
                    }

                    HorizontalDivider(color = MysticGold.copy(alpha = 0.2f))

                    // Modal Scrollable Body
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ModalSpecCard(
                                label = "${MysticUiTranslations.labelElement(language).removeSuffix(":")} & ${MysticUiTranslations.labelModality(language).removeSuffix(":")}",
                                value = "${activeModalSign.localizedElement(language)} • ${activeModalSign.localizedModality(language)}",
                                valueColor = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                            ModalSpecCard(
                                label = MysticUiTranslations.labelRulingLord(language).removeSuffix(":"),
                                value = activeModalSign.localizedLord(language),
                                valueColor = MysticGold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ModalSpecCard(
                                label = appT("home.lucky_color"),
                                value = "${activeModalSign.localizedLuckyColor(language)} (${activeModalSign.luckyNumber})",
                                valueColor = MysticSky,
                                modifier = Modifier.weight(1f)
                            )
                            ModalSpecCard(
                                label = appT("home.lucky_gemstone"),
                                value = activeModalSign.localizedGemstone(language),
                                valueColor = MysticEmeraldLight,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Constellation Nakshatras
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MysticGold.copy(alpha = 0.08f))
                                .border(1.dp, MysticGold.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = MysticUiTranslations.modalNakshatraTitle(language, activeModalSign.localizedName(language).uppercase()),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MysticGold,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = activeModalSign.nakshatras,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        // Deep Article Explanation
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.MenuBook, contentDescription = null, tint = MysticGold, modifier = Modifier.size(18.dp))
                                Text(
                                    text = MysticUiTranslations.modalBlueprintTitle(language, activeModalSign.localizedName(language), activeModalSign.sanskrit),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            activeModalSign.localizedDeepArticle(language).split("\n\n").forEach { para ->
                                Text(
                                    text = para,
                                    fontSize = 16.sp,
                                    color = Color(0xFFCBD5E1),
                                    lineHeight = 24.sp
                                )
                            }
                        }

                        // Strengths & Challenges
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MysticEmeraldLight.copy(alpha = 0.06f))
                                    .border(1.dp, MysticEmeraldLight.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = MysticUiTranslations.modalStrengthsTitle(language),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MysticEmeraldLight
                                )
                                activeModalSign.localizedStrengths(language).forEach { str ->
                                    Text("• $str", fontSize = 16.sp, color = Color(0xFFE2E8F0))
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFF87171).copy(alpha = 0.06f))
                                    .border(1.dp, Color(0xFFF87171).copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = MysticUiTranslations.modalChallengesTitle(language),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFF87171)
                                )
                                activeModalSign.localizedChallenges(language).forEach { ch ->
                                    Text("• $ch", fontSize = 16.sp, color = Color(0xFFE2E8F0))
                                }
                            }
                        }

                        // Career & Love Synastry
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.03f))
                                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = MysticUiTranslations.modalCareerTitle(language),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFBBF24)
                            )
                            Text(
                                text = activeModalSign.localizedCareerPaths(language).joinToString(" • "),
                                fontSize = 16.sp,
                                color = Color(0xFFCBD5E1)
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.03f))
                                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = MysticUiTranslations.modalSynastryTitle(language),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF472B6)
                            )
                            Text(
                                text = MysticUiTranslations.modalBestCompatPrefix(
                                    language,
                                    activeModalSign.localizedCompatibleSigns(language).joinToString(", ")
                                ),
                                fontSize = 16.sp,
                                color = Color.White
                            )
                        }

                        // Sacred Mantra Box
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            MysticGold.copy(alpha = 0.12f),
                                            Color(0xFF8B5CF6).copy(alpha = 0.12f)
                                        )
                                    )
                                )
                                .border(1.dp, MysticGold.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = MysticUiTranslations.modalMantraHeader(language),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MysticGold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = activeModalSign.mantra,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontFamily = FontMono,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = MysticUiTranslations.modalMantraHint(language),
                                fontSize = 14.sp,
                                color = Color(0xFFCBD5E1),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    HorizontalDivider(color = MysticGold.copy(alpha = 0.2f))

                    // Modal Footer Actions (FlowRow prevents horizontal crushing on compact phones)
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.4f))
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (onOpenChart != null) {
                            Row(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 42.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Brush.linearGradient(listOf(MysticGold, MysticGoldDark)))
                                    .clickable {
                                        val id = activeModalSign.id
                                        modalSign = null
                                        onOpenChart(id)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.PieChart, null, tint = Color(0xFF06070E), modifier = Modifier.size(16.dp))
                                Text(
                                    text = MysticUiTranslations.calculateBirthChartBtn(language),
                                    color = Color(0xFF06070E),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (onAskAI != null) {
                            Row(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 42.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF8B5CF6).copy(alpha = 0.2f))
                                    .border(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                    .clickable {
                                        val sName = activeModalSign.localizedName(language)
                                        val sSanskrit = activeModalSign.sanskrit
                                        modalSign = null
                                        onAskAI(MysticUiTranslations.askSignForecastPrompt(language, sName, sSanskrit))
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.AutoAwesome, null, tint = MysticVioletLight, modifier = Modifier.size(16.dp))
                                Text(
                                    text = MysticUiTranslations.askAstrologerBtn(language),
                                    color = MysticVioletLight,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 42.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
                                .clickable { modalSign = null }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = MysticUiTranslations.closeDossier(language),
                                color = Color(0xFFCBD5E1),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModalSpecCard(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.03f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(text = label, fontSize = 14.sp, color = Color(0xFF94A3B8))
        Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = valueColor)
    }
}

@Composable
private fun ZodiacSignSvgIcon(signId: String) {
    Canvas(modifier = Modifier.size(36.dp)) {
        val s = size.minDimension / 24f
        val stroke = Stroke(width = 1.8f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val gold = Color(0xFFF5D061)

        val p = Path()
        when (signId) {
            "aries" -> {
                p.moveTo(12f * s, 21f * s)
                p.lineTo(12f * s, 9f * s)
                p.moveTo(12f * s, 9f * s)
                p.cubicTo(12f * s, 5f * s, 6f * s, 4f * s, 5f * s, 8f * s)
                p.moveTo(12f * s, 9f * s)
                p.cubicTo(12f * s, 5f * s, 18f * s, 4f * s, 19f * s, 8f * s)
                drawPath(p, color = gold, style = stroke)
            }
            "taurus" -> {
                drawCircle(color = gold, radius = 6f * s, center = Offset(12f * s, 14f * s), style = stroke)
                p.moveTo(5f * s, 5f * s)
                p.cubicTo(7f * s, 9f * s, 17f * s, 9f * s, 19f * s, 5f * s)
                drawPath(p, color = gold, style = stroke)
            }
            "gemini" -> {
                p.moveTo(6f * s, 5f * s); p.lineTo(18f * s, 5f * s)
                p.moveTo(6f * s, 19f * s); p.lineTo(18f * s, 19f * s)
                p.moveTo(9f * s, 5f * s); p.lineTo(9f * s, 19f * s)
                p.moveTo(15f * s, 5f * s); p.lineTo(15f * s, 19f * s)
                drawPath(p, color = gold, style = stroke)
            }
            "cancer" -> {
                drawCircle(color = gold, radius = 3f * s, center = Offset(8f * s, 9f * s), style = stroke)
                drawCircle(color = gold, radius = 3f * s, center = Offset(16f * s, 15f * s), style = stroke)
                p.moveTo(8f * s, 6f * s); p.cubicTo(13f * s, 6f * s, 18f * s, 8f * s, 19f * s, 11f * s)
                p.moveTo(16f * s, 18f * s); p.cubicTo(11f * s, 18f * s, 6f * s, 16f * s, 5f * s, 13f * s)
                drawPath(p, color = gold, style = stroke)
            }
            "leo" -> {
                drawCircle(color = gold, radius = 3.5f * s, center = Offset(7.5f * s, 14.5f * s), style = stroke)
                p.moveTo(10.5f * s, 12.5f * s)
                p.cubicTo(11f * s, 6f * s, 18f * s, 6f * s, 17f * s, 14f * s)
                p.cubicTo(16.5f * s, 17f * s, 18f * s, 19f * s, 20f * s, 18f * s)
                drawPath(p, color = gold, style = stroke)
            }
            "virgo" -> {
                p.moveTo(5f * s, 6f * s); p.lineTo(5f * s, 18f * s)
                p.moveTo(5f * s, 9f * s); p.cubicTo(7f * s, 6f * s, 10f * s, 6f * s, 10f * s, 9f * s); p.lineTo(10f * s, 18f * s)
                p.moveTo(10f * s, 9f * s); p.cubicTo(12f * s, 6f * s, 15f * s, 6f * s, 15f * s, 9f * s); p.lineTo(15f * s, 17f * s)
                p.cubicTo(15f * s, 19f * s, 18f * s, 19f * s, 19f * s, 15f * s)
                drawPath(p, color = gold, style = stroke)
            }
            "libra" -> {
                p.moveTo(4f * s, 18f * s); p.lineTo(20f * s, 18f * s)
                p.moveTo(4f * s, 14f * s); p.lineTo(8.5f * s, 14f * s)
                p.cubicTo(7f * s, 8f * s, 17f * s, 8f * s, 15.5f * s, 14f * s)
                p.lineTo(20f * s, 14f * s)
                drawPath(p, color = gold, style = stroke)
            }
            "scorpio" -> {
                p.moveTo(4f * s, 6f * s); p.lineTo(4f * s, 17f * s)
                p.moveTo(4f * s, 9f * s); p.cubicTo(6f * s, 6f * s, 9f * s, 6f * s, 9f * s, 9f * s); p.lineTo(9f * s, 17f * s)
                p.moveTo(9f * s, 9f * s); p.cubicTo(11f * s, 6f * s, 14f * s, 6f * s, 14f * s, 9f * s); p.lineTo(14f * s, 17f * s)
                p.lineTo(19f * s, 14f * s)
                drawPath(p, color = gold, style = stroke)
            }
            "sagittarius" -> {
                p.moveTo(5f * s, 19f * s); p.lineTo(19f * s, 5f * s)
                p.moveTo(13f * s, 5f * s); p.lineTo(19f * s, 5f * s); p.lineTo(19f * s, 11f * s)
                p.moveTo(8f * s, 12f * s); p.lineTo(12f * s, 16f * s)
                drawPath(p, color = gold, style = stroke)
            }
            "capricorn" -> {
                p.moveTo(5f * s, 7f * s); p.lineTo(9f * s, 17f * s); p.lineTo(13f * s, 9f * s)
                p.cubicTo(15f * s, 9f * s, 18f * s, 12f * s, 17f * s, 16f * s)
                drawCircle(color = gold, radius = 2.5f * s, center = Offset(16.5f * s, 17.5f * s), style = stroke)
                drawPath(p, color = gold, style = stroke)
            }
            "aquarius" -> {
                p.moveTo(3f * s, 10f * s)
                p.lineTo(6f * s, 7f * s); p.lineTo(9f * s, 10f * s); p.lineTo(12f * s, 7f * s)
                p.lineTo(15f * s, 10f * s); p.lineTo(18f * s, 7f * s); p.lineTo(21f * s, 10f * s)
                p.moveTo(3f * s, 16f * s)
                p.lineTo(6f * s, 13f * s); p.lineTo(9f * s, 16f * s); p.lineTo(12f * s, 13f * s)
                p.lineTo(15f * s, 16f * s); p.lineTo(18f * s, 13f * s); p.lineTo(21f * s, 16f * s)
                drawPath(p, color = gold, style = stroke)
            }
            else -> { // pisces
                p.moveTo(4f * s, 12f * s); p.lineTo(20f * s, 12f * s)
                p.moveTo(7f * s, 4f * s); p.cubicTo(10f * s, 8f * s, 10f * s, 16f * s, 7f * s, 20f * s)
                p.moveTo(17f * s, 4f * s); p.cubicTo(14f * s, 8f * s, 14f * s, 16f * s, 17f * s, 20f * s)
                drawPath(p, color = gold, style = stroke)
            }
        }
    }
}
