import { useSyncExternalStore } from "react";
import type { ParentAnswers, StudentAnswers } from "./assessment";

export type SessionState = {
  student: StudentAnswers;
  studentDone: boolean;
  parent: ParentAnswers;
  parentDone: boolean;
};

const EMPTY: SessionState = {
  student: {},
  studentDone: false,
  parent: {},
  parentDone: false,
};

const KEY = "margdarsh-session";

let state: SessionState = EMPTY;
let hydrated = false;
const listeners = new Set<() => void>();

function hydrate() {
  if (hydrated || typeof window === "undefined") return;
  hydrated = true;
  try {
    const raw = window.sessionStorage.getItem(KEY);
    if (raw) state = { ...EMPTY, ...(JSON.parse(raw) as SessionState) };
  } catch {
    state = EMPTY;
  }
}

function persist() {
  if (typeof window === "undefined") return;
  try {
    window.sessionStorage.setItem(KEY, JSON.stringify(state));
  } catch {
    /* ignore */
  }
}

function emit() {
  for (const l of listeners) l();
}

export function setSession(patch: Partial<SessionState>) {
  state = { ...state, ...patch };
  persist();
  emit();
}

export function resetSession() {
  state = EMPTY;
  persist();
  emit();
}

export function getSession(): SessionState {
  hydrate();
  return state;
}

function subscribe(cb: () => void) {
  hydrate();
  listeners.add(cb);
  return () => {
    listeners.delete(cb);
  };
}

export function useSession(): SessionState {
  return useSyncExternalStore(subscribe, getSession, () => EMPTY);
}
