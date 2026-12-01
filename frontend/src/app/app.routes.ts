import { Routes } from '@angular/router';
import { Dashboard } from './pages/dashboard';
import { CrudPage } from './pages/crud-page';

const crud = (path: string, entity: string) => ({ path, component: CrudPage, data: { entity } });

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
  { path: 'dashboard', component: Dashboard },
  crud('reservierungen', 'reservations'),
  crud('bestellungen', 'orders'),
  crud('positionen', 'order-items'),
  crud('speisekarte', 'menu-items'),
  crud('kategorien', 'menu-categories'),
  crud('tische', 'tables'),
  crud('bereiche', 'areas'),
  crud('kunden', 'customers'),
  crud('personal', 'employees'),
  { path: '**', redirectTo: 'dashboard' },
];
