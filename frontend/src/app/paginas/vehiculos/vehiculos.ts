import { HttpClient, HttpErrorResponse, httpResource } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Observable } from 'rxjs';
import { URL_API } from '../../nucleo/api';
import { mensajeError } from '../../nucleo/errores';

interface Categoria {
  id: number;
  nombre: string;
}

interface Vehiculo {
  id: number;
  categoriaId: number;
  categoria: string;
  placa: string;
  marca: string;
  modelo: string;
  anio: number;
  color: string;
  tarifaDiaria: number;
  estado: 'DISPONIBLE' | 'RENTADO' | 'EN_MANTENIMIENTO';
}

@Component({
  selector: 'app-vehiculos',
  imports: [ReactiveFormsModule],
  template: `
    <h1>Vehículos</h1>
    <form class="tarjeta formulario" [formGroup]="formulario" (ngSubmit)="guardar()">
      <label>Categoría
        <select formControlName="categoriaId">
          <option [ngValue]="0" disabled>Selecciona</option>
          @for (c of categorias.value(); track c.id) {
            <option [ngValue]="c.id">{{ c.nombre }}</option>
          }
        </select>
      </label>
      <label>Placa <input formControlName="placa" maxlength="10" /></label>
      <label>Marca <input formControlName="marca" /></label>
      <label>Modelo <input formControlName="modelo" /></label>
      <label>Año <input type="number" formControlName="anio" /></label>
      <label>Color <input formControlName="color" /></label>
      <label>Tarifa diaria <input type="number" step="0.01" formControlName="tarifaDiaria" /></label>
      <div class="acciones">
        <button type="submit" [disabled]="formulario.invalid">{{ editando() ? 'Guardar cambios' : 'Agregar vehículo' }}</button>
        @if (editando()) {
          <button type="button" class="secundario" (click)="limpiar()">Cancelar</button>
        }
      </div>
    </form>
    @if (error()) {
      <p class="error" role="alert">{{ error() }}</p>
    }
    @if (vehiculos.error()) {
      <p class="error" role="alert">No se pudo consultar la lista.</p>
    } @else {
      <div class="tabla">
        <table>
          <thead>
            <tr><th>Placa</th><th>Vehículo</th><th>Categoría</th><th>Tarifa</th><th>Estado</th><th>Acciones</th></tr>
          </thead>
          <tbody>
            @for (v of vehiculos.value(); track v.id) {
              <tr>
                <td>{{ v.placa }}</td>
                <td>{{ v.marca }} {{ v.modelo }} {{ v.anio }}, {{ v.color }}</td>
                <td>{{ v.categoria }}</td>
                <td>\${{ v.tarifaDiaria.toFixed(2) }}</td>
                <td><span class="estado" [attr.data-estado]="v.estado">{{ v.estado.replace('_', ' ') }}</span></td>
                <td class="acciones">
                  <button type="button" class="secundario" (click)="editar(v)">Editar</button>
                  @if (v.estado === 'DISPONIBLE') {
                    <button type="button" class="secundario" (click)="cambiarEstado(v, 'EN_MANTENIMIENTO')">Reportar falla</button>
                  } @else if (v.estado === 'EN_MANTENIMIENTO') {
                    <button type="button" class="secundario" (click)="cambiarEstado(v, 'DISPONIBLE')">Marcar reparado</button>
                  }
                  <button type="button" class="peligro" (click)="eliminar(v)">Eliminar</button>
                </td>
              </tr>
            } @empty {
              <tr><td colspan="6">{{ vehiculos.isLoading() ? 'Cargando…' : 'No hay vehículos' }}</td></tr>
            }
          </tbody>
        </table>
      </div>
    }
  `,
})
export class Vehiculos {
  private readonly http = inject(HttpClient);
  private readonly url = `${URL_API}/vehiculos`;

  readonly vehiculos = httpResource<Vehiculo[]>(() => this.url, { defaultValue: [] });
  readonly categorias = httpResource<Categoria[]>(() => `${URL_API}/categorias`, { defaultValue: [] });
  readonly editando = signal<number | null>(null);
  readonly error = signal('');
  readonly formulario = inject(FormBuilder).nonNullable.group({
    categoriaId: [0, Validators.min(1)],
    placa: ['', [Validators.required, Validators.maxLength(10)]],
    marca: ['', [Validators.required, Validators.maxLength(50)]],
    modelo: ['', [Validators.required, Validators.maxLength(50)]],
    anio: [new Date().getFullYear(), [Validators.required, Validators.min(1990), Validators.max(2100)]],
    color: ['', [Validators.required, Validators.maxLength(30)]],
    tarifaDiaria: [0, [Validators.required, Validators.min(0.01)]],
  });

  guardar(): void {
    const datos = this.formulario.getRawValue();
    const id = this.editando();
    this.ejecutar(id ? this.http.put(`${this.url}/${id}`, datos) : this.http.post(this.url, datos));
  }

  editar(vehiculo: Vehiculo): void {
    this.editando.set(vehiculo.id);
    this.formulario.patchValue(vehiculo);
    this.error.set('');
  }

  cambiarEstado(vehiculo: Vehiculo, estado: Vehiculo['estado']): void {
    this.ejecutar(this.http.put(`${this.url}/${vehiculo.id}/estado`, { estado }));
  }

  eliminar(vehiculo: Vehiculo): void {
    if (!confirm(`¿Eliminar el vehículo ${vehiculo.placa}?`)) return;
    this.ejecutar(this.http.delete(`${this.url}/${vehiculo.id}`));
  }

  limpiar(): void {
    this.editando.set(null);
    this.formulario.reset();
    this.error.set('');
  }

  private ejecutar(peticion: Observable<unknown>): void {
    peticion.subscribe({
      next: () => {
        this.limpiar();
        this.vehiculos.reload();
      },
      error: (e: HttpErrorResponse) => this.error.set(mensajeError(e)),
    });
  }
}
