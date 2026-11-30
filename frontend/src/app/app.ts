import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  protected readonly groups = [
    { title: 'Betrieb', items: [
      { path: 'dashboard', label: 'Dashboard' },
      { path: 'reservierungen', label: 'Reservierungen' },
      { path: 'bestellungen', label: 'Bestellungen' },
      { path: 'positionen', label: 'Positionen' },
    ] },
    { title: 'Stammdaten', items: [
      { path: 'speisekarte', label: 'Speisekarte' },
      { path: 'kategorien', label: 'Kategorien' },
      { path: 'tische', label: 'Tische' },
      { path: 'bereiche', label: 'Bereiche' },
      { path: 'kunden', label: 'Kunden' },
      { path: 'personal', label: 'Personal' },
    ] },
  ];
}
