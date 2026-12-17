import { httpResource } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { URL_API } from '../../nucleo/api';
import { fechaLocal } from '../../nucleo/fechas';
import { Renta } from '../../nucleo/modelos';

interface ReporteRentas {
  cantidad: number;
  ingresos: number;
  rentas: Renta[];
}

interface Disponibilidad {
  disponibles: number;
  rentados: number;
  enMantenimiento: number;
}

@Component({
  selector: 'app-reportes',
  imports: [ReactiveFormsModule],
  template: `
    <h1>Reportes</h1>

    <h2>Rentas realizadas</h2>
    <form class="tarjeta formulario" [formGroup]="rango" (ngSubmit)="consultar()">
      <label>Desde <input type="date" formControlName="desde" /></label>
      <label>Hasta <input type="date" formControlName="hasta" /></label>
      <div class="acciones"><button type="submit" [disabled]="rango.invalid">Consultar</button></div>
    </form>
    @if (realizadas.error()) {
      <p class="error" role="alert">No se pudo consultar. Revisa que las fechas estén en orden.</p>
    } @else if (realizadas.hasValue()) {
      <p><b>{{ realizadas.value().cantidad }}</b> rentas · ingresos cobrados <b>\${{ realizadas.value().ingresos.toFixed(2) }}</b></p>
      <div class="tabla">
        <table>
          <thead><tr><th>Cliente</th><th>Vehículo</th><th>Inicio</th><th>Estado</th><th>Total</th></tr></thead>
          <tbody>
            @for (r of realizadas.value().rentas; track r.id) {
              <tr>
                <td>{{ r.cliente }}</td><td>{{ r.placa }} {{ r.vehiculo }}</td><td>{{ r.fechaInicio }}</td>
                <td>{{ r.estado }}</td><td>{{ r.total === null ? '-' : '$' + r.total.toFixed(2) }}</td>
              </tr>
            } @empty {
              <tr><td colspan="5">Sin rentas en el periodo</td></tr>
            }
          </tbody>
        </table>
      </div>
    }

    <h2>Rentas activas</h2>
    @if (activas.error()) {
      <p class="error" role="alert">No se pudo consultar.</p>
    } @else if (activas.hasValue()) {
      <div class="tabla">
        <table>
          <thead><tr><th>Cliente</th><th>Vehículo</th><th>Inicio</th><th>Devolución prevista</th><th>Atendió</th></tr></thead>
          <tbody>
            @for (r of activas.value().rentas; track r.id) {
              <tr>
                <td>{{ r.cliente }}</td><td>{{ r.placa }} {{ r.vehiculo }}</td><td>{{ r.fechaInicio }}</td>
                <td>{{ r.fechaDevolucionPrevista }}</td><td>{{ r.empleado }}</td>
              </tr>
            } @empty {
              <tr><td colspan="5">No hay rentas activas</td></tr>
            }
          </tbody>
        </table>
      </div>
    }

    <h2>Disponibilidad de vehículos</h2>
    @if (disponibilidad.error()) {
      <p class="error" role="alert">No se pudo consultar.</p>
    } @else if (disponibilidad.hasValue()) {
      <div class="resumen">
        <div class="tarjeta"><b>{{ disponibilidad.value().disponibles }}</b>Disponibles</div>
        <div class="tarjeta"><b>{{ disponibilidad.value().rentados }}</b>Rentados</div>
        <div class="tarjeta"><b>{{ disponibilidad.value().enMantenimiento }}</b>En mantenimiento</div>
      </div>
    }
  `,
})
export class Reportes {
  readonly rango = inject(FormBuilder).nonNullable.group({
    desde: [fechaLocal(new Date(new Date().getFullYear(), new Date().getMonth() - 1, 1)), Validators.required],
    hasta: [fechaLocal(), Validators.required],
  });
  private readonly periodo = signal(this.rango.getRawValue());

  readonly realizadas = httpResource<ReporteRentas>(
    () => `${URL_API}/reportes/rentas?desde=${this.periodo().desde}&hasta=${this.periodo().hasta}`,
  );
  readonly activas = httpResource<ReporteRentas>(() => `${URL_API}/reportes/rentas-activas`);
  readonly disponibilidad = httpResource<Disponibilidad>(() => `${URL_API}/reportes/disponibilidad`);

  consultar(): void {
    this.periodo.set(this.rango.getRawValue());
  }
}
