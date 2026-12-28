package com.example.core

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.Chapter
import com.example.data.ContentStatus
import com.example.data.QuizType

enum class CourseLanguage(
    val code: String,
    val nativeLabel: String,
    val shortLabel: String,
) {
    ENGLISH("en", "English", "EN"),
    HINDI("hi", "हिन्दी", "हिं");

    companion object {
        fun fromMedium(medium: String?): CourseLanguage = when (medium?.trim()?.lowercase()) {
            "hindi", "bilingual", "हिन्दी", "hi" -> HINDI
            else -> ENGLISH
        }

        fun fromCode(code: String?): CourseLanguage =
            if (code == "hi") HINDI else ENGLISH
    }
}

data class VisualExample(
    @param:DrawableRes val drawableRes: Int,
    val figureLabel: String,
    val title: String,
    val caption: String,
)

data class EduStrings(
    // Navigation
    val navHome: String,
    val navChapters: String,
    val navPractice: String,
    val navTutor: String,
    val navProfile: String,
    // Common
    val switchLabel: String,
    val back: String,
    val viewAll: String,
    val all: String,
    val classPrefix: String,
    val completed: String,
    val done: String,
    val officialSyllabus: String,
    val samplePractice: String,
    val saveChanges: String,
    val studyMedium: String,
    // Home
    val goodMorning: String,
    val goodAfternoon: String,
    val goodEvening: String,
    val studentFallback: String,
    val heroTitle: String,
    val heroSubtitle: String,
    val continueBtn: String,
    val dailyGoal: String,
    val quizAvg: String,
    val subjectsLabel: String,
    val chaptersLabel: String,
    val quickEbooks: String,
    val quickTutor: String,
    val quickMockTests: String,
    val continueLearning: String,
    val featuredVisualTitle: String,
    val openEbook: String,
    val yourSubjects: String,
    val upcomingTests: String,
    val allTests: String,
    val recentActivity: String,
    val emptyActivityHint: String,
    val chapterCountSuffix: String,
    val qsLabel: String,
    val minLabel: String,
    // Learn / E-Book Chapters
    val ebookLibraryTitle: String,
    val tabSubjects: String,
    val tabAllChapters: String,
    val searchSubjectsHint: String,
    val searchChaptersHint: String,
    val boardShelfNote: String,
    val syllabusScope: String,
    val chapterShort: String,
    val readEbook: String,
    val readTimeSuffix: String,
    val readerTabBook: String,
    val readerTabExamples: String,
    val readerTabRevision: String,
    val chapterSummary: String,
    val visualExampleHeading: String,
    val topicsCovered: String,
    val definitionsFormulas: String,
    val detailedNotes: String,
    val solvedExamples: String,
    val importantQuestions: String,
    val quickRevision: String,
    val practiceQuizPrefix: String,
    val officialPdfHeading: String,
    val openOfficialResource: String,
    val noPdfAttached: String,
    val askTutorTitle: String,
    val askTutorSubtitle: String,
    val markComplete: String,
    val chapterCompleted: String,
    val prevChapter: String,
    val nextChapter: String,
    val noChaptersFound: String,
    // Practice
    val quizzesTitle: String,
    val quizzesSubtitle: String,
    val noQuizzesCategory: String,
    val startNow: String,
    val recentScores: String,
    // Profile
    val editLabel: String,
    val courseLanguageTitle: String,
    val courseLanguageSubtitle: String,
    val appearanceTitle: String,
    val themeSystem: String,
    val themeLight: String,
    val themeDark: String,
    val learningProgress: String,
    val totalMinutes: String,
    val savedBookmarks: String,
    val emptyBookmarks: String,
    val adminPanelTitle: String,
    val adminPanelSubtitle: String,
    val signOut: String,
    val childSafeNote: String,
    // Board Sheet
    val switchBoardClassTitle: String,
    val educationBoardLabel: String,
    val selectClassLabel: String,
    val exploreClassPrefix: String,
)

fun eduStringsFor(lang: CourseLanguage): EduStrings = when (lang) {
    CourseLanguage.ENGLISH -> EduStrings(
        navHome = "Home",
        navChapters = "Books",
        navPractice = "Practice",
        navTutor = "Doubt",
        navProfile = "Profile",
        switchLabel = "Switch",
        back = "Back",
        viewAll = "View all",
        all = "All",
        classPrefix = "Class",
        completed = "Completed",
        done = "done",
        officialSyllabus = "Official Syllabus",
        samplePractice = "Sample Practice",
        saveChanges = "Save Changes",
        studyMedium = "Course Language",
        goodMorning = "Good morning",
        goodAfternoon = "Good afternoon",
        goodEvening = "Good evening",
        studentFallback = "Student",
        heroTitle = "Ready to read & learn today?",
        heroSubtitle = "Visual E-Book chapters tailored to your board.",
        continueBtn = "Read Now",
        dailyGoal = "Daily Study Goal",
        quizAvg = "Quiz Avg",
        subjectsLabel = "Subjects",
        chaptersLabel = "Chapters",
        quickEbooks = "NCERT Books",
        quickTutor = "Scan Doubt",
        quickMockTests = "Mock Tests",
        continueLearning = "Continue Reading",
        featuredVisualTitle = "Visual Chapter Picks",
        openEbook = "Open E-Book",
        yourSubjects = "Your Subjects",
        upcomingTests = "Upcoming Tests & Quizzes",
        allTests = "All tests",
        recentActivity = "Recent Activity",
        emptyActivityHint = "Read a chapter, take a quiz, or chat with the AI Tutor to see your learning history here.",
        chapterCountSuffix = "chapters",
        qsLabel = "Qs",
        minLabel = "min",
        ebookLibraryTitle = "E-Book & Chapters",
        tabSubjects = "Subjects",
        tabAllChapters = "All Chapters",
        searchSubjectsHint = "Search subjects or streams…",
        searchChaptersHint = "Search chapters or topics…",
        boardShelfNote = "Official board-aligned E-Book shelf with visual examples",
        syllabusScope = "Syllabus Scope",
        chapterShort = "Ch",
        readEbook = "Read",
        readTimeSuffix = "min read",
        readerTabBook = "E-Book",
        readerTabExamples = "Examples",
        readerTabRevision = "Revision & PDF",
        chapterSummary = "Chapter Overview",
        visualExampleHeading = "Visual Concept Diagram",
        topicsCovered = "Topics in this Chapter",
        definitionsFormulas = "Key Definitions & Formulas",
        detailedNotes = "E-Book Study Notes",
        solvedExamples = "Solved Examples",
        importantQuestions = "Important Practice Questions",
        quickRevision = "Quick Revision Box",
        practiceQuizPrefix = "Practice Quiz",
        officialPdfHeading = "Official Board Textbook Resource",
        openOfficialResource = "Open Official Textbook Portal",
        noPdfAttached = "No external PDF attached yet.",
        askTutorTitle = "Still have a doubt?",
        askTutorSubtitle = "Ask AI Tutor in Hindi or English for step-by-step help",
        markComplete = "Mark Done",
        chapterCompleted = "Completed",
        prevChapter = "Prev",
        nextChapter = "Next",
        noChaptersFound = "No matching chapters found. Try another subject or clear search.",
        quizzesTitle = "Quizzes & Mock Tests",
        quizzesSubtitle = "Timed exams with instant explanations",
        noQuizzesCategory = "No quizzes in this category yet.",
        startNow = "Start",
        recentScores = "Recent Quiz Attempts",
        editLabel = "Edit",
        courseLanguageTitle = "Course Language / माध्यम",
        courseLanguageSubtitle = "Switch subjects, E-Book chapters, and quizzes anytime",
        appearanceTitle = "Appearance",
        themeSystem = "System",
        themeLight = "Light",
        themeDark = "Dark",
        learningProgress = "Your Study Progress",
        totalMinutes = "Study Mins",
        savedBookmarks = "Saved Chapters",
        emptyBookmarks = "Tap the bookmark icon on any chapter to save it for quick revision.",
        adminPanelTitle = "Admin Panel",
        adminPanelSubtitle = "Manage boards, subjects, chapters & quizzes",
        signOut = "Sign Out",
        childSafeNote = "Safe for students • Progress is private to your account",
        switchBoardClassTitle = "Switch Board & Class",
        educationBoardLabel = "Education Board",
        selectClassLabel = "Select Class (1–12)",
        exploreClassPrefix = "Explore Class",
    )

    CourseLanguage.HINDI -> EduStrings(
        navHome = "होम",
        navChapters = "पुस्तकें",
        navPractice = "अभ्यास",
        navTutor = "डाउट",
        navProfile = "प्रोफ़ाइल",
        switchLabel = "बदलें",
        back = "वापस",
        viewAll = "सभी देखें",
        all = "सभी",
        classPrefix = "कक्षा",
        completed = "पूर्ण",
        done = "पूर्ण",
        officialSyllabus = "आधिकारिक पाठ्यक्रम",
        samplePractice = "अभ्यास सामग्री",
        saveChanges = "बदलाव सहेजें",
        studyMedium = "पढ़ाई की भाषा",
        goodMorning = "सुप्रभात",
        goodAfternoon = "शुभ दोपहर",
        goodEvening = "शुभ संध्या",
        studentFallback = "विद्यार्थी",
        heroTitle = "आज क्या पढ़ना चाहेंगे?",
        heroSubtitle = "आपके बोर्ड के अनुसार चित्र सहित ई-बुक अध्याय।",
        continueBtn = "अभी पढ़ें",
        dailyGoal = "दैनिक अध्ययन लक्ष्य",
        quizAvg = "क्विज़ औसत",
        subjectsLabel = "विषय",
        chaptersLabel = "अध्याय",
        quickEbooks = "NCERT पुस्तकें",
        quickTutor = "डाउट स्कैन",
        quickMockTests = "मॉक टेस्ट",
        continueLearning = "पढ़ना जारी रखें",
        featuredVisualTitle = "चित्र सहित प्रमुख अध्याय",
        openEbook = "ई-बुक खोलें",
        yourSubjects = "आपके विषय",
        upcomingTests = "आगामी टेस्ट व क्विज़",
        allTests = "सभी टेस्ट",
        recentActivity = "हाल की गतिविधि",
        emptyActivityHint = "कोई अध्याय पढ़ें, क्विज़ दें या AI शिक्षक से प्रश्न पूछें ताकि आपकी प्रगति यहाँ दिखे।",
        chapterCountSuffix = "अध्याय",
        qsLabel = "प्रश्न",
        minLabel = "मिनट",
        ebookLibraryTitle = "ई-बुक और अध्याय",
        tabSubjects = "विषय",
        tabAllChapters = "सभी अध्याय",
        searchSubjectsHint = "विषय या वर्ग खोजें…",
        searchChaptersHint = "अध्याय या विषय-वस्तु खोजें…",
        boardShelfNote = "आपके मूल बोर्ड के अनुसार चित्र सहित ई-बुक लाइब्रेरी",
        syllabusScope = "पाठ्यक्रम का दायरा",
        chapterShort = "अध्याय",
        readEbook = "पढ़ें",
        readTimeSuffix = "मिनट पठन",
        readerTabBook = "ई-बुक पाठ",
        readerTabExamples = "उदाहरण",
        readerTabRevision = "रिवीज़न व PDF",
        chapterSummary = "अध्याय का परिचय",
        visualExampleHeading = "चित्र सहित मुख्य उदाहरण",
        topicsCovered = "इस अध्याय के मुख्य बिंदु",
        definitionsFormulas = "मुख्य परिभाषाएँ व सूत्र",
        detailedNotes = "विस्तृत अध्ययन नोट्स",
        solvedExamples = "हल सहित उदाहरण",
        importantQuestions = "महत्वपूर्ण अभ्यास प्रश्न",
        quickRevision = "त्वरित पुनरावृत्ति (Revision)",
        practiceQuizPrefix = "अभ्यास क्विज़",
        officialPdfHeading = "आधिकारिक बोर्ड पाठ्यपुस्तक पोर्टल",
        openOfficialResource = "आधिकारिक पाठ्यपुस्तक खोलें",
        noPdfAttached = "अभी कोई बाहरी PDF जुड़ा नहीं है।",
        askTutorTitle = "कोई प्रश्न या शंका है?",
        askTutorSubtitle = "सरल हिन्दी या अंग्रेज़ी में AI शिक्षक से चरण-दर-चरण समझें",
        markComplete = "पूर्ण करें",
        chapterCompleted = "पूर्ण हुआ",
        prevChapter = "पिछला",
        nextChapter = "अगला",
        noChaptersFound = "कोई अध्याय नहीं मिला। कृपया दूसरा विषय चुनें या खोज बदलें।",
        quizzesTitle = "क्विज़ और मॉक टेस्ट",
        quizzesSubtitle = "समयबद्ध परीक्षा और तुरंत उत्तर व्याख्या",
        noQuizzesCategory = "इस श्रेणी में अभी कोई क्विज़ उपलब्ध नहीं है।",
        startNow = "शुरू करें",
        recentScores = "हाल के क्विज़ परिणाम",
        editLabel = "बदलें",
        courseLanguageTitle = "कोर्स भाषा (Course Language)",
        courseLanguageSubtitle = "विषय, ई-बुक अध्याय और क्विज़ कभी भी हिन्दी/अंग्रेज़ी में बदलें",
        appearanceTitle = "थीम (Appearance)",
        themeSystem = "सिस्टम",
        themeLight = "लाइट",
        themeDark = "डार्क",
        learningProgress = "आपकी अध्ययन प्रगति",
        totalMinutes = "अध्ययन मिनट",
        savedBookmarks = "सहेजे गए अध्याय",
        emptyBookmarks = "त्वरित रिवीज़न के लिए किसी भी अध्याय पर बुकमार्क दबाएँ।",
        adminPanelTitle = "एडमिन पैनल",
        adminPanelSubtitle = "बोर्ड, विषय, अध्याय और क्विज़ प्रबंधित करें",
        signOut = "लॉग आउट",
        childSafeNote = "विद्यार्थियों के लिए सुरक्षित • आपकी प्रगति केवल आपके खाते में रहती है",
        switchBoardClassTitle = "बोर्ड और कक्षा बदलें",
        educationBoardLabel = "शिक्षा बोर्ड",
        selectClassLabel = "कक्षा चुनें (1–12)",
        exploreClassPrefix = "कक्षा देखें:",
    )
}

fun contentStatusLabel(status: String, lang: CourseLanguage): String {
    val parsed = ContentStatus.fromRaw(status)
    return when (lang) {
        CourseLanguage.ENGLISH -> parsed.label
        CourseLanguage.HINDI -> if (parsed == ContentStatus.OFFICIAL_SYLLABUS) "आधिकारिक पाठ्यक्रम" else "अभ्यास सामग्री"
    }
}

fun quizTypeLabel(type: QuizType, lang: CourseLanguage): String = when (lang) {
    CourseLanguage.ENGLISH -> type.label
    CourseLanguage.HINDI -> when (type) {
        QuizType.CHAPTER_QUIZ -> "अध्याय क्विज़"
        QuizType.MOCK_TEST -> "मॉक टेस्ट"
        QuizType.PYQ -> "पिछले प्रश्न पत्र"
    }
}

fun visualExampleFor(chapter: Chapter, lang: CourseLanguage): VisualExample {
    val key = chapter.subjectId.lowercase()
    val titleLower = chapter.title.lowercase()
    val isHi = lang == CourseLanguage.HINDI
    return when {
        "biology" in key || "life process" in titleLower || "जैव" in chapter.title ||
            "cell" in titleLower || "plant" in titleLower || "कोशिका" in chapter.title ||
            "पौध" in chapter.title || "living" in titleLower || "physiology" in titleLower -> VisualExample(
            drawableRes = R.drawable.img_visual_biology,
            figureLabel = if (isHi) "चित्र ${chapter.chapterNumber}.1" else "Fig ${chapter.chapterNumber}.1",
            title = if (isHi) "प्रकाश संश्लेषण व जीवित कोशिका संरचना" else "Photosynthesis & Living Cell Structure",
            caption = if (isHi) {
                "बाईं ओर सूर्य के प्रकाश, जल और पत्तियों की सहायता से प्रकाश संश्लेषण; दाईं ओर केंद्रक व माइटोकॉन्ड्रिया सहित कोशिका का सरल चित्र।"
            } else {
                "Left: Photosynthesis using sunlight, water, and leaf chlorophyll. Right: Simplified living cell showing nucleus and mitochondria."
            }
        )
        "math" in key || "number" in titleLower || "polynomial" in titleLower ||
            "quadratic" in titleLower || "trigonomet" in titleLower || "triangle" in titleLower ||
            "संख्या" in chapter.title || "बहुपद" in chapter.title || "द्विघात" in chapter.title ||
            "त्रिकोण" in chapter.title || "algebra" in titleLower || "shape" in titleLower -> VisualExample(
            drawableRes = R.drawable.img_visual_math,
            figureLabel = if (isHi) "चित्र ${chapter.chapterNumber}.1" else "Fig ${chapter.chapterNumber}.1",
            title = if (isHi) "ज्यामितीय आकृतियाँ, समकोण त्रिभुज व परवलय ग्राफ" else "Geometry Shapes, Right Triangle & Parabola Graph",
            caption = if (isHi) {
                "समकोण त्रिभुज (ABC) से त्रिकोणमितीय अनुपात व पाइथागोरस प्रमेय, दाईं ओर द्विघात बहुपद का परवलय ग्राफ और नीचे प्रमुख बहुभुज आकृतियाँ।"
            } else {
                "Right triangle ABC illustrates trigonometric ratios & Pythagoras theorem; the teal curve shows a quadratic parabola; bottom row compares polygons."
            }
        )
        "science" in key && "social" !in key && "political" !in key && "computer" !in key ||
            "physics" in key || "chem" in key || "electric" in titleLower || "reaction" in titleLower ||
            "विद्युत" in chapter.title || "रासायनिक" in chapter.title || "motion" in titleLower ||
            "atom" in titleLower -> VisualExample(
            drawableRes = R.drawable.img_visual_science,
            figureLabel = if (isHi) "चित्र ${chapter.chapterNumber}.1" else "Fig ${chapter.chapterNumber}.1",
            title = if (isHi) "विद्युत परिपथ एवं रासायनिक अभिक्रिया मॉडल" else "Electric Circuit & Chemical Reaction Model",
            caption = if (isHi) {
                "बाईं ओर बैटरी, स्विच व बल्ब से जुड़ा सरल विद्युत परिपथ और धारा की दिशा; दाईं ओर अभिक्रियाशील फ्लास्क व परमाणु संरचना।"
            } else {
                "Left: Simple electric circuit loop with battery, switch, bulb & current direction arrows. Right: Chemical reaction flasks & atomic orbit model."
            }
        )
        "social" in key || "geo" in key || "evs" in key || "history" in key ||
            "political" in key || "gk" in key || "water" in titleLower || "जल" in chapter.title ||
            "पर्यावरण" in chapter.title || "भूगोल" in chapter.title || "climate" in titleLower -> VisualExample(
            drawableRes = R.drawable.img_visual_social,
            figureLabel = if (isHi) "चित्र ${chapter.chapterNumber}.1" else "Fig ${chapter.chapterNumber}.1",
            title = if (isHi) "प्राकृतिक जल चक्र और पर्यावरण संतुलन" else "Natural Water Cycle & Environment",
            caption = if (isHi) {
                "सूर्य की गर्मी से वाष्पीकरण, बादलों का बनना (संघनन), पर्वतों पर वर्षा और नदियों का पुनः सागर में मिलना।"
            } else {
                "Evaporation from ocean under sunlight, condensation into clouds, rainfall on mountains, and rivers flowing back to the sea."
            }
        )
        else -> VisualExample(
            drawableRes = R.drawable.img_hero_study,
            figureLabel = if (isHi) "चित्र ${chapter.chapterNumber}.1" else "Fig ${chapter.chapterNumber}.1",
            title = if (isHi) "सक्रिय अध्ययन व नोट्स बनाने का दृश्य उदाहरण" else "Active Study & Smart Note-Taking Visual",
            caption = if (isHi) {
                "मुख्य बिंदुओं को रेखांकित करें, अपने शब्दों में सारांश लिखें और नीचे दिए AI शिक्षक से सरल उदाहरण पूछें।"
            } else {
                "Highlight key ideas, write short summaries in your own words, and ask the AI Tutor for extra practice examples below."
            }
        )
    }
}
