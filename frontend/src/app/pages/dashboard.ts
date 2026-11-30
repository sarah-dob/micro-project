import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ApiService } from '../api.service';
import { STATUS, eur, nowLocal } from '../entities';
import { Icon } from '../icon';
import { errorText } from '../ui';

interface Data { tables: any[]; areas: any[]; orders: any[]; items: any[]; res: any[]; emps: any[] }

@Component({
  selector: 'app-dashboard',
  imports: [RouterLink, Icon],
  template: `
    <header class="page-head">
      <div>
        <h1>Dashboard</h1>
        <p class="sub">{{ today }}</p>
      </div>
      <a class="btn" routerLink="/bestellungen"><app-icon name="plus" /> Neue Bestellung</a>
    </header>

    @if (error()) {
      <div class="alert page-alert" role="alert"><app-icon name="alert" /><span>{{ error() }}</span></div>
    }

    @if (vm(); as v) {
      <section class="kpis" aria-label="Kennzahlen">
        <div class="kpi"><div class="label">Offene Bestellungen</div><div class="value">{{ v.open.length }}</div><div class="hint">{{ v.openTables }}</div></div>
        <div class="kpi"><div class="label">Kommende Reservierungen</div><div class="value">{{ v.upcoming }}</div><div class="hint">bestätigt</div></div>
        <div class="kpi"><div class="label">Offener Umsatz</div><div class="value">{{ v.revenue }}</div><div class="hint">aus offenen Bestellungen</div></div>
        <div class="kpi"><div class="label">Freie Tische</div><div class="value">{{ v.free }} / {{ v.tables.length }}</div><div class="hint">aktuell</div></div>
      </section>

      <div class="grid2">
        <section class="card">
          <div class="card-head">
            <h2>Tischplan</h2>
            <div class="legend" aria-hidden="true">
              <span><i></i>Frei</span>
              <span><i class="busy"></i>Belegt</span>
            </div>
          </div>
          <div class="tables">
            @for (t of v.tables; track t.id) {
              <div class="tbl" [class.busy]="t.busy">
                <div class="name">Tisch {{ t.tableNumber }}</div>
                <div class="meta">{{ t.area }}</div>
                <div class="seats" [attr.aria-label]="t.seats + ' Plätze'">
                  @for (s of seatDots(t.seats); track $index) { <i></i> }
                </div>
                <div class="state">{{ t.busy ? 'Belegt · Bestellung ' + t.orderId : 'Frei' }}</div>
              </div>
            } @empty {
              <p class="muted">Noch keine Tische angelegt.</p>
            }
          </div>
        </section>

        <section class="card">
          <div class="card-head"><h2>Letzte Bestellungen</h2></div>
          @if (v.recent.length) {
            <div class="orders">
              @for (o of v.recent; track o.id) {
                <div class="row">
                  <div>
                    <div class="t">Tisch {{ o.table }} · Bestellung {{ o.id }}</div>
                    <div class="muted">{{ o.waiter }} · {{ o.time }}</div>
                  </div>
                  <div class="end">
                    <span class="sum">{{ o.total }}</span>
                    <span class="pill" [class]="o.cls">{{ o.label }}</span>
                  </div>
                </div>
              }
            </div>
          } @else {
            <p class="empty-note">Noch keine Bestellungen.</p>
          }
        </section>
      </div>
    } @else if (!error()) {
      <p class="muted">Lade Daten…</p>
    }
  `,
})
export class Dashboard {
  private readonly api = inject(ApiService);
  protected readonly data = signal<Data | null>(null);
  protected readonly error = signal('');
  protected readonly today = new Date().toLocaleDateString('de-AT', { dateStyle: 'full' });

  constructor() {
    forkJoin({
      tables: this.api.list('tables'),
      areas: this.api.list('areas'),
      orders: this.api.list('orders'),
      items: this.api.list('order-items'),
      res: this.api.list('reservations'),
      emps: this.api.list('employees'),
    }).subscribe({
      next: (d) => this.data.set(d),
      error: (err) => this.error.set('Daten konnten nicht geladen werden. ' + errorText(err)),
    });
  }

  /** One dot per seat, capped so big tables still fit. */
  protected seatDots(seats: number): number[] {
    return Array.from({ length: Math.min(seats ?? 0, 12) });
  }

  protected readonly vm = computed(() => {
    const d = this.data();
    if (!d) return null;
    const open = d.orders.filter((o) => o.status === 'OPEN');
    const total = (orderId: number) =>
      d.items.filter((i) => i.orderId === orderId).reduce((s, i) => s + i.quantity * i.unitPrice, 0);
    const tableNo = (id: number) => d.tables.find((t) => t.id === id)?.tableNumber ?? '?';
    const tables = [...d.tables]
      .sort((a, b) => a.tableNumber - b.tableNumber)
      .map((t) => {
        const o = open.find((x) => x.tableId === t.id);
        return { ...t, busy: !!o, orderId: o?.id, area: d.areas.find((a) => a.id === t.areaId)?.name ?? '' };
      });
    const now = nowLocal();
    const recent = [...d.orders]
      .sort((a, b) => String(b.createdAt).localeCompare(String(a.createdAt)))
      .slice(0, 6)
      .map((o) => {
        const w = d.emps.find((e) => e.id === o.waiterId);
        return {
          id: o.id,
          table: tableNo(o.tableId),
          total: eur(total(o.id)),
          waiter: w ? `${w.firstName} ${w.lastName}` : '–',
          time: new Date(o.createdAt).toLocaleString('de-AT', { dateStyle: 'short', timeStyle: 'short' }),
          label: STATUS[o.status]?.label ?? o.status,
          cls: STATUS[o.status]?.cls ?? '',
        };
      });
    return {
      open,
      tables,
      recent,
      free: tables.filter((t) => !t.busy).length,
      openTables: open.length ? 'Tisch ' + open.map((o) => tableNo(o.tableId)).join(', ') : 'keine offen',
      upcoming: d.res.filter((r) => r.status === 'CONFIRMED' && String(r.reservedFrom) >= now).length,
      revenue: eur(open.reduce((s, o) => s + total(o.id), 0)),
    };
  });
}
