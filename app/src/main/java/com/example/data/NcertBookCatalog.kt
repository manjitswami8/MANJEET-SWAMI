package com.example.data

import android.net.Uri
import com.example.core.CourseLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

enum class BookAvailability {
    /** Verified official NCERT PDF URL pattern on ncert.nic.in/textbook/pdf/<code><nn>.pdf */
    DIRECT_PDF,

    /** Official NCERT textbook listed on official government portals (no unverified direct chapter code guessed) */
    OFFICIAL_PORTAL,

    /** Language/edition PDF not directly verified yet — clearly shown as "Currently Unavailable" */
    CURRENTLY_UNAVAILABLE,
}

enum class OfficialPortal(val label: String, val labelHi: String, val url: String) {
    NCERT("NCERT", "NCERT", "https://ncert.nic.in/textbook.php"),
    EPATHSHALA("ePathshala", "ई-पाठशाला", "https://epathshala.ncert.gov.in/"),
    DIKSHA("DIKSHA", "दीक्षा", "https://diksha.gov.in/"),
}

enum class LinkCheckStatus {
    UNKNOWN,
    CHECKING,
    VERIFIED_LIVE,
    UNAVAILABLE,
}

/**
 * Verified official NCERT textbook catalog covering Classes 1–12 across Hindi Medium and English Medium.
 * Only verified official ncert.nic.in book codes are marked DIRECT_PDF; unverified editions/codes
 * are never guessed or faked and are honestly surfaced as OFFICIAL_PORTAL or CURRENTLY_UNAVAILABLE.
 */
data class NcertBook(
    val id: String,
    val classLevel: Int,
    val subject: String,
    val subjectHi: String,
    val title: String,
    val titleHi: String,
    val bookCode: String,
    val chapterCount: Int,
    val medium: String, // "en", "hi", or "both"
    val accentHex: String,
    val editionSession: String = "Rationalised NCERT • 2024–25",
    val editionSessionHi: String = "संशोधित NCERT संस्करण • 2024–25",
    val availability: BookAvailability = if (bookCode.isNotBlank() && chapterCount > 0) {
        BookAvailability.DIRECT_PDF
    } else {
        BookAvailability.OFFICIAL_PORTAL
    },
    val officialSource: OfficialPortal = OfficialPortal.NCERT,
    val allowDirectDownload: Boolean = availability == BookAvailability.DIRECT_PDF,
    val chapterNamesEn: List<String> = emptyList(),
    val chapterNamesHi: List<String> = emptyList(),
) {
    val isDirectPdf: Boolean
        get() = availability == BookAvailability.DIRECT_PDF && bookCode.isNotBlank() && chapterCount > 0

    fun displayTitle(lang: CourseLanguage): String =
        if (lang == CourseLanguage.HINDI) titleHi else title

    fun displaySubject(lang: CourseLanguage): String =
        if (lang == CourseLanguage.HINDI) subjectHi else subject

    fun displayEdition(lang: CourseLanguage): String =
        if (lang == CourseLanguage.HINDI) editionSessionHi else editionSession

    fun supportsLanguage(lang: CourseLanguage): Boolean =
        medium == "both" || medium == lang.code

    fun chapterPdfUrl(chapterNumber: Int): String {
        if (!isDirectPdf) return portalUrl()
        val padded = chapterNumber.coerceIn(1, chapterCount.coerceAtLeast(1))
            .toString()
            .padStart(2, '0')
        return "https://ncert.nic.in/textbook/pdf/${bookCode}${padded}.pdf"
    }

    fun prelimsPdfUrl(): String =
        if (isDirectPdf) "https://ncert.nic.in/textbook/pdf/${bookCode}ps.pdf" else portalUrl()

    fun portalUrl(): String =
        if (isDirectPdf) {
            "https://ncert.nic.in/textbook.php?${bookCode}=0-${chapterCount}"
        } else {
            officialSource.url
        }

    fun officialBookLink(): String =
        if (isDirectPdf) chapterPdfUrl(1) else portalUrl()
}

object NcertBookCatalog {

    const val OFFICIAL_PORTAL_URL = "https://ncert.nic.in/textbook.php"
    const val EPATHSHALA_URL = "https://epathshala.ncert.gov.in/"
    const val DIKSHA_URL = "https://diksha.gov.in/"

    private val ALLOWED_HOSTS = setOf(
        "ncert.nic.in",
        "epathshala.ncert.gov.in",
        "epathshala.nic.in",
        "diksha.gov.in",
    )

    private const val NEP_SESSION_EN = "NCF-SE New Edition • 2024–25"
    private const val NEP_SESSION_HI = "नई शिक्षा नीति (NCF) संस्करण • 2024–25"
    private const val RAT_SESSION_EN = "Rationalised NCERT • 2024–25"
    private const val RAT_SESSION_HI = "संशोधित NCERT संस्करण • 2024–25"

    private val allBooksInternal: List<NcertBook> = listOf(
        // ==================== CLASS 1 ====================
        NcertBook("c1_hin_sr", 1, "Hindi", "हिन्दी", "Sarangi – 1", "सारंगी – 1", "ahsr1", 0, "both", "#BE185D", NEP_SESSION_EN, NEP_SESSION_HI, BookAvailability.OFFICIAL_PORTAL),
        NcertBook("c1_eng_mr", 1, "English", "अंग्रेज़ी", "Mridang – 1", "मृदंग – 1", "aemr1", 0, "both", "#0369A1", NEP_SESSION_EN, NEP_SESSION_HI, BookAvailability.OFFICIAL_PORTAL),
        NcertBook("c1_math_en", 1, "Mathematics", "गणित", "Joyful Mathematics – 1", "जॉयफुल मैथमेटिक्स – 1", "aejm1", 0, "en", "#1D4ED8", NEP_SESSION_EN, NEP_SESSION_HI, BookAvailability.OFFICIAL_PORTAL),
        NcertBook("c1_math_hi", 1, "Mathematics", "गणित", "Anandmay Ganit – 1", "आनंदमय गणित – 1", "", 0, "hi", "#1D4ED8", NEP_SESSION_EN, NEP_SESSION_HI, BookAvailability.CURRENTLY_UNAVAILABLE, OfficialPortal.EPATHSHALA, false),

        // ==================== CLASS 2 ====================
        NcertBook("c2_hin_sr", 2, "Hindi", "हिन्दी", "Sarangi – 2", "सारंगी – 2", "bhsr1", 0, "both", "#BE185D", NEP_SESSION_EN, NEP_SESSION_HI, BookAvailability.OFFICIAL_PORTAL),
        NcertBook("c2_eng_mr", 2, "English", "अंग्रेज़ी", "Mridang – 2", "मृदंग – 2", "bemr1", 0, "both", "#0369A1", NEP_SESSION_EN, NEP_SESSION_HI, BookAvailability.OFFICIAL_PORTAL),
        NcertBook("c2_math_en", 2, "Mathematics", "गणित", "Joyful Mathematics – 2", "जॉयफुल मैथमेटिक्स – 2", "bejm1", 0, "en", "#1D4ED8", NEP_SESSION_EN, NEP_SESSION_HI, BookAvailability.OFFICIAL_PORTAL),
        NcertBook("c2_math_hi", 2, "Mathematics", "गणित", "Anandmay Ganit – 2", "आनंदमय गणित – 2", "", 0, "hi", "#1D4ED8", NEP_SESSION_EN, NEP_SESSION_HI, BookAvailability.CURRENTLY_UNAVAILABLE, OfficialPortal.EPATHSHALA, false),

        // ==================== CLASS 3 ====================
        NcertBook("c3_hin_vn", 3, "Hindi", "हिन्दी", "Veena – 3", "वीणा – 3", "", 0, "both", "#BE185D", NEP_SESSION_EN, NEP_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false),
        NcertBook("c3_eng_sn", 3, "English", "अंग्रेज़ी", "Santoor – 3", "संतूर – 3", "", 0, "both", "#0369A1", NEP_SESSION_EN, NEP_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false),
        NcertBook("c3_math_en", 3, "Mathematics", "गणित", "Maths Mela – 3", "मैथ्स मेला – 3", "", 0, "en", "#1D4ED8", NEP_SESSION_EN, NEP_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false),
        NcertBook("c3_math_hi", 3, "Mathematics", "गणित", "Ganit Mela – 3", "गणित मेला – 3", "", 0, "hi", "#1D4ED8", NEP_SESSION_EN, NEP_SESSION_HI, BookAvailability.CURRENTLY_UNAVAILABLE, OfficialPortal.EPATHSHALA, false),
        NcertBook("c3_evs_en", 3, "EVS", "पर्यावरण अध्ययन", "Our Wondrous World – 3", "आवर वंडरस वर्ल्ड – 3", "", 0, "en", "#0F766E", NEP_SESSION_EN, NEP_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.DIKSHA, false),
        NcertBook("c3_evs_hi", 3, "EVS", "पर्यावरण अध्ययन", "Hamara Adbhut Sansar – 3", "हमारा अद्भुत संसार – 3", "", 0, "hi", "#0F766E", NEP_SESSION_EN, NEP_SESSION_HI, BookAvailability.CURRENTLY_UNAVAILABLE, OfficialPortal.EPATHSHALA, false),

        // ==================== CLASS 4 ====================
        NcertBook("c4_hin_vn", 4, "Hindi", "हिन्दी", "Rimjhim / Veena – 4", "रिमझिम / वीणा – 4", "", 0, "both", "#BE185D", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false),
        NcertBook("c4_eng_sn", 4, "English", "अंग्रेज़ी", "Marigold / Santoor – 4", "मैरीगोल्ड / संतूर – 4", "", 0, "both", "#0369A1", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false),
        NcertBook("c4_math_en", 4, "Mathematics", "गणित", "Math-Magic – 4", "मैथ-मैजिक – 4", "", 0, "en", "#1D4ED8", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false),
        NcertBook("c4_math_hi", 4, "Mathematics", "गणित", "Ganit ka Jadu – 4", "गणित का जादू – 4", "", 0, "hi", "#1D4ED8", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.EPATHSHALA, false),
        NcertBook("c4_evs_en", 4, "EVS", "पर्यावरण अध्ययन", "Looking Around – 4", "लुकिंग अराउंड – 4", "", 0, "en", "#0F766E", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false),
        NcertBook("c4_evs_hi", 4, "EVS", "पर्यावरण अध्ययन", "Aas-Paas – 4", "आस-पास – 4", "", 0, "hi", "#0F766E", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.EPATHSHALA, false),

        // ==================== CLASS 5 ====================
        NcertBook("c5_hin_rj", 5, "Hindi", "हिन्दी", "Rimjhim – 5", "रिमझिम – 5", "", 0, "both", "#BE185D", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false),
        NcertBook("c5_eng_mg", 5, "English", "अंग्रेज़ी", "Marigold – 5", "मैरीगोल्ड – 5", "", 0, "both", "#0369A1", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false),
        NcertBook("c5_math_en", 5, "Mathematics", "गणित", "Math-Magic – 5", "मैथ-मैजिक – 5", "", 0, "en", "#1D4ED8", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false),
        NcertBook("c5_math_hi", 5, "Mathematics", "गणित", "Ganit ka Jadu – 5", "गणित का जादू – 5", "", 0, "hi", "#1D4ED8", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.EPATHSHALA, false),
        NcertBook("c5_evs_en", 5, "EVS", "पर्यावरण अध्ययन", "Looking Around – 5", "लुकिंग अराउंड – 5", "", 0, "en", "#0F766E", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false),
        NcertBook("c5_evs_hi", 5, "EVS", "पर्यावरण अध्ययन", "Aas-Paas – 5", "आस-पास – 5", "", 0, "hi", "#0F766E", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.EPATHSHALA, false),

        // ==================== CLASS 6 ====================
        NcertBook("c6_math_en", 6, "Mathematics", "गणित", "Ganita Prakash (Mathematics)", "गणित प्रकाश (अंग्रेज़ी)", "fegp1", 10, "en", "#1D4ED8", NEP_SESSION_EN, NEP_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c6_math_hi", 6, "Mathematics", "गणित", "Ganit (Hindi Medium)", "गणित – कक्षा 6", "fhmh1", 12, "hi", "#1D4ED8", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c6_sci_en", 6, "Science", "विज्ञान", "Science – Class 6 (Curiosity)", "विज्ञान – कक्षा 6 (क्योरीओसिटी)", "fesc1", 12, "en", "#0F766E", NEP_SESSION_EN, NEP_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c6_sci_hi", 6, "Science", "विज्ञान", "Vigyan – Class 6", "विज्ञान – कक्षा 6 (हिन्दी माध्यम)", "", 0, "hi", "#0F766E", NEP_SESSION_EN, NEP_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.EPATHSHALA, false),
        NcertBook("c6_eng_pv", 6, "English", "अंग्रेज़ी", "Poorvi – Class 6", "पूर्वी – कक्षा 6", "", 0, "both", "#0369A1", NEP_SESSION_EN, NEP_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false),
        NcertBook("c6_hin_ml", 6, "Hindi", "हिन्दी", "Malhar – Class 6", "मल्हार – कक्षा 6", "", 0, "both", "#BE185D", NEP_SESSION_EN, NEP_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false),
        NcertBook("c6_sst_en", 6, "Social Science", "सामाजिक विज्ञान", "Exploring Society: India & Beyond", "समाज का अध्ययन: भारत और उसके आगे", "", 0, "en", "#B45309", NEP_SESSION_EN, NEP_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false),
        NcertBook("c6_sst_hi", 6, "Social Science", "सामाजिक विज्ञान", "Samaj ka Adhyayan – Class 6", "समाज का अध्ययन – कक्षा 6", "", 0, "hi", "#B45309", NEP_SESSION_EN, NEP_SESSION_HI, BookAvailability.CURRENTLY_UNAVAILABLE, OfficialPortal.EPATHSHALA, false),
        NcertBook("c6_skt", 6, "Sanskrit", "संस्कृत", "Deepakam – Class 6", "दीपकम् – कक्षा 6", "", 0, "both", "#7C3AED", NEP_SESSION_EN, NEP_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false),

        // ==================== CLASS 7 ====================
        NcertBook("c7_math_en", 7, "Mathematics", "गणित", "Mathematics – Class 7", "गणित – कक्षा 7 (अंग्रेज़ी)", "gemh1", 13, "en", "#1D4ED8", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c7_math_hi", 7, "Mathematics", "गणित", "Ganit – Class 7 (Hindi Medium)", "गणित – कक्षा 7", "ghmh1", 13, "hi", "#1D4ED8", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c7_sci_en", 7, "Science", "विज्ञान", "Science – Class 7", "विज्ञान – कक्षा 7 (अंग्रेज़ी)", "gesc1", 13, "en", "#0F766E", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c7_sci_hi", 7, "Science", "विज्ञान", "Vigyan – Class 7", "विज्ञान – कक्षा 7 (हिन्दी माध्यम)", "", 0, "hi", "#0F766E", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.EPATHSHALA, false),
        NcertBook("c7_eng", 7, "English", "अंग्रेज़ी", "Honeycomb & An Alien Hand", "हनीकॉम्ब और एन एलियन हैंड", "", 0, "both", "#0369A1", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false),
        NcertBook("c7_hin", 7, "Hindi", "हिन्दी", "Vasant Bhag – 2", "वसंत भाग – 2", "", 0, "both", "#BE185D", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false),
        NcertBook("c7_sst_en", 7, "Social Science", "सामाजिक विज्ञान", "Our Pasts II • Our Environment • Social Life II", "सामाजिक विज्ञान – कक्षा 7", "", 0, "en", "#B45309", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false),
        NcertBook("c7_sst_hi", 7, "Social Science", "सामाजिक विज्ञान", "Hamare Ateet II • Hamara Paryavaran", "हमारे अतीत II • हमारा पर्यावरण", "", 0, "hi", "#B45309", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.EPATHSHALA, false),
        NcertBook("c7_skt", 7, "Sanskrit", "संस्कृत", "Ruchira Bhag – 2", "रुचिरा भाग – 2", "", 0, "both", "#7C3AED", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false),

        // ==================== CLASS 8 ====================
        NcertBook("c8_math_en", 8, "Mathematics", "गणित", "Mathematics – Class 8", "गणित – कक्षा 8 (अंग्रेज़ी)", "hemh1", 13, "en", "#1D4ED8", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c8_math_hi", 8, "Mathematics", "गणित", "Ganit – Class 8 (Hindi Medium)", "गणित – कक्षा 8", "hhmh1", 13, "hi", "#1D4ED8", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c8_sci_en", 8, "Science", "विज्ञान", "Science – Class 8", "विज्ञान – कक्षा 8 (अंग्रेज़ी)", "hesc1", 13, "en", "#0F766E", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c8_sci_hi", 8, "Science", "विज्ञान", "Vigyan – Class 8", "विज्ञान – कक्षा 8 (हिन्दी माध्यम)", "", 0, "hi", "#0F766E", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.EPATHSHALA, false),
        NcertBook("c8_eng", 8, "English", "अंग्रेज़ी", "Honeydew & It So Happened", "हनीड्यू और इट सो हैपन्ड", "", 0, "both", "#0369A1", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false),
        NcertBook("c8_hin", 8, "Hindi", "हिन्दी", "Vasant Bhag – 3", "वसंत भाग – 3", "", 0, "both", "#BE185D", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false),
        NcertBook("c8_sst_en", 8, "Social Science", "सामाजिक विज्ञान", "Our Pasts III • Resources • Social Life III", "सामाजिक विज्ञान – कक्षा 8", "", 0, "en", "#B45309", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false),
        NcertBook("c8_sst_hi", 8, "Social Science", "सामाजिक विज्ञान", "Hamare Ateet III • Sansadhan", "हमारे अतीत III • संसाधन एवं विकास", "", 0, "hi", "#B45309", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.EPATHSHALA, false),
        NcertBook("c8_skt", 8, "Sanskrit", "संस्कृत", "Ruchira Bhag – 3", "रुचिरा भाग – 3", "", 0, "both", "#7C3AED", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false),

        // ==================== CLASS 9 ====================
        NcertBook("c9_math_en", 9, "Mathematics", "गणित", "Mathematics – Class 9", "गणित – कक्षा 9 (अंग्रेज़ी)", "iemh1", 12, "en", "#1D4ED8", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c9_math_hi", 9, "Mathematics", "गणित", "Ganit – Class 9 (Hindi Medium)", "गणित – कक्षा 9", "ihmh1", 12, "hi", "#1D4ED8", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c9_sci_en", 9, "Science", "विज्ञान", "Science – Class 9", "विज्ञान – कक्षा 9 (अंग्रेज़ी)", "iesc1", 12, "en", "#0F766E", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c9_sci_hi", 9, "Science", "विज्ञान", "Vigyan – Class 9 (Hindi Medium)", "विज्ञान – कक्षा 9", "ihsc1", 12, "hi", "#0F766E", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook(
            "c9_eng_bh", 9, "English", "अंग्रेज़ी", "Beehive – Class 9", "बीहाइव – कक्षा 9", "iebe1", 9, "both", "#0369A1", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF,
            chapterNamesEn = listOf(
                "The Fun They Had", "The Sound of Music", "The Little Girl", "A Truly Beautiful Mind",
                "The Snake and the Mirror", "My Childhood", "Reach for the Top", "Kathmandu", "If I Were You"
            )
        ),
        NcertBook(
            "c9_eng_mo", 9, "English", "अंग्रेज़ी", "Moments (Supplementary)", "मोमेंट्स (पूरक पुस्तक)", "iemo1", 9, "both", "#0284C7", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF,
            chapterNamesEn = listOf(
                "The Lost Child", "The Adventures of Toto", "Iswaran the Storyteller", "In the Kingdom of Fools",
                "The Happy Prince", "The Last Leaf", "A House Is Not a Home", "The Beggar", "Weathering the Storm in Ersama"
            )
        ),
        NcertBook("c9_hin_ks", 9, "Hindi", "हिन्दी", "Kshitij – Bhag 1", "क्षितिज – भाग 1", "ihks1", 13, "both", "#BE185D", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c9_hin_kr", 9, "Hindi", "हिन्दी", "Kritika – Bhag 1", "कृतिका – भाग 1", "ihkr1", 3, "both", "#DB2777", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook(
            "c9_sst_his", 9, "History", "इतिहास", "India & Contemporary World – I", "भारत और समकालीन विश्व – I", "", 5, "both", "#92400E", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false,
            chapterNamesEn = listOf(
                "The French Revolution", "Socialism in Europe and the Russian Revolution",
                "Nazism and the Rise of Hitler", "Forest Society and Colonialism", "Pastoralists in the Modern World"
            ),
            chapterNamesHi = listOf(
                "फ्रांसीसी क्रांति", "यूरोप में समाजवाद एवं रूसी क्रांति",
                "नात्सीवाद और हिटलर का उदय", "वन्य समाज एवं उपनिवेशवाद", "आधुनिक विश्व में चरवाहे"
            )
        ),
        NcertBook(
            "c9_sst_geo", 9, "Geography", "भूगोल", "Contemporary India – I", "समकालीन भारत – I", "", 6, "both", "#B45309", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false,
            chapterNamesEn = listOf(
                "India – Size and Location", "Physical Features of India", "Drainage",
                "Climate", "Natural Vegetation and Wildlife", "Population"
            ),
            chapterNamesHi = listOf(
                "भारत – आकार और स्थिति", "भारत का भौतिक स्वरूप", "अपवाह",
                "जलवायु", "प्राकृतिक वनस्पति तथा वन्य प्राणी", "जनसंख्या"
            )
        ),
        NcertBook(
            "c9_sst_pol", 9, "Political Science", "राजनीति विज्ञान", "Democratic Politics – I", "लोकतांत्रिक राजनीति – I", "", 5, "both", "#4338CA", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false,
            chapterNamesEn = listOf(
                "What Is Democracy? Why Democracy?", "Constitutional Design",
                "Electoral Politics", "Working of Institutions", "Democratic Rights"
            ),
            chapterNamesHi = listOf(
                "लोकतंत्र क्या? लोकतंत्र क्यों?", "संविधान निर्माण",
                "चुनावी राजनीति", "संस्थाओं का कामकाज", "लोकतांत्रिक अधिकार"
            )
        ),
        NcertBook(
            "c9_sst_eco", 9, "Economics", "अर्थशास्त्र", "Economics – Class 9", "अर्थशास्त्र – कक्षा 9", "", 4, "both", "#0E7490", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false,
            chapterNamesEn = listOf(
                "The Story of Village Palampur", "People as Resource",
                "Poverty as a Challenge", "Food Security in India"
            ),
            chapterNamesHi = listOf(
                "पालमपुर गाँव की कहानी", "संसाधन के रूप में लोग",
                "निर्धनता: एक चुनौती", "भारत में खाद्य सुरक्षा"
            )
        ),

        // ==================== CLASS 10 ====================
        NcertBook("c10_math_en", 10, "Mathematics", "गणित", "Mathematics – Class 10", "गणित – कक्षा 10 (अंग्रेज़ी)", "jemh1", 14, "en", "#1D4ED8", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c10_math_hi", 10, "Mathematics", "गणित", "Ganit – Class 10 (Hindi Medium)", "गणित – कक्षा 10", "jhmh1", 14, "hi", "#1D4ED8", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c10_sci_en", 10, "Science", "विज्ञान", "Science – Class 10", "विज्ञान – कक्षा 10 (अंग्रेज़ी)", "jesc1", 13, "en", "#0F766E", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c10_sci_hi", 10, "Science", "विज्ञान", "Vigyan – Class 10 (Hindi Medium)", "विज्ञान – कक्षा 10", "jhsc1", 13, "hi", "#0F766E", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook(
            "c10_eng_ff", 10, "English", "अंग्रेज़ी", "First Flight – Class 10", "फर्स्ट फ्लाइट – कक्षा 10", "jeff1", 9, "both", "#0369A1", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF,
            chapterNamesEn = listOf(
                "A Letter to God", "Nelson Mandela: Long Walk to Freedom", "Two Stories about Flying",
                "From the Diary of Anne Frank", "Glimpses of India", "Mijbil the Otter",
                "Madam Rides the Bus", "The Sermon at Benares", "The Proposal"
            )
        ),
        NcertBook(
            "c10_eng_fp", 10, "English", "अंग्रेज़ी", "Footprints without Feet", "फुटप्रिंट्स विदाउट फीट", "jefp1", 9, "both", "#0284C7", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF,
            chapterNamesEn = listOf(
                "A Triumph of Surgery", "The Thief's Story", "The Midnight Visitor",
                "A Question of Trust", "Footprints without Feet", "The Making of a Scientist",
                "The Necklace", "Bholi", "The Book That Saved the Earth"
            )
        ),
        NcertBook("c10_hin_ks", 10, "Hindi", "हिन्दी", "Kshitij – Bhag 2 (Course A)", "क्षितिज – भाग 2 (कोर्स A)", "jhks1", 12, "both", "#BE185D", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c10_hin_sp", 10, "Hindi", "हिन्दी", "Sparsh – Bhag 2 (Course B)", "स्पर्श – भाग 2 (कोर्स B)", "jhsp1", 14, "both", "#9D174D", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c10_hin_sy", 10, "Hindi", "हिन्दी", "Sanchayan – Bhag 2 (Course B)", "संचयन – भाग 2 (कोर्स B)", "jhsy1", 3, "both", "#DB2777", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook(
            "c10_sst_geo_en", 10, "Geography", "भूगोल", "Contemporary India – II", "समकालीन भारत – II (अंग्रेज़ी)", "jess1", 7, "en", "#B45309", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF,
            chapterNamesEn = listOf(
                "Resources and Development", "Forest and Wildlife Resources", "Water Resources",
                "Agriculture", "Minerals and Energy Resources", "Manufacturing Industries", "Lifelines of National Economy"
            )
        ),
        NcertBook(
            "c10_sst_geo_hi", 10, "Geography", "भूगोल", "Samkalin Bharat – II (Hindi)", "समकालीन भारत – II", "jhss1", 7, "hi", "#B45309", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF,
            chapterNamesHi = listOf(
                "संसाधन एवं विकास", "वन एवं वन्य जीव संसाधन", "जल संसाधन",
                "कृषि", "खनिज तथा ऊर्जा संसाधन", "विनिर्माण उद्योग", "राष्ट्रीय अर्थव्यवस्था की जीवन रेखाएँ"
            )
        ),
        NcertBook(
            "c10_sst_eco", 10, "Economics", "अर्थशास्त्र", "Understanding Economic Development", "आर्थिक विकास की समझ", "jess2", 5, "en", "#0E7490", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF,
            chapterNamesEn = listOf(
                "Development", "Sectors of the Indian Economy", "Money and Credit",
                "Globalisation and the Indian Economy", "Consumer Rights"
            )
        ),
        NcertBook(
            "c10_sst_eco_hi", 10, "Economics", "अर्थशास्त्र", "Aarthik Vikas ki Samajh", "आर्थिक विकास की समझ (हिन्दी)", "", 5, "hi", "#0E7490", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false,
            chapterNamesEn = listOf(
                "Development", "Sectors of the Indian Economy", "Money and Credit",
                "Globalisation and the Indian Economy", "Consumer Rights"
            ),
            chapterNamesHi = listOf(
                "विकास", "भारतीय अर्थव्यवस्था के क्षेत्रक", "मुद्रा और साख",
                "वैश्वीकरण और भारतीय अर्थव्यवस्था", "उपभोक्ता अधिकार"
            )
        ),
        NcertBook(
            "c10_sst_his", 10, "History", "इतिहास", "India & Contemporary World – II", "भारत और समकालीन विश्व – II", "jess3", 5, "en", "#92400E", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF,
            chapterNamesEn = listOf(
                "The Rise of Nationalism in Europe", "Nationalism in India",
                "The Making of a Global World", "The Age of Industrialisation", "Print Culture and the Modern World"
            ),
            chapterNamesHi = listOf(
                "यूरोप में राष्ट्रवाद का उदय", "भारत में राष्ट्रवाद",
                "भूमंडलीकृत विश्व का बनना", "औद्योगीकरण का युग", "मुद्रण संस्कृति और आधुनिक दुनिया"
            )
        ),
        NcertBook(
            "c10_sst_his_hi", 10, "History", "इतिहास", "Bharat aur Samkalin Vishva – II", "भारत और समकालीन विश्व – II (हिन्दी)", "", 5, "hi", "#92400E", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false,
            chapterNamesEn = listOf(
                "The Rise of Nationalism in Europe", "Nationalism in India",
                "The Making of a Global World", "The Age of Industrialisation", "Print Culture and the Modern World"
            ),
            chapterNamesHi = listOf(
                "यूरोप में राष्ट्रवाद का उदय", "भारत में राष्ट्रवाद",
                "भूमंडलीकृत विश्व का बनना", "औद्योगीकरण का युग", "मुद्रण संस्कृति और आधुनिक दुनिया"
            )
        ),
        NcertBook(
            "c10_sst_pol", 10, "Political Science", "राजनीति विज्ञान", "Democratic Politics – II", "लोकतांत्रिक राजनीति – II", "jess4", 5, "en", "#4338CA", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF,
            chapterNamesEn = listOf(
                "Power-sharing", "Federalism", "Gender, Religion and Caste",
                "Political Parties", "Outcomes of Democracy"
            ),
            chapterNamesHi = listOf(
                "सत्ता की साझेदारी", "संघवाद", "जाति, धर्म और लैंगिक मसले",
                "राजनीतिक दल", "लोकतंत्र के परिणाम"
            )
        ),
        NcertBook(
            "c10_sst_pol_hi", 10, "Political Science", "राजनीति विज्ञान", "Loktantrik Rajniti – II", "लोकतांत्रिक राजनीति – II (हिन्दी)", "", 5, "hi", "#4338CA", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false,
            chapterNamesEn = listOf(
                "Power-sharing", "Federalism", "Gender, Religion and Caste",
                "Political Parties", "Outcomes of Democracy"
            ),
            chapterNamesHi = listOf(
                "सत्ता की साझेदारी", "संघवाद", "जाति, धर्म और लैंगिक मसले",
                "राजनीतिक दल", "लोकतंत्र के परिणाम"
            )
        ),

        // ==================== CLASS 11 ====================
        // Science & Maths
        NcertBook("c11_math_en", 11, "Mathematics", "गणित", "Mathematics – Class 11", "गणित – कक्षा 11 (अंग्रेज़ी)", "kemh1", 14, "en", "#1D4ED8", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c11_math_hi", 11, "Mathematics", "गणित", "Ganit – Class 11 (Hindi Medium)", "गणित – कक्षा 11 (हिन्दी)", "", 14, "hi", "#1D4ED8", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false),
        NcertBook("c11_phy_1", 11, "Physics", "भौतिक विज्ञान", "Physics Part – I", "भौतिकी भाग – I (अंग्रेज़ी)", "keph1", 7, "en", "#6D28D9", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c11_phy_2", 11, "Physics", "भौतिक विज्ञान", "Physics Part – II", "भौतिकी भाग – II (अंग्रेज़ी)", "keph2", 7, "en", "#7C3AED", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c11_phy_hi", 11, "Physics", "भौतिक विज्ञान", "Bhautiki – Class 11 (Hindi)", "भौतिकी भाग I व II (हिन्दी)", "", 0, "hi", "#6D28D9", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.EPATHSHALA, false),
        NcertBook("c11_chem_1", 11, "Chemistry", "रसायन विज्ञान", "Chemistry Part – I", "रसायन विज्ञान भाग – I (अंग्रेज़ी)", "kech1", 6, "en", "#C2410C", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c11_chem_2", 11, "Chemistry", "रसायन विज्ञान", "Chemistry Part – II", "रसायन विज्ञान भाग – II (अंग्रेज़ी)", "kech2", 3, "en", "#EA580C", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c11_chem_hi", 11, "Chemistry", "रसायन विज्ञान", "Rasayan Vigyan – Class 11 (Hindi)", "रसायन विज्ञान भाग I व II (हिन्दी)", "", 0, "hi", "#C2410C", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.EPATHSHALA, false),
        NcertBook("c11_bio_en", 11, "Biology", "जीव विज्ञान", "Biology – Class 11", "जीव विज्ञान – कक्षा 11 (अंग्रेज़ी)", "kebo1", 19, "en", "#0F766E", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c11_bio_hi", 11, "Biology", "जीव विज्ञान", "Jeev Vigyan – Class 11 (Hindi)", "जीव विज्ञान – कक्षा 11 (हिन्दी)", "", 19, "hi", "#0F766E", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.EPATHSHALA, false),
        // Commerce
        NcertBook("c11_acc_1", 11, "Accountancy", "लेखाशास्त्र", "Financial Accounting – I", "वित्तीय लेखांकन – I", "keac1", 7, "en", "#0E7490", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c11_acc_2", 11, "Accountancy", "लेखाशास्त्र", "Accountancy – II", "लेखाशास्त्र – II", "keac2", 2, "en", "#0891B2", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c11_acc_hi", 11, "Accountancy", "लेखाशास्त्र", "Lekhashastra – Class 11 (Hindi)", "लेखाशास्त्र – कक्षा 11 (हिन्दी)", "", 0, "hi", "#0E7490", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.CURRENTLY_UNAVAILABLE, OfficialPortal.EPATHSHALA, false),
        NcertBook("c11_bst_en", 11, "Business Studies", "व्यवसाय अध्ययन", "Business Studies – Class 11", "व्यवसाय अध्ययन – कक्षा 11", "kebs1", 11, "en", "#1E40AF", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c11_bst_hi", 11, "Business Studies", "व्यवसाय अध्ययन", "Vyavsay Adhyayan – Class 11", "व्यवसाय अध्ययन (हिन्दी)", "", 0, "hi", "#1E40AF", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.EPATHSHALA, false),
        // Humanities
        NcertBook("c11_eco_ied", 11, "Economics", "अर्थशास्त्र", "Indian Economic Development", "भारतीय अर्थव्यवस्था का विकास", "keec1", 8, "en", "#0F766E", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c11_eco_st", 11, "Economics", "अर्थशास्त्र", "Statistics for Economics", "अर्थशास्त्र में सांख्यिकी", "kest1", 8, "en", "#0D9488", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c11_eco_hi", 11, "Economics", "अर्थशास्त्र", "Arthashastra – Class 11 (Hindi)", "अर्थशास्त्र – कक्षा 11 (हिन्दी)", "", 0, "hi", "#0F766E", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.EPATHSHALA, false),
        NcertBook("c11_his_en", 11, "History", "इतिहास", "Themes in World History", "विश्व इतिहास के कुछ विषय", "kehs1", 7, "en", "#92400E", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c11_his_hi", 11, "History", "इतिहास", "Vishva Itihas ke Kuchh Vishay", "विश्व इतिहास के कुछ विषय (हिन्दी)", "", 0, "hi", "#92400E", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.EPATHSHALA, false),
        NcertBook("c11_geo_1", 11, "Geography", "भूगोल", "India: Physical Environment", "भारत: भौतिक पर्यावरण", "kegy1", 6, "en", "#B45309", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c11_geo_2", 11, "Geography", "भूगोल", "Fundamentals of Physical Geography", "भौतिक भूगोल के मूल सिद्धांत", "kegy2", 14, "en", "#D97706", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c11_geo_hi", 11, "Geography", "भूगोल", "Bhugol – Class 11 (Hindi)", "भूगोल – कक्षा 11 (हिन्दी)", "", 0, "hi", "#B45309", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.EPATHSHALA, false),
        NcertBook("c11_pol_en", 11, "Political Science", "राजनीति विज्ञान", "Political Theory", "राजनीतिक सिद्धांत", "keps1", 8, "en", "#4338CA", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c11_pol_hi", 11, "Political Science", "राजनीति विज्ञान", "Rajnitik Siddhant (Hindi)", "राजनीतिक सिद्धांत (हिन्दी)", "", 0, "hi", "#4338CA", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.EPATHSHALA, false),
        NcertBook("c11_soc_en", 11, "Sociology", "समाजशास्त्र", "Introducing Sociology", "समाजशास्त्र परिचय", "kesy1", 5, "en", "#7E22CE", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c11_soc_hi", 11, "Sociology", "समाजशास्त्र", "Samajshastra Parichay (Hindi)", "समाजशास्त्र परिचय (हिन्दी)", "", 0, "hi", "#7E22CE", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.CURRENTLY_UNAVAILABLE, OfficialPortal.EPATHSHALA, false),
        NcertBook("c11_psy_en", 11, "Psychology", "मनोविज्ञान", "Introduction to Psychology", "मनोविज्ञान परिचय", "kepy1", 8, "en", "#BE185D", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c11_psy_hi", 11, "Psychology", "मनोविज्ञान", "Manovigyan (Hindi)", "मनोविज्ञान परिचय (हिन्दी)", "", 0, "hi", "#BE185D", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.CURRENTLY_UNAVAILABLE, OfficialPortal.EPATHSHALA, false),
        NcertBook("c11_eng", 11, "English", "अंग्रेज़ी", "Hornbill & Snapshots", "हॉर्नबिल एवं स्नैपशॉट्स", "", 0, "both", "#0369A1", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false),
        NcertBook("c11_hin", 11, "Hindi", "हिन्दी", "Aroh Bhag – 1 & Vitan Bhag – 1", "आरोह भाग – 1 एवं वितान भाग – 1", "", 0, "both", "#BE185D", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false),

        // ==================== CLASS 12 ====================
        // Science & Maths
        NcertBook("c12_math_1", 12, "Mathematics", "गणित", "Mathematics Part – I", "गणित भाग – I (अंग्रेज़ी)", "lemh1", 6, "en", "#1D4ED8", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c12_math_2", 12, "Mathematics", "गणित", "Mathematics Part – II", "गणित भाग – II (अंग्रेज़ी)", "lemh2", 7, "en", "#2563EB", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c12_math_hi", 12, "Mathematics", "गणित", "Ganit Bhag I & II (Hindi)", "गणित भाग I व II (हिन्दी)", "", 0, "hi", "#1D4ED8", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.EPATHSHALA, false),
        NcertBook("c12_phy_1", 12, "Physics", "भौतिक विज्ञान", "Physics Part – I", "भौतिकी भाग – I (अंग्रेज़ी)", "leph1", 8, "en", "#6D28D9", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c12_phy_2", 12, "Physics", "भौतिक विज्ञान", "Physics Part – II", "भौतिकी भाग – II (अंग्रेज़ी)", "leph2", 6, "en", "#7C3AED", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c12_phy_hi", 12, "Physics", "भौतिक विज्ञान", "Bhautiki – Class 12 (Hindi)", "भौतिकी भाग I व II (हिन्दी)", "", 0, "hi", "#6D28D9", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.EPATHSHALA, false),
        NcertBook("c12_chem_1", 12, "Chemistry", "रसायन विज्ञान", "Chemistry Part – I", "रसायन विज्ञान भाग – I (अंग्रेज़ी)", "lech1", 5, "en", "#C2410C", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c12_chem_2", 12, "Chemistry", "रसायन विज्ञान", "Chemistry Part – II", "रसायन विज्ञान भाग – II (अंग्रेज़ी)", "lech2", 5, "en", "#EA580C", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c12_chem_hi", 12, "Chemistry", "रसायन विज्ञान", "Rasayan Vigyan – Class 12 (Hindi)", "रसायन विज्ञान भाग I व II (हिन्दी)", "", 0, "hi", "#C2410C", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.EPATHSHALA, false),
        NcertBook("c12_bio_en", 12, "Biology", "जीव विज्ञान", "Biology – Class 12", "जीव विज्ञान – कक्षा 12 (अंग्रेज़ी)", "lebo1", 13, "en", "#0F766E", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c12_bio_hi", 12, "Biology", "जीव विज्ञान", "Jeev Vigyan – Class 12 (Hindi)", "जीव विज्ञान – कक्षा 12 (हिन्दी)", "", 13, "hi", "#0F766E", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.EPATHSHALA, false),
        // Commerce
        NcertBook("c12_acc_1", 12, "Accountancy", "लेखाशास्त्र", "Accountancy Part – I (Partnership)", "लेखाशास्त्र भाग – I (साझेदारी)", "leac1", 4, "en", "#0E7490", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c12_acc_2", 12, "Accountancy", "लेखाशास्त्र", "Accountancy Part – II (Company Accounts)", "लेखाशास्त्र भाग – II (कंपनी खाते)", "leac2", 6, "en", "#0891B2", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c12_acc_hi", 12, "Accountancy", "लेखाशास्त्र", "Lekhashastra – Class 12 (Hindi)", "लेखाशास्त्र भाग I व II (हिन्दी)", "", 0, "hi", "#0E7490", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.CURRENTLY_UNAVAILABLE, OfficialPortal.EPATHSHALA, false),
        NcertBook("c12_bst_1", 12, "Business Studies", "व्यवसाय अध्ययन", "Business Studies Part – I", "व्यवसाय अध्ययन भाग – I", "lebs1", 8, "en", "#1E40AF", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c12_bst_2", 12, "Business Studies", "व्यवसाय अध्ययन", "Business Studies Part – II", "व्यवसाय अध्ययन भाग – II", "lebs2", 3, "en", "#1D4ED8", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c12_bst_hi", 12, "Business Studies", "व्यवसाय अध्ययन", "Vyavsay Adhyayan – Class 12", "व्यवसाय अध्ययन भाग I व II (हिन्दी)", "", 0, "hi", "#1E40AF", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.EPATHSHALA, false),
        // Humanities
        NcertBook("c12_eco_micro", 12, "Economics", "अर्थशास्त्र", "Introductory Microeconomics", "व्यष्टि अर्थशास्त्र एक परिचय", "leec2", 5, "en", "#0F766E", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c12_eco_macro", 12, "Economics", "अर्थशास्त्र", "Introductory Macroeconomics", "समष्टि अर्थशास्त्र एक परिचय", "leec1", 6, "en", "#0D9488", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c12_eco_hi", 12, "Economics", "अर्थशास्त्र", "Arthashastra – Class 12 (Hindi)", "व्यष्टि एवं समष्टि अर्थशास्त्र (हिन्दी)", "", 0, "hi", "#0F766E", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.EPATHSHALA, false),
        NcertBook("c12_his_1", 12, "History", "इतिहास", "Themes in Indian History – I", "भारतीय इतिहास के कुछ विषय – I", "lehs1", 4, "en", "#92400E", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c12_his_2", 12, "History", "इतिहास", "Themes in Indian History – II", "भारतीय इतिहास के कुछ विषय – II", "lehs2", 4, "en", "#B45309", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c12_his_3", 12, "History", "इतिहास", "Themes in Indian History – III", "भारतीय इतिहास के कुछ विषय – III", "lehs3", 4, "en", "#D97706", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c12_his_hi", 12, "History", "इतिहास", "Bhartiya Itihas ke Kuchh Vishay (Hindi)", "भारतीय इतिहास के कुछ विषय (हिन्दी)", "", 0, "hi", "#92400E", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.EPATHSHALA, false),
        NcertBook("c12_geo_1", 12, "Geography", "भूगोल", "Fundamentals of Human Geography", "मानव भूगोल के मूल सिद्धांत", "legy1", 8, "en", "#B45309", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c12_geo_2", 12, "Geography", "भूगोल", "India: People and Economy", "भारत: लोग और अर्थव्यवस्था", "legy2", 9, "en", "#D97706", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c12_geo_hi", 12, "Geography", "भूगोल", "Bhugol – Class 12 (Hindi)", "भूगोल – कक्षा 12 (हिन्दी)", "", 0, "hi", "#B45309", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.EPATHSHALA, false),
        NcertBook("c12_pol_1", 12, "Political Science", "राजनीति विज्ञान", "Contemporary World Politics", "समकालीन विश्व राजनीति", "leps1", 7, "en", "#4338CA", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c12_pol_2", 12, "Political Science", "राजनीति विज्ञान", "Politics in India Since Independence", "स्वतंत्र भारत में राजनीति", "leps2", 8, "en", "#4F46E5", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c12_pol_hi", 12, "Political Science", "राजनीति विज्ञान", "Rajniti Vigyan – Class 12 (Hindi)", "राजनीति विज्ञान (हिन्दी)", "", 0, "hi", "#4338CA", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.EPATHSHALA, false),
        NcertBook("c12_soc_1", 12, "Sociology", "समाजशास्त्र", "Indian Society", "भारतीय समाज", "lesy1", 6, "en", "#7E22CE", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c12_soc_2", 12, "Sociology", "समाजशास्त्र", "Social Change & Development in India", "भारत में सामाजिक परिवर्तन एवं विकास", "lesy2", 8, "en", "#9333EA", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c12_soc_hi", 12, "Sociology", "समाजशास्त्र", "Samajshastra – Class 12 (Hindi)", "समाजशास्त्र – कक्षा 12 (हिन्दी)", "", 0, "hi", "#7E22CE", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.CURRENTLY_UNAVAILABLE, OfficialPortal.EPATHSHALA, false),
        NcertBook("c12_psy_en", 12, "Psychology", "मनोविज्ञान", "Psychology – Class 12", "मनोविज्ञान – कक्षा 12 (अंग्रेज़ी)", "lepy1", 7, "en", "#BE185D", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.DIRECT_PDF),
        NcertBook("c12_psy_hi", 12, "Psychology", "मनोविज्ञान", "Manovigyan – Class 12 (Hindi)", "मनोविज्ञान – कक्षा 12 (हिन्दी)", "", 0, "hi", "#BE185D", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.CURRENTLY_UNAVAILABLE, OfficialPortal.EPATHSHALA, false),
        NcertBook("c12_eng", 12, "English", "अंग्रेज़ी", "Flamingo & Vistas", "फ्लेमिंगो एवं विस्टास", "", 0, "both", "#0369A1", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false),
        NcertBook("c12_hin", 12, "Hindi", "हिन्दी", "Aroh Bhag – 2 & Vitan Bhag – 2", "आरोह भाग – 2 एवं वितान भाग – 2", "", 0, "both", "#BE185D", RAT_SESSION_EN, RAT_SESSION_HI, BookAvailability.OFFICIAL_PORTAL, OfficialPortal.NCERT, false),
    )

    val allBooks: List<NcertBook>
        get() = allBooksInternal

    fun booksFor(classLevel: Int, language: CourseLanguage): List<NcertBook> =
        allBooksInternal.filter { it.classLevel == classLevel && it.supportsLanguage(language) }

    fun subjectsFor(classLevel: Int, language: CourseLanguage): List<Pair<String, String>> =
        booksFor(classLevel, language)
            .distinctBy { it.subject }
            .map { it.subject to it.subjectHi }

    fun subjectsAcrossAll(language: CourseLanguage): List<Pair<String, String>> =
        allBooksInternal
            .filter { it.supportsLanguage(language) }
            .distinctBy { it.subject }
            .map { it.subject to it.subjectHi }

    fun searchBooks(
        classLevel: Int?, // null = all classes 1..12
        language: CourseLanguage,
        subjectFilter: String?, // null = all subjects
        query: String,
        bookmarkedOnly: Boolean = false,
        bookmarkedIds: Set<String> = emptySet(),
    ): List<NcertBook> {
        val trimmed = query.trim().lowercase()
        return allBooksInternal.filter { book ->
            if (classLevel != null && book.classLevel != classLevel) return@filter false
            if (!book.supportsLanguage(language)) return@filter false
            if (!subjectFilter.isNullOrBlank() && book.subject != subjectFilter) return@filter false
            if (bookmarkedOnly && book.id !in bookmarkedIds) return@filter false
            if (trimmed.isBlank()) return@filter true

            val matchesBook = book.title.lowercase().contains(trimmed) ||
                book.titleHi.lowercase().contains(trimmed) ||
                book.subject.lowercase().contains(trimmed) ||
                book.subjectHi.lowercase().contains(trimmed) ||
                book.bookCode.lowercase().contains(trimmed) ||
                "class ${book.classLevel}".contains(trimmed)

            if (matchesBook) return@filter true

            // Match verified chapter names stored on the book OR inside NcertChapterContent
            val matchesBookChapters = book.chapterNamesEn.any { it.lowercase().contains(trimmed) } ||
                book.chapterNamesHi.any { it.lowercase().contains(trimmed) }
            if (matchesBookChapters) return@filter true

            NcertChapterContent.chaptersFor(book).any { ch ->
                ch.titleEn.lowercase().contains(trimmed) ||
                    ch.titleHi.lowercase().contains(trimmed)
            }
        }
    }

    fun findById(id: String): NcertBook? =
        allBooksInternal.firstOrNull { it.id == id }

    fun isAllowedNcertUrl(url: String): Boolean = try {
        val uri = Uri.parse(url)
        val scheme = uri.scheme?.lowercase()
        val host = uri.host?.lowercase() ?: return false
        scheme == "https" && ALLOWED_HOSTS.any { allowed ->
            host == allowed || host.endsWith(".$allowed")
        }
    } catch (_: Exception) {
        false
    }

    enum class LinkPreflightResult {
        VERIFIED_LIVE,
        CERT_DATE_ERROR,
        UNREACHABLE,
    }

    /**
     * Strict TLS pre-flight check for official NCERT/ePathshala/DIKSHA HTTPS URLs.
     * Distinguishes certificate validity/date failures (e.g. emulator clock mismatch,
     * Chromium net_error -201) from network reachability issues without ever bypassing TLS.
     */
    suspend fun preflightOfficialUrl(url: String): LinkPreflightResult = withContext(Dispatchers.IO) {
        if (!isAllowedNcertUrl(url)) return@withContext LinkPreflightResult.UNREACHABLE
        var currentUrl = url
        var redirects = 0
        var conn: HttpURLConnection? = null
        try {
            while (true) {
                if (!isAllowedNcertUrl(currentUrl)) return@withContext LinkPreflightResult.UNREACHABLE
                val nextConn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "HEAD"
                    connectTimeout = 6_000
                    readTimeout = 6_000
                    instanceFollowRedirects = false
                    setRequestProperty("User-Agent", "Mozilla/5.0 EduSphere Android")
                }
                conn = nextConn
                val code = nextConn.responseCode
                if (code in 300..399) {
                    val loc = nextConn.getHeaderField("Location")
                    nextConn.disconnect()
                    conn = null
                    if (loc.isNullOrBlank() || redirects >= 4) {
                        return@withContext LinkPreflightResult.UNREACHABLE
                    }
                    currentUrl = URL(URL(currentUrl), loc).toString()
                    redirects++
                    continue
                }
                return@withContext if (code in 200..299 || code == 405 || code == 403) {
                    // 405/403 on HEAD still proves TLS handshake succeeded and server is reachable
                    LinkPreflightResult.VERIFIED_LIVE
                } else {
                    LinkPreflightResult.UNREACHABLE
                }
            }
        } catch (e: Exception) {
            return@withContext if (isCertDateOrTlsError(e)) {
                LinkPreflightResult.CERT_DATE_ERROR
            } else {
                LinkPreflightResult.UNREACHABLE
            }
        } finally {
            conn?.disconnect()
        }
        LinkPreflightResult.UNREACHABLE
    }

    private fun isCertDateOrTlsError(error: Throwable): Boolean {
        var curr: Throwable? = error
        var depth = 0
        while (curr != null && depth < 8) {
            val name = curr.javaClass.simpleName
            val msg = curr.message?.lowercase().orEmpty()
            if (curr is java.security.cert.CertificateExpiredException ||
                curr is java.security.cert.CertificateNotYetValidException ||
                name.contains("CertPathValidator") ||
                msg.contains("validity") ||
                msg.contains("expired") ||
                msg.contains("not yet valid")
            ) {
                return true
            }
            curr = curr.cause
            depth++
        }
        return false
    }

    /**
     * Checks live HTTPS reachability of an official NCERT/ePathshala/DIKSHA link without bypassing TLS.
     * Returns true only when an allowlisted HTTPS server completes TLS handshake and responds cleanly.
     */
    suspend fun checkOfficialLinkReachable(url: String): Boolean =
        preflightOfficialUrl(url) == LinkPreflightResult.VERIFIED_LIVE
}
