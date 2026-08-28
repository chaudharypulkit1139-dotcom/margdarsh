export type TraitKey =
  | "analytical"
  | "spatial"
  | "verbal"
  | "creative"
  | "social"
  | "practical"
  | "enterprising";

export const TRAIT_LABELS: Record<TraitKey, string> = {
  analytical: "Analytical Thinking",
  spatial: "Spatial & Numeric Reasoning",
  verbal: "Verbal Aptitude",
  creative: "Creative Expression",
  social: "Social & Empathic Insight",
  practical: "Practical Execution",
  enterprising: "Enterprising Drive",
};

export type Stream = "Science" | "Commerce" | "Humanities";

export type StudentQuestion = {
  id: string;
  text: string;
  section: string;
  /** weight applied to traits when answering "Agree" (5) */
  weights: Partial<Record<TraitKey, number>>;
};

export const STUDENT_QUESTIONS: StudentQuestion[] = [
  {
    id: "s1",
    section: "Thinking Type",
    text: "I prefer solving problems that have a single clear answer over exploring multiple subjective possibilities.",
    weights: { analytical: 1, spatial: 0.6 },
  },
  {
    id: "s2",
    section: "Thinking Type",
    text: "When I read a long passage, I can quickly restate its argument in my own words.",
    weights: { verbal: 1 },
  },
  {
    id: "s3",
    section: "Thinking Type",
    text: "I enjoy breaking a complicated situation into smaller logical steps before acting.",
    weights: { analytical: 1, practical: 0.4 },
  },
  {
    id: "s4",
    section: "Learning Potential",
    text: "I can picture how an object would look if it were rotated or taken apart.",
    weights: { spatial: 1, creative: 0.3 },
  },
  {
    id: "s5",
    section: "Learning Potential",
    text: "I keep working on a difficult chapter until I understand it, even without external pressure.",
    weights: { practical: 0.8, analytical: 0.5 },
  },
  {
    id: "s6",
    section: "Learning Potential",
    text: "I learn faster when I can experiment or build something rather than only read about it.",
    weights: { practical: 1, spatial: 0.4 },
  },
  {
    id: "s7",
    section: "Interests",
    text: "Mathematics and physics problems feel like puzzles I want to finish.",
    weights: { analytical: 1.2, spatial: 0.8 },
  },
  {
    id: "s8",
    section: "Interests",
    text: "I follow news about markets, businesses, startups or money.",
    weights: { enterprising: 1.2, analytical: 0.3 },
  },
  {
    id: "s9",
    section: "Interests",
    text: "History, culture, law or human behaviour genuinely interest me.",
    weights: { verbal: 1, social: 0.8 },
  },
  {
    id: "s10",
    section: "Interests",
    text: "I like designing, drawing, writing, filming or making music in my free time.",
    weights: { creative: 1.3, spatial: 0.3 },
  },
  {
    id: "s11",
    section: "Personality",
    text: "In a group project I naturally take charge and organise other people.",
    weights: { enterprising: 1, social: 0.7 },
  },
  {
    id: "s12",
    section: "Personality",
    text: "Friends come to me when they need someone to listen and understand them.",
    weights: { social: 1.2 },
  },
  {
    id: "s13",
    section: "Personality",
    text: "I am comfortable taking calculated risks even when the outcome is uncertain.",
    weights: { enterprising: 1.1, practical: 0.3 },
  },
  {
    id: "s14",
    section: "Personality",
    text: "I prefer a structured routine with clear expectations over open-ended freedom.",
    weights: { practical: 1, analytical: 0.4 },
  },
  {
    id: "s15",
    section: "Working Style",
    text: "I would rather work with instruments, machines or code than with people all day.",
    weights: { analytical: 0.8, spatial: 0.8, practical: 0.6 },
  },
  {
    id: "s16",
    section: "Working Style",
    text: "Presenting, debating or persuading an audience energises me.",
    weights: { verbal: 1, enterprising: 0.8, social: 0.5 },
  },
  {
    id: "s17",
    section: "Working Style",
    text: "I notice details and errors that most people around me miss.",
    weights: { analytical: 0.9, practical: 0.6 },
  },
  {
    id: "s18",
    section: "Working Style",
    text: "I would happily spend years mastering one unusual, specialised craft.",
    weights: { creative: 0.9, practical: 0.6 },
  },
  {
    id: "s19",
    section: "Aptitude & Reasoning",
    text: "When I see a sequence of numbers or shapes, I instinctively look for the pattern behind it.",
    weights: { analytical: 1, spatial: 0.7 },
  },
  {
    id: "s20",
    section: "Aptitude & Reasoning",
    text: "I can estimate quickly — prices, distances, quantities — without a calculator and be close to right.",
    weights: { spatial: 0.8, analytical: 0.6, enterprising: 0.3 },
  },
  {
    id: "s21",
    section: "Aptitude & Reasoning",
    text: "When someone makes a claim, I automatically check whether their evidence actually supports it.",
    weights: { analytical: 1, verbal: 0.5 },
  },
  {
    id: "s22",
    section: "Aptitude & Reasoning",
    text: "I can follow and spot the flaw in a long logical argument, even when I agree with its conclusion.",
    weights: { analytical: 0.8, verbal: 0.8 },
  },
  {
    id: "s23",
    section: "Aptitude & Reasoning",
    text: "Word problems that mix percentages, ratios and time feel natural rather than confusing to me.",
    weights: { spatial: 1, analytical: 0.7 },
  },
  {
    id: "s24",
    section: "Aptitude & Reasoning",
    text: "Given an unfamiliar puzzle or game, I figure out the winning strategy without being told the tricks.",
    weights: { analytical: 0.9, enterprising: 0.5 },
  },
  {
    id: "s25",
    section: "Skills & Strengths",
    text: "I can memorise facts, formulas or vocabulary quickly and recall them accurately weeks later.",
    weights: { practical: 0.7, analytical: 0.4, verbal: 0.4 },
  },
  {
    id: "s26",
    section: "Skills & Strengths",
    text: "I write or speak clearly enough that people rarely ask me to repeat or explain myself.",
    weights: { verbal: 1.1 },
  },
  {
    id: "s27",
    section: "Skills & Strengths",
    text: "I am good with my hands — repairing, assembling, sketching or building things comes easily.",
    weights: { practical: 1, spatial: 0.6 },
  },
  {
    id: "s28",
    section: "Skills & Strengths",
    text: "I can stay focused on one task for hours without getting distracted.",
    weights: { practical: 0.9, analytical: 0.5 },
  },
  {
    id: "s29",
    section: "Skills & Strengths",
    text: "I read people well — I notice mood, hesitation and what is left unsaid.",
    weights: { social: 1.1, verbal: 0.3 },
  },
  {
    id: "s30",
    section: "Skills & Strengths",
    text: "I come up with unusual ideas or solutions that others hadn't thought of.",
    weights: { creative: 1.1, enterprising: 0.4 },
  },
];

export const LIKERT_LABELS = [
  "Disagree",
  "Somewhat disagree",
  "Neutral",
  "Somewhat agree",
  "Agree",
];

export type ParentChoiceQuestion = {
  id: string;
  section: string;
  text: string;
  options: { value: string; label: string }[];
};

export const PARENT_QUESTIONS: ParentChoiceQuestion[] = [
  {
    id: "budget",
    section: "Financial Context",
    text: "What total budget can your family comfortably allocate for the child's entire higher education?",
    options: [
      { value: "low", label: "Under ₹8 lakh" },
      { value: "mid", label: "₹8 lakh – ₹25 lakh" },
      { value: "high", label: "₹25 lakh – ₹60 lakh" },
      { value: "premium", label: "Above ₹60 lakh" },
    ],
  },
  {
    id: "funding",
    section: "Financial Context",
    text: "How open are you to education loans or scholarship-dependent routes?",
    options: [
      { value: "none", label: "Prefer to avoid loans entirely" },
      { value: "some", label: "Open to a modest loan" },
      { value: "full", label: "Comfortable with loans or scholarship routes" },
    ],
  },
  {
    id: "relocation",
    section: "Mobility",
    text: "How far are you willing to let the child relocate for studies?",
    options: [
      { value: "home", label: "Stay in our home city" },
      { value: "state", label: "Anywhere within our state" },
      { value: "india", label: "Anywhere in India" },
      { value: "abroad", label: "India or abroad" },
    ],
  },
  {
    id: "region",
    section: "Mobility",
    text: "Which region are you based in?",
    options: [
      { value: "north", label: "North India" },
      { value: "south", label: "South India" },
      { value: "west", label: "West India" },
      { value: "east", label: "East / North-East India" },
    ],
  },
  {
    id: "calibre",
    section: "Your View of the Child",
    text: "How would you describe your child's current academic performance?",
    options: [
      { value: "top", label: "Consistently among the top of the class" },
      { value: "above", label: "Above average, steady" },
      { value: "average", label: "Average, improves with support" },
      { value: "struggling", label: "Struggles with exams, strong elsewhere" },
    ],
  },
  {
    id: "aspiration",
    section: "Your Aspirations",
    text: "Which outcome matters most to you for your child?",
    options: [
      { value: "stability", label: "A secure, stable job" },
      { value: "earning", label: "High earning potential" },
      { value: "passion", label: "Doing what they truly love" },
      { value: "impact", label: "Respect and social impact" },
    ],
  },
  {
    id: "preferredStream",
    section: "Your Aspirations",
    text: "Is there a stream you have in mind for your child?",
    options: [
      { value: "Science", label: "Science" },
      { value: "Commerce", label: "Commerce" },
      { value: "Humanities", label: "Humanities" },
      { value: "open", label: "Fully open to guidance" },
    ],
  },
  {
    id: "risk",
    section: "Your Aspirations",
    text: "How comfortable are you with an uncommon or non-traditional career path?",
    options: [
      { value: "low", label: "Prefer well-known professions" },
      { value: "medium", label: "Open, if the path is credible" },
      { value: "high", label: "Very open to unconventional careers" },
    ],
  },
];

export type ParentAnswers = Record<string, string>;
export type StudentAnswers = Record<string, number>;

export type Career = {
  id: string;
  title: string;
  stream: Stream;
  tag: "High Growth" | "Emerging" | "Stable" | "Uncommon";
  traits: TraitKey[];
  costMin: number; // lakh
  costMax: number; // lakh
  costLabel: string;
  scope: string;
  mobility: "home" | "state" | "india" | "abroad";
  description: string;
  benefits: string;
};

export const CAREERS: Career[] = [
  {
    id: "data-arch",
    title: "Data & AI Engineering",
    stream: "Science",
    tag: "High Growth",
    traits: ["analytical", "spatial"],
    costMin: 8,
    costMax: 18,
    costLabel: "₹8L – ₹18L",
    scope: "Global / remote-friendly",
    mobility: "state",
    description:
      "Building the data and machine-learning systems behind Indian fintech, health-tech and global cloud platforms.",
    benefits:
      "Strong entry salaries, remote work options, and demand that outpaces supply across every sector.",
  },
  {
    id: "robotics",
    title: "Robotics & Mechatronics",
    stream: "Science",
    tag: "Emerging",
    traits: ["spatial", "practical"],
    costMin: 12,
    costMax: 25,
    costLabel: "₹12L – ₹25L",
    scope: "Manufacturing hubs: Pune, Chennai, Hosur",
    mobility: "india",
    description:
      "Automation for India's aerospace, EV and logistics build-out, blending mechanical design with embedded software.",
    benefits:
      "Hands-on work, growing PLI-backed industry, and clear paths into R&D or your own automation firm.",
  },
  {
    id: "medicine",
    title: "Medicine & Surgery (MBBS)",
    stream: "Science",
    tag: "Stable",
    traits: ["analytical", "social"],
    costMin: 10,
    costMax: 80,
    costLabel: "₹10L (govt.) – ₹80L (private)",
    scope: "Universal demand, every district",
    mobility: "india",
    description:
      "The long clinical route through NEET, MBBS and specialisation into practice or hospital medicine.",
    benefits:
      "Deep social respect, lifelong employability, and independence through private practice later on.",
  },
  {
    id: "clim",
    title: "Climate & Energy Systems",
    stream: "Science",
    tag: "Uncommon",
    traits: ["analytical", "practical"],
    costMin: 10,
    costMax: 22,
    costLabel: "₹10L – ₹22L",
    scope: "Solar, storage and grid firms; policy bodies",
    mobility: "india",
    description:
      "Designing renewable generation, storage and grid infrastructure for India's 2070 net-zero commitment.",
    benefits:
      "A field being funded for decades ahead, with fewer competitors and unusually early responsibility.",
  },
  {
    id: "bioinfo",
    title: "Bioinformatics & Genomics",
    stream: "Science",
    tag: "Uncommon",
    traits: ["analytical", "creative"],
    costMin: 12,
    costMax: 30,
    costLabel: "₹12L – ₹30L",
    scope: "Pharma R&D, research institutes, abroad",
    mobility: "abroad",
    description:
      "Computational biology at the meeting point of genetics, statistics and drug discovery.",
    benefits:
      "Research-led career with strong international mobility and rising Indian pharma investment.",
  },
  {
    id: "ca",
    title: "Chartered Accountancy",
    stream: "Commerce",
    tag: "Stable",
    traits: ["analytical", "practical"],
    costMin: 2,
    costMax: 5,
    costLabel: "₹2L – ₹5L",
    scope: "Every city, every industry",
    mobility: "home",
    description:
      "The CA route through Foundation, Intermediate and articleship into audit, tax or corporate finance.",
    benefits:
      "Very low cost relative to earnings, can be studied from your home city, and leads to independent practice.",
  },
  {
    id: "quant",
    title: "Quantitative Finance",
    stream: "Commerce",
    tag: "High Growth",
    traits: ["analytical", "enterprising"],
    costMin: 15,
    costMax: 40,
    costLabel: "₹15L – ₹40L",
    scope: "Mumbai, Bengaluru, Singapore, London",
    mobility: "abroad",
    description:
      "Pricing, trading and risk modelling for funds and banks, built on heavy mathematics and programming.",
    benefits:
      "Among the highest early-career compensation available, with strong global portability.",
  },
  {
    id: "founder",
    title: "Entrepreneurship & Product",
    stream: "Commerce",
    tag: "Emerging",
    traits: ["enterprising", "creative"],
    costMin: 6,
    costMax: 25,
    costLabel: "₹6L – ₹25L",
    scope: "Bengaluru, Delhi NCR, Mumbai",
    mobility: "india",
    description:
      "Building or running products inside startups, moving from analyst to product owner to founder.",
    benefits:
      "Unlimited upside, fast learning, and skills that transfer to any industry if a venture does not work out.",
  },
  {
    id: "actuary",
    title: "Actuarial Science",
    stream: "Commerce",
    tag: "Uncommon",
    traits: ["analytical", "practical"],
    costMin: 4,
    costMax: 10,
    costLabel: "₹4L – ₹10L",
    scope: "Insurance and reinsurance; UK/India exams",
    mobility: "home",
    description:
      "Exam-based route into pricing risk for insurers, pensions and reinsurance companies.",
    benefits:
      "Cheap to qualify, extremely few qualified actuaries in India, and salary rises with each exam cleared.",
  },
  {
    id: "law",
    title: "Law & Public Policy",
    stream: "Humanities",
    tag: "Stable",
    traits: ["verbal", "social"],
    costMin: 8,
    costMax: 25,
    costLabel: "₹8L – ₹25L",
    scope: "National law universities, courts, think tanks",
    mobility: "india",
    description:
      "Five-year integrated law after CLAT, leading to litigation, corporate law or policy research.",
    benefits:
      "Strong public standing, entry into civil services or governance, and independent practice later.",
  },
  {
    id: "design",
    title: "Design & Visual Communication",
    stream: "Humanities",
    tag: "High Growth",
    traits: ["creative", "spatial"],
    costMin: 8,
    costMax: 20,
    costLabel: "₹8L – ₹20L",
    scope: "NID/NIFT, studios, product teams, freelance",
    mobility: "india",
    description:
      "Interaction, graphic and product design for digital products, brands and physical goods.",
    benefits:
      "Portfolio matters more than marks, freelancing is viable early, and demand keeps rising with digital products.",
  },
  {
    id: "psych",
    title: "Psychology & Counselling",
    stream: "Humanities",
    tag: "Emerging",
    traits: ["social", "verbal"],
    costMin: 5,
    costMax: 15,
    costLabel: "₹5L – ₹15L",
    scope: "Clinics, schools, corporate wellness",
    mobility: "state",
    description:
      "Clinical, organisational or educational psychology after a BA/MA and supervised practice.",
    benefits:
      "Rapidly de-stigmatising field in India, flexible private practice, and deeply meaningful work.",
  },
  {
    id: "archival",
    title: "Museology & Cultural Heritage",
    stream: "Humanities",
    tag: "Uncommon",
    traits: ["verbal", "creative"],
    costMin: 3,
    costMax: 10,
    costLabel: "₹3L – ₹10L",
    scope: "Museums, archives, heritage tourism, UNESCO",
    mobility: "india",
    description:
      "Conservation, curation and interpretation of India's archives, monuments and museum collections.",
    benefits:
      "Almost no competition, government and private heritage funding growing, and international fellowships available.",
  },
  {
    id: "sports",
    title: "Sports Science & Performance",
    stream: "Humanities",
    tag: "Uncommon",
    traits: ["practical", "social"],
    costMin: 4,
    costMax: 14,
    costLabel: "₹4L – ₹14L",
    scope: "Leagues, academies, physiotherapy clinics",
    mobility: "india",
    description:
      "Strength, rehabilitation and performance analysis for professional leagues and training academies.",
    benefits:
      "Backed by the growth of Indian leagues, practical and physical work, and a small talent pool.",
  },
];

const BUDGET_CEILING: Record<string, number> = {
  low: 8,
  mid: 25,
  high: 60,
  premium: 200,
};

const MOBILITY_RANK: Record<string, number> = {
  home: 0,
  state: 1,
  india: 2,
  abroad: 3,
};

export type TraitScores = Record<TraitKey, number>;

export function scoreTraits(answers: StudentAnswers): TraitScores {
  const totals: TraitScores = {
    analytical: 0,
    spatial: 0,
    verbal: 0,
    creative: 0,
    social: 0,
    practical: 0,
    enterprising: 0,
  };
  const max: TraitScores = { ...totals };

  for (const q of STUDENT_QUESTIONS) {
    const raw = answers[q.id];
    if (raw == null) continue;
    const norm = (raw - 1) / 4; // 0..1
    for (const [k, w] of Object.entries(q.weights) as [TraitKey, number][]) {
      totals[k] += norm * w;
      max[k] += w;
    }
  }

  const out = { ...totals };
  for (const k of Object.keys(out) as TraitKey[]) {
    out[k] = max[k] > 0 ? Math.round((totals[k] / max[k]) * 100) : 0;
  }
  return out;
}

export type StreamResult = {
  stream: Stream;
  scores: Record<Stream, number>;
  rationale: string;
};

export function recommendStream(
  traits: TraitScores,
  parent: ParentAnswers,
): StreamResult {
  const scores: Record<Stream, number> = {
    Science: traits.analytical * 0.5 + traits.spatial * 0.35 + traits.practical * 0.15,
    Commerce:
      traits.enterprising * 0.45 + traits.analytical * 0.3 + traits.practical * 0.25,
    Humanities: traits.verbal * 0.4 + traits.social * 0.32 + traits.creative * 0.28,
  };

  // Parent calibre nudges the demanding Science route
  if (parent["calibre"] === "top") scores.Science += 6;
  if (parent["calibre"] === "struggling") {
    scores.Science -= 8;
    scores.Humanities += 4;
  }
  // Budget realism: Science routes are usually the most capital-intensive
  if (parent["budget"] === "low" && parent["funding"] === "none") {
    scores.Science -= 6;
    scores.Commerce += 4;
  }
  if (parent["aspiration"] === "earning") scores.Commerce += 4;
  if (parent["aspiration"] === "impact") scores.Humanities += 4;
  if (parent["aspiration"] === "passion") {
    // amplify whichever the student leans towards
    const top = (Object.keys(scores) as Stream[]).sort((a, b) => scores[b] - scores[a])[0]!;
    scores[top] += 5;
  }
  const pref = parent["preferredStream"];
  if (pref && pref !== "open") scores[pref as Stream] += 3;

  const ranked = (Object.keys(scores) as Stream[]).sort((a, b) => scores[b] - scores[a]);
  const stream = ranked[0]!;
  const strongest = (Object.keys(traits) as TraitKey[]).sort(
    (a, b) => traits[b] - traits[a],
  )[0]!;

  const mobilityNote =
    parent["relocation"] === "home"
      ? "with programmes that can be pursued from your home city"
      : parent["relocation"] === "abroad"
        ? "including routes that extend abroad"
        : "with room to study elsewhere in India";

  const rationale = `${TRAIT_LABELS[strongest]} is this student's strongest measured trait, and it maps most directly onto ${stream}. Combined with the family's stated budget and openness to relocation, this stream gives the widest set of viable paths ${mobilityNote}.`;

  return { stream, scores, rationale };
}

export type ScoredCareer = Career & { fit: number; affordable: boolean; reachable: boolean };

export function recommendCareers(
  traits: TraitScores,
  parent: ParentAnswers,
  stream: Stream,
): ScoredCareer[] {
  const ceilingBase = BUDGET_CEILING[parent["budget"] ?? "mid"] ?? 25;
  const loanMultiplier =
    parent["funding"] === "full" ? 2 : parent["funding"] === "some" ? 1.4 : 1;
  const ceiling = ceilingBase * loanMultiplier;
  const mobility = MOBILITY_RANK[parent["relocation"] ?? "india"] ?? 2;
  const risk = parent["risk"] ?? "medium";

  return CAREERS.map((c) => {
    const traitFit =
      c.traits.reduce((sum, t) => sum + traits[t], 0) / (c.traits.length || 1);
    let fit = traitFit;
    if (c.stream === stream) fit += 18;
    const affordable = c.costMin <= ceiling;
    const reachable = (MOBILITY_RANK[c.mobility] ?? 2) <= mobility;
    if (!affordable) fit -= 25;
    if (!reachable) fit -= 20;
    if (c.tag === "Uncommon") {
      fit += risk === "high" ? 10 : risk === "medium" ? 2 : -12;
    }
    if (parent["aspiration"] === "stability" && c.tag === "Stable") fit += 6;
    if (parent["aspiration"] === "earning" && c.tag === "High Growth") fit += 6;
    return { ...c, fit: Math.round(fit), affordable, reachable };
  })
    .sort((a, b) => b.fit - a.fit)
    .slice(0, 6);
}
