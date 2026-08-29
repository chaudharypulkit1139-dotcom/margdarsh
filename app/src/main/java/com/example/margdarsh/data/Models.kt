package com.example.margdarsh.data

enum class TraitKey(val label: String) {
    ANALYTICAL("Analytical Thinking"),
    SPATIAL("Spatial & Numeric Reasoning"),
    VERBAL("Verbal Aptitude"),
    CREATIVE("Creative Expression"),
    SOCIAL("Social & Empathic Insight"),
    PRACTICAL("Practical Execution"),
    ENTERPRISING("Enterprising Drive")
}

enum class Stream(val displayName: String, val subtitle: String) {
    SCIENCE("Science", "Physics, Chemistry, Maths / Biology"),
    COMMERCE("Commerce", "Accountancy, Business Studies, Economics"),
    HUMANITIES("Humanities", "History, Political Science, Psychology, Literature")
}

enum class CareerTag(val displayName: String) {
    HIGH_GROWTH("High Growth"),
    EMERGING("Emerging"),
    STABLE("Stable"),
    UNCOMMON("Uncommon"),
    PREMIUM_ELITE("Elite / Tier-1")
}

enum class MobilityRank(val level: Int, val label: String) {
    HOME(0, "Home City"),
    STATE(1, "Within State"),
    INDIA(2, "Anywhere in India"),
    ABROAD(3, "India or Abroad")
}

enum class QuestionType {
    LIKERT,
    MCQ_APTITUDE,
    SCENARIO_PREFERENCE
}

data class McqOption(
    val id: String,
    val text: String,
    val explanation: String = "",
    val weights: Map<TraitKey, Float> = emptyMap(),
    val isCorrect: Boolean = false
)

data class StudentQuestion(
    val id: String,
    val section: String,
    val type: QuestionType,
    val text: String,
    val contextSnippet: String = "",
    val weights: Map<TraitKey, Float> = emptyMap(), // For Likert
    val options: List<McqOption> = emptyList() // For MCQ & Scenario
)

data class StudentProfile(
    val studentName: String = "",
    val parentName: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val studentClass: String = "Class 10",
    val schoolName: String = "",
    val city: String = ""
)

data class ParentOption(
    val value: String,
    val label: String
)

data class ParentChoiceQuestion(
    val id: String,
    val section: String,
    val text: String,
    val options: List<ParentOption>
)

data class Career(
    val id: String,
    val title: String,
    val stream: Stream,
    val tag: CareerTag,
    val traits: List<TraitKey>,
    val salaryEntry: String,
    val salaryExperienced: String,
    val salaryLabel: String,
    val workType: String,
    val costMin: Int, // in Lakhs
    val costMax: Int, // in Lakhs
    val costLabel: String,
    val scope: String,
    val mobility: MobilityRank,
    val growthRate: String,
    val topRecruiters: String,
    val description: String,
    val benefits: String,
    val roadmap: String = ""
)

data class ScoredCareer(
    val career: Career,
    val fit: Int,
    val affordable: Boolean,
    val reachable: Boolean,
    val isLockedTopMatch: Boolean = false
)

data class StreamResult(
    val stream: Stream,
    val scores: Map<Stream, Float>,
    val rationale: String
)

val LIKERT_LABELS = listOf(
    "Disagree",
    "Somewhat disagree",
    "Neutral",
    "Somewhat agree",
    "Agree"
)

val STUDENT_QUESTIONS: List<StudentQuestion> = listOf(
    // --- SECTION 1: LOGICAL & ANALYTICAL APTITUDE MCQs ---
    StudentQuestion(
        id = "mcq1",
        section = "Logic & Analytical Aptitude",
        type = QuestionType.MCQ_APTITUDE,
        text = "A train running at 72 km/h crosses a 200m long platform in 20 seconds. What is the length of the train?",
        contextSnippet = "Speed = 72 km/h = 20 m/s. Distance = Speed × Time.",
        options = listOf(
            McqOption("a", "180 meters", weights = mapOf(TraitKey.ANALYTICAL to 0.4f)),
            McqOption("b", "200 meters", weights = mapOf(TraitKey.ANALYTICAL to 1.5f, TraitKey.SPATIAL to 1.0f), isCorrect = true),
            McqOption("c", "240 meters", weights = mapOf(TraitKey.ANALYTICAL to 0.2f)),
            McqOption("d", "300 meters", weights = mapOf(TraitKey.ANALYTICAL to 0.0f))
        )
    ),
    StudentQuestion(
        id = "mcq2",
        section = "Pattern & Spatial Reasoning",
        type = QuestionType.MCQ_APTITUDE,
        text = "Find the missing number in the sequence: 3, 7, 15, 31, 63, ?",
        contextSnippet = "Look for geometric doubling or step addition patterns.",
        options = listOf(
            McqOption("a", "95", weights = mapOf(TraitKey.SPATIAL to 0.2f)),
            McqOption("b", "112", weights = mapOf(TraitKey.SPATIAL to 0.3f)),
            McqOption("c", "127", weights = mapOf(TraitKey.SPATIAL to 1.5f, TraitKey.ANALYTICAL to 1.2f), isCorrect = true),
            McqOption("d", "128", weights = mapOf(TraitKey.SPATIAL to 0.5f))
        )
    ),
    StudentQuestion(
        id = "mcq3",
        section = "Verbal & Critical Reasoning",
        type = QuestionType.MCQ_APTITUDE,
        text = "Statement: 'All successful entrepreneurs are risk-takers. Some risk-takers are innovators.' Which of the following MUST be logically true?",
        contextSnippet = "Deductive syllogistic inference.",
        options = listOf(
            McqOption("a", "All innovators are successful entrepreneurs", weights = mapOf(TraitKey.VERBAL to 0.1f)),
            McqOption("b", "No entrepreneur can fail without taking risks", weights = mapOf(TraitKey.VERBAL to 0.3f)),
            McqOption("c", "Some people who take risks are entrepreneurs", weights = mapOf(TraitKey.VERBAL to 1.5f, TraitKey.ANALYTICAL to 1.2f), isCorrect = true),
            McqOption("d", "All entrepreneurs are innovators", weights = mapOf(TraitKey.VERBAL to 0.2f))
        )
    ),
    StudentQuestion(
        id = "mcq4",
        section = "Data & Business Interpretation",
        type = QuestionType.MCQ_APTITUDE,
        text = "A store buys an item for ₹800 and lists it at a 25% markup. During a festive sale, they offer a 10% discount on the marked price. What is the net profit percentage?",
        contextSnippet = "Cost Price = 800. Marked Price = 1000. Sale Price = 900.",
        options = listOf(
            McqOption("a", "10%", weights = mapOf(TraitKey.ENTERPRISING to 0.4f)),
            McqOption("b", "12.5%", weights = mapOf(TraitKey.ENTERPRISING to 1.5f, TraitKey.SPATIAL to 1.2f), isCorrect = true),
            McqOption("c", "15%", weights = mapOf(TraitKey.ENTERPRISING to 0.3f)),
            McqOption("d", "17.5%", weights = mapOf(TraitKey.ENTERPRISING to 0.1f))
        )
    ),
    StudentQuestion(
        id = "mcq5",
        section = "Situational Problem Solving",
        type = QuestionType.SCENARIO_PREFERENCE,
        text = "Your school team is given 48 hours to create a project for a prestigious national innovation expo. What role do you instinctively take?",
        options = listOf(
            McqOption("a", "Architect the technical code, system circuit, or mathematical proof.", weights = mapOf(TraitKey.ANALYTICAL to 1.5f, TraitKey.SPATIAL to 1.2f)),
            McqOption("b", "Lead the pitch presentation, manage sponsor relations, and define the financial viability.", weights = mapOf(TraitKey.ENTERPRISING to 1.5f, TraitKey.VERBAL to 1.0f)),
            McqOption("c", "Design the visual UI/UX branding, aesthetic posters, and storytelling narrative.", weights = mapOf(TraitKey.CREATIVE to 1.5f, TraitKey.SPATIAL to 0.8f)),
            McqOption("d", "Interview users/citizens to understand their pain points and ensure the solution is ethical and accessible.", weights = mapOf(TraitKey.SOCIAL to 1.5f, TraitKey.VERBAL to 1.0f))
        )
    ),
    StudentQuestion(
        id = "mcq6",
        section = "Real-World Working Scenarios",
        type = QuestionType.SCENARIO_PREFERENCE,
        text = "When reading news about a new AI or healthcare policy breakthrough, what question comes to your mind first?",
        options = listOf(
            McqOption("a", "How does the algorithm or medical mechanism work under the hood?", weights = mapOf(TraitKey.ANALYTICAL to 1.4f, TraitKey.PRACTICAL to 1.0f)),
            McqOption("b", "How will startups monetize this and what market disruption will it cause?", weights = mapOf(TraitKey.ENTERPRISING to 1.5f, TraitKey.ANALYTICAL to 0.7f)),
            McqOption("c", "How will this impact ordinary citizens, inequality, and human rights?", weights = mapOf(TraitKey.SOCIAL to 1.4f, TraitKey.VERBAL to 1.2f)),
            McqOption("d", "How can this technology be applied to create novel art, cinema, or user interfaces?", weights = mapOf(TraitKey.CREATIVE to 1.5f, TraitKey.SPATIAL to 0.9f))
        )
    ),
    StudentQuestion(
        id = "mcq7",
        section = "Practical Execution & Hands-on Craft",
        type = QuestionType.SCENARIO_PREFERENCE,
        text = "You are given a broken mechanical device or a bugged computer software program. How do you tackle it?",
        options = listOf(
            McqOption("a", "Dismantle it piece by piece with screwdrivers/debuggers until I isolate the physical/software fault.", weights = mapOf(TraitKey.PRACTICAL to 1.5f, TraitKey.SPATIAL to 1.0f)),
            McqOption("b", "Study the theoretical schematic manual to understand the overarching math and circuit equations.", weights = mapOf(TraitKey.ANALYTICAL to 1.5f, TraitKey.VERBAL to 0.8f)),
            McqOption("c", "Call the expert manufacturer and negotiate a replacement or warranty upgrade.", weights = mapOf(TraitKey.ENTERPRISING to 1.2f, TraitKey.SOCIAL to 1.2f)),
            McqOption("d", "Repurpose its parts into a completely new artistic sculpture or modified gadget.", weights = mapOf(TraitKey.CREATIVE to 1.5f, TraitKey.PRACTICAL to 0.8f))
        )
    ),
    StudentQuestion(
        id = "mcq8",
        section = "Verbal & Persuasive Mastery",
        type = QuestionType.SCENARIO_PREFERENCE,
        text = "In a heated debate competition on a controversial public bill, what is your winning strategy?",
        options = listOf(
            McqOption("a", "Construct an airtight, fact-based legal argument citing empirical statistics and precedents.", weights = mapOf(TraitKey.VERBAL to 1.4f, TraitKey.ANALYTICAL to 1.2f)),
            McqOption("b", "Use powerful emotive metaphors and human stories to connect deeply with the audience's empathy.", weights = mapOf(TraitKey.SOCIAL to 1.4f, TraitKey.VERBAL to 1.2f)),
            McqOption("c", "Analyze the financial and trade cost-benefit tradeoffs to show economic reality.", weights = mapOf(TraitKey.ENTERPRISING to 1.4f, TraitKey.ANALYTICAL to 1.0f)),
            McqOption("d", "Present an unexpected out-of-the-box philosophical perspective that re-frames the entire issue.", weights = mapOf(TraitKey.CREATIVE to 1.4f, TraitKey.VERBAL to 1.1f))
        )
    ),

    // --- SECTION 2: PSYCHOMETRIC DEPTH EVALUATION (LIKERT SCALE) ---
    StudentQuestion(
        id = "s1",
        section = "Thinking Type",
        type = QuestionType.LIKERT,
        text = "I prefer solving problems that have a single clear answer over exploring multiple subjective possibilities.",
        weights = mapOf(TraitKey.ANALYTICAL to 1.0f, TraitKey.SPATIAL to 0.6f)
    ),
    StudentQuestion(
        id = "s2",
        section = "Thinking Type",
        type = QuestionType.LIKERT,
        text = "When I read a long passage, I can quickly restate its argument in my own words.",
        weights = mapOf(TraitKey.VERBAL to 1.0f)
    ),
    StudentQuestion(
        id = "s3",
        section = "Thinking Type",
        type = QuestionType.LIKERT,
        text = "I enjoy breaking a complicated situation into smaller logical steps before acting.",
        weights = mapOf(TraitKey.ANALYTICAL to 1.0f, TraitKey.PRACTICAL to 0.4f)
    ),
    StudentQuestion(
        id = "s4",
        section = "Learning Potential",
        type = QuestionType.LIKERT,
        text = "I can picture how a complex 3D object would look if it were rotated or taken apart in space.",
        weights = mapOf(TraitKey.SPATIAL to 1.0f, TraitKey.CREATIVE to 0.3f)
    ),
    StudentQuestion(
        id = "s5",
        section = "Learning Potential",
        type = QuestionType.LIKERT,
        text = "I keep working on a difficult problem or chapter until I crack it, even without external pressure.",
        weights = mapOf(TraitKey.PRACTICAL to 0.8f, TraitKey.ANALYTICAL to 0.6f)
    ),
    StudentQuestion(
        id = "s6",
        section = "Learning Potential",
        type = QuestionType.LIKERT,
        text = "I learn faster when I can experiment, code, or build something rather than only read about it.",
        weights = mapOf(TraitKey.PRACTICAL to 1.0f, TraitKey.SPATIAL to 0.4f)
    ),
    StudentQuestion(
        id = "s7",
        section = "Interests",
        type = QuestionType.LIKERT,
        text = "Mathematics, algorithms, and physics problems feel like puzzles I actively want to finish.",
        weights = mapOf(TraitKey.ANALYTICAL to 1.2f, TraitKey.SPATIAL to 0.8f)
    ),
    StudentQuestion(
        id = "s8",
        section = "Interests",
        type = QuestionType.LIKERT,
        text = "I actively track news about venture capital, markets, businesses, tech startups, or personal finance.",
        weights = mapOf(TraitKey.ENTERPRISING to 1.2f, TraitKey.ANALYTICAL to 0.4f)
    ),
    StudentQuestion(
        id = "s9",
        section = "Interests",
        type = QuestionType.LIKERT,
        text = "Constitutional law, diplomacy, history, civil governance, or human psychology genuinely fascinate me.",
        weights = mapOf(TraitKey.VERBAL to 1.0f, TraitKey.SOCIAL to 0.9f)
    ),
    StudentQuestion(
        id = "s10",
        section = "Interests",
        type = QuestionType.LIKERT,
        text = "I spend leisure time designing graphics, writing, video editing, sketching, or composing music.",
        weights = mapOf(TraitKey.CREATIVE to 1.3f, TraitKey.SPATIAL to 0.3f)
    ),
    StudentQuestion(
        id = "s11",
        section = "Personality",
        type = QuestionType.LIKERT,
        text = "In group initiatives, I naturally step up, delegate responsibilities, and coordinate milestones.",
        weights = mapOf(TraitKey.ENTERPRISING to 1.0f, TraitKey.SOCIAL to 0.7f)
    ),
    StudentQuestion(
        id = "s12",
        section = "Personality",
        type = QuestionType.LIKERT,
        text = "Peers and friends confide in me when they need thoughtful advice, empathy, and active listening.",
        weights = mapOf(TraitKey.SOCIAL to 1.2f)
    ),
    StudentQuestion(
        id = "s13",
        section = "Personality",
        type = QuestionType.LIKERT,
        text = "I am comfortable taking calculated risks when potential upside is significantly higher.",
        weights = mapOf(TraitKey.ENTERPRISING to 1.1f, TraitKey.PRACTICAL to 0.3f)
    ),
    StudentQuestion(
        id = "s14",
        section = "Working Style",
        type = QuestionType.LIKERT,
        text = "I would rather work with data architectures, scientific instruments, or software than people-management all day.",
        weights = mapOf(TraitKey.ANALYTICAL to 0.9f, TraitKey.SPATIAL to 0.8f, TraitKey.PRACTICAL to 0.5f)
    ),
    StudentQuestion(
        id = "s15",
        section = "Working Style",
        type = QuestionType.LIKERT,
        text = "Public speaking, debating, pitching ideas, and negotiating terms give me tremendous energy.",
        weights = mapOf(TraitKey.VERBAL to 1.0f, TraitKey.ENTERPRISING to 0.9f, TraitKey.SOCIAL to 0.5f)
    ),
    StudentQuestion(
        id = "s16",
        section = "Working Style",
        type = QuestionType.LIKERT,
        text = "I notice micro-details, discrepancies in figures, and edge-case errors that others routinely overlook.",
        weights = mapOf(TraitKey.ANALYTICAL to 0.9f, TraitKey.PRACTICAL to 0.6f)
    ),
    StudentQuestion(
        id = "s17",
        section = "Skills & Strengths",
        type = QuestionType.LIKERT,
        text = "Word problems mixing complex ratios, percentages, growth rates, and time feel intuitive to me.",
        weights = mapOf(TraitKey.SPATIAL to 1.0f, TraitKey.ANALYTICAL to 0.8f)
    ),
    StudentQuestion(
        id = "s18",
        section = "Skills & Strengths",
        type = QuestionType.LIKERT,
        text = "I express arguments in writing so clearly that readers immediately grasp the core thesis.",
        weights = mapOf(TraitKey.VERBAL to 1.1f, TraitKey.ANALYTICAL to 0.3f)
    ),
    StudentQuestion(
        id = "s19",
        section = "Skills & Strengths",
        type = QuestionType.LIKERT,
        text = "I can maintain deep uninterrupted focus on technical tasks for hours without checking my phone.",
        weights = mapOf(TraitKey.PRACTICAL to 0.9f, TraitKey.ANALYTICAL to 0.6f)
    ),
    StudentQuestion(
        id = "s20",
        section = "Skills & Strengths",
        type = QuestionType.LIKERT,
        text = "I frequently synthesize unorthodox ideas connecting two unrelated fields that peers hadn't considered.",
        weights = mapOf(TraitKey.CREATIVE to 1.1f, TraitKey.ENTERPRISING to 0.5f)
    )
)

val PARENT_QUESTIONS: List<ParentChoiceQuestion> = listOf(
    ParentChoiceQuestion(
        id = "budget",
        section = "Financial Context",
        text = "What total budget can your family comfortably allocate for the child's entire higher education?",
        options = listOf(
            ParentOption("low", "Under ₹8 lakh"),
            ParentOption("mid", "₹8 lakh – ₹25 lakh"),
            ParentOption("high", "₹25 lakh – ₹60 lakh"),
            ParentOption("premium", "Above ₹60 lakh (Global/Elite Tier)")
        )
    ),
    ParentChoiceQuestion(
        id = "funding",
        section = "Financial Context",
        text = "How open is your family to education loans or merit scholarship-dependent routes?",
        options = listOf(
            ParentOption("none", "Prefer to self-fund completely (no debt)"),
            ParentOption("some", "Open to moderate education loan (₹10L - ₹25L)"),
            ParentOption("full", "Comfortable with high-leverage loans or international fellowships")
        )
    ),
    ParentChoiceQuestion(
        id = "relocation",
        section = "Mobility",
        text = "How far are you willing to let the child relocate for university & early career?",
        options = listOf(
            ParentOption("home", "Stay within our home city / metro"),
            ParentOption("state", "Any premier institution within our state"),
            ParentOption("india", "Any top tier college anywhere in India (IITs/NLUs/IIMs)"),
            ParentOption("abroad", "Open to India and top global universities abroad")
        )
    ),
    ParentChoiceQuestion(
        id = "region",
        section = "Mobility",
        text = "Which region is your family primarily based in?",
        options = listOf(
            ParentOption("north", "North India (Delhi NCR, Punjab, UP, Rajasthan, etc.)"),
            ParentOption("south", "South India (Bengaluru, Chennai, Hyderabad, Kerala)"),
            ParentOption("west", "West India (Mumbai, Pune, Gujarat)"),
            ParentOption("east", "East & North-East India (Kolkata, Assam, Odisha, Bihar)")
        )
    ),
    ParentChoiceQuestion(
        id = "calibre",
        section = "Academic Assessment",
        text = "How would you describe your child's natural academic exam performance & study stamina?",
        options = listOf(
            ParentOption("top", "Consistently top 5% of class, self-driven study habits"),
            ParentOption("above", "Above average (80-90%), excels when focused"),
            ParentOption("average", "Average (65-80%), requires structured mentoring & coaching"),
            ParentOption("struggling", "Struggles with rote exams, excels in hands-on / creative tasks")
        )
    ),
    ParentChoiceQuestion(
        id = "aspiration",
        section = "Family Aspirations",
        text = "Which long-term outcome is the highest priority for your family?",
        options = listOf(
            ParentOption("earning", "Maximum Earning Potential & Fast Wealth Creation"),
            ParentOption("stability", "Job Security, Brand Stability & Work-Life Balance"),
            ParentOption("impact", "High Social Respect, Governance & Institutional Power"),
            ParentOption("passion", "Personal Fulfillment & Creative Freedom")
        )
    ),
    ParentChoiceQuestion(
        id = "preferredStream",
        section = "Stream Leanings",
        text = "Does the family currently have a specific Class 11 stream in mind?",
        options = listOf(
            ParentOption("Science", "Science (PCM / PCB / PCMB)"),
            ParentOption("Commerce", "Commerce (With/Without Maths)"),
            ParentOption("Humanities", "Humanities & Social Sciences"),
            ParentOption("open", "Completely open to scientific assessment guidance")
        )
    ),
    ParentChoiceQuestion(
        id = "risk",
        section = "Risk Appetite",
        text = "How open are you to high-growth, modern emerging career tracks vs classical routes?",
        options = listOf(
            ParentOption("low", "Prefer classical proven routes (MBBS, CA, Govt/Civil Services)"),
            ParentOption("medium", "Open to modern tech/finance if college placement is strong"),
            ParentOption("high", "Very open to emerging AI, venture capital, design, or global tracks")
        )
    )
)

val CAREERS: List<Career> = listOf(
    // --- SCIENCE CAREERS ---
    Career(
        id = "ai-systems",
        title = "Artificial Intelligence & Large System Architecture",
        stream = Stream.SCIENCE,
        tag = CareerTag.PREMIUM_ELITE,
        traits = listOf(TraitKey.ANALYTICAL, TraitKey.SPATIAL),
        salaryEntry = "₹18 LPA – ₹32 LPA",
        salaryExperienced = "₹45 LPA – ₹90+ LPA",
        salaryLabel = "₹18L – ₹90L+ PA",
        workType = "Algorithmic Engineering, Neural Nets & Cloud Scale Infrastructure",
        costMin = 10,
        costMax = 25,
        costLabel = "₹10L – ₹25L (B.Tech IIT/NIT/BITS)",
        scope = "Global tech hubs (Bengaluru, SF, London, Singapore)",
        mobility = MobilityRank.ABROAD,
        growthRate = "+48% YoY High Demand",
        topRecruiters = "Google DeepMind, Microsoft, NVIDIA, OpenAI, Meta",
        description = "Designing distributed machine learning pipelines, LLM fine-tuning clusters, and autonomous software platforms powering next-generation global software.",
        benefits = "Exceptional salary progression, global visa sponsorships, remote work flexibility, and immense technical leverage."
    ),
    Career(
        id = "data-arch",
        title = "Full-Stack Data Engineering & Analytics",
        stream = Stream.SCIENCE,
        tag = CareerTag.HIGH_GROWTH,
        traits = listOf(TraitKey.ANALYTICAL, TraitKey.PRACTICAL),
        salaryEntry = "₹12 LPA – ₹20 LPA",
        salaryExperienced = "₹30 LPA – ₹65 LPA",
        salaryLabel = "₹12L – ₹65L PA",
        workType = "Data Warehousing, Pipeline Automation & Business Intelligence",
        costMin = 8,
        costMax = 18,
        costLabel = "₹8L – ₹18L",
        scope = "India tech corridors & Remote Global",
        mobility = MobilityRank.STATE,
        growthRate = "+34% YoY",
        topRecruiters = "Amazon, Flipkart, Snowflake, Uber, Databricks",
        description = "Transforming petabytes of raw behavioral data into real-time decision infrastructure for enterprise platforms and fintech apps.",
        benefits = "High entry compensation, rapid promotions into Data Leadership, and high demand across banking, retail, and tech."
    ),
    Career(
        id = "robotics",
        title = "Autonomous Robotics & Mechatronics Engineering",
        stream = Stream.SCIENCE,
        tag = CareerTag.EMERGING,
        traits = listOf(TraitKey.SPATIAL, TraitKey.PRACTICAL),
        salaryEntry = "₹10 LPA – ₹18 LPA",
        salaryExperienced = "₹28 LPA – ₹55 LPA",
        salaryLabel = "₹10L – ₹55L PA",
        workType = "Hardware-Software Co-Design, Embedded Firmware & Control Systems",
        costMin = 12,
        costMax = 25,
        costLabel = "₹12L – ₹25L",
        scope = "EV, Defense & Aerospace hubs (Pune, Chennai, Bengaluru)",
        mobility = MobilityRank.INDIA,
        growthRate = "+28% YoY",
        topRecruiters = "ISRO, DRDO, Tata Motors EV, Tesla, Boston Dynamics, GreyOrange",
        description = "Architecting robotic manipulators, autonomous drones, and smart EV powertrain electronics combining mechanical physics and real-time C++ code.",
        benefits = "Hands-on engineering craft, national PLI scheme expansion, and massive industrial patent upside."
    ),
    Career(
        id = "medicine",
        title = "Clinical Medicine & Super-Specialty Surgery (MBBS/MD)",
        stream = Stream.SCIENCE,
        tag = CareerTag.STABLE,
        traits = listOf(TraitKey.ANALYTICAL, TraitKey.SOCIAL),
        salaryEntry = "₹9 LPA – ₹16 LPA (Residency)",
        salaryExperienced = "₹35 LPA – ₹80+ LPA (Consultant)",
        salaryLabel = "₹9L – ₹80L+ PA",
        workType = "Clinical Patient Care, Diagnostic Medicine & Surgical Procedures",
        costMin = 8,
        costMax = 80,
        costLabel = "₹8L (Govt AIIMS/GMC) – ₹75L+ (Private)",
        scope = "Universal, all cities and international medical boards",
        mobility = MobilityRank.INDIA,
        growthRate = "Permanent Resilient Demand",
        topRecruiters = "Apollo Hospitals, Fortis, Max Healthcare, AIIMS, Private Practice",
        description = "The gold-standard clinical path via NEET into MBBS and MD/MS specializations (Cardiology, Neurosurgery, Radiology).",
        benefits = "Unmatched societal prestige, 100% lifelong job security, and complete professional autonomy with personal clinics."
    ),
    Career(
        id = "bioinfo",
        title = "Computational Genomics & Precision Medicine",
        stream = Stream.SCIENCE,
        tag = CareerTag.UNCOMMON,
        traits = listOf(TraitKey.ANALYTICAL, TraitKey.CREATIVE),
        salaryEntry = "₹11 LPA – ₹18 LPA",
        salaryExperienced = "₹26 LPA – ₹60 LPA",
        salaryLabel = "₹11L – ₹60L PA",
        workType = "DNA Sequencing Analysis, Drug Target Discovery & Molecular Modeling",
        costMin = 12,
        costMax = 30,
        costLabel = "₹12L – ₹30L",
        scope = "Pharma R&D, Genomic Labs (Hyderabad, Boston, Basel)",
        mobility = MobilityRank.ABROAD,
        growthRate = "+38% YoY",
        topRecruiters = "Biocon, Dr. Reddy's, Illumina, Pfizer, Novartis",
        description = "Intersecting molecular biology, statistical genetics, and AI models to engineer personalized cancer therapies and genetic vaccines.",
        benefits = "Global PhD and research mobility, high IP royalties, and solving humanity's hardest disease puzzles."
    ),
    Career(
        id = "clim",
        title = "Clean Energy & Battery Storage Infrastructure",
        stream = Stream.SCIENCE,
        tag = CareerTag.UNCOMMON,
        traits = listOf(TraitKey.ANALYTICAL, TraitKey.PRACTICAL),
        salaryEntry = "₹9 LPA – ₹15 LPA",
        salaryExperienced = "₹24 LPA – ₹50 LPA",
        salaryLabel = "₹9L – ₹50L PA",
        workType = "Grid Modernization, Solar/Wind Engineering & Chemical Cell Design",
        costMin = 10,
        costMax = 22,
        costLabel = "₹10L – ₹22L",
        scope = "Green Energy Corridors, Policy & Climate Funds",
        mobility = MobilityRank.INDIA,
        growthRate = "+35% YoY",
        topRecruiters = "Adani Green, Tata Power, ReNew Power, Tesla Energy, Enphase",
        description = "Developing multi-gigawatt renewable power grids, microgrid battery storage, and green hydrogen plants for India's 2070 Net-Zero plan.",
        benefits = "Vast green investment inflow, lower competition than traditional IT, and early managerial leadership."
    ),

    // --- COMMERCE CAREERS ---
    Career(
        id = "quant",
        title = "Quantitative Trading & Algorithmic Finance",
        stream = Stream.COMMERCE,
        tag = CareerTag.PREMIUM_ELITE,
        traits = listOf(TraitKey.ANALYTICAL, TraitKey.ENTERPRISING),
        salaryEntry = "₹25 LPA – ₹45 LPA",
        salaryExperienced = "₹60 LPA – ₹1.2 Cr+ PA",
        salaryLabel = "₹25L – ₹1.2 Cr+ PA",
        workType = "Stochastic Mathematical Modeling, HFT Strategies & Derivative Pricing",
        costMin = 12,
        costMax = 35,
        costLabel = "₹12L – ₹35L (Eco/Maths/B.Tech + MFE)",
        scope = "Financial Capitals (Mumbai, Singapore, London, New York)",
        mobility = MobilityRank.ABROAD,
        growthRate = "+42% YoY Top Tier Pay",
        topRecruiters = "Citadel, Jane Street, Tower Research, Goldman Sachs, DE Shaw",
        description = "Engineering ultra-low-latency statistical models and algorithmic arbitrage execution across global equity, commodity, and currency markets.",
        benefits = "Highest entry compensation across all undergraduate domains, performance bonuses reaching 100-300% of base salary."
    ),
    Career(
        id = "ib-pe",
        title = "Investment Banking & Private Equity",
        stream = Stream.COMMERCE,
        tag = CareerTag.HIGH_GROWTH,
        traits = listOf(TraitKey.ENTERPRISING, TraitKey.ANALYTICAL),
        salaryEntry = "₹16 LPA – ₹28 LPA",
        salaryExperienced = "₹45 LPA – ₹95 LPA",
        salaryLabel = "₹16L – ₹95L PA",
        workType = "M&A Deal Execution, LBO Financial Valuation & Capital Advisory",
        costMin = 10,
        costMax = 30,
        costLabel = "₹10L – ₹30L (SRCC/IIM/St. Stephen's)",
        scope = "Mumbai (BKC/Nariman Point), Delhi NCR, London",
        mobility = MobilityRank.INDIA,
        growthRate = "+25% YoY",
        topRecruiters = "Morgan Stanley, J.P. Morgan, Blackstone, KKR, Avendus Capital",
        description = "Advising Fortune 500 CEOs and unicorn founders on billion-dollar acquisitions, initial public offerings (IPOs), and leveraged buyouts.",
        benefits = "Steep wealth generation curve, high executive exposure, and seamless exit routes into C-Suite or Venture Funds."
    ),
    Career(
        id = "ca",
        title = "Chartered Accountancy & Corporate Tax Strategy",
        stream = Stream.COMMERCE,
        tag = CareerTag.STABLE,
        traits = listOf(TraitKey.ANALYTICAL, TraitKey.PRACTICAL),
        salaryEntry = "₹10 LPA – ₹16 LPA",
        salaryExperienced = "₹25 LPA – ₹60+ LPA",
        salaryLabel = "₹10L – ₹60L+ PA",
        workType = "Statutory Auditing, Forensic Accounting & International Tax Structuring",
        costMin = 2,
        costMax = 6,
        costLabel = "₹2L – ₹6L (ICAI Route)",
        scope = "Pan-India in every commercial hub & Big 4 Advisory",
        mobility = MobilityRank.HOME,
        growthRate = "+18% Stable Growth",
        topRecruiters = "Deloitte, PwC, EY, KPMG, BDO, Independent Audit Practice",
        description = "The premier professional qualification regulating corporate balance sheets, forensic investigation, and international transfer pricing.",
        benefits = "Lowest education cost to ROI ratio, flexibility to practice from home city, and legal signatory powers under the Companies Act."
    ),
    Career(
        id = "founder",
        title = "Startup Venture Building & Product Leadership",
        stream = Stream.COMMERCE,
        tag = CareerTag.EMERGING,
        traits = listOf(TraitKey.ENTERPRISING, TraitKey.CREATIVE),
        salaryEntry = "₹12 LPA – ₹22 LPA",
        salaryExperienced = "₹35 LPA – ₹80L+ / Equity Upside",
        salaryLabel = "₹12L – ₹80L+ PA",
        workType = "Product-Market Fit, Growth Loops & Tech-Commercial Strategy",
        costMin = 6,
        costMax = 25,
        costLabel = "₹6L – ₹25L",
        scope = "Startup hubs (Bengaluru, Gurugram, Mumbai)",
        mobility = MobilityRank.INDIA,
        growthRate = "+30% High Disruption",
        topRecruiters = "Zomato, Swiggy, Razorpay, CRED, Peak XV Backed Startups",
        description = "Driving high-velocity growth from 0 to 1 as an Associate Product Manager (APM) or founding venture operator with early equity stakes.",
        benefits = "Unlimited wealth creation via ESOPs, extreme autonomy, and transferable general-management capabilities."
    ),
    Career(
        id = "actuary",
        title = "Actuarial Science & Risk Mathematics",
        stream = Stream.COMMERCE,
        tag = CareerTag.UNCOMMON,
        traits = listOf(TraitKey.ANALYTICAL, TraitKey.SPATIAL),
        salaryEntry = "₹11 LPA – ₹18 LPA",
        salaryExperienced = "₹30 LPA – ₹70 LPA",
        salaryLabel = "₹11L – ₹70L PA",
        workType = "Statistical Risk Modeling, Longevity & Catastrophe Insurance Pricing",
        costMin = 4,
        costMax = 10,
        costLabel = "₹4L – ₹10L (IAI / IFoA exams)",
        scope = "Mumbai, Gurugram, Zurich, London Reinsurance",
        mobility = MobilityRank.HOME,
        growthRate = "+24% Niche Scarcity",
        topRecruiters = "Swiss Re, Munich Re, HDFC Life, LIC, Milliman, Aon",
        description = "Applying advanced probability to price mega-risks for global insurance, pension funds, and climate reinsurance balance sheets.",
        benefits = "Extremely small qualified talent pool (<1000 Fellows in India), guaranteed salary jumps with every exam passed."
    ),

    // --- HUMANITIES CAREERS ---
    Career(
        id = "corp-law",
        title = "Corporate Law, M&A & International Arbitration",
        stream = Stream.HUMANITIES,
        tag = CareerTag.PREMIUM_ELITE,
        traits = listOf(TraitKey.VERBAL, TraitKey.ANALYTICAL),
        salaryEntry = "₹16 LPA – ₹24 LPA",
        salaryExperienced = "₹45 LPA – ₹1 Cr+ PA (Partner)",
        salaryLabel = "₹16L – ₹1 Cr+ PA",
        workType = "Contract Negotiation, Cross-Border Litigation & Regulatory Advisory",
        costMin = 10,
        costMax = 25,
        costLabel = "₹10L – ₹25L (NLUs via CLAT)",
        scope = "Tier-1 Law Firms (Delhi, Mumbai, Bengaluru, London)",
        mobility = MobilityRank.INDIA,
        growthRate = "+26% YoY",
        topRecruiters = "Shardul Amarchand Mangaldas, Cyril Amarchand, AZB & Partners, Khaitan",
        description = "Drafting complex cross-border corporate mergers, IP licensing contracts, and representing global conglomerates in commercial arbitration tribunals.",
        benefits = "High societal status, premier entry packages comparable to top tech firms, and paths to Equity Partnership."
    ),
    Career(
        id = "civil-services",
        title = "Civil Services & Public Administration (IAS/IPS/IFS)",
        stream = Stream.HUMANITIES,
        tag = CareerTag.STABLE,
        traits = listOf(TraitKey.VERBAL, TraitKey.SOCIAL),
        salaryEntry = "₹10 LPA + Housing & Governance Perks",
        salaryExperienced = "₹22 LPA – ₹30 LPA (Cabinet Secretary Level)",
        salaryLabel = "₹10L – ₹30L PA + Perks",
        workType = "District Governance, Policy Formulation & National Security/Diplomacy",
        costMin = 4,
        costMax = 12,
        costLabel = "₹4L – ₹12L (UPSC Route)",
        scope = "Central & State Governments, District Magistrate Offices",
        mobility = MobilityRank.INDIA,
        growthRate = "Permanent Institutional Power",
        topRecruiters = "Government of India, State Civil Services, Ministry of External Affairs",
        description = "Direct administrative control over districts, formulating public welfare schemes, maintaining law & order, and representing India in foreign embassies.",
        benefits = "Pinnacle of executive authority, immense direct citizen impact, high societal respect, and lifelong security."
    ),
    Career(
        id = "ux-design",
        title = "Product Design & Spatial UX Strategy",
        stream = Stream.HUMANITIES,
        tag = CareerTag.HIGH_GROWTH,
        traits = listOf(TraitKey.CREATIVE, TraitKey.SPATIAL),
        salaryEntry = "₹12 LPA – ₹20 LPA",
        salaryExperienced = "₹32 LPA – ₹70 LPA",
        salaryLabel = "₹12L – ₹70L PA",
        workType = "Human-Centered Design, Interaction Flows & Design Systems",
        costMin = 8,
        costMax = 22,
        costLabel = "₹8L – ₹22L (NID / IIT IDC / UCEED)",
        scope = "Global Digital Product Teams, Remote & Design Agencies",
        mobility = MobilityRank.INDIA,
        growthRate = "+36% YoY High Demand",
        topRecruiters = "Apple, Figma, Airbnb, Swiggy, Microsoft, Spotify",
        description = "Crafting intuitive digital interfaces, mobile app ergonomics, and spatial design systems used by hundreds of millions of consumers.",
        benefits = "Merit-based portfolio hiring regardless of board percentages, lucrative freelance consulting, and high creative freedom."
    ),
    Career(
        id = "clinical-psych",
        title = "Clinical Neuropsychology & Behavioral Science",
        stream = Stream.HUMANITIES,
        tag = CareerTag.EMERGING,
        traits = listOf(TraitKey.SOCIAL, TraitKey.VERBAL),
        salaryEntry = "₹8 LPA – ₹14 LPA",
        salaryExperienced = "₹22 LPA – ₹50 LPA",
        salaryLabel = "₹8L – ₹50L PA",
        workType = "Cognitive Behavioral Therapy, Diagnostic Assessment & Mental Health",
        costMin = 6,
        costMax = 18,
        costLabel = "₹6L – ₹18L (BA/MA + M.Phil/PsyD RCI)",
        scope = "Hospitals, Corporate Wellness & Private Practice",
        mobility = MobilityRank.STATE,
        growthRate = "+40% Rapid Expansion",
        topRecruiters = "NIMHANS, Medanta, Corporate Tech Wellness Programs, Elite Clinics",
        description = "Diagnosing neurocognitive patterns, trauma intervention, and providing evidence-backed psychotherapy for individuals and corporate leadership.",
        benefits = "Rapidly expanding mental healthcare awareness in India, personal clinic consultation fees (₹2,000 – ₹5,000/hr), and immense humanitarian impact."
    ),
    Career(
        id = "policy-econ",
        title = "Development Economics & Global Public Policy",
        stream = Stream.HUMANITIES,
        tag = CareerTag.UNCOMMON,
        traits = listOf(TraitKey.VERBAL, TraitKey.ANALYTICAL),
        salaryEntry = "₹11 LPA – ₹18 LPA",
        salaryExperienced = "₹28 LPA – ₹65 LPA",
        salaryLabel = "₹11L – ₹65L PA",
        workType = "Econometric Evaluation, Think-Tank Policy Briefs & Impact Assessment",
        costMin = 8,
        costMax = 24,
        costLabel = "₹8L – ₹24L (DSE / Ashoka / J-PAL / Oxford)",
        scope = "Think Tanks (NITI Aayog, Brookings, World Bank, J-PAL)",
        mobility = MobilityRank.ABROAD,
        growthRate = "+28% YoY",
        topRecruiters = "World Bank, IMF, NITI Aayog, Gates Foundation, Dalberg Advisory",
        description = "Evaluating nationwide poverty alleviation programs, fiscal tax policies, and climate transition models for global governance organizations.",
        benefits = "International diplomatic mobility, advisory access to ministers and cabinet secretariats, and intellectually stimulating research."
    )
)
