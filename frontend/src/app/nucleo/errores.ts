import { HttpErrorResponse } from '@angular/common/http';

export function mensajeError(error: HttpErrorResponse): string {
  return error.error?.detail ?? 'No se pudo completar la operación';
}
