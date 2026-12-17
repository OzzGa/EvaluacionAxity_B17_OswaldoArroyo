import { Routes } from '@angular/router';
import { Estructura } from './estructura/estructura';
import { guardiaSesion } from './nucleo/guardia-sesion';
import { Clientes } from './paginas/clientes/clientes';
import { Inicio } from './paginas/inicio/inicio';
import { Login } from './paginas/login/login';
import { Rentas } from './paginas/rentas/rentas';
import { Reportes } from './paginas/reportes/reportes';
import { Vehiculos } from './paginas/vehiculos/vehiculos';

export const rutas: Routes = [
  { path: 'login', component: Login },
  {
    path: '',
    component: Estructura,
    canActivate: [guardiaSesion],
    children: [
      { path: '', component: Inicio },
      { path: 'clientes', component: Clientes },
      { path: 'vehiculos', component: Vehiculos },
      { path: 'rentas', component: Rentas },
      { path: 'reportes', component: Reportes },
    ],
  },
  { path: '**', redirectTo: '' },
];
