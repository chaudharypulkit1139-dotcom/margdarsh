import { Link } from "@tanstack/react-router";

export function SiteNav() {
  return (
    <nav className="sticky top-0 z-50 border-b border-border bg-background/80 backdrop-blur-sm">
      <div className="mx-auto flex h-16 max-w-6xl items-center justify-between px-6">
        <Link to="/" className="flex items-center gap-2">
          <div className="size-6 rounded-full bg-primary" />
          <span className="font-serif text-xl italic text-primary">Margdarsh</span>
        </Link>
        <div className="flex items-center gap-6">
          <Link
            to="/student"
            className="text-sm font-medium text-foreground/60 transition-colors hover:text-foreground"
          >
            Student Test
          </Link>
          <Link
            to="/parent"
            className="text-sm font-medium text-foreground/60 transition-colors hover:text-foreground"
          >
            Parent Survey
          </Link>
          <Link
            to="/results"
            className="rounded-full bg-primary px-4 py-1.5 text-sm font-medium text-primary-foreground transition-opacity hover:opacity-90"
          >
            Dashboard
          </Link>
        </div>
      </div>
    </nav>
  );
}

export function SiteFooter() {
  return (
    <footer className="bg-surface py-16">
      <div className="mx-auto max-w-6xl px-6">
        <div className="flex flex-col justify-between gap-12 md:flex-row">
          <div className="max-w-[30ch]">
            <div className="mb-4 flex items-center gap-2">
              <div className="size-4 rounded-full bg-primary" />
              <span className="font-serif text-lg italic text-primary">Margdarsh</span>
            </div>
            <p className="text-xs leading-relaxed text-foreground/50">
              Scientific career guidance for the next generation of Indian students.
              Assessment results stay in this browser session only.
            </p>
          </div>
          <div className="flex gap-16">
            <div>
              <h6 className="mb-4 text-[10px] font-semibold tracking-widest text-foreground/40 uppercase">
                Assessment
              </h6>
              <ul className="space-y-2 text-xs font-medium text-foreground/60">
                <li>
                  <Link to="/student">For Students</Link>
                </li>
                <li>
                  <Link to="/parent">For Parents</Link>
                </li>
                <li>
                  <Link to="/results">Report</Link>
                </li>
              </ul>
            </div>
            <div>
              <h6 className="mb-4 text-[10px] font-semibold tracking-widest text-foreground/40 uppercase">
                Method
              </h6>
              <ul className="space-y-2 text-xs font-medium text-foreground/60">
                <li>Trait scoring</li>
                <li>Family context</li>
                <li>Career library</li>
              </ul>
            </div>
          </div>
        </div>
        <div className="mt-16 flex items-center justify-between border-t border-border pt-8">
          <span className="text-[10px] text-foreground/30">
            © {new Date().getFullYear()} Margdarsh Assessments
          </span>
          <div className="flex gap-4">
            <div className="size-4 rounded-full bg-foreground/5" />
            <div className="size-4 rounded-full bg-foreground/5" />
          </div>
        </div>
      </div>
    </footer>
  );
}
