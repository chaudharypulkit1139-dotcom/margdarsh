import { createFileRoute, useNavigate } from "@tanstack/react-router";
import { SiteFooter, SiteNav } from "@/components/SiteChrome";
import { PARENT_QUESTIONS } from "@/lib/assessment";
import { getSession, setSession, useSession } from "@/lib/session";

export const Route = createFileRoute("/parent")({
  head: () => ({
    meta: [
      { title: "Parent Survey — Margdarsh" },
      {
        name: "description",
        content:
          "Parents share budget, relocation flexibility, region and their view of the child's calibre so recommendations stay realistic.",
      },
      { property: "og:title", content: "Parent Survey — Margdarsh" },
      {
        property: "og:description",
        content:
          "Eight questions on finances, mobility and aspirations that shape the final stream and career report.",
      },
    ],
  }),
  component: ParentSurvey,
});

function ParentSurvey() {
  const session = useSession();
  const navigate = useNavigate();

  function choose(id: string, value: string) {
    const next = { ...getSession().parent, [id]: value };
    const done = PARENT_QUESTIONS.every((q) => next[q.id]);
    setSession({ parent: next, parentDone: done });
  }

  const answered = PARENT_QUESTIONS.filter((q) => session.parent[q.id]).length;
  const complete = answered === PARENT_QUESTIONS.length;

  return (
    <div className="min-h-screen bg-background font-sans text-foreground selection:bg-accent/20">
      <SiteNav />

      <section className="py-20">
        <div className="mx-auto max-w-3xl px-6">
          <div className="mb-12 flex items-center gap-4">
            <div className="h-1.5 flex-1 overflow-hidden rounded-full bg-muted">
              <div
                className="h-full bg-accent transition-all"
                style={{ width: `${(answered / PARENT_QUESTIONS.length) * 100}%` }}
              />
            </div>
            <span className="text-xs font-medium text-foreground/40">
              {answered} of {PARENT_QUESTIONS.length} answered
            </span>
          </div>

          <h1 className="mb-4 text-balance font-serif text-4xl leading-tight text-accent">
            Parent Perspectives
          </h1>
          <p className="mb-16 max-w-[52ch] text-pretty text-foreground/70">
            Your answers keep the recommendation grounded in what your family can actually
            support — money, distance and your own reading of your child.
          </p>

          <div className="space-y-14">
            {PARENT_QUESTIONS.map((q, qi) => (
              <div key={q.id}>
                <span className="text-[10px] font-semibold tracking-widest text-accent uppercase">
                  {q.section}
                </span>
                <h2 className="mt-3 mb-6 text-pretty font-serif text-2xl leading-snug text-primary">
                  {qi + 1}. {q.text}
                </h2>
                <div className="grid gap-3 sm:grid-cols-2">
                  {q.options.map((opt) => {
                    const selected = session.parent[q.id] === opt.value;
                    return (
                      <button
                        key={opt.value}
                        onClick={() => choose(q.id, opt.value)}
                        className={`flex items-center justify-between rounded-xl px-5 py-4 text-left text-sm transition-colors ${
                          selected
                            ? "bg-accent/10 text-foreground ring-2 ring-accent"
                            : "bg-card text-foreground/80 ring-1 ring-black/5 hover:bg-surface"
                        }`}
                      >
                        <span>{opt.label}</span>
                        <span
                          className={`size-3.5 shrink-0 rounded-full ${
                            selected ? "bg-accent" : "border border-input"
                          }`}
                        />
                      </button>
                    );
                  })}
                </div>
              </div>
            ))}
          </div>

          <div className="mt-16 flex flex-wrap items-center justify-between gap-4 border-t border-border pt-8">
            <p className="text-xs text-foreground/50">
              {complete
                ? "All set — the report is ready."
                : "Answer every question to unlock the report."}
            </p>
            <button
              onClick={() => void navigate({ to: "/results" })}
              disabled={!complete}
              className="rounded-full bg-primary px-5 py-2.5 text-sm font-medium text-primary-foreground transition-opacity hover:opacity-90 disabled:opacity-30"
            >
              See recommendation
            </button>
          </div>
        </div>
      </section>

      <SiteFooter />
    </div>
  );
}
