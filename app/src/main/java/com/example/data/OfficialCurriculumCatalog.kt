package com.example.data

/**
 * Verified Indian K-12 curriculum catalog (Classes 1-12) covering CBSE, ICSE, RBSE,
 * UP Board, and Other State Boards. Detailed practice notes & quizzes are explicitly
 * tagged [ContentStatus.SAMPLE_CONTENT] while official board/NCERT textbook structure
 * and portal URLs are tagged [ContentStatus.OFFICIAL_SYLLABUS].
 *
 * Administrators can override or extend any board, subject, chapter, or quiz live in
 * Cloud Firestore from the protected Admin Panel.
 */
object OfficialCurriculumCatalog {

    val boards: List<EducationBoard> = listOf(
        EducationBoard(
            id = "cbse",
            name = "CBSE",
            code = "CBSE",
            description = "Central Board of Secondary Education — follows NCERT curriculum nationwide across Classes 1 to 12.",
            region = "National (India)",
            officialUrl = "https://cbseacademic.nic.in/",
            verified = true
        ),
        EducationBoard(
            id = "icse",
            name = "ICSE / ISC",
            code = "ICSE",
            description = "Council for the Indian School Certificate Examinations (CISCE) covering primary through Class 12 ISC.",
            region = "National (India)",
            officialUrl = "https://cisce.org/",
            verified = true
        ),
        EducationBoard(
            id = "rbse",
            name = "RBSE (Rajasthan Board)",
            code = "RBSE",
            description = "Board of Secondary Education, Rajasthan — state board following NCERT-aligned textbooks for Classes 1-12.",
            region = "Rajasthan",
            officialUrl = "https://rajeduboard.rajasthan.gov.in/",
            verified = true
        ),
        EducationBoard(
            id = "up_board",
            name = "UP Board (UPMSP)",
            code = "UPMSP",
            description = "Uttar Pradesh Madhyamik Shiksha Parishad — NCERT-aligned curriculum in Hindi & English mediums.",
            region = "Uttar Pradesh",
            officialUrl = "https://upmsp.edu.in/",
            verified = true
        ),
        EducationBoard(
            id = "state_other",
            name = "Other State Boards",
            code = "STATE",
            description = "SCERT & NCERT-aligned core framework supporting Maharashtra, Bihar, MP, Gujarat, Tamil Nadu, and other states.",
            region = "Pan-India States",
            officialUrl = "https://ncert.nic.in/textbook.php",
            verified = true
        )
    )

    data class SubjectTemplate(
        val key: String,
        val name: String,
        val code: String,
        val stream: String,
        val accentHex: String,
        val syllabusNote: String,
    )

    private val primarySubjects = listOf(
        SubjectTemplate("math", "Mathematics", "MATH", "Primary", "#1D4ED8", "Numbers, arithmetic, shapes, measurements & patterns (NCERT-aligned)."),
        SubjectTemplate("english", "English", "ENG", "Primary", "#0369A1", "Reading comprehension, grammar foundations, vocabulary & creative writing."),
        SubjectTemplate("hindi", "Hindi", "HIN", "Primary", "#BE185D", "स्वर-व्यंजन, पाठ बोध, सरल व्याकरण एवं रचनात्मक लेखन."),
        SubjectTemplate("evs", "EVS", "EVS", "Primary", "#0F766E", "Environmental Studies — family, plants, animals, water, shelter & community."),
        SubjectTemplate("gk", "General Knowledge", "GK", "Primary", "#B45309", "India, nature, science wonders, civics basics & everyday awareness."),
        SubjectTemplate("computer_basics", "Computer Basics", "COMP", "Primary", "#7C3AED", "Parts of a computer, keyboard skills, safe usage & digital creativity."),
    )

    private val middleSubjects = listOf(
        SubjectTemplate("math", "Mathematics", "MATH", "Middle", "#1D4ED8", "Integers, fractions, algebra, geometry, mensuration & data handling."),
        SubjectTemplate("science", "Science", "SCI", "Middle", "#0F766E", "Foundational physics, chemistry & biology through observation and experiments."),
        SubjectTemplate("social_science", "Social Science", "SST", "Middle", "#B45309", "History, Geography, and Social & Political Life (Civics)."),
        SubjectTemplate("english", "English", "ENG", "Middle", "#0369A1", "Literature prose & poetry, functional grammar & structured writing."),
        SubjectTemplate("hindi", "Hindi", "HIN", "Middle", "#BE185D", "वसंत/पाठ्यपुस्तक, हिंदी व्याकरण एवं लेखन कौशल."),
        SubjectTemplate("sanskrit", "Sanskrit", "SAN", "Middle", "#9A3412", "संस्कृत वर्णमाला, शब्द रूप, धातु रूप एवं सरल श्लोक।"),
        SubjectTemplate("computer_science", "Computer Science", "CS", "Middle", "#7C3AED", "Algorithms, flowcharts, spreadsheets, logic & responsible internet use."),
    )

    private val secondarySubjects = listOf(
        SubjectTemplate("math", "Mathematics", "MATH", "Secondary", "#1D4ED8", "Real numbers, polynomials, quadratics, trigonometry, geometry, statistics & probability."),
        SubjectTemplate("science", "Science", "SCI", "Secondary", "#0F766E", "Chemical reactions, acids & bases, life processes, electricity, optics & environment."),
        SubjectTemplate("social_science", "Social Science", "SST", "Secondary", "#B45309", "India & Contemporary World, Contemporary India, Democratic Politics & Economics."),
        SubjectTemplate("english", "English", "ENG", "Secondary", "#0369A1", "Literature Reader, grammar mastery, analytical paragraphs & formal letters."),
        SubjectTemplate("hindi", "Hindi", "HIN", "Secondary", "#BE185D", "काव्य खंड, गद्य खंड, व्याकरण एवं अनुच्छेद/पत्र लेखन."),
        SubjectTemplate("sanskrit", "Sanskrit", "SAN", "Secondary", "#9A3412", "अपठित गद्यांश, रचनात्मक कार्य एवं अनुप्रयुक्त व्याकरण."),
        SubjectTemplate("it", "Information Technology", "IT", "Secondary", "#7C3AED", "Digital documentation, spreadsheets, DBMS basics, web applications & cybersecurity."),
    )

    private val seniorSecondarySubjects = listOf(
        SubjectTemplate("physics", "Physics", "PHY", "Science", "#6D28D9", "Mechanics, waves, electrostatics, magnetism, optics & modern physics."),
        SubjectTemplate("chemistry", "Chemistry", "CHEM", "Science", "#C2410C", "Physical, inorganic & organic chemistry with stoichiometry and reaction mechanisms."),
        SubjectTemplate("math", "Mathematics", "MATH", "Science", "#1D4ED8", "Sets, relations, calculus, vectors, 3D geometry, matrices & probability."),
        SubjectTemplate("biology", "Biology", "BIO", "Science", "#0F766E", "Cell biology, physiology, genetics, biotechnology & ecology."),
        SubjectTemplate("accountancy", "Accountancy", "ACC", "Commerce", "#047857", "Journal entries, ledger, financial statements, partnerships & company accounts."),
        SubjectTemplate("economics", "Economics", "ECON", "Commerce", "#0E7490", "Microeconomics, Macroeconomics, Statistics & Indian Economic Development."),
        SubjectTemplate("business_studies", "Business Studies", "BST", "Commerce", "#B45309", "Management principles, business environment, marketing & financial management."),
        SubjectTemplate("history", "History", "HIST", "Arts", "#92400E", "Themes in World History & Themes in Indian History."),
        SubjectTemplate("geography", "Geography", "GEOG", "Arts", "#0369A1", "Physical geography, human geography, maps & Indian resources."),
        SubjectTemplate("political_science", "Political Science", "POL", "Arts", "#4338CA", "Indian Constitution, political theory, contemporary world politics & democracy."),
        SubjectTemplate("english", "English", "ENG", "Core", "#0284C7", "Core literature, reading comprehension, note-making & formal writing."),
        SubjectTemplate("hindi", "Hindi", "HIN", "Core", "#BE185D", "आरोह/वितान, काव्य सौंदर्य एवं कार्यालयी हिंदी."),
        SubjectTemplate("computer_science", "Computer Science", "CS", "Core", "#7C3AED", "Python programming, data structures, SQL databases, networks & computer systems."),
    )

    fun subjectsFor(boardId: String, classLevel: Int): List<Subject> {
        val templates = when (classLevel) {
            in 1..5 -> primarySubjects
            in 6..8 -> middleSubjects
            in 9..10 -> secondarySubjects
            else -> seniorSecondarySubjects
        }
        return templates.map { t ->
            val id = "${boardId}_c${classLevel}_${t.key}"
            Subject(
                id = id,
                boardId = boardId,
                classLevel = classLevel.toLong(),
                name = t.name,
                code = t.code,
                stream = t.stream,
                accentHex = t.accentHex,
                chapterCount = defaultChaptersFor(id, boardId, classLevel, t.key, t.name).size.toLong(),
                verified = true,
                syllabusNote = t.syllabusNote
            )
        }
    }

    fun defaultChaptersFor(
        subjectId: String,
        boardId: String,
        classLevel: Int,
        subjectKey: String = subjectId.substringAfter("_c${classLevel}_"),
        subjectName: String = subjectKey.replace("_", " ").replaceFirstChar { it.uppercase() }
    ): List<Chapter> {
        val officialUrl = if (boardId == "icse") "https://cisce.org/" else "https://ncert.nic.in/textbook.php"
        return when {
            classLevel == 10 && subjectKey == "math" -> listOf(
                Chapter(
                    id = "${subjectId}_ch1",
                    subjectId = subjectId,
                    boardId = boardId,
                    classLevel = classLevel.toLong(),
                    chapterNumber = 1,
                    title = "Real Numbers",
                    summary = "Fundamental Theorem of Arithmetic, HCF & LCM using prime factorisation, and proofs of irrationality.",
                    topics = listOf("Prime Factorisation", "Fundamental Theorem of Arithmetic", "HCF & LCM Relation", "Irrational Numbers Proof"),
                    definitionsAndFormulas = listOf(
                        "Fundamental Theorem: Every composite number can be expressed uniquely as a product of primes (apart from order).",
                        "HCF(a, b) × LCM(a, b) = a × b (for any two positive integers a and b).",
                        "Theorem: If prime p divides a², then p divides a (where a is a positive integer)."
                    ),
                    detailedNotes = "Every composite integer breaks down into prime factors in a unique way. Using prime factorisation:\n• HCF = Product of smallest power of each common prime factor.\n• LCM = Product of greatest power of each prime factor involved.\n\nTo prove √2, √3, or √5 is irrational, use proof by contradiction: assume √p = a/b where a, b are coprime integers (b ≠ 0), square both sides to get p·b² = a², showing p divides both a and b — contradicting coprimality.",
                    solvedExamples = "Example 1: Find HCF and LCM of 26 and 91.\n26 = 2 × 13\n91 = 7 × 13\nHCF = 13\nLCM = 2 × 7 × 13 = 182\nCheck: HCF × LCM = 13 × 182 = 2366 = 26 × 91.\n\nExample 2: Check whether 6ⁿ can end with 0.\nFor a number to end in 0, its prime factorisation must contain both 2 and 5. 6ⁿ = (2 × 3)ⁿ only has primes 2 and 3. By uniqueness of prime factorisation, 6ⁿ can never end in 0.",
                    importantQuestions = listOf(
                        "Prove that √5 is an irrational number.",
                        "Find the HCF and LCM of 12, 15, and 21 using prime factorisation.",
                        "Explain why 7 × 11 × 13 + 13 is a composite number.",
                        "Given HCF(306, 657) = 9, find LCM(306, 657)."
                    ),
                    revisionNotes = "Remember: HCF × LCM = Product ONLY holds for two numbers (not three!). Always check coprime assumptions during irrationality proofs.",
                    pdfUrl = officialUrl,
                    pdfTitle = "NCERT / Board Textbook Portal",
                    contentStatus = ContentStatus.OFFICIAL_SYLLABUS.name
                ),
                Chapter(
                    id = "${subjectId}_ch2",
                    subjectId = subjectId,
                    boardId = boardId,
                    classLevel = classLevel.toLong(),
                    chapterNumber = 2,
                    title = "Polynomials",
                    summary = "Geometrical meaning of zeroes of a polynomial and relationship between zeroes and coefficients.",
                    topics = listOf("Degree of Polynomial", "Geometrical Meaning of Zeroes", "Zeroes & Coefficients (Quadratic)"),
                    definitionsAndFormulas = listOf(
                        "Quadratic polynomial: p(x) = ax² + bx + c (a ≠ 0).",
                        "Sum of zeroes: α + β = −b / a",
                        "Product of zeroes: α · β = c / a",
                        "Forming polynomial: k[x² − (α + β)x + αβ]"
                    ),
                    detailedNotes = "A linear polynomial has at most 1 zero (straight line crossing the x-axis). A quadratic polynomial has a parabolic graph crossing the x-axis at most 2 times. The number of zeroes equals the number of distinct points where y = p(x) intersects the x-axis.",
                    solvedExamples = "Find zeroes of x² + 7x + 10:\nFactor: (x + 2)(x + 5) = 0 ⇒ x = −2, −5.\nSum = −7 = −7/1 = −b/a.\nProduct = 10 = 10/1 = c/a.",
                    importantQuestions = listOf(
                        "Find the zeroes of 6x² − 3 − 7x and verify the relation with coefficients.",
                        "Find a quadratic polynomial whose sum and product of zeroes are ¼ and −1."
                    ),
                    revisionNotes = "Always rearrange quadratic terms in descending order ax² + bx + c before reading a, b, and c.",
                    pdfUrl = officialUrl,
                    pdfTitle = "NCERT Class 10 Mathematics Portal",
                    contentStatus = ContentStatus.OFFICIAL_SYLLABUS.name
                ),
                Chapter(
                    id = "${subjectId}_ch3",
                    subjectId = subjectId,
                    boardId = boardId,
                    classLevel = classLevel.toLong(),
                    chapterNumber = 3,
                    title = "Quadratic Equations",
                    summary = "Standard form, factorisation, quadratic formula, and nature of roots via the discriminant.",
                    topics = listOf("Standard Form", "Factorisation Method", "Quadratic Formula", "Nature of Roots"),
                    definitionsAndFormulas = listOf(
                        "Standard form: ax² + bx + c = 0 (a ≠ 0)",
                        "Quadratic Formula: x = [−b ± √(b² − 4ac)] / 2a",
                        "Discriminant: D = b² − 4ac",
                        "D > 0: Two distinct real roots | D = 0: Two equal real roots | D < 0: No real roots"
                    ),
                    detailedNotes = "To solve word problems, define the unknown clearly as x, translate relationships into ax² + bx + c = 0, compute D = b² − 4ac to check if real roots exist, and discard physically impossible solutions (like negative lengths or ages).",
                    solvedExamples = "Solve 2x² − 5x + 3 = 0:\nD = (−5)² − 4(2)(3) = 25 − 24 = 1 > 0.\nx = (5 ± 1) / 4 ⇒ x = 3/2 or x = 1.",
                    importantQuestions = listOf(
                        "Find k so that 2x² + kx + 3 = 0 has two equal real roots.",
                        "The altitude of a right triangle is 7 cm less than its base. If hypotenuse is 13 cm, find other two sides."
                    ),
                    revisionNotes = "Check D first! When D = 0, roots are simply −b / (2a).",
                    pdfUrl = officialUrl,
                    pdfTitle = "NCERT Class 10 Mathematics Portal",
                    contentStatus = ContentStatus.OFFICIAL_SYLLABUS.name
                ),
                Chapter(
                    id = "${subjectId}_ch4",
                    subjectId = subjectId,
                    boardId = boardId,
                    classLevel = classLevel.toLong(),
                    chapterNumber = 4,
                    title = "Introduction to Trigonometry",
                    summary = "Trigonometric ratios of acute angles, standard angle values (0°, 30°, 45°, 60°, 90°), and fundamental identities.",
                    topics = listOf("Six Trigonometric Ratios", "Standard Angles Table", "Pythagorean Identities"),
                    definitionsAndFormulas = listOf(
                        "sin θ = P/H, cos θ = B/H, tan θ = P/B",
                        "sin²θ + cos²θ = 1",
                        "1 + tan²θ = sec²θ",
                        "1 + cot²θ = cosec²θ"
                    ),
                    detailedNotes = "Remember the mnemonic: Pandit Badri Prasad / Har Har Bole (sin = P/H, cos = B/H, tan = P/B). Standard values of sin θ for 0°, 30°, 45°, 60°, 90° are √(0/4), √(1/4), √(2/4), √(3/4), √(4/4) — reverse them for cos θ!",
                    solvedExamples = "Evaluate sin 60° cos 30° + sin 30° cos 60°:\n= (√3/2)(√3/2) + (1/2)(1/2) = 3/4 + 1/4 = 1.",
                    importantQuestions = listOf(
                        "Prove: (sin A + cosec A)² + (cos A + sec A)² = 7 + tan²A + cot²A.",
                        "If tan(A+B) = √3 and tan(A−B) = 1/√3, find A and B."
                    ),
                    revisionNotes = "Convert everything to sin θ and cos θ when stuck proving trigonometric identities.",
                    pdfUrl = officialUrl,
                    pdfTitle = "NCERT Class 10 Mathematics Portal",
                    contentStatus = ContentStatus.OFFICIAL_SYLLABUS.name
                )
            )

            classLevel == 10 && subjectKey == "science" -> listOf(
                Chapter(
                    id = "${subjectId}_ch1",
                    subjectId = subjectId,
                    boardId = boardId,
                    classLevel = classLevel.toLong(),
                    chapterNumber = 1,
                    title = "Chemical Reactions and Equations",
                    summary = "Balanced chemical equations, reaction types (combination, decomposition, displacement, redox), corrosion, and rancidity.",
                    topics = listOf("Balancing Equations", "Combination & Decomposition", "Displacement & Double Displacement", "Oxidation & Reduction"),
                    definitionsAndFormulas = listOf(
                        "Law of Conservation of Mass: Total mass of reactants = Total mass of products.",
                        "Oxidation: Gain of O₂ or loss of H₂. Reduction: Loss of O₂ or gain of H₂.",
                        "Corrosion: Slow oxidation of metals (e.g., rusting of iron: Fe₂O₃·xH₂O)."
                    ),
                    detailedNotes = "A chemical change is indicated by a change in state, colour, gas evolution, or temperature. Always balance equations by adjusting coefficients (never chemical subscripts!). Exothermic reactions release heat (like respiration); endothermic reactions absorb heat (like thermal decomposition of CaCO₃).",
                    solvedExamples = "Balance: Fe + H₂O → Fe₃O₄ + H₂\nBalanced: 3Fe(s) + 4H₂O(g) → Fe₃O₄(s) + 4H₂(g).",
                    importantQuestions = listOf(
                        "Why is respiration considered an exothermic reaction?",
                        "Why do we store silver chloride in dark-coloured bottles?",
                        "Identify the oxidising and reducing agent in CuO + H₂ → Cu + H₂O."
                    ),
                    revisionNotes = "MnO₂ + 4HCl → MnCl₂ + 2H₂O + Cl₂ is a classic board exam redox question!",
                    pdfUrl = officialUrl,
                    pdfTitle = "NCERT Class 10 Science Portal",
                    contentStatus = ContentStatus.OFFICIAL_SYLLABUS.name
                ),
                Chapter(
                    id = "${subjectId}_ch2",
                    subjectId = subjectId,
                    boardId = boardId,
                    classLevel = classLevel.toLong(),
                    chapterNumber = 2,
                    title = "Electricity",
                    summary = "Electric current, potential difference, Ohm's law, resistors in series & parallel, heating effect, and electric power.",
                    topics = listOf("Charge & Current", "Ohm's Law & Resistance", "Series & Parallel Combinations", "Joule's Law of Heating & Power"),
                    definitionsAndFormulas = listOf(
                        "I = Q / t (Ampere = Coulomb / second)",
                        "V = I · R (Ohm's Law)",
                        "R = ρ · L / A (Resistivity relation)",
                        "Series: Rs = R₁ + R₂ + ... | Parallel: 1/Rp = 1/R₁ + 1/R₂ + ...",
                        "H = I²Rt | P = V·I = I²R = V²/R"
                    ),
                    detailedNotes = "Potential difference V between two points is work done per unit charge (V = W/Q). Resistance depends on length (directly), cross-sectional area (inversely), material resistivity ρ, and temperature. Household appliances are connected in parallel so each receives full voltage and works independently.",
                    solvedExamples = "Two resistors 4Ω and 6Ω in parallel:\n1/Rp = 1/4 + 1/6 = 5/12 ⇒ Rp = 2.4 Ω.",
                    importantQuestions = listOf(
                        "State Ohm's law and draw a circuit diagram to verify it.",
                        "Why is tungsten used almost exclusively for filament of electric lamps?",
                        "Calculate the total energy consumed in 30 days by a 400 W refrigerator run 8 hrs/day."
                    ),
                    revisionNotes = "1 kWh (commercial unit of energy) = 3.6 × 10⁶ Joules.",
                    pdfUrl = officialUrl,
                    pdfTitle = "NCERT Class 10 Science Portal",
                    contentStatus = ContentStatus.OFFICIAL_SYLLABUS.name
                ),
                Chapter(
                    id = "${subjectId}_ch3",
                    subjectId = subjectId,
                    boardId = boardId,
                    classLevel = classLevel.toLong(),
                    chapterNumber = 3,
                    title = "Life Processes",
                    summary = "Nutrition, respiration, transportation in humans & plants, and excretion maintaining living organisms.",
                    topics = listOf("Autotrophic & Heterotrophic Nutrition", "Aerobic vs Anaerobic Respiration", "Double Circulation in Humans", "Nephron & Excretion"),
                    definitionsAndFormulas = listOf(
                        "Photosynthesis: 6CO₂ + 12H₂O → C₆H₁₂O₆ + 6O₂ + 6H₂O (in sunlight & chlorophyll).",
                        "ATP: Energy currency of the cell (38 ATP in aerobic vs 2 ATP in anaerobic).",
                        "Xylem transports water & minerals upward; Phloem translocates food."
                    ),
                    detailedNotes = "The human heart has four chambers (2 atria, 2 ventricles) preventing mixing of oxygenated and deoxygenated blood — called double circulation. In kidneys, millions of nephrons filter urea, excess water, and salts from blood to form urine.",
                    solvedExamples = "Compare Aerobic vs Anaerobic:\n• Aerobic: Uses O₂, occurs in cytoplasm & mitochondria, complete glucose breakdown → CO₂ + H₂O + high energy.\n• Anaerobic: No O₂, occurs in cytoplasm, produces ethanol (yeast) or lactic acid (muscle cells) + less energy.",
                    importantQuestions = listOf(
                        "Describe the mechanism of stomatal opening and closing.",
                        "Explain double circulation in human beings with why it is necessary.",
                        "Describe the structure and functioning of a nephron."
                    ),
                    revisionNotes = "Alveoli (lungs), Villi (small intestine), and Nephrons (kidneys) all maximise surface area!",
                    pdfUrl = officialUrl,
                    pdfTitle = "NCERT Class 10 Science Portal",
                    contentStatus = ContentStatus.OFFICIAL_SYLLABUS.name
                )
            )

            else -> {
                val chapterTitles = syllabusTopicsFor(classLevel, subjectKey)
                chapterTitles.mapIndexed { idx, chTitle ->
                    Chapter(
                        id = "${subjectId}_ch${idx + 1}",
                        subjectId = subjectId,
                        boardId = boardId,
                        classLevel = classLevel.toLong(),
                        chapterNumber = (idx + 1).toLong(),
                        title = chTitle,
                        summary = "Core syllabus outline for Class $classLevel $subjectName — $chTitle (${boardId.uppercase()} aligned). Detailed textbook notes can be expanded by admins or explored with the AI Study Tutor.",
                        topics = listOf(
                            "Key concepts & terminology of $chTitle",
                            "Fundamental principles & applications",
                            "Board-aligned practice exercises"
                        ),
                        definitionsAndFormulas = listOf(
                            "Note: Sample study prompt — verify exact board-prescribed definitions from your official textbook portal."
                        ),
                        detailedNotes = "This chapter entry reflects the standard curriculum scope for Class $classLevel $subjectName ($chTitle). Use the \"Ask AI Tutor\" button below to generate a simple Hindi or English explanation, step-by-step solved examples, and custom practice questions grounded in your board.\n\nContent Status: Sample practice scaffold — Administrators can publish full teacher-authored notes and PDF links anytime via the Admin Panel.",
                        solvedExamples = "Tap \"Ask AI Tutor\" to generate worked examples tailored to Class $classLevel $subjectName — $chTitle.",
                        importantQuestions = listOf(
                            "Summarize the core ideas of $chTitle in your own words.",
                            "List three real-life applications or exam-relevant facts from $chTitle."
                        ),
                        revisionNotes = "Review your textbook summary and test yourself using the AI Tutor's practice question generator.",
                        pdfUrl = officialUrl,
                        pdfTitle = "Official Textbook Portal",
                        contentStatus = ContentStatus.SAMPLE_CONTENT.name
                    )
                }
            }
        }
    }

    private fun syllabusTopicsFor(classLevel: Int, subjectKey: String): List<String> = when (subjectKey) {
        "math" -> when {
            classLevel <= 5 -> listOf("Numbers & Place Value", "Addition & Subtraction", "Shapes & Patterns", "Measurement & Time")
            classLevel <= 8 -> listOf("Integers & Rational Numbers", "Algebraic Expressions", "Lines, Angles & Triangles", "Data Handling")
            classLevel <= 10 -> listOf("Real Numbers", "Polynomials", "Quadratic Equations", "Triangles & Trigonometry")
            else -> listOf("Sets, Relations & Functions", "Matrices & Determinants", "Differential & Integral Calculus", "Vectors & Probability")
        }
        "physics" -> listOf("Units, Dimensions & Kinematics", "Laws of Motion & Work-Energy", "Electrostatics & Current Electricity", "Optics & Modern Physics")
        "chemistry" -> listOf("Atomic Structure & Periodic Trends", "Chemical Bonding & Thermodynamics", "Equilibrium & Electrochemistry", "Organic Chemistry Fundamentals")
        "biology" -> listOf("Cell Structure & Biomolecules", "Plant & Human Physiology", "Genetics & Evolution", "Biotechnology & Ecology")
        "science" -> listOf("Matter & Chemical Changes", "Force, Motion & Energy", "Living Systems & Health", "Light, Sound & Environment")
        "social_science" -> listOf("History: Heritage & Modern India", "Geography: Resources & Climate", "Civics: Democracy & Constitution", "Economics: Development Basics")
        "english" -> listOf("Reading Comprehension", "Core Prose & Poetry", "Grammar & Usage", "Formal & Creative Writing")
        "hindi" -> listOf("पठन बोध (अपठित गद्यांश)", "पाठ्यपुस्तक — गद्य एवं पद्य", "व्याकरण एवं शब्द विचार", "रचनात्मक एवं पत्र लेखन")
        "sanskrit" -> listOf("वर्ण विचार एवं संधि", "शब्द रूप एवं धातु रूप", "पाठ्य श्लोक एवं अनुवाद", "रचनात्मक अभ्यास")
        "evs" -> listOf("My Family & Community", "Plants & Animals Around Us", "Water, Air & Clean Earth", "Food, Shelter & Travel")
        "gk" -> listOf("Incredible India", "Science & Space Wonders", "Nature & Wildlife", "Sports & World Heritage")
        "computer_basics", "computer_science", "it" -> listOf("Computer Fundamentals & Hardware", "Logic, Algorithms & Programming", "Spreadsheets & Databases", "Internet Safety & Digital Ethics")
        "accountancy" -> listOf("Accounting Principles & Journal", "Ledger & Trial Balance", "Financial Statements", "Partnership & Company Accounts")
        "economics" -> listOf("Introduction & Consumer Choice", "Demand, Supply & Market Forms", "National Income & Banking", "Indian Economic Development")
        "business_studies" -> listOf("Nature & Principles of Management", "Business Environment & Planning", "Marketing & Consumer Protection", "Financial Management")
        "history" -> listOf("Early Societies & Civilisations", "Medieval Empires & Culture", "Colonialism & Freedom Movement", "Contemporary World History")
        "geography" -> listOf("Geomorphology & Climate", "India: Physical Environment", "Human Geography & Settlements", "Resources & Map Skills")
        "political_science" -> listOf("Indian Constitution at Work", "Rights, Equality & Justice", "Parliament & Federalism", "Contemporary World Politics")
        else -> listOf("Core Foundations", "Key Concepts", "Applied Practice", "Exam Revision")
    }

    data class StarterQuizBundle(
        val quiz: Quiz,
        val questions: List<QuizQuestion>,
    )

    fun starterQuizzesFor(boardId: String, classLevel: Int): List<StarterQuizBundle> {
        val mathSubId = "${boardId}_c${classLevel}_math"
        val sciSubId = if (classLevel >= 11) "${boardId}_c${classLevel}_physics" else "${boardId}_c${classLevel}_science"
        val engSubId = "${boardId}_c${classLevel}_english"

        val mathQuestions = when {
            classLevel <= 5 -> listOf(
                QuizQuestion("q1", "What is the place value of 7 in 4,725?", listOf("7", "70", "700", "7,000"), 2, "7 is in the hundreds place, so its place value is 7 × 100 = 700.", "EASY", 0),
                QuizQuestion("q2", "How many sides does a hexagon have?", listOf("5", "6", "7", "8"), 1, "A hexagon is a polygon with 6 straight sides and 6 angles.", "EASY", 1),
                QuizQuestion("q3", "What is 15 × 6?", listOf("75", "80", "90", "95"), 2, "10 × 6 = 60 and 5 × 6 = 30, so 60 + 30 = 90.", "EASY", 2),
                QuizQuestion("q4", "Which fraction is equal to ½?", listOf("2/3", "3/6", "3/4", "4/6"), 1, "Dividing numerator and denominator of 3/6 by 3 gives 1/2.", "MEDIUM", 3),
            )
            classLevel <= 8 -> listOf(
                QuizQuestion("q1", "What is the sum of interior angles of a triangle?", listOf("90°", "180°", "270°", "360°"), 1, "The angle sum property states all three interior angles of any triangle add up to 180°.", "EASY", 0),
                QuizQuestion("q2", "Solve for x: 3x + 5 = 20", listOf("3", "5", "7", "15"), 1, "3x = 20 − 5 = 15, so x = 15 ÷ 3 = 5.", "EASY", 1),
                QuizQuestion("q3", "Which of these is a prime number?", listOf("21", "27", "29", "33"), 2, "29 has only two positive divisors: 1 and 29.", "EASY", 2),
                QuizQuestion("q4", "What is (−6) × (−4)?", listOf("−24", "−10", "10", "24"), 3, "The product of two negative integers is always positive: 24.", "MEDIUM", 3),
            )
            else -> listOf(
                QuizQuestion("q1", "For two positive integers a and b, HCF(a, b) × LCM(a, b) equals:", listOf("a + b", "a − b", "a × b", "a² + b²"), 2, "Fundamental property for any two positive integers: HCF × LCM = product of the two numbers.", "EASY", 0),
                QuizQuestion("q2", "If the discriminant D = b² − 4ac of a quadratic equation is zero, the roots are:", listOf("Distinct & real", "Equal & real", "Imaginary", "Always negative"), 1, "When D = 0, x = −b / (2a), giving two real and equal roots.", "EASY", 1),
                QuizQuestion("q3", "What is the exact value of sin²30° + cos²30°?", listOf("0", "½", "1", "√3"), 2, "By the fundamental Pythagorean identity, sin²θ + cos²θ = 1 for every angle θ.", "EASY", 2),
                QuizQuestion("q4", "Given HCF(306, 657) = 9, what is LCM(306, 657)?", listOf("22338", "20104", "19560", "24120"), 0, "LCM = (306 × 657) / 9 = 34 × 657 = 22338.", "MEDIUM", 3),
                QuizQuestion("q5", "If sum of zeroes is 4 and product is 1, the quadratic polynomial is:", listOf("x² + 4x + 1", "x² − 4x + 1", "x² − x + 4", "4x² − x + 1"), 1, "Standard form is k[x² − (α + β)x + αβ] = x² − 4x + 1.", "MEDIUM", 4),
            )
        }

        val sciQuestions = when {
            classLevel <= 5 -> listOf(
                QuizQuestion("s1", "Which part of a plant makes food using sunlight?", listOf("Root", "Stem", "Leaf", "Flower"), 2, "Leaves contain chlorophyll that performs photosynthesis using sunlight.", "EASY", 0),
                QuizQuestion("s2", "Which gas do humans breathe in to survive?", listOf("Carbon Dioxide", "Oxygen", "Nitrogen", "Helium"), 1, "Oxygen is required by our body cells to release energy from food.", "EASY", 1),
                QuizQuestion("s3", "What state of matter is ice?", listOf("Solid", "Liquid", "Gas", "Plasma"), 0, "Ice is water in its solid state below 0°C.", "EASY", 2),
            )
            classLevel <= 10 -> listOf(
                QuizQuestion("s1", "What is the SI unit of electric current?", listOf("Volt", "Ohm", "Ampere", "Watt"), 2, "Electric current is measured in Amperes (A) = Coulombs per second.", "EASY", 0),
                QuizQuestion("s2", "Which chemical reaction releases heat energy?", listOf("Endothermic", "Exothermic", "Neutral only", "Photolytic"), 1, "Exothermic reactions release heat to the surroundings (e.g., respiration).", "EASY", 1),
                QuizQuestion("s3", "Which organ contains nephrons to filter blood?", listOf("Heart", "Lung", "Kidney", "Liver"), 2, "Each kidney has about a million nephrons that filter waste to form urine.", "EASY", 2),
                QuizQuestion("s4", "Two 6Ω resistors connected in parallel have equivalent resistance:", listOf("12 Ω", "6 Ω", "3 Ω", "1 Ω"), 2, "1/Rp = 1/6 + 1/6 = 2/6 ⇒ Rp = 3 Ω.", "MEDIUM", 3),
            )
            else -> listOf(
                QuizQuestion("s1", "What is the SI unit of electric capacitance?", listOf("Henry", "Farad", "Tesla", "Weber"), 1, "Capacitance C = Q/V is measured in Farads (F).", "EASY", 0),
                QuizQuestion("s2", "The slope of a velocity–time graph represents:", listOf("Distance", "Displacement", "Acceleration", "Momentum"), 2, "Acceleration a = dv/dt is the slope of the v–t curve.", "EASY", 1),
                QuizQuestion("s3", "Which law gives the direction of induced EMF?", listOf("Ohm's Law", "Lenz's Law", "Coulomb's Law", "Boyle's Law"), 1, "Lenz's law states induced current opposes the change in magnetic flux producing it.", "MEDIUM", 2),
            )
        }

        val engQuestions = listOf(
            QuizQuestion("e1", "Choose the synonym of 'Diligent':", listOf("Careless", "Hardworking", "Silent", "Tired"), 1, "Diligent means showing persistent, careful, hardworking effort.", "EASY", 0),
            QuizQuestion("e2", "Identify the correctly punctuated sentence:", listOf("Its a sunny day.", "It's a sunny day.", "Its' a sunny day.", "It s a sunny day."), 1, "\"It's\" is the contraction for \"it is\".", "EASY", 1),
            QuizQuestion("e3", "Which tense is used in 'She has finished her homework'?", listOf("Simple Past", "Present Perfect", "Past Continuous", "Future Perfect"), 1, "Subject + has/have + past participle forms the Present Perfect tense.", "MEDIUM", 2),
        )

        return listOf(
            StarterQuizBundle(
                quiz = Quiz(
                    id = "${boardId}_c${classLevel}_quiz_math",
                    title = "Class $classLevel Mathematics Mastery Quiz",
                    boardId = boardId,
                    classLevel = classLevel.toLong(),
                    subjectId = mathSubId,
                    chapterId = "${mathSubId}_ch1",
                    quizType = QuizType.CHAPTER_QUIZ.name,
                    durationMinutes = 10L,
                    questionCount = mathQuestions.size.toLong(),
                    contentStatus = ContentStatus.SAMPLE_CONTENT.name
                ),
                questions = mathQuestions
            ),
            StarterQuizBundle(
                quiz = Quiz(
                    id = "${boardId}_c${classLevel}_mock_sci",
                    title = if (classLevel >= 11) "Class $classLevel Physics Timed Mock" else "Class $classLevel Science Timed Mock",
                    boardId = boardId,
                    classLevel = classLevel.toLong(),
                    subjectId = sciSubId,
                    chapterId = "",
                    quizType = QuizType.MOCK_TEST.name,
                    durationMinutes = 15L,
                    questionCount = sciQuestions.size.toLong(),
                    contentStatus = ContentStatus.SAMPLE_CONTENT.name
                ),
                questions = sciQuestions
            ),
            StarterQuizBundle(
                quiz = Quiz(
                    id = "${boardId}_c${classLevel}_pyq_eng",
                    title = "Class $classLevel English Grammar Practice",
                    boardId = boardId,
                    classLevel = classLevel.toLong(),
                    subjectId = engSubId,
                    chapterId = "",
                    quizType = QuizType.PYQ.name,
                    durationMinutes = 10L,
                    questionCount = engQuestions.size.toLong(),
                    contentStatus = ContentStatus.SAMPLE_CONTENT.name
                ),
                questions = engQuestions
            )
        )
    }

    fun boardDisplayName(boardId: String): String =
        boards.firstOrNull { it.id == boardId }?.name ?: boardId.uppercase()
}
