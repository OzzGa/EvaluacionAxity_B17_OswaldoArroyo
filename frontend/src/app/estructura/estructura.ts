import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AutenticacionService } from '../nucleo/autenticacion.service';

@Component({
  selector: 'app-estructura',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <header>
      <strong>Renta de Vehículos</strong>
      <nav>
        <a routerLink="/" routerLinkActive="activo" [routerLinkActiveOptions]="{ exact: true }">Inicio</a>
        <a routerLink="/clientes" routerLinkActive="activo">Clientes</a>
        <a routerLink="/vehiculos" routerLinkActive="activo">Vehículos</a>
        <a routerLink="/rentas" routerLinkActive="activo">Rentas</a>
        <a routerLink="/reportes" routerLinkActive="activo">Reportes</a>
      </nav>
      <span class="usuario">{{ autenticacion.sesion()?.nombreCompleto }}</span>
      <button type="button" (click)="autenticacion.cerrarSesion()">Cerrar sesión</button>
    </header>
    <main class="contenido">
      <router-outlet />
    </main>
  `,
})
export class Estructura {
  readonly autenticacion = inject(AutenticacionService);
}
