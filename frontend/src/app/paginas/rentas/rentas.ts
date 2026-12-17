import { HttpClient, HttpErrorResponse, httpResource } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { URL_API } from '../../nucleo/api';
import { mensajeError } from '../../nucleo/errores';
import { fechaLocal } from '../../nucleo/fechas';
import { Renta } from '../../nucleo/modelos';

interface Cliente {
  id: number;
  nombreCompleto: string;
}

interface Vehiculo {
  id: number;
  placa: string;
  marca: string;
  modelo: string;
  tarifaDiaria: number;
  estado: string;
}

@Component({
  selector: 'app-rentas',
  imports: [ReactiveFormsModule],
  template: `
    <h1>Rentas y devoluciones</h1>
    <form class="tarjeta formulario" [formGroup]="formulario" (ngSubmit)="registrar()">
      <label>Cliente
        <select formControlName="clienteId">
          <option [ngValue]="0" disabled>Selecciona</option>
          @for (c of clientes.value(); track c.id) {
            <option [ngValue]="c.id">{{ c.nombreCompleto }}</option>
          }
        </select>
      </label>
      <label>Vehículo disponible
        <select formControlName="vehiculoId">
          <option [ngValue]="0" disabled>Selecciona</option>
          @for (v of vehiculos.value(); track v.id) {
            <option [ngValue]="v.id">{{ v.placa }} · {{ v.marca }} {{ v.modelo }} · \${{ v.tarifaDiaria }}/día · {{ v.estado }}</option>
          }
        </select>
      </label>
      <label>Fecha de devolución <input type="date" formControlName="fechaDevolucionPrevista" [min]="hoy" /></label>
      <div class="acciones"><button type="submit" [disabled]="formulario.invalid">Registrar renta</button></div>
    </form>

    @if (error()) {
      <p class="error" role="alert">{{ error() }}</p>
    }
    @if (aviso()) {
      <p class="aviso" role="status">{{ aviso() }}</p>
    }

    @if (porDevolver(); as renta) {
      <form class="tarjeta formulario" [formGroup]="devolucion" (ngSubmit)="devolver(renta)">
        <strong>Devolución de {{ renta.vehiculo }} ({{ renta.placa }}), {{ renta.cliente }}</strong>
        <label class="casilla"><input type="checkbox" formControlName="conFallas" /> El vehículo presenta fallas</label>
        <label>Observaciones <input formControlName="observaciones" maxlength="500" /></label>
        <div class="acciones">
          <button type="submit">Confirmar devolución</button>
          <button type="button" class="secundario" (click)="porDevolver.set(null)">Cancelar</button>
        </div>
      </form>
    }

    <label class="filtro">Mostrar
      <select (change)="filtro.set($any($event.target).value)">
        <option value="">Todas</option>
        <option value="ACTIVA">Activas</option>
        <option value="FINALIZADA">Finalizadas</option>
      </select>
    </label>
    @if (rentas.error()) {
      <p class="error" role="alert">No se pudo consultar la lista.</p>
    } @else {
      <div class="tabla">
        <table>
          <thead>
            <tr><th>Cliente</th><th>Vehículo</th><th>Inicio</th><th>Prevista</th><th>Devuelto</th><th>Total</th><th>Estado</th><th></th></tr>
          </thead>
          <tbody>
            @for (r of visibles(); track r.id) {
              <tr>
                <td>{{ r.cliente }}</td>
                <td>{{ r.placa }} {{ r.vehiculo }}</td>
                <td>{{ r.fechaInicio }}</td>
                <td>{{ r.fechaDevolucionPrevista }}</td>
                <td>{{ r.fechaDevolucionReal ?? '-' }}</td>
                <td>{{ r.total === null ? '-' : '$' + r.total.toFixed(2) }}</td>
                <td>{{ r.estado }}</td>
                <td>
                  @if (r.estado === 'ACTIVA') {
                    <button type="button" class="secundario" (click)="abrirDevolucion(r)">Devolver</button>
                  }
                </td>
              </tr>
            } @empty {
              <tr><td colspan="8">{{ rentas.isLoading() ? 'Cargando…' : 'No hay rentas' }}</td></tr>
            }
          </tbody>
        </table>
      </div>
    }
  `,
})
export class Rentas {
  private readonly http = inject(HttpClient);
  private readonly fb = inject(FormBuilder).nonNullable;
  private readonly url = `${URL_API}/rentas`;

  readonly hoy = fechaLocal();
  readonly clientes = httpResource<Cliente[]>(() => `${URL_API}/clientes`, { defaultValue: [] });
  readonly vehiculos = httpResource<Vehiculo[]>(() => `${URL_API}/vehiculos?estado=DISPONIBLE`, { defaultValue: [] });
  readonly rentas = httpResource<Renta[]>(() => this.url, { defaultValue: [] });
  readonly filtro = signal('');
  readonly visibles = computed(() =>
    this.rentas.value().filter((r) => !this.filtro() || r.estado === this.filtro()),
  );
  readonly porDevolver = signal<Renta | null>(null);
  readonly error = signal('');
  readonly aviso = signal('');

  readonly formulario = this.fb.group({
    clienteId: [0, Validators.min(1)],
    vehiculoId: [0, Validators.min(1)],
    fechaDevolucionPrevista: ['', Validators.required],
  });
  readonly devolucion = this.fb.group({ conFallas: [false], observaciones: [''] });

  registrar(): void {
    this.limpiarMensajes();
    this.http.post<Renta>(this.url, this.formulario.getRawValue()).subscribe({
      next: (renta) => {
        this.aviso.set(`Renta registrada: ${renta.vehiculo} para ${renta.cliente}`);
        this.formulario.reset();
        this.recargar();
      },
      error: (e: HttpErrorResponse) => this.error.set(mensajeError(e)),
    });
  }

  abrirDevolucion(renta: Renta): void {
    this.limpiarMensajes();
    this.devolucion.reset();
    this.porDevolver.set(renta);
  }

  devolver(renta: Renta): void {
    this.limpiarMensajes();
    this.http.post<Renta>(`${this.url}/${renta.id}/devolucion`, this.devolucion.getRawValue()).subscribe({
      next: (cerrada) => {
        this.aviso.set(`Devolución registrada. Total a cobrar: $${cerrada.total?.toFixed(2)}`);
        this.porDevolver.set(null);
        this.recargar();
      },
      error: (e: HttpErrorResponse) => this.error.set(mensajeError(e)),
    });
  }

  private recargar(): void {
    this.rentas.reload();
    this.vehiculos.reload();
  }

  private limpiarMensajes(): void {
    this.error.set('');
    this.aviso.set('');
  }
}
