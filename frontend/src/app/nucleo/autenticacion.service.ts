import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { URL_API } from './api';

export interface Sesion {
  token: string;
  nombreCompleto: string;
}

const CLAVE = 'sesion';

@Injectable({ providedIn: 'root' })
export class AutenticacionService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  readonly sesion = signal<Sesion | null>(leerSesion());

  iniciarSesion(numeroEmpleado: string, contrasena: string): Observable<Sesion> {
    return this.http
      .post<Sesion>(`${URL_API}/autenticacion/iniciar-sesion`, { numeroEmpleado, contrasena })
      .pipe(
        tap((sesion) => {
          sessionStorage.setItem(CLAVE, JSON.stringify(sesion));
          this.sesion.set(sesion);
        }),
      );
  }

  cerrarSesion(): void {
    sessionStorage.removeItem(CLAVE);
    this.sesion.set(null);
    void this.router.navigate(['/login']);
  }
}

function leerSesion(): Sesion | null {
  const guardada = sessionStorage.getItem(CLAVE);
  return guardada ? (JSON.parse(guardada) as Sesion) : null;
}
