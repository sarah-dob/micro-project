export type FieldType = 'text' | 'number' | 'email' | 'date' | 'datetime' | 'checkbox' | 'select' | 'ref';
export interface Opt { value: string; label: string }
export interface Field {
  key: string; label: string; type: FieldType;
  required?: boolean; options?: Opt[]; ref?: string; step?: string; lockOnEdit?: boolean;
  /** Take the full width of the form instead of half. */
  full?: boolean;
}
export interface Col {
  key: string; label: string;
  kind?: 'text' | 'money' | 'date' | 'datetime' | 'bool' | 'status' | 'ref';
  ref?: string;
}
export interface Entity {
  endpoint: string; title: string; subtitle: string; singular: string;
  rowKey: (r: any) => string;
  fields: Field[]; cols: Col[];
  defaults?: () => Record<string, any>;
  /** Fill in related form values when a field changes (e.g. the price of a dish). */
  onChange?: (key: string, value: any, refs: Record<string, any[]>) => Record<string, any> | undefined;
}

export const eur = (v: number | null | undefined) =>
  new Intl.NumberFormat('de-AT', { style: 'currency', currency: 'EUR' }).format(v ?? 0);

/** Reads "2026-11-30" as a local date. new Date("2026-11-30") would be UTC and can show the day before. */
export const localDate = (v: string) => new Date(v.length === 10 ? v + 'T00:00:00' : v);

export const nowLocal = () => {
  const d = new Date();
  d.setMinutes(d.getMinutes() - d.getTimezoneOffset());
  return d.toISOString().slice(0, 16);
};

export const STATUS: Record<string, { label: string; cls: string }> = {
  OPEN: { label: 'Offen', cls: 'warn' },
  SERVED: { label: 'Serviert', cls: 'info' },
  PAID: { label: 'Bezahlt', cls: 'ok' },
  CANCELLED: { label: 'Storniert', cls: 'bad' },
  CONFIRMED: { label: 'Bestätigt', cls: 'ok' },
  COMPLETED: { label: 'Abgeschlossen', cls: 'info' },
  WAITER: { label: 'Kellner', cls: 'neutral' },
  COOK: { label: 'Koch', cls: 'neutral' },
  MANAGER: { label: 'Manager', cls: 'info' },
};

const opts = (keys: string[]): Opt[] => keys.map((k) => ({ value: k, label: STATUS[k].label }));

export function refLabel(endpoint: string, r: any): string {
  switch (endpoint) {
    case 'tables': return `Tisch ${r.tableNumber}`;
    case 'customers':
    case 'employees': return `${r.firstName} ${r.lastName}`;
    case 'orders': return `Bestellung #${r.id}`;
    default: return r.name ?? `#${r.id}`;
  }
}

const person: Field[] = [
  { key: 'firstName', label: 'Vorname', type: 'text', required: true },
  { key: 'lastName', label: 'Nachname', type: 'text', required: true },
  { key: 'email', label: 'E-Mail', type: 'email' },
  { key: 'phone', label: 'Telefon', type: 'text' },
];
const personCols: Col[] = [
  { key: 'firstName', label: 'Vorname' },
  { key: 'lastName', label: 'Nachname' },
  { key: 'email', label: 'E-Mail' },
  { key: 'phone', label: 'Telefon' },
];
const byId = (r: any) => String(r.id);

export const ENTITIES: Record<string, Entity> = {
  reservations: {
    endpoint: 'reservations', title: 'Reservierungen', subtitle: 'Tischreservierungen der Gäste', singular: 'Reservierung',
    rowKey: byId,
    fields: [
      { key: 'customerId', label: 'Kunde', type: 'ref', ref: 'customers', required: true },
      { key: 'tableId', label: 'Tisch', type: 'ref', ref: 'tables', required: true },
      { key: 'reservedFrom', label: 'Von', type: 'datetime', required: true },
      { key: 'reservedTo', label: 'Bis', type: 'datetime', required: true },
      { key: 'partySize', label: 'Personen', type: 'number', required: true },
      { key: 'status', label: 'Status', type: 'select', options: opts(['CONFIRMED', 'CANCELLED', 'COMPLETED']), required: true },
    ],
    cols: [
      { key: 'customerId', label: 'Kunde', kind: 'ref', ref: 'customers' },
      { key: 'tableId', label: 'Tisch', kind: 'ref', ref: 'tables' },
      { key: 'reservedFrom', label: 'Von', kind: 'datetime' },
      { key: 'reservedTo', label: 'Bis', kind: 'datetime' },
      { key: 'partySize', label: 'Personen' },
      { key: 'status', label: 'Status', kind: 'status' },
    ],
    defaults: () => ({ status: 'CONFIRMED', partySize: 2 }),
  },
  orders: {
    endpoint: 'orders', title: 'Bestellungen', subtitle: 'Offene und abgeschlossene Bestellungen', singular: 'Bestellung',
    rowKey: byId,
    fields: [
      { key: 'tableId', label: 'Tisch', type: 'ref', ref: 'tables', required: true },
      { key: 'waiterId', label: 'Kellner', type: 'ref', ref: 'employees', required: true },
      { key: 'customerId', label: 'Kunde (optional)', type: 'ref', ref: 'customers', full: true },
      { key: 'createdAt', label: 'Zeitpunkt', type: 'datetime', required: true },
      { key: 'status', label: 'Status', type: 'select', options: opts(['OPEN', 'SERVED', 'PAID', 'CANCELLED']), required: true },
    ],
    cols: [
      { key: 'id', label: 'Nr.' },
      { key: 'tableId', label: 'Tisch', kind: 'ref', ref: 'tables' },
      { key: 'waiterId', label: 'Kellner', kind: 'ref', ref: 'employees' },
      { key: 'customerId', label: 'Kunde', kind: 'ref', ref: 'customers' },
      { key: 'createdAt', label: 'Zeitpunkt', kind: 'datetime' },
      { key: 'status', label: 'Status', kind: 'status' },
    ],
    defaults: () => ({ status: 'OPEN', createdAt: nowLocal() }),
  },
  'order-items': {
    endpoint: 'order-items', title: 'Positionen', subtitle: 'Bestellte Gerichte je Bestellung', singular: 'Position',
    rowKey: (r) => `${r.orderId}/${r.menuItemId}`,
    fields: [
      { key: 'orderId', label: 'Bestellung', type: 'ref', ref: 'orders', required: true, lockOnEdit: true },
      { key: 'menuItemId', label: 'Gericht', type: 'ref', ref: 'menu-items', required: true, lockOnEdit: true },
      { key: 'quantity', label: 'Menge', type: 'number', required: true },
      { key: 'unitPrice', label: 'Einzelpreis (€)', type: 'number', step: '0.01', required: true },
      { key: 'note', label: 'Notiz', type: 'text', full: true },
    ],
    cols: [
      { key: 'orderId', label: 'Bestellung', kind: 'ref', ref: 'orders' },
      { key: 'menuItemId', label: 'Gericht', kind: 'ref', ref: 'menu-items' },
      { key: 'quantity', label: 'Menge' },
      { key: 'unitPrice', label: 'Einzelpreis', kind: 'money' },
      { key: 'note', label: 'Notiz' },
    ],
    defaults: () => ({ quantity: 1 }),
    // Picking a dish fills in its current menu price.
    onChange: (key, value, refs) => {
      if (key !== 'menuItemId') return undefined;
      const dish = (refs['menu-items'] ?? []).find((m) => m.id === value);
      return dish ? { unitPrice: dish.price } : undefined;
    },
  },
  'menu-items': {
    endpoint: 'menu-items', title: 'Speisekarte', subtitle: 'Gerichte und Getränke', singular: 'Gericht',
    rowKey: byId,
    fields: [
      { key: 'name', label: 'Name', type: 'text', required: true, full: true },
      { key: 'price', label: 'Preis (€)', type: 'number', step: '0.01', required: true },
      { key: 'categoryId', label: 'Kategorie', type: 'ref', ref: 'menu-categories', required: true },
      { key: 'available', label: 'Verfügbar', type: 'checkbox' },
    ],
    cols: [
      { key: 'name', label: 'Name' },
      { key: 'categoryId', label: 'Kategorie', kind: 'ref', ref: 'menu-categories' },
      { key: 'price', label: 'Preis', kind: 'money' },
      { key: 'available', label: 'Verfügbar', kind: 'bool' },
    ],
    defaults: () => ({ available: true }),
  },
  'menu-categories': {
    endpoint: 'menu-categories', title: 'Kategorien', subtitle: 'Gruppen der Speisekarte', singular: 'Kategorie',
    rowKey: byId,
    fields: [{ key: 'name', label: 'Name', type: 'text', required: true, full: true }],
    cols: [{ key: 'name', label: 'Name' }],
  },
  tables: {
    endpoint: 'tables', title: 'Tische', subtitle: 'Tische und Sitzplätze', singular: 'Tisch',
    rowKey: byId,
    fields: [
      { key: 'tableNumber', label: 'Tischnummer', type: 'number', required: true },
      { key: 'seats', label: 'Sitzplätze', type: 'number', required: true },
      { key: 'areaId', label: 'Bereich', type: 'ref', ref: 'areas', required: true },
    ],
    cols: [
      { key: 'tableNumber', label: 'Nr.' },
      { key: 'seats', label: 'Sitzplätze' },
      { key: 'areaId', label: 'Bereich', kind: 'ref', ref: 'areas' },
    ],
  },
  areas: {
    endpoint: 'areas', title: 'Bereiche', subtitle: 'Gastraum, Terrasse und weitere', singular: 'Bereich',
    rowKey: byId,
    fields: [
      { key: 'name', label: 'Name', type: 'text', required: true, full: true },
      { key: 'smokingAllowed', label: 'Rauchen erlaubt', type: 'checkbox' },
    ],
    cols: [{ key: 'name', label: 'Name' }, { key: 'smokingAllowed', label: 'Rauchen erlaubt', kind: 'bool' }],
    defaults: () => ({ smokingAllowed: false }),
  },
  customers: {
    endpoint: 'customers', title: 'Kunden', subtitle: 'Stammgäste und Treuepunkte', singular: 'Kunde',
    rowKey: byId,
    fields: [
      ...person,
      { key: 'loyaltyPoints', label: 'Treuepunkte', type: 'number' },
      { key: 'registeredSince', label: 'Registriert seit', type: 'date' },
    ],
    cols: [...personCols, { key: 'loyaltyPoints', label: 'Punkte' }, { key: 'registeredSince', label: 'Seit', kind: 'date' }],
    defaults: () => ({ loyaltyPoints: 0, registeredSince: nowLocal().slice(0, 10) }),
  },
  employees: {
    endpoint: 'employees', title: 'Personal', subtitle: 'Kellner, Köche und Leitung', singular: 'Mitarbeiter',
    rowKey: byId,
    fields: [
      ...person,
      { key: 'role', label: 'Rolle', type: 'select', options: opts(['WAITER', 'COOK', 'MANAGER']), required: true },
      { key: 'hireDate', label: 'Eintritt', type: 'date' },
      { key: 'hourlyWage', label: 'Stundenlohn (€)', type: 'number', step: '0.01' },
    ],
    cols: [
      ...personCols,
      { key: 'role', label: 'Rolle', kind: 'status' },
      { key: 'hireDate', label: 'Eintritt', kind: 'date' },
      { key: 'hourlyWage', label: 'Stundenlohn', kind: 'money' },
    ],
    defaults: () => ({ role: 'WAITER' }),
  },
};
