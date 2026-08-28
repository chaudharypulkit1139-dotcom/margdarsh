import { createFileRoute, Link } from "@tanstack/react-router";
import { SiteFooter, SiteNav } from "@/components/SiteChrome";
import {
  PARENT_QUESTIONS,
  STUDENT_QUESTIONS,
  TRAIT_LABELS,
  recommendCareers,
  recommendStream,
  scoreTraits,
  type TraitKey,
} from "@/lib/assessment";
import { resetSession, useSession } from "@/lib/session";

export const Route = createFileRoute("/results")({
  head: () => ({
    meta: [
      { title: "Your Stream & Career Report — Margdarsh" },
      {
        name: "description",
        content:
          "A combined report: recommended Class 11 stream, trait profile, and career paths with estimated cost, benefits and industry scope.",
      },
      { property: "og:title", content: "Your Stream & Career Report — Margdarsh" },
      {
        property: "og:description",
        content:
          "See the recommended stream and matched careers with investment needed, benefits and scope in India.",
      },
    ],
  }),
  component: Results,
});

const STREAM_SUBTITLE: Record<string, string> = {
  Science: "Physics, Chemistry, Maths / Biology",
  Commerce: "Accountancy, Business Studies, Economics",
  Humanities: "History, Political Science, Psychology, Literature",
};

function Results() {
  const session = useSession();
  const studentAnswered = STUDENT_QUESTIONS.filter(
    (q) => session.student[q.id] != null,
  ).length;
  const parentAnswered = PARENT_QUESTIONS.filter((q) => session.parent[q.id]).length;
  const ready = studentAnswered >= STUDENT_QUESTIONS.length / 2 && parentAnswered > 0;

  if (!ready) {
    return (
      <div className="min-h-screen bg-background font-sans text-foreground">
        <SiteNav />
        <section className="mx-auto max-w-2xl px-6 py-32 text-center">
          <h1 className="mb-4 text-balance font-serif text-4xl text-primary">
            The report needs both voices.
          </h1>
          <p className="mb-10 text-pretty text-foreground/70">
            Completed {studentAnswered} of {STUDENT_QUESTIONS.length} student questions and{" "}
            {parentAnswered} of {PARENT_QUESTIONS.length} parent questions so far.
          </p>
          <div className="flex justify-center gap-3">
            <Link
              to="/student"
              className="rounded-full bg-primary px-5 py-2.5 text-sm font-medium text-primary-foreground"
            >
              Student test
            </Link>
            <Link
              to="/parent"
              className="rounded-full border border-accent/20 px-5 py-2.5 text-sm font-medium text-accent"
            >
              Parent survey
            </Link>
          </div>
        </section>
        <SiteFooter />
      </div>
    );
  }

  const traits = scoreTraits(session.student);
  const stream = recommendStream(traits, session.parent);
  const careers = recommendCareers(traits, session.parent, stream.stream);
  const traitOrder = (Object.keys(traits) as TraitKey[]).sort(
    (a, b) => traits[b] - traits[a],
  );
  const strengths = traitOrder.slice(0, 3);
  const weaknesses = traitOrder.slice(-2);

  return (
    <div className="min-h-screen bg-background font-sans text-foreground selection:bg-accent/20">
      <SiteNav />

      <section className="py-24">
        <div className="mx-auto max-w-6xl px-6">
          <div className="mb-16 border-b border-border pb-12">
            <h2 className="mb-2 font-serif text-sm italic text-accent">
              Your Recommendation
            </h2>
            <div className="flex flex-col justify-between gap-8 md:flex-row md:items-end">
              <div>
                <h1 className="text-balance font-serif text-5xl text-primary">
                  {stream.stream}: {STREAM_SUBTITLE[stream.stream]}
                </h1>
                <p className="mt-4 max-w-[48ch] text-pretty text-foreground/70">
                  {stream.rationale}
                </p>
              </div>
              <div className="flex gap-2">
                <button
                  onClick={() => window.print()}
                  className="rounded-full border border-input px-4 py-2 text-xs font-medium"
                >
                  Print report
                </button>
                <button
                  onClick={() => resetSession()}
                  className="rounded-full bg-foreground px-4 py-2 text-xs font-medium text-background"
                >
                  Start over
                </button>
              </div>
            </div>
          </div>

          <div className="grid gap-8 lg:grid-cols-3">
            <div className="space-y-10 lg:col-span-1">
              <div className="space-y-6">
                <h3 className="text-xs font-semibold tracking-widest text-foreground/40 uppercase">
                  Trait Profile
                </h3>
                <div className="space-y-4">
                  {traitOrder.map((t) => (
                    <div key={t}>
                      <div className="mb-1 flex justify-between text-xs">
                        <span className="font-medium">{TRAIT_LABELS[t]}</span>
                        <span className="text-foreground/50">{traits[t]}%</span>
                      </div>
                      <div className="h-1.5 rounded-full bg-muted">
                        <div
                          className="h-full rounded-full bg-primary"
                          style={{ width: `${traits[t]}%` }}
                        />
                      </div>
                    </div>
                  ))}
                </div>
              </div>

              <div className="space-y-6">
                <h3 className="text-xs font-semibold tracking-widest text-foreground/40 uppercase">
                  Stream Alignment
                </h3>
                <div className="space-y-4">
                  {(["Science", "Commerce", "Humanities"] as const).map((s) => (
                    <div key={s}>
                      <div className="mb-1 flex justify-between text-xs">
                        <span className="font-medium">{s}</span>
                        <span className="text-foreground/50">
                          {Math.round(stream.scores[s])}
                        </span>
                      </div>
                      <div className="h-1.5 rounded-full bg-muted">
                        <div
                          className={`h-full rounded-full ${
                            s === stream.stream ? "bg-accent" : "bg-foreground/20"
                          }`}
                          style={{
                            width: `${Math.min(100, Math.max(0, stream.scores[s]))}%`,
                          }}
                        />
                      </div>
                    </div>
                  ))}
                </div>
              </div>

              <div className="rounded-xl bg-surface p-6">
                <h3 className="mb-4 text-xs font-semibold tracking-widest text-foreground/40 uppercase">
                  Strengths & Watch-outs
                </h3>
                <p className="mb-3 text-xs leading-relaxed text-foreground/70">
                  <span className="font-medium text-primary">Strengths: </span>
                  {strengths.map((t) => TRAIT_LABELS[t]).join(", ")}.
                </p>
                <p className="text-xs leading-relaxed text-foreground/70">
                  <span className="font-medium text-accent">Needs support: </span>
                  {weaknesses.map((t) => TRAIT_LABELS[t]).join(", ")} — worth building
                  deliberately through electives, clubs or coaching in Class 11.
                </p>
              </div>
            </div>

            <div className="lg:col-span-2">
              <h3 className="mb-6 text-xs font-semibold tracking-widest text-foreground/40 uppercase">
                Suggested Career Paths
              </h3>
              <div className="grid gap-4 md:grid-cols-2">
                {careers.map((c) => (
                  <div key={c.id} className="rounded-xl bg-card p-6 ring-1 ring-black/5">
                    <div className="mb-4 flex items-start justify-between gap-3">
                      <h4 className="font-serif text-xl text-primary">{c.title}</h4>
                      <span
                        className={`shrink-0 rounded px-2 py-0.5 text-[10px] font-medium ${
                          c.tag === "Uncommon"
                            ? "bg-accent/10 text-accent"
                            : "bg-primary/5 text-primary"
                        }`}
                      >
                        {c.tag}
                      </span>
                    </div>
                    <div className="mb-6 space-y-2">
                      <div className="flex justify-between gap-4 text-xs">
                        <span className="text-foreground/50">Financial resource</span>
                        <span className="text-right font-medium">{c.costLabel}</span>
                      </div>
                      <div className="flex justify-between gap-4 text-xs">
                        <span className="text-foreground/50">Industry scope</span>
                        <span className="text-right font-medium text-primary">
                          {c.scope}
                        </span>
                      </div>
                      <div className="flex justify-between gap-4 text-xs">
                        <span className="text-foreground/50">Stream</span>
                        <span className="text-right font-medium">{c.stream}</span>
                      </div>
                      {!c.affordable || !c.reachable ? (
                        <div className="pt-1 text-[11px] leading-relaxed text-accent">
                          {!c.affordable
                            ? "Above the stated budget — needs a scholarship or loan. "
                            : ""}
                          {!c.reachable
                            ? "Requires relocating further than currently preferred."
                            : ""}
                        </div>
                      ) : null}
                    </div>
                    <p className="mb-3 text-xs leading-relaxed text-foreground/60">
                      {c.description}
                    </p>
                    <p className="text-xs leading-relaxed text-foreground/60">
                      <span className="font-medium text-foreground/80">Benefits: </span>
                      {c.benefits}
                    </p>
                  </div>
                ))}
              </div>
            </div>
          </div>
        </div>
      </section>

      <section className="border-t border-border bg-surface-warm py-20">
        <div className="mx-auto max-w-4xl px-6 text-center">
          <h2 className="mb-2 font-serif text-sm italic text-accent">
            Take the next step
          </h2>
          <h3 className="mx-auto mb-4 max-w-[26ch] text-balance font-serif text-3xl text-primary">
            This report is the beginning — not the decision.
          </h3>
          <p className="mx-auto mb-10 max-w-[52ch] text-pretty text-sm leading-relaxed text-foreground/70">
            A short conversation with a counsellor can open doors a report alone
            cannot: better colleges for the same budget, scholarship routes,
            backup options and a plan tailored to your family. For better
            options and personal guidance, contact our counsellor today.
          </p>
          <div className="mx-auto mb-8 max-w-md rounded-2xl bg-card p-8 text-left ring-1 ring-black/5">
            <p className="mb-1 font-serif text-xl text-primary">Nape Banty Panchal</p>
            <p className="mb-5 text-xs tracking-widest text-foreground/40 uppercase">
              Career Counsellor
            </p>
            <div className="space-y-3 text-sm">
              <a
                href="tel:+917909806620"
                className="flex items-center justify-between rounded-lg border border-border px-4 py-3 transition-colors hover:border-accent/40"
              >
                <span className="text-foreground/50">Phone</span>
                <span className="font-medium text-primary">+91 79098 06620</span>
              </a>
              <a
                href="mailto:pulkit410@gmail.com"
                className="flex items-center justify-between rounded-lg border border-border px-4 py-3 transition-colors hover:border-accent/40"
              >
                <span className="text-foreground/50">Email</span>
                <span className="font-medium text-primary">pulkit410@gmail.com</span>
              </a>
            </div>
          </div>
          <div className="flex flex-wrap justify-center gap-3">
            <a
              href="tel:+917909806620"
              className="rounded-full bg-primary px-6 py-3 text-sm font-medium text-primary-foreground"
            >
              Call the counsellor now
            </a>
            <a
              href="mailto:pulkit410@gmail.com?subject=Career%20guidance%20for%20my%20child"
              className="rounded-full border border-accent/30 px-6 py-3 text-sm font-medium text-accent"
            >
              Write for guidance
            </a>
          </div>
        </div>
      </section>

      <SiteFooter />
    </div>
  );
}
