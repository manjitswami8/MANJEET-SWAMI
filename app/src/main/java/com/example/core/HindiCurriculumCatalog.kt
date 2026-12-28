package com.example.core

import com.example.data.Chapter
import com.example.data.EducationBoard
import com.example.data.Quiz
import com.example.data.QuizQuestion
import com.example.data.Subject

/**
 * Provides clear, student-friendly Hindi (Devanagari) translations for official
 * Indian K-12 boards, subjects, chapters, formulas, solved examples, and starter quizzes.
 */
object HindiCurriculumCatalog {

    private val DEVANAGARI_REGEX = Regex("[\\u0900-\\u097F]")

    private fun hasDevanagari(text: String): Boolean = DEVANAGARI_REGEX.containsMatchIn(text)

    fun boardName(board: EducationBoard, lang: CourseLanguage): String =
        if (lang == CourseLanguage.ENGLISH) board.name
        else when (board.id) {
            "cbse" -> "CBSE (केंद्रीय बोर्ड)"
            "icse" -> "ICSE / ISC बोर्ड"
            "rbse" -> "RBSE (राजस्थान बोर्ड)"
            "up_board" -> "UP बोर्ड (UPMSP)"
            "state_other" -> "अन्य राज्य बोर्ड"
            else -> board.name
        }

    fun boardCode(board: EducationBoard?, lang: CourseLanguage): String {
        if (board == null) return if (lang == CourseLanguage.HINDI) "CBSE" else "CBSE"
        return if (lang == CourseLanguage.HINDI && board.id == "state_other") "राज्य" else board.code
    }

    fun subjectKeyFrom(subject: Subject): String =
        subject.id.substringAfter("_c${subject.classLevel}_", missingDelimiterValue = subject.name.lowercase())

    fun subjectName(subject: Subject, lang: CourseLanguage): String {
        if (lang == CourseLanguage.ENGLISH || hasDevanagari(subject.name)) return subject.name
        val key = subjectKeyFrom(subject)
        return when (key) {
            "math" -> "गणित"
            "science" -> "विज्ञान"
            "social_science" -> "सामाजिक विज्ञान"
            "english" -> "अंग्रेज़ी"
            "hindi" -> "हिन्दी"
            "sanskrit" -> "संस्कृत"
            "evs" -> "पर्यावरण अध्ययन (EVS)"
            "gk" -> "सामान्य ज्ञान"
            "computer_basics" -> "कंप्यूटर बेसिक्स"
            "computer_science" -> "कंप्यूटर विज्ञान"
            "it" -> "सूचना प्रौद्योगिकी (IT)"
            "physics" -> "भौतिक विज्ञान"
            "chemistry" -> "रसायन विज्ञान"
            "biology" -> "जीव विज्ञान"
            "accountancy" -> "लेखाशास्त्र"
            "economics" -> "अर्थशास्त्र"
            "business_studies" -> "व्यवसाय अध्ययन"
            "history" -> "इतिहास"
            "geography" -> "भूगोल"
            "political_science" -> "राजनीति विज्ञान"
            else -> subject.name
        }
    }

    fun streamName(stream: String, lang: CourseLanguage): String {
        if (lang == CourseLanguage.ENGLISH) return stream
        return when (stream.lowercase()) {
            "primary" -> "प्राथमिक"
            "middle" -> "उच्च प्राथमिक"
            "secondary" -> "हाई स्कूल"
            "science" -> "विज्ञान वर्ग"
            "commerce" -> "वाणिज्य वर्ग"
            "arts" -> "कला वर्ग"
            "core" -> "मुख्य विषय"
            else -> stream
        }
    }

    fun syllabusNote(subject: Subject, lang: CourseLanguage): String {
        if (lang == CourseLanguage.ENGLISH || hasDevanagari(subject.syllabusNote)) return subject.syllabusNote
        return when (subjectKeyFrom(subject)) {
            "math" -> if (subject.classLevel <= 5) {
                "संख्याएँ, स्थानीय मान, जोड़-घटाव, आकृतियाँ, मापन और पैटर्न (NCERT आधारित)।"
            } else if (subject.classLevel <= 8) {
                "पूर्णांक, भिन्न, बीजगणित, ज्यामिति, क्षेत्रमिति एवं आँकड़ों का प्रबंधन।"
            } else if (subject.classLevel <= 10) {
                "वास्तविक संख्याएँ, बहुपद, द्विघात समीकरण, त्रिकोणमिति, ज्यामिति, सांख्यिकी व प्रायिकता।"
            } else {
                "समुच्चय, फलन, आव्यूह, अवकलन-समाकलन, सदिश, 3D ज्यामिति व प्रायिकता।"
            }
            "science" -> if (subject.classLevel <= 8) {
                "प्रयोग और अवलोकन द्वारा भौतिक, रसायन एवं जीव विज्ञान की मूल अवधारणाएँ।"
            } else {
                "रासायनिक अभिक्रियाएँ, अम्ल-क्षार, जैव प्रक्रम, विद्युत, प्रकाशिकी एवं पर्यावरण।"
            }
            "social_science" -> "इतिहास, भूगोल, नागरिक शास्त्र (लोकतांत्रिक राजनीति) और अर्थशास्त्र।"
            "english" -> "पठन बोध (Reading), गद्य-पद्य साहित्य, व्याकरण और रचनात्मक लेखन।"
            "hindi" -> "गद्य खंड, काव्य खंड, हिन्दी व्याकरण एवं रचनात्मक/पत्र लेखन।"
            "sanskrit" -> "वर्णमाला, संधि, शब्द रूप, धातु रूप, श्लोक अनुवाद व सरल व्याकरण।"
            "evs" -> "परिवार, पेड़-पौधे, जीव-जंतु, जल, वायु, आवास और हमारा पर्यावरण।"
            "gk" -> "भारत, विज्ञान के चमत्कार, प्रकृति, खेल और विश्व विरासत।"
            "computer_basics" -> "कंप्यूटर के भाग, कीबोर्ड कौशल, सुरक्षित उपयोग व डिजिटल समझ।"
            "computer_science" -> "एल्गोरिथ्म, फ्लोचार्ट, प्रोग्रामिंग (Python), डेटाबेस (SQL) एवं इंटरनेट सुरक्षा।"
            "it" -> "डिजिटल दस्तावेज़, स्प्रेडशीट, डेटाबेस मूल बातें, वेब एप्लिकेशन एवं साइबर सुरक्षा।"
            "physics" -> "यांत्रिकी, गति के नियम, स्थिर वैद्युतिकी, चुंबकत्व, प्रकाशिकी व आधुनिक भौतिकी।"
            "chemistry" -> "भौतिक, अकार्बनिक एवं कार्बनिक रसायन — परमाणु संरचना, बंधन व अभिक्रियाएँ।"
            "biology" -> "कोशिका विज्ञान, पादप व मानव शरीर क्रिया विज्ञान, आनुवंशिकी और पारिस्थितिकी।"
            "accountancy" -> "लेखांकन सिद्धांत, जर्नल, खाता बही, वित्तीय विवरण एवं साझेदारी/कंपनी खाते।"
            "economics" -> "व्यष्टि व समष्टि अर्थशास्त्र, सांख्यिकी और भारतीय आर्थिक विकास।"
            "business_studies" -> "प्रबंधन के सिद्धांत, व्यावसायिक वातावरण, विपणन और वित्तीय प्रबंधन।"
            "history" -> "प्राचीन, मध्यकालीन व आधुनिक भारतीय इतिहास तथा विश्व इतिहास के मुख्य विषय।"
            "geography" -> "भौतिक भूगोल, भारत का प्राकृतिक पर्यावरण, मानव भूगोल एवं मानचित्र कौशल।"
            "political_science" -> "भारतीय संविधान, लोकतंत्र, अधिकार, संसद और समकालीन विश्व राजनीति।"
            else -> subject.syllabusNote
        }
    }

    private val chapterTitleHiMap = mapOf(
        // Primary Math
        "Numbers & Place Value" to "संख्याएँ एवं स्थानीय मान",
        "Addition & Subtraction" to "जोड़ एवं घटाव",
        "Shapes & Patterns" to "आकृतियाँ और पैटर्न",
        "Measurement & Time" to "मापन एवं समय",
        // Middle Math
        "Integers & Rational Numbers" to "पूर्णांक एवं परिमेय संख्याएँ",
        "Algebraic Expressions" to "बीजीय व्यंजक",
        "Lines, Angles & Triangles" to "रेखाएँ, कोण एवं त्रिभुज",
        "Data Handling" to "आँकड़ों का प्रबंधन",
        // Secondary Math
        "Real Numbers" to "वास्तविक संख्याएँ",
        "Polynomials" to "बहुपद",
        "Quadratic Equations" to "द्विघात समीकरण",
        "Introduction to Trigonometry" to "त्रिकोणमिति का परिचय",
        "Triangles & Trigonometry" to "त्रिभुज और त्रिकोणमिति",
        // Senior Math
        "Sets, Relations & Functions" to "समुच्चय, संबंध एवं फलन",
        "Matrices & Determinants" to "आव्यूह एवं सारणिक",
        "Differential & Integral Calculus" to "अवकलन एवं समाकलन",
        "Vectors & Probability" to "सदिश एवं प्रायिकता",
        // Science / Physics / Chemistry / Biology
        "Chemical Reactions and Equations" to "रासायनिक अभिक्रियाएँ एवं समीकरण",
        "Electricity" to "विद्युत",
        "Life Processes" to "जैव प्रक्रम",
        "Matter & Chemical Changes" to "पदार्थ एवं रासायनिक परिवर्तन",
        "Force, Motion & Energy" to "बल, गति एवं ऊर्जा",
        "Living Systems & Health" to "सजीव तंत्र एवं स्वास्थ्य",
        "Light, Sound & Environment" to "प्रकाश, ध्वनि एवं पर्यावरण",
        "Units, Dimensions & Kinematics" to "मात्रक, विमाएँ एवं गतिकी",
        "Laws of Motion & Work-Energy" to "गति के नियम एवं कार्य-ऊर्जा",
        "Electrostatics & Current Electricity" to "स्थिर वैद्युतिकी एवं धारा विद्युत",
        "Optics & Modern Physics" to "प्रकाशिकी एवं आधुनिक भौतिकी",
        "Atomic Structure & Periodic Trends" to "परमाणु संरचना एवं आवर्त प्रवृत्तियाँ",
        "Chemical Bonding & Thermodynamics" to "रासायनिक आबंधन एवं ऊष्मागतिकी",
        "Equilibrium & Electrochemistry" to "साम्यावस्था एवं विद्युत रसायन",
        "Organic Chemistry Fundamentals" to "कार्बनिक रसायन की मूल बातें",
        "Cell Structure & Biomolecules" to "कोशिका संरचना एवं जैव अणु",
        "Plant & Human Physiology" to "पादप एवं मानव कार्यिकी",
        "Genetics & Evolution" to "आनुवंशिकी एवं विकास",
        "Biotechnology & Ecology" to "जैव प्रौद्योगिकी एवं पारिस्थितिकी",
        // SST / Humanities / Commerce / Languages / CS
        "History: Heritage & Modern India" to "इतिहास: विरासत व आधुनिक भारत",
        "Geography: Resources & Climate" to "भूगोल: संसाधन एवं जलवायु",
        "Civics: Democracy & Constitution" to "नागरिक शास्त्र: लोकतंत्र व संविधान",
        "Economics: Development Basics" to "अर्थशास्त्र: विकास की मूल बातें",
        "Reading Comprehension" to "पठन बोध (गद्यांश)",
        "Core Prose & Poetry" to "गद्य एवं पद्य साहित्य",
        "Grammar & Usage" to "व्याकरण एवं प्रयोग",
        "Formal & Creative Writing" to "औपचारिक व रचनात्मक लेखन",
        "My Family & Community" to "मेरा परिवार और समुदाय",
        "Plants & Animals Around Us" to "हमारे आस-पास के पौधे और जानवर",
        "Water, Air & Clean Earth" to "जल, वायु और स्वच्छ पृथ्वी",
        "Food, Shelter & Travel" to "भोजन, आवास और यात्रा",
        "Incredible India" to "अतुल्य भारत",
        "Science & Space Wonders" to "विज्ञान और अंतरिक्ष के चमत्कार",
        "Nature & Wildlife" to "प्रकृति और वन्यजीव",
        "Sports & World Heritage" to "खेल और विश्व विरासत",
        "Computer Fundamentals & Hardware" to "कंप्यूटर मूल बातें एवं हार्डवेयर",
        "Logic, Algorithms & Programming" to "तर्क, एल्गोरिथ्म और प्रोग्रामिंग",
        "Spreadsheets & Databases" to "स्प्रेडशीट एवं डेटाबेस",
        "Internet Safety & Digital Ethics" to "इंटरनेट सुरक्षा एवं डिजिटल नैतिकता",
        "Accounting Principles & Journal" to "लेखांकन सिद्धांत एवं जर्नल",
        "Ledger & Trial Balance" to "खाता बही एवं तलपट",
        "Financial Statements" to "वित्तीय विवरण",
        "Partnership & Company Accounts" to "साझेदारी एवं कंपनी खाते",
        "Introduction & Consumer Choice" to "परिचय एवं उपभोक्ता व्यवहार",
        "Demand, Supply & Market Forms" to "माँग, पूर्ति एवं बाज़ार के रूप",
        "National Income & Banking" to "राष्ट्रीय आय एवं बैंकिंग",
        "Indian Economic Development" to "भारतीय आर्थिक विकास",
        "Nature & Principles of Management" to "प्रबंधन की प्रकृति एवं सिद्धांत",
        "Business Environment & Planning" to "व्यावसायिक वातावरण एवं नियोजन",
        "Marketing & Consumer Protection" to "विपणन एवं उपभोक्ता संरक्षण",
        "Financial Management" to "वित्तीय प्रबंधन",
        "Early Societies & Civilisations" to "प्रारंभिक समाज एवं सभ्यताएँ",
        "Medieval Empires & Culture" to "मध्यकालीन साम्राज्य एवं संस्कृति",
        "Colonialism & Freedom Movement" to "उपनिवेशवाद एवं स्वतंत्रता आंदोलन",
        "Contemporary World History" to "समकालीन विश्व इतिहास",
        "Geomorphology & Climate" to "भू-आकृति विज्ञान एवं जलवायु",
        "India: Physical Environment" to "भारत: भौतिक पर्यावरण",
        "Human Geography & Settlements" to "मानव भूगोल एवं बस्तियाँ",
        "Resources & Map Skills" to "संसाधन एवं मानचित्र कौशल",
        "Indian Constitution at Work" to "भारतीय संविधान: कार्यप्रणाली",
        "Rights, Equality & Justice" to "अधिकार, समानता एवं न्याय",
        "Parliament & Federalism" to "संसद एवं संघवाद",
        "Contemporary World Politics" to "समकालीन विश्व राजनीति",
        "Core Foundations" to "मूल अवधारणाएँ",
        "Key Concepts" to "प्रमुख सिद्धांत",
        "Applied Practice" to "व्यावहारिक अभ्यास",
        "Exam Revision" to "परीक्षा पुनरावृत्ति",
    )

    fun localizeChapter(
        chapter: Chapter,
        subjectNameHi: String,
        boardNameHi: String,
        lang: CourseLanguage,
    ): Chapter {
        if (lang == CourseLanguage.ENGLISH || hasDevanagari(chapter.title)) return chapter
        return when (chapter.title) {
            "Real Numbers" -> chapter.copy(
                title = "वास्तविक संख्याएँ",
                summary = "अंकगणित की आधारभूत प्रमेय, अभाज्य गुणनखंडन द्वारा HCF व LCM और अपरिमेय संख्याओं का सत्यापन।",
                topics = listOf(
                    "अभाज्य गुणनखंडन (Prime Factorisation)",
                    "अंकगणित की आधारभूत प्रमेय",
                    "HCF और LCM में संबंध",
                    "अपरिमेय संख्याओं (√2, √3, √5) का सिद्ध करना"
                ),
                definitionsAndFormulas = listOf(
                    "आधारभूत प्रमेय: प्रत्येक भाज्य संख्या को अभाज्य संख्याओं के एक अद्वितीय गुणनफल के रूप में लिखा जा सकता है।",
                    "HCF(a, b) × LCM(a, b) = a × b (दो धनात्मक पूर्णांकों a और b के लिए)",
                    "प्रमेय: यदि कोई अभाज्य संख्या p, a² को विभाजित करती है, तो p, a को भी विभाजित करेगी।"
                ),
                detailedNotes = "प्रत्येक भाज्य पूर्णांक अपने अभाज्य गुणनखंडों में अद्वितीय रूप से टूटता है।\n• HCF = उभयनिष्ठ अभाज्य गुणनखंडों की सबसे छोटी घात का गुणनफल।\n• LCM = सभी अभाज्य गुणनखंडों की सबसे बड़ी घात का गुणनफल।\n\n√2, √3 या √5 को अपरिमेय सिद्ध करने के लिए विरोधाभास विधि का उपयोग करें: मान लें √p = a/b जहाँ a और b सह-अभाज्य (coprime) पूर्णांक हैं (b ≠ 0)। दोनों पक्षों का वर्ग करने पर p·b² = a² मिलता है, जिससे पता चलता है कि p, a और b दोनों को विभाजित करता है — जो सह-अभाज्य मानने का विरोधाभास है।",
                solvedExamples = "उदाहरण 1: 26 और 91 का HCF और LCM ज्ञात करें।\n26 = 2 × 13\n91 = 7 × 13\nHCF = 13\nLCM = 2 × 7 × 13 = 182\nजाँच: HCF × LCM = 13 × 182 = 2366 = 26 × 91।\n\nउदाहरण 2: क्या 6ⁿ अंक 0 पर समाप्त हो सकता है?\nअंक 0 पर समाप्त होने के लिए गुणनखंड में 2 और 5 दोनों होने चाहिए। 6ⁿ = (2 × 3)ⁿ में केवल 2 और 3 हैं। अतः 6ⁿ कभी 0 पर समाप्त नहीं होगा।",
                importantQuestions = listOf(
                    "सिद्ध कीजिए कि √5 एक अपरिमेय संख्या है।",
                    "अभाज्य गुणनखंडन विधि से 12, 15 और 21 का HCF व LCM ज्ञात कीजिए।",
                    "व्याख्या कीजिए कि 7 × 11 × 13 + 13 एक भाज्य संख्या क्यों है।",
                    "यदि HCF(306, 657) = 9 हो, तो LCM(306, 657) ज्ञात कीजिए।"
                ),
                revisionNotes = "याद रखें: HCF × LCM = दोनों संख्याओं का गुणनफल केवल दो संख्याओं के लिए सत्य है (तीन संख्याओं के लिए नहीं)।",
                pdfTitle = "आधिकारिक NCERT / बोर्ड पाठ्यपुस्तक पोर्टल"
            )
            "Polynomials" -> chapter.copy(
                title = "बहुपद",
                summary = "बहुपद के शून्यकों का ज्यामितीय अर्थ तथा शून्यकों और गुणांकों के बीच संबंध।",
                topics = listOf("बहुपद की घात", "शून्यकों का ज्यामितीय अर्थ (ग्राफ)", "द्विघात बहुपद के शून्यक व गुणांक"),
                definitionsAndFormulas = listOf(
                    "द्विघात बहुपद: p(x) = ax² + bx + c (a ≠ 0)",
                    "शून्यकों का योग: α + β = −b / a",
                    "शून्यकों का गुणनफल: α · β = c / a",
                    "नया बहुपद बनाना: k[x² − (α + β)x + αβ]"
                ),
                detailedNotes = "रैखिक बहुपद का ग्राफ एक सीधी रेखा होता है और x-अक्ष को अधिक से अधिक 1 बार काटता है। द्विघात बहुपद का ग्राफ परवलय (Parabola) होता है जो x-अक्ष को अधिक से अधिक 2 बिंदुओं पर काटता है। ग्राफ x-अक्ष को जितनी बार काटता है, उतने ही वास्तविक शून्यक होते हैं।",
                solvedExamples = "उदाहरण: x² + 7x + 10 के शून्यक ज्ञात कीजिए।\nगुणनखंड: (x + 2)(x + 5) = 0 ⇒ x = −2, −5।\nशून्यकों का योग = −2 + (−5) = −7 = −b/a।\nगुणनफल = (−2) × (−5) = 10 = c/a।",
                importantQuestions = listOf(
                    "बहुपद 6x² − 3 − 7x के शून्यक ज्ञात करें और गुणांकों के साथ संबंध की जाँच करें।",
                    "एक द्विघात बहुपद ज्ञात कीजिए जिसके शून्यकों का योग ¼ और गुणनफल −1 है।"
                ),
                revisionNotes = "a, b और c का मान पढ़ने से पहले बहुपद को हमेशा ax² + bx + c के मानक क्रम में लिखें।",
                pdfTitle = "आधिकारिक NCERT कक्षा 10 गणित पोर्टल"
            )
            "Quadratic Equations" -> chapter.copy(
                title = "द्विघात समीकरण",
                summary = "मानक रूप, गुणनखंड विधि, द्विघाती सूत्र (श्रीधराचार्य) और विविक्तकर द्वारा मूलों की प्रकृति।",
                topics = listOf("द्विघात समीकरण का मानक रूप", "गुणनखंड विधि", "द्विघाती सूत्र", "मूलों की प्रकृति (विविक्तकर D)"),
                definitionsAndFormulas = listOf(
                    "मानक रूप: ax² + bx + c = 0 (a ≠ 0)",
                    "द्विघाती सूत्र: x = [−b ± √(b² − 4ac)] / 2a",
                    "विविक्तकर (Discriminant): D = b² − 4ac",
                    "D > 0: दो भिन्न वास्तविक मूल | D = 0: दो समान मूल | D < 0: कोई वास्तविक मूल नहीं"
                ),
                detailedNotes = "शब्द समस्याओं (word problems) को हल करते समय अज्ञात राशि को x मानें, शर्तों के अनुसार ax² + bx + c = 0 समीकरण बनाएँ और पहले D = b² − 4ac ज्ञात करें। ऋणात्मक लंबाई या आयु जैसे असंभव उत्तर छोड़ दें।",
                solvedExamples = "उदाहरण: 2x² − 5x + 3 = 0 हल कीजिए।\nD = (−5)² − 4(2)(3) = 25 − 24 = 1 > 0।\nx = (5 ± 1) / 4 ⇒ x = 3/2 या x = 1।",
                importantQuestions = listOf(
                    "k का मान ज्ञात कीजिए ताकि 2x² + kx + 3 = 0 के दो समान वास्तविक मूल हों।",
                    "एक समकोण त्रिभुज की ऊँचाई उसके आधार से 7 सेमी कम है। यदि कर्ण 13 सेमी है, तो अन्य दो भुजाएँ ज्ञात कीजिए।"
                ),
                revisionNotes = "हमेशा पहले D की जाँच करें! जब D = 0 हो तो दोनों मूल −b / (2a) होते हैं।",
                pdfTitle = "आधिकारिक NCERT कक्षा 10 गणित पोर्टल"
            )
            "Introduction to Trigonometry" -> chapter.copy(
                title = "त्रिकोणमिति का परिचय",
                summary = "न्यूनकोणों के त्रिकोणमितीय अनुपात, मानक कोण सारणी (0° से 90°) और प्रमुख सर्वसमिकाएँ।",
                topics = listOf("छह त्रिकोणमितीय अनुपात", "मानक कोणों की सारणी", "प्रमुख त्रिकोणमितीय सर्वसमिकाएँ"),
                definitionsAndFormulas = listOf(
                    "sin θ = लंब/कर्ण (P/H), cos θ = आधार/कर्ण (B/H), tan θ = लंब/आधार (P/B)",
                    "sin²θ + cos²θ = 1",
                    "1 + tan²θ = sec²θ",
                    "1 + cot²θ = cosec²θ"
                ),
                detailedNotes = "याद रखने की आसान ट्रिक: लाल बटे कक्का (LAL/KKA) — sin = लंब/कर्ण, cos = आधार/कर्ण, tan = लंब/आधार। 0°, 30°, 45°, 60°, 90° के sin मान क्रमशः √(0/4), √(1/4), √(2/4), √(3/4), √(4/4) हैं; इन्हें उल्टा करने पर cos के मान मिल जाते हैं!",
                solvedExamples = "उदाहरण: sin 60° cos 30° + sin 30° cos 60° का मान ज्ञात करें।\n= (√3/2)(√3/2) + (1/2)(1/2) = 3/4 + 1/4 = 1।",
                importantQuestions = listOf(
                    "सिद्ध करें: (sin A + cosec A)² + (cos A + sec A)² = 7 + tan²A + cot²A।",
                    "यदि tan(A+B) = √3 और tan(A−B) = 1/√3 हो, तो A और B ज्ञात कीजिए।"
                ),
                revisionNotes = "सर्वसमिका सिद्ध करते समय यदि प्रश्न कठिन लगे तो सभी पदों को sin θ और cos θ में बदल लें।",
                pdfTitle = "आधिकारिक NCERT कक्षा 10 गणित पोर्टल"
            )
            "Chemical Reactions and Equations" -> chapter.copy(
                title = "रासायनिक अभिक्रियाएँ एवं समीकरण",
                summary = "संतुलित रासायनिक समीकरण, अभिक्रियाओं के प्रकार (संयोजन, वियोजन, विस्थापन, रेडॉक्स), संक्षारण व विकृतगंधिता।",
                topics = listOf("समीकरणों का संतुलन", "संयोजन व वियोजन अभिक्रियाएँ", "विस्थापन व द्विविस्थापन", "उपचयन एवं अपचयन (रेडॉक्स)"),
                definitionsAndFormulas = listOf(
                    "द्रव्यमान संरक्षण नियम: अभिकारकों का कुल द्रव्यमान = उत्पादों का कुल द्रव्यमान।",
                    "उपचयन (Oxidation): O₂ का जुड़ना या H₂ का निकलना। अपचयन: O₂ का निकलना या H₂ का जुड़ना।",
                    "संक्षारण: नमी व वायु से धातुओं का धीरे-धीरे क्षरण (जैसे लोहे पर जंग: Fe₂O₃·xH₂O)।"
                ),
                detailedNotes = "अवस्था, रंग, गैस उत्सर्जन या तापमान में परिवर्तन रासायनिक अभिक्रिया का संकेत है। समीकरण संतुलित करते समय हमेशा आगे गुणांक (coefficient) बदलें, रासायनिक सूत्र नहीं! ऊष्माक्षेपी अभिक्रियाओं में ऊष्मा निकलती है (जैसे श्वसन), जबकि ऊष्माशोषी में ऊष्मा अवशोषित होती है।",
                solvedExamples = "उदाहरण: संतुलित कीजिए — Fe + H₂O → Fe₃O₄ + H₂\nसंतुलित समीकरण: 3Fe(s) + 4H₂O(g) → Fe₃O₄(s) + 4H₂(g)।",
                importantQuestions = listOf(
                    "श्वसन को ऊष्माक्षेपी अभिक्रिया क्यों कहते हैं?",
                    "सिल्वर क्लोराइड को गहरे रंग की बोतलों में क्यों रखा जाता है?",
                    "CuO + H₂ → Cu + H₂O में उपचायक और अपचायक पहचानिए।"
                ),
                revisionNotes = "MnO₂ + 4HCl → MnCl₂ + 2H₂O + Cl₂ बोर्ड परीक्षा का बहुत महत्वपूर्ण रेडॉक्स प्रश्न है!",
                pdfTitle = "आधिकारिक NCERT कक्षा 10 विज्ञान पोर्टल"
            )
            "Electricity" -> chapter.copy(
                title = "विद्युत",
                summary = "विद्युत धारा, विभवांतर, ओम का नियम, श्रेणीक्रम व समांतरक्रम प्रतिरोध, ऊष्मीय प्रभाव एवं विद्युत शक्ति।",
                topics = listOf("आवेश और विद्युत धारा", "ओम का नियम व प्रतिरोध", "श्रेणी व समांतर संयोजन", "जूल का तापन नियम एवं शक्ति"),
                definitionsAndFormulas = listOf(
                    "I = Q / t (एम्पियर = कूलॉम / सेकंड)",
                    "V = I · R (ओम का नियम)",
                    "R = ρ · L / A (प्रतिरोधकता सूत्र)",
                    "श्रेणीक्रम: Rs = R₁ + R₂ | समांतरक्रम: 1/Rp = 1/R₁ + 1/R₂",
                    "H = I²Rt | P = V·I = I²R = V²/R"
                ),
                detailedNotes = "एकांक आवेश को एक बिंदु से दूसरे बिंदु तक लाने में किया गया कार्य विभवांतर (V = W/Q) कहलाता है। किसी चालक का प्रतिरोध लंबाई के समानुपाती और अनुप्रस्थ काट के क्षेत्रफल के व्युत्क्रमानुपाती होता है। घरों के उपकरण समांतरक्रम में जोड़े जाते हैं ताकि सभी को पूरा वोल्टेज मिले और वे स्वतंत्र रूप से चल सकें।",
                solvedExamples = "उदाहरण: 4Ω और 6Ω के दो प्रतिरोध समांतरक्रम में जुड़े हैं:\n1/Rp = 1/4 + 1/6 = 5/12 ⇒ Rp = 2.4 Ω।",
                importantQuestions = listOf(
                    "ओम का नियम लिखिए और इसके सत्यापन का परिपथ चित्र बनाइए।",
                    "विद्युत बल्बों के तंतु (filament) के लिए टंगस्टन का ही उपयोग क्यों किया जाता है?",
                    "400 W का फ्रिज प्रतिदिन 8 घंटे चले तो 30 दिनों की कुल विद्युत ऊर्जा (kWh में) ज्ञात कीजिए।"
                ),
                revisionNotes = "1 kWh (विद्युत ऊर्जा का व्यावसायिक मात्रक / 1 यूनिट) = 3.6 × 10⁶ जूल।",
                pdfTitle = "आधिकारिक NCERT कक्षा 10 विज्ञान पोर्टल"
            )
            "Life Processes" -> chapter.copy(
                title = "जैव प्रक्रम",
                summary = "पोषण, श्वसन, पौधों व मानव में परिवहन तथा उत्सर्जन — जीवन बनाए रखने वाली मूल क्रियाएँ।",
                topics = listOf("स्वपोषी व विषमपोषी पोषण", "वायवीय व अवायवीय श्वसन", "मानव में दोहरा परिसंचरण", "नेफ्रॉन और उत्सर्जन"),
                definitionsAndFormulas = listOf(
                    "प्रकाश संश्लेषण: 6CO₂ + 12H₂O → C₆H₁₂O₆ + 6O₂ + 6H₂O (सूर्य का प्रकाश व क्लोरोफिल)।",
                    "ATP: कोशिका की ऊर्जा मुद्रा (वायवीय में अधिक ऊर्जा, अवायवीय में कम ऊर्जा)।",
                    "ज़ाइलम जल व खनिज ऊपर पहुँचाता है; फ्लोएम भोजन का संवहन करता है।"
                ),
                detailedNotes = "मानव हृदय में चार कोष्ठ (2 आलिंद, 2 निलय) होते हैं जो ऑक्सीजनयुक्त और ऑक्सीजनरहित रक्त को मिलने से रोकते हैं — इसे दोहरा परिसंचरण कहते हैं। वृक्क (किडनी) में लाखों नेफ्रॉन रक्त से यूरिया, अतिरिक्त जल और लवण छानकर मूत्र का निर्माण करते हैं।",
                solvedExamples = "वायवीय बनाम अवायवीय श्वसन:\n• वायवीय: O₂ की उपस्थिति में, माइटोकॉन्ड्रिया में, ग्लूकोज़ का पूर्ण विखंडन → CO₂ + H₂O + उच्च ऊर्जा।\n• अवायवीय: O₂ की अनुपस्थिति में, कोशिकाद्रव्य में, इथेनॉल या लैक्टिक अम्ल + कम ऊर्जा।",
                importantQuestions = listOf(
                    "रंध्रों (Stomata) के खुलने और बंद होने की क्रियाविधि समझाइए।",
                    "मानव में दोहरे परिसंचरण की व्याख्या कीजिए और यह क्यों आवश्यक है?",
                    "वृक्काणु (नेफ्रॉन) की संरचना एवं कार्यविधि का वर्णन कीजिए।"
                ),
                revisionNotes = "कूपिकाएँ (फेफड़े), दीर्घरोम (छोटी आँत) और नेफ्रॉन (वृक्क) — सभी पृष्ठीय क्षेत्रफल बढ़ाते हैं!",
                pdfTitle = "आधिकारिक NCERT कक्षा 10 विज्ञान पोर्टल"
            )
            else -> {
                val hiTitle = chapterTitleHiMap[chapter.title] ?: chapter.title
                chapter.copy(
                    title = hiTitle,
                    summary = "कक्षा ${chapter.classLevel} $subjectNameHi ($boardNameHi) के लिए \"$hiTitle\" का पाठ्यक्रम सारांश और ई-बुक रूपरेखा।",
                    topics = listOf(
                        "$hiTitle की मूल अवधारणाएँ व परिभाषाएँ",
                        "मुख्य सिद्धांत एवं दैनिक जीवन में उपयोग",
                        "बोर्ड परीक्षा के अनुरूप अभ्यास प्रश्न"
                    ),
                    definitionsAndFormulas = listOf(
                        "नोट: यह अभ्यास मार्गदर्शिका है — सटीक परिभाषाओं के लिए नीचे दिए आधिकारिक बोर्ड पाठ्यपुस्तक पोर्टल का मिलान करें।"
                    ),
                    detailedNotes = "यह अध्याय कक्षा ${chapter.classLevel} $subjectNameHi ($boardNameHi) के मानक पाठ्यक्रम के अंतर्गत \"$hiTitle\" के मुख्य विषयों को दर्शाता है।\n\nनीचे दिए गए \"AI शिक्षक से पूछें\" बटन को दबाकर आप सरल हिन्दी में पूरा पाठ, चरण-दर-चरण हल सहित उदाहरण और अतिरिक्त परीक्षा प्रश्न तुरंत प्राप्त कर सकते हैं। एडमिन पैनल से शिक्षक इस अध्याय में विस्तृत नोट्स और PDF भी जोड़ सकते हैं।",
                    solvedExamples = "सरल हिन्दी में हल सहित उदाहरण पाने के लिए नीचे \"AI शिक्षक से पूछें\" बटन दबाएँ।",
                    importantQuestions = listOf(
                        "\"$hiTitle\" के मुख्य बिंदुओं को अपने शब्दों में लिखिए।",
                        "इस अध्याय से संबंधित तीन व्यावहारिक या परीक्षा उपयोगी उदाहरण बताइए।"
                    ),
                    revisionNotes = "अध्याय का सारांश दोहराएँ और अभ्यास टैब या AI शिक्षक से छोटे-छोटे प्रश्न हल करें।",
                    pdfTitle = "आधिकारिक बोर्ड पाठ्यपुस्तक पोर्टल"
                )
            }
        }
    }

    fun localizeQuizTitle(quiz: Quiz, lang: CourseLanguage): String {
        if (lang == CourseLanguage.ENGLISH || hasDevanagari(quiz.title)) return quiz.title
        val cls = quiz.classLevel
        return when {
            "Mathematics Mastery" in quiz.title -> "कक्षा $cls गणित अभ्यास क्विज़"
            "Physics Timed Mock" in quiz.title -> "कक्षा $cls भौतिक विज्ञान मॉक टेस्ट"
            "Science Timed Mock" in quiz.title -> "कक्षा $cls विज्ञान मॉक टेस्ट"
            "English Grammar" in quiz.title -> "कक्षा $cls अंग्रेज़ी व्याकरण अभ्यास"
            else -> quiz.title
        }
    }

    fun localizeQuizQuestion(q: QuizQuestion, lang: CourseLanguage): QuizQuestion {
        if (lang == CourseLanguage.ENGLISH || hasDevanagari(q.prompt)) return q
        return when (q.prompt) {
            "What is the place value of 7 in 4,725?" -> q.copy(
                prompt = "4,725 में 7 का स्थानीय मान क्या है?",
                explanation = "7 सैकड़े के स्थान पर है, इसलिए इसका स्थानीय मान 7 × 100 = 700 है।"
            )
            "How many sides does a hexagon have?" -> q.copy(
                prompt = "षट्भुज (Hexagon) में कितनी भुजाएँ होती हैं?",
                explanation = "षट्भुज एक 6 भुजाओं और 6 कोणों वाला बहुभुज है।"
            )
            "What is 15 × 6?" -> q.copy(
                prompt = "15 × 6 का मान क्या होगा?",
                explanation = "10 × 6 = 60 और 5 × 6 = 30, इसलिए 60 + 30 = 90।"
            )
            "Which fraction is equal to ½?" -> q.copy(
                prompt = "निम्न में से कौन सा भिन्न ½ के बराबर है?",
                explanation = "3/6 के अंश और हर को 3 से भाग देने पर 1/2 प्राप्त होता है।"
            )
            "What is the sum of interior angles of a triangle?" -> q.copy(
                prompt = "किसी त्रिभुज के तीनों अंतः कोणों का योग कितना होता है?",
                explanation = "कोण योग गुणधर्म के अनुसार किसी भी त्रिभुज के तीनों कोणों का योग 180° होता है।"
            )
            "Solve for x: 3x + 5 = 20" -> q.copy(
                prompt = "x का मान ज्ञात कीजिए: 3x + 5 = 20",
                explanation = "3x = 20 − 5 = 15, इसलिए x = 15 ÷ 3 = 5।"
            )
            "Which of these is a prime number?" -> q.copy(
                prompt = "इनमें से कौन सी एक अभाज्य संख्या है?",
                explanation = "29 के केवल दो धनात्मक गुणनखंड हैं: 1 और 29।"
            )
            "What is (−6) × (−4)?" -> q.copy(
                prompt = "(−6) × (−4) का मान क्या है?",
                explanation = "दो ऋणात्मक पूर्णांकों का गुणनफल हमेशा धनात्मक होता है: 24।"
            )
            "For two positive integers a and b, HCF(a, b) × LCM(a, b) equals:" -> q.copy(
                prompt = "दो धनात्मक पूर्णांकों a और b के लिए HCF(a, b) × LCM(a, b) बराबर होता है:",
                explanation = "दोनों संख्याओं के HCF और LCM का गुणनफल उन दोनों संख्याओं के गुणनफल के बराबर होता है।"
            )
            "If the discriminant D = b² − 4ac of a quadratic equation is zero, the roots are:" -> q.copy(
                prompt = "यदि द्विघात समीकरण का विविक्तकर D = b² − 4ac शून्य हो, तो मूल होंगे:",
                options = listOf("भिन्न व वास्तविक", "समान व वास्तविक", "काल्पनिक", "हमेशा ऋणात्मक"),
                explanation = "जब D = 0 हो, तो x = −b/(2a), जिससे दो समान वास्तविक मूल मिलते हैं।"
            )
            "What is the exact value of sin²30° + cos²30°?" -> q.copy(
                prompt = "sin²30° + cos²30° का सटीक मान क्या है?",
                explanation = "मूल सर्वसमिका sin²θ + cos²θ = 1 प्रत्येक कोण θ के लिए सत्य है।"
            )
            "Given HCF(306, 657) = 9, what is LCM(306, 657)?" -> q.copy(
                prompt = "यदि HCF(306, 657) = 9 हो, तो LCM(306, 657) क्या होगा?",
                explanation = "LCM = (306 × 657) / 9 = 34 × 657 = 22338।"
            )
            "If sum of zeroes is 4 and product is 1, the quadratic polynomial is:" -> q.copy(
                prompt = "यदि शून्यकों का योग 4 और गुणनफल 1 हो, तो द्विघात बहुपद होगा:",
                explanation = "मानक रूप k[x² − (α + β)x + αβ] = x² − 4x + 1।"
            )
            "Which part of a plant makes food using sunlight?" -> q.copy(
                prompt = "पौधे का कौन सा भाग सूर्य के प्रकाश से भोजन बनाता है?",
                options = listOf("जड़", "तना", "पत्ती", "फूल"),
                explanation = "पत्तियों में क्लोरोफिल होता है जो प्रकाश संश्लेषण करता है।"
            )
            "Which gas do humans breathe in to survive?" -> q.copy(
                prompt = "मनुष्य जीवित रहने के लिए कौन सी गैस अंदर लेते हैं?",
                options = listOf("कार्बन डाइऑक्साइड", "ऑक्सीजन", "नाइट्रोजन", "हीलियम"),
                explanation = "शरीर की कोशिकाओं में ऊर्जा बनाने के लिए ऑक्सीजन आवश्यक है।"
            )
            "What state of matter is ice?" -> q.copy(
                prompt = "बर्फ पदार्थ की कौन सी अवस्था है?",
                options = listOf("ठोस", "द्रव", "गैस", "प्लाज़्मा"),
                explanation = "0°C से कम तापमान पर जल ठोस रूप (बर्फ) में रहता है।"
            )
            "What is the SI unit of electric current?" -> q.copy(
                prompt = "विद्युत धारा का SI मात्रक क्या है?",
                options = listOf("वोल्ट", "ओम", "एम्पियर", "वाट"),
                explanation = "विद्युत धारा को एम्पियर (A = कूलॉम/सेकंड) में मापा जाता है।"
            )
            "Which chemical reaction releases heat energy?" -> q.copy(
                prompt = "किस रासायनिक अभिक्रिया में ऊष्मा ऊर्जा निकलती है?",
                options = listOf("ऊष्माशोषी", "ऊष्माक्षेपी", "केवल उदासीन", "प्रकाशीय"),
                explanation = "ऊष्माक्षेपी अभिक्रियाएँ ऊष्मा बाहर छोड़ती हैं (जैसे श्वसन)।"
            )
            "Which organ contains nephrons to filter blood?" -> q.copy(
                prompt = "रक्त छानने वाले नेफ्रॉन किस अंग में पाए जाते हैं?",
                options = listOf("हृदय", "फेफड़े", "वृक्क (किडनी)", "यकृत"),
                explanation = "प्रत्येक किडनी में लाखों नेफ्रॉन होते हैं जो अपशिष्ट छानकर मूत्र बनाते हैं।"
            )
            "Two 6Ω resistors connected in parallel have equivalent resistance:" -> q.copy(
                prompt = "समांतरक्रम में जुड़े दो 6Ω प्रतिरोधों का तुल्य प्रतिरोध क्या होगा?",
                explanation = "1/Rp = 1/6 + 1/6 = 2/6 ⇒ Rp = 3 Ω।"
            )
            "What is the SI unit of electric capacitance?" -> q.copy(
                prompt = "विद्युत धारिता का SI मात्रक क्या है?",
                options = listOf("हेनरी", "फ़ैरड", "टेस्ला", "वेबर"),
                explanation = "धारिता C = Q/V का मात्रक फ़ैरड (F) है।"
            )
            "The slope of a velocity–time graph represents:" -> q.copy(
                prompt = "वेग–समय ग्राफ की ढाल (slope) क्या दर्शाती है?",
                options = listOf("दूरी", "विस्थापन", "त्वरण", "संवेग"),
                explanation = "त्वरण a = dv/dt, वेग–समय ग्राफ की ढाल होती है।"
            )
            "Which law gives the direction of induced EMF?" -> q.copy(
                prompt = "प्रेरित विद्युत वाहक बल (EMF) की दिशा कौन सा नियम बताता है?",
                options = listOf("ओम का नियम", "लेंज़ का नियम", "कूलॉम का नियम", "बॉयल का नियम"),
                explanation = "लेंज़ के नियम के अनुसार प्रेरित धारा उस कारण का विरोध करती है जिससे वह उत्पन्न होती है।"
            )
            else -> q
        }
    }
}
