import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { URL_API } from './api';
import { AutenticacionService } from './autenticacion.service';

export const interceptorToken: HttpInterceptorFn = (peticion, siguiente) => {
  const autenticacion = inject(AutenticacionService);
  const token = autenticacion.sesion()?.token;
  if (!token || !peticion.url.startsWith(URL_API) || peticion.url.endsWith('/iniciar-sesion')) {
    return siguiente(peticion);
  }
  return siguiente(peticion.clone({ setHeaders: { Authorization: `Bearer ${token}` } })).pipe(
    catchError((error: HttpErrorResponse) => {
      // Token vencido o inválido: volver al login
      if (error.status === 401) {
        autenticacion.cerrarSesion();
      }
      return throwError(() => error);
    }),
  );
};
