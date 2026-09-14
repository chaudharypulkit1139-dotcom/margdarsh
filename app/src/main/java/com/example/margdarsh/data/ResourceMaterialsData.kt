package com.example.margdarsh.data

data class ResourceMaterial(
    val id: String,
    val title: String,
    val subtitle: String,
    val pagesCount: Int,
    val category: String,
    val keyTakeaways: List<String>,
    val targetAudience: String,
    val detailedSummary: String
)

val LOCKED_PARENT_RESOURCES = listOf(
    ResourceMaterial(
        id = "after_12th_commerce",
        title = "After XII Commerce: Comprehensive Career Directory",
        subtitle = "Detailed analysis of 75+ degree courses, top tier-1 colleges, and high-paying jobs",
        pagesCount = 77,
        category = "Commerce, Management & Law",
        targetAudience = "Class 10-12 Students & Parents considering Commerce / Humanities",
        keyTakeaways = listOf(
            "Complete directory of 75+ accredited professional courses (B.Com Hons, BBA, BAF, BFM, CA, CS, Actuarial Science).",
            "Top colleges mapped across India (SRCC, LSR, St. Xavier's, NMIMS, Christ, Symbiosis, NLUs).",
            "Verified salary benchmarks, corporate roles (Investment Banking, Risk, Forensic Accounting, FinTech), and recruiter trends.",
            "Detailed entrance exam pathways, cutoffs, and application timelines."
        ),
        detailedSummary = "This 77-page comprehensive resource covers every major specialization after Class 12: B.Com in Banking & Insurance, Financial Markets, Business Analytics, International Accounting (IAF), Actuarial Science, Logistics & Supply Chain, Event & Sports Management, Corporate Law, and Digital Marketing. Includes full lists of top institutions, course structures, and career trajectories."
    ),
    ResourceMaterial(
        id = "neutral_career_options",
        title = "Neutral Career Options (Open to Any Stream)",
        subtitle = "Elite careers that any student can pursue regardless of Science, Commerce, or Arts",
        pagesCount = 28,
        category = "Stream-Neutral Opportunities",
        targetAudience = "Students uncertain about Science vs. Commerce vs. Arts stream lock-in",
        keyTakeaways = listOf(
            "Exhaustive breakdown of high-paying neutral careers: Design (B.Des), Legal Studies (BA/BBA LLB), Media & Communication, Economics, Hotel Management, and Liberal Arts.",
            "Top entrance examinations roadmap: UCEED, NID DAT, NIFT, CLAT, AILET, LSAT-India, SET, and CUCET.",
            "Directory of elite institutes: NID Ahmedabad, IIT Bombay (IDC), Ashoka, OP Jindal, Symbiosis Pune, and FTII.",
            "Step-by-step studio tests, portfolio creation tips, and interview preparation strategies."
        ),
        detailedSummary = "A parent's master guide demonstrating that career success is not limited to Engineering and Medical. Reveals stream-neutral pathways like Industrial Design, Communication & Film/Video Design, Corporate Law, Economics Honours, and Hospitality Management with full admission schedules."
    ),
    ResourceMaterial(
        id = "stream_selection_risk_audit",
        title = "Class 10 & 11 Stream Selection Risk & ROI Audit",
        subtitle = "How to avoid wasting ₹4.5 Lakhs in wrong coaching fees and 2 lost academic years",
        pagesCount = 35,
        category = "Strategic Academic Planning",
        targetAudience = "Class 10 Parents finalizing stream selection for Class 11",
        keyTakeaways = listOf(
            "The 5 costly mistakes Indian parents make under peer and societal pressure.",
            "Hidden dropout and failure rates in conventional coaching factory pipelines.",
            "Smart subject combinations that maximize government exam, private sector, and foreign admission doors.",
            "Decision matrix linking your child's cognitive strengths with sustainable 2026-2030 job market growth."
        ),
        detailedSummary = "Written specifically for Indian families, this report audits the real financial and psychological costs of choosing streams based on herd mentality. It offers a structured framework to evaluate cognitive aptitude before locking into 2-year expensive coaching contracts."
    ),
    ResourceMaterial(
        id = "scholarship_directory_2026",
        title = "Top Indian & Global Undergraduate Scholarships Directory",
        subtitle = "Non-obvious merit & means-based financial aid worth up to ₹5,00,000/year",
        pagesCount = 42,
        category = "Financial Aid & Scholarships",
        targetAudience = "Parents seeking scholarships to fund elite college education",
        keyTakeaways = listOf(
            "State & Central Government scholarships (NTSE, INSPIRE, PMSS, Post-Matric schemes).",
            "Corporate foundation scholarships (Tata, Reliance Foundation, Aditya Birla, HDFC Badhte Kadam).",
            "Full tuition waivers and international undergraduate grants for Indian students.",
            "Application calendar, eligibility criteria, and interview preparation guidelines."
        ),
        detailedSummary = "Every year, crores of rupees in scholarship funds remain unclaimed due to lack of awareness. This directory catalogs over 60 active merit and means-based scholarships in India with clear application windows and verification guidelines."
    )
)
