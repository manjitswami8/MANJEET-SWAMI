package com.example.data

import androidx.annotation.DrawableRes
import com.example.R
import com.example.core.CourseLanguage

data class FormulaBreakdown(
    val expression: String,
    val nameEn: String,
    val nameHi: String,
    val variablesEn: String,
    val variablesHi: String,
) {
    fun name(lang: CourseLanguage): String = if (lang == CourseLanguage.HINDI) nameHi else nameEn
    fun variables(lang: CourseLanguage): String = if (lang == CourseLanguage.HINDI) variablesHi else variablesEn
}

data class NcertChapterGuide(
    val number: Int,
    val titleEn: String,
    val titleHi: String,
    val summaryEn: String,
    val summaryHi: String,
    val conceptsEn: List<String>,
    val conceptsHi: List<String>,
    val formulas: List<FormulaBreakdown>,
    val solvedProblemEn: String,
    val solvedProblemHi: String,
    val solvedStepsEn: String,
    val solvedStepsHi: String,
    val importantQsEn: List<String>,
    val importantQsHi: List<String>,
    val revisionEn: String,
    val revisionHi: String,
    @param:DrawableRes val diagramRes: Int,
    val diagramCaptionEn: String,
    val diagramCaptionHi: String,
) {
    fun title(lang: CourseLanguage): String = if (lang == CourseLanguage.HINDI) titleHi else titleEn
    fun summary(lang: CourseLanguage): String = if (lang == CourseLanguage.HINDI) summaryHi else summaryEn
    fun concepts(lang: CourseLanguage): List<String> = if (lang == CourseLanguage.HINDI) conceptsHi else conceptsEn
    fun solvedProblem(lang: CourseLanguage): String = if (lang == CourseLanguage.HINDI) solvedProblemHi else solvedProblemEn
    fun solvedSteps(lang: CourseLanguage): String = if (lang == CourseLanguage.HINDI) solvedStepsHi else solvedStepsEn
    fun importantQs(lang: CourseLanguage): List<String> = if (lang == CourseLanguage.HINDI) importantQsHi else importantQsEn
    fun revision(lang: CourseLanguage): String = if (lang == CourseLanguage.HINDI) revisionHi else revisionEn
    fun diagramCaption(lang: CourseLanguage): String = if (lang == CourseLanguage.HINDI) diagramCaptionHi else diagramCaptionEn
}

data class FormulaCategory(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val accentHex: String,
    @param:DrawableRes val diagramRes: Int,
    val formulas: List<FormulaBreakdown>,
) {
    fun title(lang: CourseLanguage): String = if (lang == CourseLanguage.HINDI) titleHi else titleEn
}

object NcertChapterContent {

    @DrawableRes
    fun diagramForSubject(subject: String): Int {
        val s = subject.lowercase()
        return when {
            "phys" in s || "electric" in s || "optic" in s || "light" in s -> R.drawable.img_visual_physics
            "chem" in s || "acid" in s || "atom" in s -> R.drawable.img_visual_chemistry
            "bio" in s || "life" in s -> R.drawable.img_visual_biology
            "math" in s || "ganit" in s || "गणित" in s -> R.drawable.img_visual_math
            "hist" in s || "geo" in s || "econ" in s || "pol" in s || "social" in s -> R.drawable.img_visual_social
            else -> R.drawable.img_visual_science
        }
    }

    @DrawableRes
    fun diagramForDoubtTopic(text: String): Int {
        val t = text.lowercase()
        return when {
            listOf("ohm", "volt", "current", "resistor", "circuit", "prism", "lens", "mirror", "refraction", "velocity", "force", "momentum", "newton", "watt", "ओम", "विद्युत", "प्रतिरोध", "प्रकाश", "प्रिज्म", "लेंस", "बल", "वेग").any { it in t } ->
                R.drawable.img_visual_physics
            listOf("ph ", "acid", "base", "atom", "electron", "mole", "reaction", "balanced", "chemical", "oxide", "h2o", "co2", "alkali", "अम्ल", "क्षार", "परमाणु", "रासायनिक", "अभिक्रिया").any { it in t } ->
                R.drawable.img_visual_chemistry
            listOf("cell", "mitochondria", "nucleus", "photosynthesis", "dna", "heart", "organ", "plant", "biology", "neuron", "कोशिका", "प्रकाश संश्लेषण", "जीव", "हृदय").any { it in t } ->
                R.drawable.img_visual_biology
            listOf("history", "geography", "democracy", "economy", "gdp", "constitution", "map", "revolution", "इतिहास", "भूगोल", "लोकतंत्र", "अर्थशास्त्र", "संविधान").any { it in t } ->
                R.drawable.img_visual_social
            listOf("quadratic", "triangle", "sin", "cos", "tan", "hypotenuse", "area", "volume", "equation", "polynomial", "circle", "probability", "hcf", "lcm", "mean", "median", "समीकरण", "त्रिभुज", "त्रिकोणमिति", "क्षेत्रफल", "आयतन", "वृत्त", "प्रायिकता", "द्विघात").any { it in t } ->
                R.drawable.img_visual_math
            else -> R.drawable.img_visual_science
        }
    }

    fun chapterCountFor(book: NcertBook): Int =
        when {
            book.chapterCount > 0 -> book.chapterCount
            book.chapterNamesEn.isNotEmpty() -> book.chapterNamesEn.size
            book.chapterNamesHi.isNotEmpty() -> book.chapterNamesHi.size
            else -> chaptersFor(book).size
        }

    fun chaptersFor(book: NcertBook): List<NcertChapterGuide> {
        val code = book.bookCode.lowercase()
        return when {
            code in setOf("jemh1", "jhmh1") -> class10MathChapters
            code in setOf("jesc1", "jhsc1") -> class10ScienceChapters
            code in setOf("iemh1", "ihmh1") -> class9MathChapters
            code in setOf("iesc1", "ihsc1") -> class9ScienceChapters
            code == "keph1" || code == "keph2" || code == "leph1" || code == "leph2" ->
                buildSubjectChapters(book, physicsTitlesFor(code), physicsFormulas)
            code == "kech1" || code == "kech2" || code == "lech1" || code == "lech2" ->
                buildSubjectChapters(book, chemistryTitlesFor(code), chemistryFormulas)
            code == "kemh1" || code == "lemh1" || code == "lemh2" ->
                buildSubjectChapters(book, seniorMathTitlesFor(code), mathFormulas)
            code == "kebo1" || code == "lebo1" ->
                buildSubjectChapters(book, biologyTitlesFor(code), biologyFormulas)
            book.id == "c11_phy_hi" ->
                buildSubjectChapters(book, physicsTitlesFor("keph1") + physicsTitlesFor("keph2"), physicsFormulas)
            book.id == "c11_chem_hi" ->
                buildSubjectChapters(book, chemistryTitlesFor("kech1") + chemistryTitlesFor("kech2"), chemistryFormulas)
            book.id == "c11_math_hi" ->
                buildSubjectChapters(book, seniorMathTitlesFor("kemh1"), mathFormulas)
            book.id == "c11_bio_hi" ->
                buildSubjectChapters(book, biologyTitlesFor("kebo1"), biologyFormulas)
            book.id == "c12_phy_hi" ->
                buildSubjectChapters(book, physicsTitlesFor("leph1") + physicsTitlesFor("leph2"), physicsFormulas)
            book.id == "c12_chem_hi" ->
                buildSubjectChapters(book, chemistryTitlesFor("lech1") + chemistryTitlesFor("lech2"), chemistryFormulas)
            book.id == "c12_math_hi" ->
                buildSubjectChapters(book, seniorMathTitlesFor("lemh1") + seniorMathTitlesFor("lemh2"), mathFormulas)
            book.id == "c12_bio_hi" ->
                buildSubjectChapters(book, biologyTitlesFor("lebo1"), biologyFormulas)
            book.chapterNamesEn.isNotEmpty() || book.chapterNamesHi.isNotEmpty() -> {
                val count = maxOf(book.chapterCount, book.chapterNamesEn.size, book.chapterNamesHi.size)
                val pairs = (0 until count).map { idx ->
                    val en = book.chapterNamesEn.getOrNull(idx)
                        ?: book.chapterNamesHi.getOrNull(idx)
                        ?: "${book.title} – Chapter ${idx + 1}"
                    val hi = book.chapterNamesHi.getOrNull(idx)
                        ?: book.chapterNamesEn.getOrNull(idx)
                        ?: "${book.titleHi} – अध्याय ${idx + 1}"
                    en to hi
                }
                buildSubjectChapters(
                    book = book,
                    titles = pairs,
                    formulasPool = listOf(
                        FormulaBreakdown(
                            expression = "Who • What • Why • Example",
                            nameEn = "Smart Reading Framework",
                            nameHi = "स्मार्ट पढ़ाई विधि",
                            variablesEn = "Track key terms, main theme, cause-effect, and one short example",
                            variablesHi = "मुख्य शब्द, केंद्रीय विचार, कारण-परिणाम और एक संक्षिप्त उदाहरण लिखें"
                        )
                    )
                )
            }
            else -> buildGenericNcertChapters(book)
        }
    }

    private fun buildSubjectChapters(
        book: NcertBook,
        titles: List<Pair<String, String>>,
        formulasPool: List<FormulaBreakdown>,
    ): List<NcertChapterGuide> {
        val count = if (book.chapterCount > 0) book.chapterCount else titles.size.coerceAtLeast(4)
        val diag = diagramForSubject(book.subject)
        return (1..count).map { num ->
            val pair = titles.getOrNull(num - 1)
                ?: ("Chapter $num: ${book.subject}" to "अध्याय $num: ${book.subjectHi}")
            val f = formulasPool[(num - 1) % formulasPool.size]
            val f2 = formulasPool[num % formulasPool.size]
            NcertChapterGuide(
                number = num,
                titleEn = pair.first,
                titleHi = pair.second,
                summaryEn = "In-app NCERT companion study guide for Class ${book.classLevel} ${book.subject} — ${pair.first}. Read explanations, formulas, solved steps, and revision notes without leaving EduSphere.",
                summaryHi = "कक्षा ${book.classLevel} ${book.subjectHi} के अध्याय \"${pair.second}\" की पूरी अध्ययन सामग्री सीधे ऐप के अंदर। सरल व्याख्या, सूत्र, हल किए उदाहरण और रिवीजन नोट्स पढ़ें।",
                conceptsEn = listOf(
                    "Core definitions and principles of ${pair.first}",
                    "SI units, standard notation, and diagram-based understanding",
                    "Common numerical patterns asked in school & board exams",
                    "Step-by-step problem solving using verified formulas"
                ),
                conceptsHi = listOf(
                    "${pair.second} की मुख्य परिभाषाएँ और मूल सिद्धांत",
                    "SI मात्रक, मानक संकेत और चित्र आधारित समझ",
                    "बोर्ड और स्कूल परीक्षा में पूछे जाने वाले महत्वपूर्ण प्रश्न पैटर्न",
                    "सूत्रों के सही उपयोग से चरण-दर-चरण हल करने की विधि"
                ),
                formulas = listOf(f, f2).distinctBy { it.expression },
                solvedProblemEn = "Apply ${f.nameEn} (${f.expression}) to identify the known quantities, substitute values carefully in SI units, and verify your final answer.",
                solvedProblemHi = "${f.nameHi} (${f.expression}) का उपयोग कर ज्ञात मानों को लिखें, सही SI मात्रक में मान रखें और अंतिम उत्तर की जाँच करें।",
                solvedStepsEn = "Step 1: Write all Given values with units.\nStep 2: Choose the matching formula: ${f.expression}\nStep 3: Substitute values accurately (${f.variablesEn}).\nStep 4: Simplify step by step and box the final answer with unit.",
                solvedStepsHi = "चरण 1: प्रश्न में दिए गए सभी मान (मात्रक सहित) लिखें।\nचरण 2: सही सूत्र चुनें: ${f.expression}\nचरण 3: सूत्र में मान रखें (${f.variablesHi})।\nचरण 4: सरल करके अंतिम उत्तर मात्रक सहित लिखें।",
                importantQsEn = listOf(
                    "Define the core concept of ${pair.first} with one real-life example.",
                    "Write the formula ${f.expression} and explain every symbol clearly.",
                    "Solve one numerical/application question from this chapter step by step."
                ),
                importantQsHi = listOf(
                    "${pair.second} की मुख्य अवधारणा को एक दैनिक उदाहरण सहित समझाइए।",
                    "सूत्र ${f.expression} लिखिए और प्रत्येक प्रतीक का अर्थ बताइए।",
                    "इस अध्याय से एक महत्वपूर्ण प्रश्न को चरण-दर-चरण हल कीजिए।"
                ),
                revisionEn = "• Memorize ${f.expression} and its variables.\n• Practice drawing neat labelled diagrams.\n• Use the Doubt tab anytime to scan a textbook question for instant step-by-step help.",
                revisionHi = "• सूत्र ${f.expression} और उसके संकेतों को अच्छे से याद रखें।\n• साफ़-सुथरे नामांकित चित्र बनाने का अभ्यास करें।\n• किसी भी प्रश्न का हल पाने के लिए डाउट टैब में फोटो स्कैन करें।",
                diagramRes = diag,
                diagramCaptionEn = "Visual concept guide for ${book.subject}",
                diagramCaptionHi = "${book.subjectHi} के लिए चित्र आधारित समझ"
            )
        }
    }

    private fun buildGenericNcertChapters(book: NcertBook): List<NcertChapterGuide> {
        val count = if (book.chapterCount > 0) book.chapterCount else 6
        val diag = diagramForSubject(book.subject)
        val formulaPool = when {
            "math" in book.subject.lowercase() -> mathFormulas
            "sci" in book.subject.lowercase() -> physicsFormulas + chemistryFormulas
            else -> emptyList()
        }
        return (1..count).map { num ->
            val fList = if (formulaPool.isNotEmpty()) {
                listOf(formulaPool[(num - 1) % formulaPool.size])
            } else {
                listOf(
                    FormulaBreakdown(
                        expression = "Who • What • Why • Example",
                        nameEn = "Smart Reading Framework",
                        nameHi = "स्मार्ट पढ़ाई विधि",
                        variablesEn = "Note main character/idea, key event, reason, and one short example",
                        variablesHi = "मुख्य विचार, महत्वपूर्ण तथ्य, कारण और एक संक्षिप्त उदाहरण लिखें"
                    )
                )
            }
            val leadFormula = fList.first()
            NcertChapterGuide(
                number = num,
                titleEn = "${book.title} — Chapter $num",
                titleHi = "${book.titleHi} — अध्याय $num",
                summaryEn = "Complete in-app study companion for ${book.title}, Chapter $num (Class ${book.classLevel}). Read key points, definitions, solved examples, and revision notes right here with zero connection errors.",
                summaryHi = "कक्षा ${book.classLevel} की पुस्तक \"${book.titleHi}\" के अध्याय $num की पूरी अध्ययन सामग्री सीधे ऐप के अंदर। बिना किसी कनेक्शन त्रुटि के तुरंत पढ़ें और अभ्यास करें।",
                conceptsEn = listOf(
                    "Main theme and learning goals of Chapter $num",
                    "Important terms, definitions, and textbook highlights",
                    "Connecting chapter ideas to everyday Indian examples",
                    "Exam-oriented answer writing structure (Introduction → Points → Conclusion)"
                ),
                conceptsHi = listOf(
                    "अध्याय $num का मुख्य विषय और सीखने के उद्देश्य",
                    "महत्वपूर्ण शब्द, परिभाषाएँ और मुख्य बिंदु",
                    "अध्याय को दैनिक जीवन के उदाहरणों से जोड़कर समझना",
                    "परीक्षा में उत्तर लिखने का सही तरीका (परिचय → मुख्य बिंदु → निष्कर्ष)"
                ),
                formulas = fList,
                solvedProblemEn = "Read the core question from Chapter $num and break it into clear bullet points with a neat heading and conclusion.",
                solvedProblemHi = "अध्याय $num के मुख्य प्रश्न को पढ़कर उसे स्पष्ट बिंदुओं, शीर्षक और निष्कर्ष के साथ सरल भाषा में लिखें।",
                solvedStepsEn = "Step 1: Underline key words in the question.\nStep 2: Recall the definition or rule (${leadFormula.expression}).\nStep 3: Write 3–4 short, accurate points.\nStep 4: Finish with one example or concluding line.",
                solvedStepsHi = "चरण 1: प्रश्न के मुख्य शब्दों को ध्यान से पढ़ें।\nचरण 2: मुख्य नियम/परिभाषा याद करें (${leadFormula.expression})।\nचरण 3: 3–4 स्पष्ट और सटीक बिंदु लिखें।\nचरण 4: अंत में एक उदाहरण या निष्कर्ष लिखें।",
                importantQsEn = listOf(
                    "Write the central idea of Chapter $num in your own words.",
                    "List 3 key terms learned in this chapter with short meanings.",
                    "Scan any exercise question using the Doubt Solver tab for a step-by-step answer."
                ),
                importantQsHi = listOf(
                    "अध्याय $num का मुख्य विचार अपने शब्दों में लिखिए।",
                    "इस अध्याय के 3 महत्वपूर्ण शब्द और उनके सरल अर्थ लिखिए।",
                    "किसी भी अभ्यास प्रश्न का हल पाने के लिए डाउट टैब में फोटो स्कैन करें।"
                ),
                revisionEn = "• Read the summary once before practice questions.\n• Highlight tricky words and write short notes.\n• Tap 'Ask Doubt' below to scan any page question for an instant explanation.",
                revisionHi = "• अभ्यास प्रश्नों से पहले सारांश को एक बार ध्यान से पढ़ें।\n• कठिन शब्दों और मुख्य बिंदुओं के संक्षिप्त नोट्स बनाएँ।\n• किसी भी प्रश्न को समझने के लिए नीचे 'डाउट पूछें' बटन दबाएँ।",
                diagramRes = diag,
                diagramCaptionEn = "Visual study aid for ${book.subject}",
                diagramCaptionHi = "${book.subjectHi} के लिए चित्र सहायक"
            )
        }
    }

    // -------- Curated Formula Hub (All-in-One Student Reference) --------
    val formulaHubCategories: List<FormulaCategory> by lazy {
        listOf(
            FormulaCategory(
                id = "math",
                titleEn = "Mathematics",
                titleHi = "गणित",
                accentHex = "#1D4ED8",
                diagramRes = R.drawable.img_visual_math,
                formulas = mathFormulas
            ),
            FormulaCategory(
                id = "physics",
                titleEn = "Physics",
                titleHi = "भौतिक विज्ञान",
                accentHex = "#6D28D9",
                diagramRes = R.drawable.img_visual_physics,
                formulas = physicsFormulas
            ),
            FormulaCategory(
                id = "chemistry",
                titleEn = "Chemistry",
                titleHi = "रसायन विज्ञान",
                accentHex = "#C2410C",
                diagramRes = R.drawable.img_visual_chemistry,
                formulas = chemistryFormulas
            ),
            FormulaCategory(
                id = "biology",
                titleEn = "Biology",
                titleHi = "जीव विज्ञान",
                accentHex = "#0F766E",
                diagramRes = R.drawable.img_visual_biology,
                formulas = biologyFormulas
            ),
        )
    }

    private val mathFormulas = listOf(
        FormulaBreakdown(
            expression = "x = (-b ± √(b² - 4ac)) / 2a",
            nameEn = "Quadratic Formula",
            nameHi = "द्विघात सूत्र",
            variablesEn = "a, b, c are coefficients in ax² + bx + c = 0; D = b² - 4ac is the discriminant",
            variablesHi = "ax² + bx + c = 0 में a, b, c गुणांक हैं; D = b² - 4ac विविक्तकर है"
        ),
        FormulaBreakdown(
            expression = "H² = P² + B²",
            nameEn = "Pythagoras Theorem",
            nameHi = "पाइथागोरस प्रमेय",
            variablesEn = "H = Hypotenuse, P = Perpendicular, B = Base of a right triangle",
            variablesHi = "H = कर्ण, P = लंब, B = आधार (समकोण त्रिभुज में)"
        ),
        FormulaBreakdown(
            expression = "sin²θ + cos²θ = 1",
            nameEn = "Trigonometric Identity",
            nameHi = "त्रिकोणमितीय सर्वसमिका",
            variablesEn = "sin θ = P/H, cos θ = B/H, tan θ = P/B for acute angle θ",
            variablesHi = "न्यून कोण θ के लिए sin θ = लंब/कर्ण, cos θ = आधार/कर्ण, tan θ = लंब/आधार"
        ),
        FormulaBreakdown(
            expression = "aₙ = a + (n - 1)d",
            nameEn = "Arithmetic Progression (nth term)",
            nameHi = "समान्तर श्रेणी (n वाँ पद)",
            variablesEn = "a = first term, d = common difference, n = term position",
            variablesHi = "a = प्रथम पद, d = सार्व अंतर, n = पदों की संख्या"
        ),
        FormulaBreakdown(
            expression = "Sₙ = (n / 2)[2a + (n - 1)d]",
            nameEn = "Sum of AP (n terms)",
            nameHi = "समान्तर श्रेणी का योग",
            variablesEn = "Sₙ = sum of first n terms, a = first term, d = common difference",
            variablesHi = "Sₙ = प्रथम n पदों का योग, a = प्रथम पद, d = सार्व अंतर"
        ),
        FormulaBreakdown(
            expression = "d = √((x₂ - x₁)² + (y₂ - y₁)²)",
            nameEn = "Distance Formula",
            nameHi = "दूरी सूत्र",
            variablesEn = "Distance between points (x₁, y₁) and (x₂, y₂)",
            variablesHi = "बिंदुओं (x₁, y₁) और (x₂, y₂) के बीच की दूरी"
        ),
        FormulaBreakdown(
            expression = "Area = πr², Circumference = 2πr",
            nameEn = "Circle Mensuration",
            nameHi = "वृत्त का क्षेत्रफल व परिधि",
            variablesEn = "r = radius, π ≈ 22/7 or 3.14",
            variablesHi = "r = त्रिज्या, π ≈ 22/7 या 3.14"
        ),
        FormulaBreakdown(
            expression = "P(E) = Favourable Outcomes / Total Outcomes",
            nameEn = "Probability",
            nameHi = "प्रायिकता",
            variablesEn = "Always lies between 0 (impossible) and 1 (certain)",
            variablesHi = "मान हमेशा 0 (असंभव) और 1 (निश्चित) के बीच रहता है"
        ),
    )

    private val physicsFormulas = listOf(
        FormulaBreakdown(
            expression = "V = I × R",
            nameEn = "Ohm's Law",
            nameHi = "ओम का नियम",
            variablesEn = "V = Voltage (Volts), I = Current (Ampere), R = Resistance (Ohm Ω)",
            variablesHi = "V = विभवांतर (वोल्ट), I = विद्युत धारा (एम्पियर), R = प्रतिरोध (ओम Ω)"
        ),
        FormulaBreakdown(
            expression = "1/f = 1/v - 1/u  (Lens)  |  1/f = 1/v + 1/u  (Mirror)",
            nameEn = "Lens & Mirror Formula",
            nameHi = "लेंस एवं दर्पण सूत्र",
            variablesEn = "f = focal length, v = image distance, u = object distance (use sign convention)",
            variablesHi = "f = फोकस दूरी, v = प्रतिबिंब दूरी, u = बिंब दूरी (चिह्न परिपाटी सहित)"
        ),
        FormulaBreakdown(
            expression = "P = V × I = I²R = V²/R",
            nameEn = "Electric Power",
            nameHi = "विद्युत शक्ति",
            variablesEn = "P = Power in Watts (W); Energy E = P × t",
            variablesHi = "P = शक्ति (वाट W); विद्युत ऊर्जा E = P × t"
        ),
        FormulaBreakdown(
            expression = "F = m × a",
            nameEn = "Newton's Second Law",
            nameHi = "न्यूटन का द्वितीय नियम",
            variablesEn = "F = Force (N), m = Mass (kg), a = Acceleration (m/s²)",
            variablesHi = "F = बल (न्यूटन), m = द्रव्यमान (kg), a = त्वरण (m/s²)"
        ),
        FormulaBreakdown(
            expression = "v = u + at  |  s = ut + ½at²  |  v² - u² = 2as",
            nameEn = "Equations of Motion",
            nameHi = "गति के समीकरण",
            variablesEn = "u = initial velocity, v = final velocity, a = acceleration, t = time, s = distance",
            variablesHi = "u = प्रारंभिक वेग, v = अंतिम वेग, a = त्वरण, t = समय, s = दूरी"
        ),
        FormulaBreakdown(
            expression = "KE = ½mv²  |  PE = mgh",
            nameEn = "Kinetic & Potential Energy",
            nameHi = "गतिज एवं स्थितिज ऊर्जा",
            variablesEn = "m = mass, v = velocity, g = 9.8 m/s², h = height (Energy unit: Joule J)",
            variablesHi = "m = द्रव्यमान, v = वेग, g = 9.8 m/s², h = ऊँचाई (ऊर्जा मात्रक: जूल)"
        ),
    )

    private val chemistryFormulas = listOf(
        FormulaBreakdown(
            expression = "pH = -log₁₀[H⁺]   (0–6 Acidic, 7 Neutral, 8–14 Basic)",
            nameEn = "pH Scale",
            nameHi = "pH स्केल",
            variablesEn = "[H⁺] = hydrogen ion concentration; lower pH means stronger acid",
            variablesHi = "[H⁺] = हाइड्रोजन आयन सांद्रता; कम pH अर्थात् अधिक अम्लीय"
        ),
        FormulaBreakdown(
            expression = "n = Given Mass (m) / Molar Mass (M)",
            nameEn = "Mole Concept",
            nameHi = "मोल संकल्पना",
            variablesEn = "n = number of moles; 1 mole = 6.022 × 10²³ particles (Avogadro's number)",
            variablesHi = "n = मोल की संख्या; 1 मोल = 6.022 × 10²³ कण (आवोगाद्रो संख्या)"
        ),
        FormulaBreakdown(
            expression = "2H₂ + O₂ → 2H₂O",
            nameEn = "Law of Conservation of Mass",
            nameHi = "द्रव्यमान संरक्षण का नियम",
            variablesEn = "Total atoms of each element on LHS (reactants) = RHS (products)",
            variablesHi = "अभिकारक और उत्पाद दोनों ओर प्रत्येक तत्व के परमाणुओं की संख्या बराबर होती है"
        ),
        FormulaBreakdown(
            expression = "PV = nRT",
            nameEn = "Ideal Gas Equation",
            nameHi = "आदर्श गैस समीकरण",
            variablesEn = "P = Pressure, V = Volume, n = moles, R = Gas constant, T = Temperature (Kelvin)",
            variablesHi = "P = दाब, V = आयतन, n = मोल, R = गैस स्थिरांक, T = ताप (केल्विन)"
        ),
        FormulaBreakdown(
            expression = "Molarity (M) = Moles of Solute / Volume of Solution (L)",
            nameEn = "Molarity Formula",
            nameHi = "मोलरता सूत्र",
            variablesEn = "Measures concentration of a solution in mol/L",
            variablesHi = "विलयन की सांद्रता mol/L में मापता है"
        ),
    )

    private val biologyFormulas = listOf(
        FormulaBreakdown(
            expression = "6CO₂ + 12H₂O —(Sunlight/Chlorophyll)→ C₆H₁₂O₆ + 6O₂ + 6H₂O",
            nameEn = "Photosynthesis Equation",
            nameHi = "प्रकाश संश्लेषण समीकरण",
            variablesEn = "Carbon dioxide + Water form Glucose and Oxygen in presence of sunlight",
            variablesHi = "सूर्य के प्रकाश और क्लोरोफिल की उपस्थिति में ग्लूकोज़ और ऑक्सीजन बनता है"
        ),
        FormulaBreakdown(
            expression = "C₆H₁₂O₆ + 6O₂ → 6CO₂ + 6H₂O + Energy (ATP)",
            nameEn = "Aerobic Respiration",
            nameHi = "वायवीय श्वसन",
            variablesEn = "Occurs in mitochondria; releases energy stored in ATP molecules",
            variablesHi = "माइटोकॉन्ड्रिया में होता है और ATP के रूप में ऊर्जा मुक्त होती है"
        ),
        FormulaBreakdown(
            expression = "BMI = Weight (kg) / [Height (m)]²",
            nameEn = "Body Mass Index",
            nameHi = "बॉडी मास इंडेक्स (BMI)",
            variablesEn = "Quick health ratio using mass in kg and height in metres",
            variablesHi = "भार (kg) और लंबाई (मीटर) से स्वास्थ्य अनुपात निकालने का सूत्र"
        ),
    )

    // -------- Verified Official NCERT Chapter Lists --------

    private val class10MathChapters: List<NcertChapterGuide> by lazy {
        val list = listOf(
            "Real Numbers" to "वास्तविक संख्याएँ",
            "Polynomials" to "बहुपद",
            "Pair of Linear Equations in Two Variables" to "दो चर वाले रैखिक समीकरण युग्म",
            "Quadratic Equations" to "द्विघात समीकरण",
            "Arithmetic Progressions" to "समांतर श्रेढ़ियाँ",
            "Triangles" to "त्रिभुज",
            "Coordinate Geometry" to "निर्देशांक ज्यामिति",
            "Introduction to Trigonometry" to "त्रिकोणमिति का परिचय",
            "Some Applications of Trigonometry" to "त्रिकोणमिति के कुछ अनुप्रयोग",
            "Circles" to "वृत्त",
            "Areas Related to Circles" to "वृत्तों से संबंधित क्षेत्रफल",
            "Surface Areas and Volumes" to "पृष्ठीय क्षेत्रफल और आयतन",
            "Statistics" to "सांख्यिकी",
            "Probability" to "प्रायिकता",
        )
        list.mapIndexed { idx, (en, hi) ->
            val f = mathFormulas[idx % mathFormulas.size]
            NcertChapterGuide(
                number = idx + 1,
                titleEn = en,
                titleHi = hi,
                summaryEn = "Complete in-app NCERT study guide for Class 10 Mathematics Chapter ${idx + 1}: $en. Understand theorems, formulas, solved steps, and practice questions right inside EduSphere.",
                summaryHi = "कक्षा 10 गणित अध्याय ${idx + 1}: $hi की संपूर्ण अध्ययन सामग्री सीधे ऐप में। प्रमेय, सूत्र, हल उदाहरण और महत्वपूर्ण प्रश्न तुरंत पढ़ें।",
                conceptsEn = listOf(
                    "Fundamental definitions and NCERT theorem statements for $en",
                    "Visual interpretation and geometric/algebraic reasoning",
                    "Standard board-exam question types with step-marking tips",
                    "Checking final units, signs, and boundary conditions"
                ),
                conceptsHi = listOf(
                    "$hi की मूल परिभाषाएँ और महत्वपूर्ण प्रमेय",
                    "चित्र और ज्यामितीय/बीजगणितीय समझ",
                    "बोर्ड परीक्षा में पूछे जाने वाले प्रश्न और अंक वितरण के टिप्स",
                    "अंतिम उत्तर में चिह्न, मात्रक और जाँच करने का तरीका"
                ),
                formulas = listOf(f, mathFormulas[(idx + 1) % mathFormulas.size]).distinctBy { it.expression },
                solvedProblemEn = when (idx + 1) {
                    1 -> "Find HCF(96, 404) by prime factorisation and hence find LCM(96, 404)."
                    4 -> "Find the roots of 2x² - 7x + 3 = 0 using the quadratic formula."
                    5 -> "Find the 10th term of the AP: 2, 7, 12, …"
                    8 -> "If sin A = 3/5, find cos A and tan A."
                    else -> "Solve a standard problem from $en using ${f.nameEn} (${f.expression})."
                },
                solvedProblemHi = when (idx + 1) {
                    1 -> "अभाज्य गुणनखंड विधि से HCF(96, 404) और फिर LCM(96, 404) ज्ञात कीजिए।"
                    4 -> "द्विघात सूत्र से 2x² - 7x + 3 = 0 के मूल ज्ञात कीजिए।"
                    5 -> "समान्तर श्रेणी 2, 7, 12, … का 10वाँ पद ज्ञात कीजिए।"
                    8 -> "यदि sin A = 3/5 हो, तो cos A और tan A ज्ञात कीजिए।"
                    else -> "${f.nameHi} (${f.expression}) की सहायता से $hi का एक मानक प्रश्न हल कीजिए।"
                },
                solvedStepsEn = when (idx + 1) {
                    1 -> "Step 1: 96 = 2⁵ × 3 and 404 = 2² × 101.\nStep 2: HCF = 2² = 4.\nStep 3: LCM × HCF = Product of numbers → LCM = (96 × 404) / 4 = 9696."
                    4 -> "Step 1: Compare with ax² + bx + c = 0 → a = 2, b = -7, c = 3.\nStep 2: D = b² - 4ac = (-7)² - 4(2)(3) = 49 - 24 = 25.\nStep 3: x = (7 ± √25) / 4 = (7 ± 5) / 4 → x = 3 or x = 1/2."
                    5 -> "Step 1: Given a = 2, d = 7 - 2 = 5, n = 10.\nStep 2: Formula aₙ = a + (n - 1)d.\nStep 3: a₁₀ = 2 + (10 - 1)(5) = 2 + 45 = 47."
                    8 -> "Step 1: sin A = P/H = 3/5 → P = 3k, H = 5k.\nStep 2: By Pythagoras: B = √(25k² - 9k²) = √(16k²) = 4k.\nStep 3: cos A = B/H = 4/5, tan A = P/B = 3/4."
                    else -> "Step 1: List Given values cleanly.\nStep 2: Apply ${f.expression}.\nStep 3: Simplify carefully (${f.variablesEn}).\nStep 4: Box the final answer."
                },
                solvedStepsHi = when (idx + 1) {
                    1 -> "चरण 1: 96 = 2⁵ × 3 और 404 = 2² × 101।\nचरण 2: HCF = 2² = 4।\nचरण 3: LCM = (96 × 404) / 4 = 9696।"
                    4 -> "चरण 1: ax² + bx + c = 0 से तुलना: a = 2, b = -7, c = 3।\nचरण 2: D = b² - 4ac = 49 - 24 = 25।\nचरण 3: x = (7 ± √25) / 4 → x = 3 या x = 1/2।"
                    5 -> "चरण 1: दिया है a = 2, d = 5, n = 10।\nचरण 2: सूत्र aₙ = a + (n - 1)d।\nचरण 3: a₁₀ = 2 + 9 × 5 = 47।"
                    8 -> "चरण 1: sin A = लंब/कर्ण = 3/5 → P = 3k, H = 5k।\nचरण 2: आधार B = √(25k² - 9k²) = 4k।\nचरण 3: cos A = 4/5, tan A = 3/4।"
                    else -> "चरण 1: दिए गए मान लिखें।\nचरण 2: सूत्र लगाएँ: ${f.expression}।\nचरण 3: चरण-दर-चरण हल करें (${f.variablesHi})।\nचरण 4: अंतिम उत्तर स्पष्ट रूप से लिखें।"
                },
                importantQsEn = listOf(
                    "State the key formula/theorem of $en and explain each variable.",
                    "Solve a 3-mark board-style application problem from Chapter ${idx + 1}.",
                    "Need a custom solution? Scan any textbook problem in the Doubt tab!"
                ),
                importantQsHi = listOf(
                    "$hi का मुख्य सूत्र/प्रमेय लिखिए और प्रत्येक संकेत का अर्थ समझाइए।",
                    "अध्याय ${idx + 1} से एक 3 अंक का महत्वपूर्ण प्रश्न हल कीजिए।",
                    "किसी भी अन्य प्रश्न के लिए डाउट टैब में फोटो स्कैन करें!"
                ),
                revisionEn = "• Remember: ${f.expression}\n• Always show Given → Formula → Substitution → Answer in board exams.\n• Practice 5 mixed problems daily for speed and accuracy.",
                revisionHi = "• याद रखें: ${f.expression}\n• परीक्षा में हमेशा दिया है → सूत्र → मान रखना → उत्तर के क्रम में लिखें।\n• प्रतिदिन कम से कम 5 प्रश्नों का अभ्यास करें।",
                diagramRes = R.drawable.img_visual_math,
                diagramCaptionEn = "Visual Math Diagram — Geometry & Equations",
                diagramCaptionHi = "गणित चित्र — ज्यामिति एवं समीकरण"
            )
        }
    }

    private val class10ScienceChapters: List<NcertChapterGuide> by lazy {
        val list = listOf(
            "Chemical Reactions and Equations" to "रासायनिक अभिक्रियाएँ एवं समीकरण",
            "Acids, Bases and Salts" to "अम्ल, क्षारक एवं लवण",
            "Metals and Non-metals" to "धातु एवं अधातु",
            "Carbon and its Compounds" to "कार्बन एवं उसके यौगिक",
            "Life Processes" to "जैव प्रक्रम",
            "Control and Coordination" to "नियंत्रण एवं समन्वय",
            "How do Organisms Reproduce?" to "जीव जनन कैसे करते हैं?",
            "Heredity" to "आनुवंशिकता",
            "Light – Reflection and Refraction" to "प्रकाश – परावर्तन तथा अपवर्तन",
            "The Human Eye and the Colourful World" to "मानव नेत्र तथा रंगबिरंगा संसार",
            "Electricity" to "विद्युत",
            "Magnetic Effects of Electric Current" to "विद्युत धारा के चुंबकीय प्रभाव",
            "Our Environment" to "हमारा पर्यावरण",
        )
        list.mapIndexed { idx, (en, hi) ->
            val ch = idx + 1
            val isChem = ch in 1..4
            val isBio = ch in 5..8 || ch == 13
            val diag = when {
                isChem -> R.drawable.img_visual_chemistry
                isBio -> R.drawable.img_visual_biology
                else -> R.drawable.img_visual_physics
            }
            val fList = when {
                isChem -> listOf(chemistryFormulas[idx % chemistryFormulas.size], chemistryFormulas[(idx + 1) % chemistryFormulas.size])
                isBio -> listOf(biologyFormulas[idx % biologyFormulas.size])
                else -> listOf(physicsFormulas[idx % physicsFormulas.size], physicsFormulas[(idx + 1) % physicsFormulas.size])
            }.distinctBy { it.expression }
            val leadF = fList.first()
            NcertChapterGuide(
                number = ch,
                titleEn = en,
                titleHi = hi,
                summaryEn = "In-app NCERT study guide for Class 10 Science Chapter $ch: $en. Learn definitions, chemical equations/formulas, diagrams, and exam-ready solved answers offline inside EduSphere.",
                summaryHi = "कक्षा 10 विज्ञान अध्याय $ch: $hi की संपूर्ण अध्ययन सामग्री। परिभाषाएँ, रासायनिक समीकरण/सूत्र, चित्र और महत्वपूर्ण उत्तर सीधे ऐप के अंदर पढ़ें।",
                conceptsEn = listOf(
                    "Clear concept overview and real-life applications of $en",
                    "Key equations, SI units, and labelled diagram points",
                    "Difference-based questions and assertion–reason highlights",
                    "Board-exam presentation tips for crisp, full-mark answers"
                ),
                conceptsHi = listOf(
                    "$hi की सरल व्याख्या और दैनिक जीवन में उपयोग",
                    "मुख्य समीकरण, SI मात्रक और चित्र के नामांकित भाग",
                    "अंतर बताओ (Difference) और कारण-कथन प्रश्न बिंदु",
                    "बोर्ड परीक्षा में पूरे अंक पाने के लिए उत्तर लिखने के टिप्स"
                ),
                formulas = fList,
                solvedProblemEn = when (ch) {
                    1 -> "Balance the equation: H₂ + O₂ → H₂O and state the type of reaction."
                    2 -> "A solution has pH 3 and another has pH 10. Which is acidic and which is basic?"
                    11 -> "A 12 V battery is connected across a 4 Ω resistor. Find the electric current (I)."
                    else -> "Explain ${leadF.nameEn} (${leadF.expression}) with a neat example."
                },
                solvedProblemHi = when (ch) {
                    1 -> "समीकरण को संतुलित कीजिए: H₂ + O₂ → H₂O और अभिक्रिया का प्रकार लिखिए।"
                    2 -> "एक विलयन का pH 3 है और दूसरे का pH 10। कौन अम्लीय है और कौन क्षारीय?"
                    11 -> "12 V की बैटरी 4 Ω प्रतिरोधक से जुड़ी है। विद्युत धारा (I) ज्ञात कीजिए।"
                    else -> "${leadF.nameHi} (${leadF.expression}) को एक सरल उदाहरण सहित समझाइए।"
                },
                solvedStepsEn = when (ch) {
                    1 -> "Step 1: Unbalanced: H₂ + O₂ → H₂O (2 O on left, 1 O on right).\nStep 2: Multiply H₂O by 2 → H₂ + O₂ → 2H₂O.\nStep 3: Multiply H₂ by 2 → 2H₂ + O₂ → 2H₂O (Balanced! Combination reaction)."
                    2 -> "Step 1: Remember pH < 7 is Acidic, pH = 7 is Neutral, pH > 7 is Basic.\nStep 2: pH 3 < 7 → Acidic (higher H⁺ concentration).\nStep 3: pH 10 > 7 → Basic / Alkaline (lower H⁺, higher OH⁻)."
                    11 -> "Step 1: Given V = 12 V, R = 4 Ω.\nStep 2: By Ohm's Law: V = I × R → I = V / R.\nStep 3: I = 12 / 4 = 3 A (Ampere)."
                    else -> "Step 1: State the law/equation clearly: ${leadF.expression}.\nStep 2: Define every term (${leadF.variablesEn}).\nStep 3: Draw a neat labelled diagram and highlight the result."
                },
                solvedStepsHi = when (ch) {
                    1 -> "चरण 1: असंतुलित: H₂ + O₂ → H₂O।\nचरण 2: ऑक्सीजन संतुलित करने पर: H₂ + O₂ → 2H₂O।\nचरण 3: हाइड्रोजन संतुलित करने पर: 2H₂ + O₂ → 2H₂O (संयोजन अभिक्रिया)।"
                    2 -> "चरण 1: नियम: pH < 7 अम्लीय, pH = 7 उदासीन, pH > 7 क्षारीय।\nचरण 2: pH 3 अम्लीय है।\nचरण 3: pH 10 क्षारीय है।"
                    11 -> "चरण 1: दिया है V = 12 V, R = 4 Ω।\nचरण 2: ओम के नियम से I = V / R।\nचरण 3: I = 12 / 4 = 3 A (एम्पियर)।"
                    else -> "चरण 1: मुख्य नियम/समीकरण लिखें: ${leadF.expression}।\nचरण 2: सभी प्रतीकों का अर्थ समझाएँ (${leadF.variablesHi})।\nचरण 3: साफ़ नामांकित चित्र बनाकर उदाहरण लिखें।"
                },
                importantQsEn = listOf(
                    "Explain the core principle of $en with a labelled diagram.",
                    "Write and explain the formula/equation: ${leadF.expression}.",
                    "Scan any NCERT exercise question in the Doubt tab for instant step-by-step answers."
                ),
                importantQsHi = listOf(
                    "नामांकित चित्र सहित $hi का मुख्य सिद्धांत समझाइए।",
                    "सूत्र/समीकरण लिखकर समझाइए: ${leadF.expression}।",
                    "किसी भी अभ्यास प्रश्न का हल पाने के लिए डाउट टैब में फोटो स्कैन करें।"
                ),
                revisionEn = "• Master the diagram shown above for quick visual memory.\n• Revise key equation: ${leadF.expression}.\n• Always mention SI units in Physics/Chemistry numericals.",
                revisionHi = "• ऊपर दिए गए चित्र का अभ्यास करें — परीक्षा में चित्र के अलग अंक मिलते हैं।\n• मुख्य सूत्र दोहराएँ: ${leadF.expression}।\n• संख्यात्मक प्रश्नों में SI मात्रक लिखना न भूलें।",
                diagramRes = diag,
                diagramCaptionEn = when {
                    isChem -> "Atomic Structure, Balanced Reactions & pH Scale"
                    isBio -> "Cell Structure & Biological Processes"
                    else -> "Ohm's Law Circuit & Light Dispersion through Prism"
                },
                diagramCaptionHi = when {
                    isChem -> "परमाणु संरचना, संतुलित अभिक्रिया एवं pH स्केल"
                    isBio -> "कोशिका संरचना एवं जैव प्रक्रम"
                    else -> "ओम का नियम परिपथ एवं प्रिज्म द्वारा प्रकाश वर्ण विक्षेपण"
                }
            )
        }
    }

    private val class9MathChapters: List<NcertChapterGuide> by lazy {
        val titles = listOf(
            "Number Systems" to "संख्या पद्धति",
            "Polynomials" to "बहुपद",
            "Coordinate Geometry" to "निर्देशांक ज्यामिति",
            "Linear Equations in Two Variables" to "दो चरों वाले रैखिक समीकरण",
            "Introduction to Euclid's Geometry" to "यूक्लिड की ज्यामिति का परिचय",
            "Lines and Angles" to "रेखाएँ और कोण",
            "Triangles" to "त्रिभुज",
            "Quadrilaterals" to "चतुर्भुज",
            "Circles" to "वृत्त",
            "Heron's Formula" to "हीरोन का सूत्र",
            "Surface Areas and Volumes" to "पृष्ठीय क्षेत्रफल और आयतन",
            "Statistics" to "सांख्यिकी",
        )
        buildSubjectChapters(
            NcertBook("c9_math_ref", 9, "Mathematics", "गणित", "Mathematics", "गणित", "iemh1", 12, "both", "#1D4ED8"),
            titles,
            mathFormulas
        )
    }

    private val class9ScienceChapters: List<NcertChapterGuide> by lazy {
        val titles = listOf(
            "Matter in Our Surroundings" to "हमारे आस-पास के पदार्थ",
            "Is Matter Around Us Pure?" to "क्या हमारे आस-पास के पदार्थ शुद्ध हैं?",
            "Atoms and Molecules" to "परमाणु एवं अणु",
            "Structure of the Atom" to "परमाणु की संरचना",
            "The Fundamental Unit of Life" to "जीवन की मौलिक इकाई",
            "Tissues" to "ऊतक",
            "Motion" to "गति",
            "Force and Laws of Motion" to "बल तथा गति के नियम",
            "Gravitation" to "गुरुत्वाकर्षण",
            "Work and Energy" to "कार्य तथा ऊर्जा",
            "Sound" to "ध्वनि",
            "Improvement in Food Resources" to "खाद्य संसाधनों में सुधार",
        )
        buildSubjectChapters(
            NcertBook("c9_sci_ref", 9, "Science", "विज्ञान", "Science", "विज्ञान", "iesc1", 12, "both", "#0F766E"),
            titles,
            physicsFormulas + chemistryFormulas + biologyFormulas
        )
    }

    private fun physicsTitlesFor(code: String): List<Pair<String, String>> = when (code) {
        "keph1" -> listOf(
            "Units and Measurements" to "मात्रक और मापन",
            "Motion in a Straight Line" to "सरल रेखा में गति",
            "Motion in a Plane" to "समतल में गति",
            "Laws of Motion" to "गति के नियम",
            "Work, Energy and Power" to "कार्य, ऊर्जा और शक्ति",
            "System of Particles and Rotational Motion" to "कणों के निकाय तथा घूर्णी गति",
            "Gravitation" to "गुरुत्वाकर्षण",
        )
        "keph2" -> listOf(
            "Mechanical Properties of Solids" to "ठोसों के यांत्रिक गुण",
            "Mechanical Properties of Fluids" to "तरलों के यांत्रिक गुण",
            "Thermal Properties of Matter" to "द्रव्य के तापीय गुण",
            "Thermodynamics" to "ऊष्मागतिकी",
            "Kinetic Theory" to "अणुगति सिद्धांत",
            "Oscillations" to "दोलन",
            "Waves" to "तरंगें",
        )
        "leph1" -> listOf(
            "Electric Charges and Fields" to "वैद्युत आवेश तथा क्षेत्र",
            "Electrostatic Potential and Capacitance" to "स्थिर वैद्युत विभव तथा धारिता",
            "Current Electricity" to "विद्युत धारा",
            "Moving Charges and Magnetism" to "गतिमान आवेश और चुंबकत्व",
            "Magnetism and Matter" to "चुंबकत्व एवं द्रव्य",
            "Electromagnetic Induction" to "वैद्युत चुंबकीय प्रेरण",
            "Alternating Current" to "प्रत्यावर्ती धारा",
            "Electromagnetic Waves" to "वैद्युत चुंबकीय तरंगें",
        )
        else -> listOf(
            "Ray Optics and Optical Instruments" to "किरण प्रकाशिकी एवं प्रकाशिक यंत्र",
            "Wave Optics" to "तरंग प्रकाशिकी",
            "Dual Nature of Radiation and Matter" to "विकिरण तथा द्रव्य की द्वैत प्रकृति",
            "Atoms" to "परमाणु",
            "Nuclei" to "नाभिक",
            "Semiconductor Electronics" to "अर्धचालक इलेक्ट्रॉनिकी",
        )
    }

    private fun chemistryTitlesFor(code: String): List<Pair<String, String>> = when (code) {
        "kech1" -> listOf(
            "Some Basic Concepts of Chemistry" to "रसायन विज्ञान की कुछ मूल अवधारणाएँ",
            "Structure of Atom" to "परमाणु की संरचना",
            "Classification of Elements" to "तत्वों का वर्गीकरण",
            "Chemical Bonding and Molecular Structure" to "रासायनिक आबंधन तथा आणविक संरचना",
            "Thermodynamics" to "ऊष्मागतिकी",
            "Equilibrium" to "साम्यावस्था",
        )
        "kech2" -> listOf(
            "Redox Reactions" to "अपचयोपचय अभिक्रियाएँ",
            "Organic Chemistry Basics" to "कार्बनिक रसायन: कुछ आधारभूत सिद्धांत",
            "Hydrocarbons" to "हाइड्रोकार्बन",
        )
        "lech1" -> listOf(
            "Solutions" to "विलयन",
            "Electrochemistry" to "वैद्युत रसायन",
            "Chemical Kinetics" to "रासायनिक बलगतिकी",
            "d and f Block Elements" to "d- एवं f- ब्लॉक के तत्व",
            "Coordination Compounds" to "उपसहसंयोजन यौगिक",
        )
        else -> listOf(
            "Haloalkanes and Haloarenes" to "हैलोऐल्केन तथा हैलोऐरीन",
            "Alcohols, Phenols and Ethers" to "ऐल्कोहॉल, फ़ीनॉल एवं ईथर",
            "Aldehydes, Ketones and Carboxylic Acids" to "ऐल्डिहाइड, कीटोन एवं कार्बोक्सिलिक अम्ल",
            "Amines" to "ऐमीन",
            "Biomolecules" to "जैव-अणु",
        )
    }

    private fun seniorMathTitlesFor(code: String): List<Pair<String, String>> = when (code) {
        "lemh1" -> listOf(
            "Relations and Functions" to "संबंध एवं फलन",
            "Inverse Trigonometric Functions" to "प्रतिलोम त्रिकोणमितीय फलन",
            "Matrices" to "आव्यूह",
            "Determinants" to "सारणिक",
            "Continuity and Differentiability" to "सांतत्य तथा अवकलनीयता",
            "Application of Derivatives" to "अवकलज के अनुप्रयोग",
        )
        "lemh2" -> listOf(
            "Integrals" to "समाकलन",
            "Application of Integrals" to "समाकलनों के अनुप्रयोग",
            "Differential Equations" to "अवकल समीकरण",
            "Vector Algebra" to "सदिश बीजगणित",
            "Three Dimensional Geometry" to "त्रिविमीय ज्यामिति",
            "Linear Programming" to "रैखिक प्रोग्रामन",
            "Probability" to "प्रायिकता",
        )
        else -> listOf(
            "Sets" to "समुच्चय",
            "Relations and Functions" to "संबंध एवं फलन",
            "Trigonometric Functions" to "त्रिकोणमितीय फलन",
            "Complex Numbers" to "सम्मिश्र संख्याएँ",
            "Linear Inequalities" to "रैखिक असमिकाएँ",
            "Permutations and Combinations" to "क्रमचय और संचय",
            "Binomial Theorem" to "द्विपद प्रमेय",
            "Sequences and Series" to "अनुक्रम तथा श्रेणी",
            "Straight Lines" to "सरल रेखाएँ",
            "Conic Sections" to "शंकु परिच्छेद",
            "3D Geometry Intro" to "त्रिविमीय ज्यामिति का परिचय",
            "Limits and Derivatives" to "सीमा और अवकलज",
            "Statistics" to "सांख्यिकी",
            "Probability" to "प्रायिकता",
        )
    }

    private fun biologyTitlesFor(code: String): List<Pair<String, String>> = when (code) {
        "lebo1" -> listOf(
            "Sexual Reproduction in Flowering Plants" to "पुष्पी पादपों में लैंगिक जनन",
            "Human Reproduction" to "मानव जनन",
            "Reproductive Health" to "जनन स्वास्थ्य",
            "Principles of Inheritance" to "वंशागति के सिद्धांत",
            "Molecular Basis of Inheritance" to "वंशागति के आणविक आधार",
            "Evolution" to "विकास",
            "Human Health and Disease" to "मानव स्वास्थ्य तथा रोग",
            "Microbes in Human Welfare" to "मानव कल्याण में सूक्ष्मजीव",
            "Biotechnology Principles" to "जैव प्रौद्योगिकी सिद्धांत",
            "Biotechnology Applications" to "जैव प्रौद्योगिकी उपयोग",
            "Organisms and Populations" to "जीव और समष्टियाँ",
            "Ecosystem" to "पारितंत्र",
            "Biodiversity and Conservation" to "जैव विविधता एवं संरक्षण",
        )
        else -> listOf(
            "The Living World" to "जीव जगत",
            "Biological Classification" to "जीव जगत का वर्गीकरण",
            "Plant Kingdom" to "वनस्पति जगत",
            "Animal Kingdom" to "प्राणि जगत",
            "Morphology of Flowering Plants" to "पुष्पी पादपों की आकारिकी",
            "Anatomy of Flowering Plants" to "पुष्पी पादपों का शरीर",
            "Structural Organisation in Animals" to "प्राणियों में संरचनात्मक संगठन",
            "Cell: The Unit of Life" to "कोशिका: जीवन की इकाई",
            "Biomolecules" to "जैव अणु",
            "Cell Cycle and Division" to "कोशिका चक्र और विभाजन",
            "Photosynthesis in Higher Plants" to "उच्च पादपों में प्रकाश संश्लेषण",
            "Respiration in Plants" to "पादप में श्वसन",
            "Plant Growth and Development" to "पादप वृद्धि एवं परिवर्धन",
            "Breathing and Exchange of Gases" to "श्वसन और गैसों का विनिमय",
            "Body Fluids and Circulation" to "शरीर द्रव तथा परिसंचरण",
            "Excretory Products" to "उत्सर्जी उत्पाद",
            "Locomotion and Movement" to "गमन एवं संचलन",
            "Neural Control" to "तंत्रिकीय नियंत्रण",
            "Chemical Coordination" to "रासायनिक समन्वय",
        )
    }
}
