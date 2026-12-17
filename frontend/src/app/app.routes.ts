import { Routes } from '@angular/router';
import { Estructura } from './estructura/estructura';
import { guardiaSesion } from './nucleo/guardia-sesion';
import { Inicio } from './paginas/inicio/inicio';
import { Login } from './paginas/login/login';

export const rutas: Routes = [
  { path: 'login', component: Login },
  {
    path: '',
    component: Estructura,
    canActivate: [guardiaSesion],
    children: [{ path: '', component: Inicio }],
  },
  { path: '**', redirectTo: '' },
];
