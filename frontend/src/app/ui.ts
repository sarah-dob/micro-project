import { HttpErrorResponse } from '@angular/common/http';
import { Directive, ElementRef, Injectable, afterNextRender, inject, signal } from '@angular/core';
import { API_BASE_URL } from './api.constants';

export interface Toast { id: number; text: string }

/** Short confirmations at the bottom of the screen, e.g. "Reservierung gespeichert". */
@Injectable({ providedIn: 'root' })
export class Toasts {
  readonly items = signal<Toast[]>([]);
  private next = 1;

  show(text: string): void {
    const id = this.next++;
    this.items.update((list) => [...list, { id, text }]);
    setTimeout(() => this.items.update((list) => list.filter((t) => t.id !== id)), 3000);
  }
}

/** Opens a native <dialog> as a modal when it appears. The browser handles focus and the Esc key. */
@Directive({ selector: 'dialog[appModal]' })
export class ModalOpen {
  constructor() {
    const el = inject<ElementRef<HTMLDialogElement>>(ElementRef).nativeElement;
    afterNextRender(() => {
      if (!el.open) el.showModal();
    });
  }
}

/** Turns an HTTP error into a sentence the user can act on. Uses the messages the backend sends. */
export function errorText(err: unknown, labels: Record<string, string> = {}): string {
  if (!(err instanceof HttpErrorResponse)) return 'Unbekannter Fehler.';
  if (err.status === 0) return `Keine Verbindung zum Backend (${API_BASE_URL}). Läuft es?`;

  const body = err.error;
  if (err.status === 400 && body && Array.isArray(body.violations)) {
    const fields = body.violations
      .map((v: { field?: string }) => String(v.field ?? '').split('.').pop() ?? '')
      .map((key: string) => labels[key] ?? key)
      .filter(Boolean);
    return fields.length ? `Bitte prüfen: ${[...new Set(fields)].join(', ')}.` : 'Bitte Eingaben prüfen.';
  }
  if (typeof body === 'string' && body.trim()) return `${body.trim()}.`;
  if (err.status === 404) return 'Der Eintrag existiert nicht mehr. Bitte Seite neu laden.';
  if (err.status === 409) return 'Der Eintrag wird noch verwendet oder ein Wert ist doppelt.';
  return `Der Server hat mit Fehler ${err.status} geantwortet.`;
}
