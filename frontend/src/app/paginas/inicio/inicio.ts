import { httpResource } from '@angular/common/http';
import { Component } from '@angular/core';
import { URL_API } from '../../nucleo/api';

interface Vehiculo {
  id: number;
  categoria: string;
  placa: string;
  marca: string;
  modelo: string;
  tarifaDiaria: number;
  estado: string;
}

interface Disponibilidad {
  disponibles: number;
  rentados: number;
  enMantenimiento: number;
  vehiculos: Vehiculo[];
}

@Component({
  selector: 'app-inicio',
  template: `
    <h1>Disponibilidad de vehículos</h1>
    @if (reporte.isLoading()) {
      <p>Cargando…</p>
    } @else if (reporte.error()) {
      <p class="error" role="alert">No se pudo consultar. Revisa que el backend esté encendido.</p>
    } @else if (reporte.hasValue()) {
      <div class="resumen">
        <div class="tarjeta"><b>{{ reporte.value().disponibles }}</b>Disponibles</div>
        <div class="tarjeta"><b>{{ reporte.value().rentados }}</b>Rentados</div>
        <div class="tarjeta"><b>{{ reporte.value().enMantenimiento }}</b>En mantenimiento</div>
      </div>
      <div class="tabla">
        <table>
          <thead>
            <tr><th>Placa</th><th>Vehículo</th><th>Categoría</th><th>Tarifa diaria</th><th>Estado</th></tr>
          </thead>
          <tbody>
            @for (v of reporte.value().vehiculos; track v.id) {
              <tr>
                <td>{{ v.placa }}</td>
                <td>{{ v.marca }} {{ v.modelo }}</td>
                <td>{{ v.categoria }}</td>
                <td>\${{ v.tarifaDiaria.toFixed(2) }}</td>
                <td><span class="estado" [attr.data-estado]="v.estado">{{ v.estado.replace('_', ' ') }}</span></td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    }
  `,
})
export class Inicio {
  readonly reporte = httpResource<Disponibilidad>(() => `${URL_API}/reportes/disponibilidad`);
}
