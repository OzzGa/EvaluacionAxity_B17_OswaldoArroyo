import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AutenticacionService } from './autenticacion.service';

export const guardiaSesion: CanActivateFn = () =>
  inject(AutenticacionService).sesion() ? true : inject(Router).createUrlTree(['/login']);
