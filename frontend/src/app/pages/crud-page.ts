import { Component, computed, effect, inject, input, signal, untracked } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { forkJoin, of } from 'rxjs';
import { ApiService } from '../api.service';
import { Col, ENTITIES, Entity, Field, STATUS, eur, refLabel } from '../entities';

@Component({
  selector: 'app-crud-page',
  imports: [FormsModule],
  template: `
    <header class="page-head">
      <div>
        <h1>{{ cfg().title }}</h1>
        <p class="muted">{{ cfg().subtitle }}</p>
      </div>
      <button class="btn" (click)="openNew()">+ {{ cfg().singular }} anlegen</button>
    </header>

    <div class="card">
      <div class="toolbar">
        <input class="input search" placeholder="Suchen…" aria-label="Suchen"
               [ngModel]="query()" (ngModelChange)="query.set($event)" />
        <span class="muted">{{ shown().length }} Einträge</span>
      </div>
      @if (error()) { <div class="alert" role="alert">{{ error() }}</div> }

      @if (loading()) {
        <p class="muted pad">Lade Daten…</p>
      } @else if (!shown().length) {
        <p class="muted pad">Keine Einträge gefunden.</p>
      } @else {
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                @for (c of cfg().cols; track c.key) { <th>{{ c.label }}</th> }
                <th></th>
              </tr>
            </thead>
            <tbody>
              @for (r of shown(); track cfg().rowKey(r)) {
                <tr>
                  @for (c of cfg().cols; track c.key) {
                    <td>
                      @switch (c.kind) {
                        @case ('status') {
                          <span class="pill" [class]="pill(r[c.key])">{{ text(r, c) }}</span>
                        }
                        @case ('bool') {
                          <span class="pill" [class]="r[c.key] ? 'ok' : 'neutral'">{{ text(r, c) }}</span>
                        }
                        @default { {{ text(r, c) }} }
                      }
                    </td>
                  }
                  <td class="actions">
                    <button class="btn ghost sm" (click)="openEdit(r)">Bearbeiten</button>
                    <button class="btn danger sm" (click)="remove(r)">Löschen</button>
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      }
    </div>

    @if (dialog()) {
      <div class="overlay" (click)="close()">
        <div class="dialog" role="dialog" aria-modal="true" (click)="$event.stopPropagation()">
          <h2>{{ dialog()!.row ? cfg().singular + ' bearbeiten' : cfg().singular + ' anlegen' }}</h2>
          @for (f of cfg().fields; track f.key) {
            @switch (f.type) {
              @case ('checkbox') {
                <label class="check">
                  <input type="checkbox" [ngModel]="form()[f.key]" (ngModelChange)="setValue(f.key, $event)" />
                  {{ f.label }}
                </label>
              }
              @case ('ref') {
                <div>
                  <label [attr.for]="'f-' + f.key">{{ f.label }}</label>
                  <select class="input" [id]="'f-' + f.key" [disabled]="isLocked(f)"
                          [ngModel]="form()[f.key]" (ngModelChange)="setValue(f.key, $event)">
                    <option [ngValue]="null">–</option>
                    @for (o of refRows(f.ref!); track o.id) {
                      <option [ngValue]="o.id">{{ label(f.ref!, o) }}</option>
                    }
                  </select>
                </div>
              }
              @case ('select') {
                <div>
                  <label [attr.for]="'f-' + f.key">{{ f.label }}</label>
                  <select class="input" [id]="'f-' + f.key"
                          [ngModel]="form()[f.key]" (ngModelChange)="setValue(f.key, $event)">
                    @for (o of f.options; track o.value) {
                      <option [ngValue]="o.value">{{ o.label }}</option>
                    }
                  </select>
                </div>
              }
              @default {
                <div>
                  <label [attr.for]="'f-' + f.key">{{ f.label }}</label>
                  <input class="input" [id]="'f-' + f.key" [type]="inputType(f)" [attr.step]="f.step ?? null"
                         [ngModel]="form()[f.key]" (ngModelChange)="setValue(f.key, $event)" />
                </div>
              }
            }
          }
          @if (formError()) { <div class="alert" role="alert">{{ formError() }}</div> }
          <div class="dialog-actions">
            <button class="btn ghost" (click)="close()">Abbrechen</button>
            <button class="btn" (click)="save()">Speichern</button>
          </div>
        </div>
      </div>
    }
  `,
})
export class CrudPage {
  private readonly api = inject(ApiService);

  /** Wird per Route-Data (withComponentInputBinding) gesetzt. */
  readonly entity = input.required<string>();
  protected readonly cfg = computed<Entity>(() => ENTITIES[this.entity()]);

  protected readonly rows = signal<any[]>([]);
  protected readonly refs = signal<Record<string, any[]>>({});
  protected readonly loading = signal(true);
  protected readonly error = signal('');
  protected readonly query = signal('');
  protected readonly dialog = signal<{ row: any | null } | null>(null);
  protected readonly form = signal<Record<string, any>>({});
  protected readonly formError = signal('');

  protected readonly shown = computed(() => {
    const q = this.query().trim().toLowerCase();
    const cfg = this.cfg();
    if (!q) return this.rows();
    return this.rows().filter((r) => cfg.cols.some((c) => this.text(r, c).toLowerCase().includes(q)));
  });

  constructor() {
    effect(() => {
      const cfg = this.cfg();
      untracked(() => this.load(cfg));
    });
  }

  private load(cfg: Entity): void {
    this.loading.set(true);
    this.error.set('');
    const refKeys = [...new Set([...cfg.cols, ...cfg.fields].map((x) => x.ref).filter((x): x is string => !!x))];
    forkJoin({
      rows: this.api.list(cfg.endpoint),
      refs: refKeys.length ? forkJoin(Object.fromEntries(refKeys.map((k) => [k, this.api.list(k)]))) : of({}),
    }).subscribe({
      next: ({ rows, refs }) => {
        this.rows.set(rows);
        this.refs.set(refs as Record<string, any[]>);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Daten konnten nicht geladen werden. Läuft das Backend auf Port 8080?');
        this.loading.set(false);
      },
    });
  }

  protected refRows(ep: string): any[] { return this.refs()[ep] ?? []; }
  protected label(ep: string, r: any): string { return refLabel(ep, r); }
  protected pill(v: string): string { return STATUS[v]?.cls ?? 'neutral'; }
  protected isLocked(f: Field): boolean { return !!f.lockOnEdit && !!this.dialog()?.row; }

  protected inputType(f: Field): string {
    return f.type === 'datetime' ? 'datetime-local' : f.type;
  }

  protected text(r: any, c: Col): string {
    const v = r[c.key];
    if (v === null || v === undefined || v === '') return '–';
    switch (c.kind) {
      case 'money': return eur(v);
      case 'date': return new Date(v).toLocaleDateString('de-AT');
      case 'datetime': return new Date(v).toLocaleString('de-AT', { dateStyle: 'short', timeStyle: 'short' });
      case 'bool': return v ? 'Ja' : 'Nein';
      case 'status': return STATUS[v]?.label ?? String(v);
      case 'ref': {
        const hit = this.refRows(c.ref!).find((x) => x.id === v);
        return hit ? refLabel(c.ref!, hit) : `#${v}`;
      }
      default: return String(v);
    }
  }

  protected setValue(key: string, value: unknown): void {
    this.form.update((f) => ({ ...f, [key]: value }));
  }

  protected openNew(): void {
    this.form.set({ ...(this.cfg().defaults?.() ?? {}) });
    this.formError.set('');
    this.dialog.set({ row: null });
  }

  protected openEdit(row: any): void {
    const f: Record<string, any> = {};
    for (const field of this.cfg().fields) {
      const v = row[field.key];
      f[field.key] = field.type === 'datetime' && typeof v === 'string' ? v.slice(0, 16) : v;
    }
    this.form.set(f);
    this.formError.set('');
    this.dialog.set({ row });
  }

  protected close(): void { this.dialog.set(null); }

  private payload(): Record<string, any> {
    const body: Record<string, any> = {};
    for (const f of this.cfg().fields) {
      let v = this.form()[f.key];
      if (v === '' || v === undefined) v = null;
      if (f.type === 'datetime' && typeof v === 'string' && v.length === 16) v += ':00';
      if (f.type === 'checkbox') v = !!v;
      body[f.key] = v;
    }
    return body;
  }

  protected save(): void {
    const cfg = this.cfg();
    const body = this.payload();
    const missing = cfg.fields.find((f) => f.required && f.type !== 'checkbox' && body[f.key] === null);
    if (missing) {
      this.formError.set(`Bitte „${missing.label}“ ausfüllen.`);
      return;
    }
    const row = this.dialog()?.row;
    const req = row ? this.api.update(cfg.endpoint, cfg.rowKey(row), body) : this.api.create(cfg.endpoint, body);
    req.subscribe({
      next: () => { this.close(); this.load(cfg); },
      error: () => this.formError.set('Speichern fehlgeschlagen. Bitte Eingaben prüfen (z. B. doppelte Werte).'),
    });
  }

  protected remove(row: any): void {
    const cfg = this.cfg();
    if (!confirm(`${cfg.singular} wirklich löschen?`)) return;
    this.api.remove(cfg.endpoint, cfg.rowKey(row)).subscribe({
      next: () => this.load(cfg),
      error: () => this.error.set('Löschen nicht möglich – der Eintrag wird vermutlich noch verwendet.'),
    });
  }
}
