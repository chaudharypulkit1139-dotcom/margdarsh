import { createFileRoute, Link } from "@tanstack/react-router";
import { SiteFooter, SiteNav } from "@/components/SiteChrome";
import { useSession } from "@/lib/session";
import { STUDENT_QUESTIONS, PARENT_QUESTIONS } from "@/lib/assessment";

export const Route = createFileRoute("/")({
  head: () => ({
    meta: [
      { title: "Margdarsh — Stream & Career Guidance for Indian Students" },
      {
        name: "description",
        content:
          "A psychometric test for students plus a parent survey that recommends the right Class 11 stream and career paths with costs, benefits and industry scope.",
      },
      {
        property: "og:title",
        content: "Margdarsh — Stream & Career Guidance for Indian Students",
      },
      {
        property: "og:description",
        content:
          "Assess thinking type, learning potential and personality, add family context, and get a Class 11 stream plus career recommendations.",
      },
    ],
  }),
  component: Index,
});

function Index() {
  const session = useSession();

  return (
    <div className="min-h-screen bg-background font-sans text-foreground selection:bg-accent/20">
      <SiteNav />

      <section className="py-20">
        <div className="mx-auto max-w-6xl px-6">
          <div className="mx-auto mb-16 max-w-[56ch] text-center">
            <h1 className="mb-6 text-balance font-serif text-5xl leading-tight text-primary">
              Mapping the path from classroom to career.
            </h1>
            <p className="text-pretty text-lg text-foreground/70">
              A holistic assessment for Indian students and parents to navigate the
              transition into senior secondary education with clinical clarity.
            </p>
          </div>

          <div className="grid gap-6 md:grid-cols-2">
            <div className="group relative overflow-hidden rounded-2xl bg-surface p-8 ring-1 ring-black/5 transition-shadow hover:shadow-xl hover:shadow-primary/5">
              <div className="mb-12 flex items-center justify-between">
                <span className="rounded-full bg-primary/10 px-3 py-1 text-[10px] font-semibold tracking-wider text-primary uppercase">
                  Phase 01
                </span>
                <span className="text-sm text-foreground/40">
                  {session.studentDone
                    ? "Completed"
                    : `${STUDENT_QUESTIONS.length} questions`}
                </span>
              </div>
              <h3 className="mb-3 font-serif text-3xl text-primary">
                Student Assessment
              </h3>
              <p className="mb-8 max-w-[40ch] text-pretty text-sm text-foreground/70">
                Evaluate cognitive patterns, learning potential and personality traits to
                identify your natural strengths and weaknesses.
              </p>
              <Link
                to="/student"
                className="inline-flex items-center gap-2 rounded-full bg-primary px-5 py-2.5 text-sm font-medium text-primary-foreground transition-transform hover:scale-[1.02]"
              >
                {session.studentDone ? "Retake Test" : "Begin Test"}
                <span className="shrink-0 opacity-60">&#8594;</span>
              </Link>
            </div>

            <div className="group relative overflow-hidden rounded-2xl bg-surface-warm p-8 ring-1 ring-black/5 transition-shadow hover:shadow-xl hover:shadow-accent/5">
              <div className="mb-12 flex items-center justify-between">
                <span className="rounded-full bg-accent/10 px-3 py-1 text-[10px] font-semibold tracking-wider text-accent uppercase">
                  Phase 02
                </span>
                <span className="text-sm text-foreground/40">
                  {session.parentDone
                    ? "Completed"
                    : `${PARENT_QUESTIONS.length} questions`}
                </span>
              </div>
              <h3 className="mb-3 font-serif text-3xl text-accent">Parent Perspectives</h3>
              <p className="mb-8 max-w-[40ch] text-pretty text-sm text-foreground/70">
                Share your aspirations, financial planning and flexibility regarding
                relocation across India or abroad.
              </p>
              <Link
                to="/parent"
                className="inline-flex items-center gap-2 rounded-full border border-accent/20 bg-background px-5 py-2.5 text-sm font-medium text-accent transition-transform hover:scale-[1.02]"
              >
                {session.parentDone ? "Edit Answers" : "Start Survey"}
                <span className="shrink-0 opacity-60">&#8594;</span>
              </Link>
            </div>
          </div>
        </div>
      </section>

      <section className="border-y border-border bg-surface/50 py-24">
        <div className="mx-auto max-w-3xl px-6 text-center">
          <h2 className="mb-6 text-pretty font-serif text-3xl leading-tight text-primary">
            Both assessments feed a single report.
          </h2>
          <p className="mb-10 text-pretty text-foreground/70">
            The student's trait profile is weighed against the family's budget, view of the
            child's calibre and willingness to relocate. The result is one recommended
            Class 11 stream and a shortlist of career paths — including uncommon ones —
            with the money each route needs, its benefits and its industry scope.
          </p>
          <Link
            to="/results"
            className="inline-flex items-center gap-2 rounded-full bg-foreground px-5 py-2.5 text-sm font-medium text-background transition-opacity hover:opacity-90"
          >
            View the dashboard
            <span className="shrink-0 opacity-60">&#8594;</span>
          </Link>
        </div>
      </section>

      <SiteFooter />
    </div>
  );
}
