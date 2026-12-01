import { Component, computed, effect, inject, input, signal, untracked } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { forkJoin, of } from 'rxjs';
import { ApiService } from '../api.service';
import { Col, ENTITIES, Entity, Field, STATUS, eur, localDate, refLabel } from '../entities';
import { Icon } from '../icon';
import { ModalOpen, Toasts, errorText } from '../ui';

/** Columns with numbers are right-aligned so digits line up. */
const NUMERIC_KEYS = ['id', 'partySize', 'quantity', 'seats', 'loyaltyPoints'];

@Component({
  selector: 'app-crud-page',
  imports: [FormsModule, Icon, ModalOpen],
  template: `
    <header class="page-head">
      <div>
        <h1>{{ cfg().title }}</h1>
        <p class="sub">{{ cfg().subtitle }}</p>
      </div>
      <button class="btn" type="button" (click)="openNew()">
        <app-icon name="plus" /> {{ cfg().singular }} anlegen
      </button>
    </header>

    <section class="card">
      <div class="toolbar">
        <label class="search">
          <app-icon name="search" />
          <span class="sr-only">Suchen</span>
          <input class="input" type="search" placeholder="Suchen…"
                 [ngModel]="query()" (ngModelChange)="query.set($event)" />
        </label>
        @if (!loading()) {
          <span class="count">{{ shown().length }} {{ shown().length === 1 ? 'Eintrag' : 'Einträge' }}</span>
        }
      </div>

      @if (error()) {
        <div class="alert" role="alert"><app-icon name="alert" /><span>{{ error() }}</span></div>
      }

      @if (loading()) {
        <div class="skeleton" aria-label="Lade Daten"><div></div><div></div><div></div><div></div><div></div></div>
      } @else if (!rows().length && !error()) {
        <div class="empty">
          <h2>Noch keine {{ cfg().title }}</h2>
          <p>Lege den ersten Eintrag an, dann erscheint er hier.</p>
          <button class="btn" type="button" (click)="openNew()"><app-icon name="plus" /> {{ cfg().singular }} anlegen</button>
        </div>
      } @else if (!shown().length && rows().length) {
        <div class="empty">
          <h2>Keine Treffer</h2>
          <p>Nichts passt zu „{{ query() }}“. Versuche einen anderen Suchbegriff.</p>
        </div>
      } @else if (shown().length) {
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                @for (c of cfg().cols; track c.key) {
                  <th [class.right]="isNum(c)" [attr.aria-sort]="sortKey() === c.key ? (sortDir() === 1 ? 'ascending' : 'descending') : null">
                    <button type="button" (click)="sortBy(c.key)">
                      {{ c.label }}
                      @if (sortKey() === c.key) { <app-icon [name]="sortDir() === 1 ? 'up' : 'down'" [size]="14" /> }
                    </button>
                  </th>
                }
                <th><span class="sr-only">Aktionen</span></th>
              </tr>
            </thead>
            <tbody>
              @for (r of shown(); track cfg().rowKey(r)) {
                <tr>
                  @for (c of cfg().cols; track c.key) {
                    <td [class.right]="isNum(c)">
                      @switch (c.kind) {
                        @case ('status') { <span class="pill" [class]="pill(r[c.key])">{{ text(r, c) }}</span> }
                        @case ('bool') { <span class="pill" [class]="r[c.key] ? 'ok' : ''">{{ text(r, c) }}</span> }
                        @default { {{ text(r, c) }} }
                      }
                    </td>
                  }
                  <td class="actions">
                    <button class="icon-btn" type="button" (click)="openEdit(r)" title="Bearbeiten" aria-label="Bearbeiten">
                      <app-icon name="edit" />
                    </button>
                    <button class="icon-btn danger" type="button" (click)="askDelete(r)" title="Löschen" aria-label="Löschen">
                      <app-icon name="trash" />
                    </button>
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      }
    </section>

    @if (dialog()) {
      <dialog appModal class="modal" aria-labelledby="form-title"
              (cancel)="$event.preventDefault(); close()" (click)="backdrop($event)">
        <header>
          <h2 id="form-title">{{ dialog()!.row ? cfg().singular + ' bearbeiten' : cfg().singular + ' anlegen' }}</h2>
          <button class="icon-btn" type="button" (click)="close()" aria-label="Schließen"><app-icon name="close" /></button>
        </header>
        <div class="body">
          <div class="fields">
            @for (f of cfg().fields; track f.key) {
              @switch (f.type) {
                @case ('checkbox') {
                  <div class="field check full">
                    <label>
                      <input type="checkbox" [ngModel]="form()[f.key]" (ngModelChange)="setValue(f.key, $event)" />
                      {{ f.label }}
                    </label>
                  </div>
                }
                @case ('ref') {
                  <div class="field" [class.full]="f.full">
                    <label [attr.for]="'f-' + f.key">{{ f.label }}@if (f.required) {<span class="req" aria-hidden="true">*</span>}</label>
                    <select class="input" [id]="'f-' + f.key" [disabled]="isLocked(f)"
                            [ngModel]="form()[f.key]" (ngModelChange)="setValue(f.key, $event)">
                      <option [ngValue]="null">Bitte wählen</option>
                      @for (o of refRows(f.ref!); track o.id) {
                        <option [ngValue]="o.id">{{ label(f.ref!, o) }}</option>
                      }
                    </select>
                  </div>
                }
                @case ('select') {
                  <div class="field" [class.full]="f.full">
                    <label [attr.for]="'f-' + f.key">{{ f.label }}@if (f.required) {<span class="req" aria-hidden="true">*</span>}</label>
                    <select class="input" [id]="'f-' + f.key"
                            [ngModel]="form()[f.key]" (ngModelChange)="setValue(f.key, $event)">
                      @for (o of f.options; track o.value) {
                        <option [ngValue]="o.value">{{ o.label }}</option>
                      }
                    </select>
                  </div>
                }
                @case ('number') {
                  <div class="field" [class.full]="f.full">
                    <label [attr.for]="'f-' + f.key">{{ f.label }}@if (f.required) {<span class="req" aria-hidden="true">*</span>}</label>
                    <input class="input" type="number" [id]="'f-' + f.key" [attr.step]="f.step ?? null" min="0"
                           [ngModel]="form()[f.key]" (ngModelChange)="setValue(f.key, $event)" />
                  </div>
                }
                @default {
                  <div class="field" [class.full]="f.full">
                    <label [attr.for]="'f-' + f.key">{{ f.label }}@if (f.required) {<span class="req" aria-hidden="true">*</span>}</label>
                    <input class="input" [id]="'f-' + f.key" [type]="inputType(f)"
                           [ngModel]="form()[f.key]" (ngModelChange)="setValue(f.key, $event)" />
                  </div>
                }
              }
            }
          </div>
          @if (formError()) {
            <div class="alert" role="alert"><app-icon name="alert" /><span>{{ formError() }}</span></div>
          }
        </div>
        <footer>
          <button class="btn ghost" type="button" (click)="close()">Abbrechen</button>
          <button class="btn" type="button" [disabled]="saving()" (click)="save()">{{ saving() ? 'Speichert…' : 'Speichern' }}</button>
        </footer>
      </dialog>
    }

    @if (toDelete()) {
      <dialog appModal class="confirm" role="alertdialog" aria-labelledby="del-title"
              (cancel)="$event.preventDefault(); toDelete.set(null)">
        <h2 id="del-title">{{ cfg().singular }} löschen?</h2>
        <p>Das kann nicht rückgängig gemacht werden.</p>
        <div class="actions">
          <button class="btn ghost" type="button" (click)="toDelete.set(null)">Abbrechen</button>
          <button class="btn danger" type="button" (click)="confirmDelete()">Löschen</button>
        </div>
      </dialog>
    }
  `,
})
export class CrudPage {
  private readonly api = inject(ApiService);
  private readonly toasts = inject(Toasts);

  /** Wird per Route-Data (withComponentInputBinding) gesetzt. */
  readonly entity = input.required<string>();
  protected readonly cfg = computed<Entity>(() => ENTITIES[this.entity()]);

  protected readonly rows = signal<any[]>([]);
  protected readonly refs = signal<Record<string, any[]>>({});
  protected readonly loading = signal(true);
  protected readonly error = signal('');
  protected readonly query = signal('');
  protected readonly sortKey = signal<string | null>(null);
  protected readonly sortDir = signal<1 | -1>(1);
  protected readonly dialog = signal<{ row: any | null } | null>(null);
  protected readonly form = signal<Record<string, any>>({});
  protected readonly formError = signal('');
  protected readonly saving = signal(false);
  protected readonly toDelete = signal<any | null>(null);

  protected readonly shown = computed(() => {
    const q = this.query().trim().toLowerCase();
    const cfg = this.cfg();
    let list = q ? this.rows().filter((r) => cfg.cols.some((c) => this.text(r, c).toLowerCase().includes(q))) : this.rows();

    const key = this.sortKey();
    const col = cfg.cols.find((c) => c.key === key);
    if (col) {
      const dir = this.sortDir();
      list = [...list].sort((a, b) => {
        const va = this.sortValue(a, col);
        const vb = this.sortValue(b, col);
        if (va === vb) return 0;
        if (va === null) return 1;
        if (vb === null) return -1;
        return (typeof va === 'number' && typeof vb === 'number' ? va - vb : String(va).localeCompare(String(vb), 'de')) * dir;
      });
    }
    return list;
  });

  constructor() {
    effect(() => {
      const cfg = this.cfg();
      untracked(() => {
        this.query.set('');
        this.sortKey.set(null);
        this.load(cfg);
      });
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
      error: (err) => {
        this.error.set('Daten konnten nicht geladen werden. ' + errorText(err));
        this.loading.set(false);
      },
    });
  }

  protected refRows(ep: string): any[] { return this.refs()[ep] ?? []; }
  protected label(ep: string, r: any): string { return refLabel(ep, r); }
  protected pill(v: string): string { return STATUS[v]?.cls ?? ''; }
  protected isLocked(f: Field): boolean { return !!f.lockOnEdit && !!this.dialog()?.row; }
  protected isNum(c: Col): boolean { return c.kind === 'money' || NUMERIC_KEYS.includes(c.key); }

  protected inputType(f: Field): string {
    return f.type === 'datetime' ? 'datetime-local' : f.type;
  }

  protected text(r: any, c: Col): string {
    const v = r[c.key];
    if (v === null || v === undefined || v === '') return '–';
    switch (c.kind) {
      case 'money': return eur(v);
      case 'date': return localDate(v).toLocaleDateString('de-AT');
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

  private sortValue(r: any, c: Col): string | number | null {
    const v = r[c.key];
    if (v === null || v === undefined || v === '') return null;
    if (typeof v === 'number' && c.kind !== 'ref') return v;
    if (c.kind === 'date' || c.kind === 'datetime') return String(v);
    return this.text(r, c).toLowerCase();
  }

  protected sortBy(key: string): void {
    if (this.sortKey() === key) {
      this.sortDir.update((d) => (d === 1 ? -1 : 1));
    } else {
      this.sortKey.set(key);
      this.sortDir.set(1);
    }
  }

  protected setValue(key: string, value: unknown): void {
    const extra = this.cfg().onChange?.(key, value, this.refs()) ?? {};
    this.form.update((f) => ({ ...f, [key]: value, ...extra }));
  }

  protected openNew(): void {
    // Start every field as null so the selects show "Bitte wählen" instead of an empty box.
    const empty = Object.fromEntries(this.cfg().fields.map((f) => [f.key, null]));
    this.form.set({ ...empty, ...(this.cfg().defaults?.() ?? {}) });
    this.formError.set('');
    this.dialog.set({ row: null });
  }

  protected openEdit(row: any): void {
    const f: Record<string, any> = {};
    for (const field of this.cfg().fields) {
      const v = row[field.key];
      f[field.key] = field.type === 'datetime' && typeof v === 'string' ? v.slice(0, 16) : (v ?? null);
    }
    this.form.set(f);
    this.formError.set('');
    this.dialog.set({ row });
  }

  protected close(): void {
    this.dialog.set(null);
    this.saving.set(false);
  }

  /** A click on the dark area around the dialog closes it. */
  protected backdrop(event: MouseEvent): void {
    if (event.target === event.currentTarget) this.close();
  }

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

  private labels(): Record<string, string> {
    return Object.fromEntries(this.cfg().fields.map((f) => [f.key, f.label]));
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
    this.saving.set(true);
    this.formError.set('');
    req.subscribe({
      next: () => {
        this.close();
        this.toasts.show(`${cfg.singular} gespeichert`);
        this.load(cfg);
      },
      error: (err) => {
        this.saving.set(false);
        this.formError.set('Speichern fehlgeschlagen. ' + errorText(err, this.labels()));
      },
    });
  }

  protected askDelete(row: any): void { this.toDelete.set(row); }

  protected confirmDelete(): void {
    const cfg = this.cfg();
    const row = this.toDelete();
    this.toDelete.set(null);
    if (!row) return;
    this.api.remove(cfg.endpoint, cfg.rowKey(row)).subscribe({
      next: () => {
        this.toasts.show(`${cfg.singular} gelöscht`);
        this.load(cfg);
      },
      error: (err) => this.error.set('Löschen nicht möglich. ' + errorText(err)),
    });
  }
}
