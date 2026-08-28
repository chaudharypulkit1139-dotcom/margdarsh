import { createFileRoute, useNavigate } from "@tanstack/react-router";
import { useState } from "react";
import { SiteFooter, SiteNav } from "@/components/SiteChrome";
import { LIKERT_LABELS, STUDENT_QUESTIONS } from "@/lib/assessment";
import { getSession, setSession, useSession } from "@/lib/session";

export const Route = createFileRoute("/student")({
  head: () => ({
    meta: [
      { title: "Student Psychometric Test — Margdarsh" },
      {
        name: "description",
        content:
          "A guided psychometric assessment measuring thinking type, learning potential, interests and personality traits for Class 10 students.",
      },
      { property: "og:title", content: "Student Psychometric Test — Margdarsh" },
      {
        property: "og:description",
        content:
          "Answer short statements to map your analytical, verbal, creative, social and practical strengths.",
      },
    ],
  }),
  component: StudentTest,
});

const SIZES = ["size-12", "size-10", "size-8", "size-10", "size-12"];

function StudentTest() {
  const session = useSession();
  const navigate = useNavigate();
  const [index, setIndex] = useState(0);

  const question = STUDENT_QUESTIONS[index]!;
  const answered = Object.keys(session.student).length;
  const current = session.student[question.id];

  function answer(value: number) {
    const next = { ...getSession().student, [question.id]: value };
    const done = STUDENT_QUESTIONS.every((q) => next[q.id] != null);
    setSession({ student: next, studentDone: done });
    if (index < STUDENT_QUESTIONS.length - 1) {
      setIndex(index + 1);
    } else if (done) {
      void navigate({ to: "/parent" });
    }
  }

  return (
    <div className="min-h-screen bg-background font-sans text-foreground selection:bg-accent/20">
      <SiteNav />

      <section className="py-20">
        <div className="mx-auto max-w-3xl px-6">
          <div className="mb-12 flex items-center gap-4">
            <div className="h-1.5 flex-1 overflow-hidden rounded-full bg-muted">
              <div
                className="h-full bg-primary transition-all"
                style={{ width: `${(answered / STUDENT_QUESTIONS.length) * 100}%` }}
              />
            </div>
            <span className="text-xs font-medium text-foreground/40">
              Question {index + 1} of {STUDENT_QUESTIONS.length}
            </span>
          </div>

          <span className="text-[10px] font-semibold tracking-widest text-accent uppercase">
            {question.section}
          </span>

          <h1 className="mt-4 mb-12 text-pretty font-serif text-3xl leading-tight text-primary">
            {question.text}
          </h1>

          <div className="grid grid-cols-5 gap-2 sm:gap-4">
            {LIKERT_LABELS.map((label, i) => {
              const value = i + 1;
              const selected = current === value;
              return (
                <button
                  key={label}
                  onClick={() => answer(value)}
                  className="flex flex-col items-center gap-4 rounded-xl p-2 transition-colors hover:bg-card sm:p-4"
                >
                  <div
                    className={`${SIZES[i]} grid place-items-center rounded-full border ${
                      selected
                        ? "border-primary/40 bg-primary/5 ring-2 ring-primary ring-offset-2"
                        : "border-input bg-background hover:ring-2 hover:ring-primary hover:ring-offset-2"
                    }`}
                  >
                    {selected ? <div className="size-4 rounded-full bg-primary" /> : null}
                  </div>
                  {i === 0 || i === 2 || i === 4 ? (
                    <span
                      className={`text-center text-[10px] font-medium tracking-wide uppercase ${
                        selected ? "text-primary" : "text-foreground/60"
                      }`}
                    >
                      {label}
                    </span>
                  ) : (
                    <span className="sr-only">{label}</span>
                  )}
                </button>
              );
            })}
          </div>

          <div className="mt-16 flex items-center justify-between border-t border-border pt-8">
            <button
              onClick={() => setIndex(Math.max(0, index - 1))}
              disabled={index === 0}
              className="rounded-full border border-input px-4 py-2 text-xs font-medium disabled:opacity-30"
            >
              Previous
            </button>
            <button
              onClick={() =>
                index < STUDENT_QUESTIONS.length - 1
                  ? setIndex(index + 1)
                  : void navigate({ to: "/parent" })
              }
              className="rounded-full bg-foreground px-4 py-2 text-xs font-medium text-background"
            >
              {index < STUDENT_QUESTIONS.length - 1 ? "Skip" : "Continue to parent survey"}
            </button>
          </div>
        </div>
      </section>

      <SiteFooter />
    </div>
  );
}
