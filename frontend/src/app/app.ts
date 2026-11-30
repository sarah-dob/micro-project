import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { Icon } from './icon';
import { Toasts } from './ui';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, Icon],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  protected readonly toasts = inject(Toasts);

  protected readonly groups = [
    { title: 'Betrieb', items: [
      { path: 'dashboard', label: 'Dashboard', icon: 'overview' },
      { path: 'reservierungen', label: 'Reservierungen', icon: 'calendar' },
      { path: 'bestellungen', label: 'Bestellungen', icon: 'receipt' },
      { path: 'positionen', label: 'Positionen', icon: 'list' },
    ] },
    { title: 'Stammdaten', items: [
      { path: 'speisekarte', label: 'Speisekarte', icon: 'menu' },
      { path: 'kategorien', label: 'Kategorien', icon: 'tag' },
      { path: 'tische', label: 'Tische', icon: 'table' },
      { path: 'bereiche', label: 'Bereiche', icon: 'area' },
      { path: 'kunden', label: 'Kunden', icon: 'guests' },
      { path: 'personal', label: 'Personal', icon: 'staff' },
    ] },
  ];
}
