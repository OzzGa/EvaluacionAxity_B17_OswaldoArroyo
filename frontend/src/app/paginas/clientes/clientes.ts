import { HttpClient, HttpErrorResponse, httpResource } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { URL_API } from '../../nucleo/api';
import { mensajeError } from '../../nucleo/errores';

interface Cliente {
  id: number;
  nombreCompleto: string;
  direccion: string;
  fechaNacimiento: string;
  telefono: string;
}

@Component({
  selector: 'app-clientes',
  imports: [ReactiveFormsModule],
  template: `
    <h1>Clientes</h1>
    <form class="tarjeta formulario" [formGroup]="formulario" (ngSubmit)="guardar()">
      <label>Nombre completo <input formControlName="nombreCompleto" /></label>
      <label>Dirección <input formControlName="direccion" /></label>
      <label>Fecha de nacimiento <input type="date" formControlName="fechaNacimiento" /></label>
      <label>Teléfono (10 dígitos) <input formControlName="telefono" maxlength="10" /></label>
      <div class="acciones">
        <button type="submit" [disabled]="formulario.invalid">{{ editando() ? 'Guardar cambios' : 'Agregar cliente' }}</button>
        @if (editando()) {
          <button type="button" class="secundario" (click)="limpiar()">Cancelar</button>
        }
      </div>
    </form>
    @if (error()) {
      <p class="error" role="alert">{{ error() }}</p>
    }
    @if (clientes.error()) {
      <p class="error" role="alert">No se pudo consultar la lista.</p>
    } @else {
      <div class="tabla">
        <table>
          <thead>
            <tr><th>Nombre</th><th>Dirección</th><th>Nacimiento</th><th>Teléfono</th><th>Acciones</th></tr>
          </thead>
          <tbody>
            @for (c of clientes.value(); track c.id) {
              <tr>
                <td>{{ c.nombreCompleto }}</td>
                <td>{{ c.direccion }}</td>
                <td>{{ c.fechaNacimiento }}</td>
                <td>{{ c.telefono }}</td>
                <td class="acciones">
                  <button type="button" class="secundario" (click)="editar(c)">Editar</button>
                  <button type="button" class="peligro" (click)="eliminar(c)">Eliminar</button>
                </td>
              </tr>
            } @empty {
              <tr><td colspan="5">{{ clientes.isLoading() ? 'Cargando…' : 'No hay clientes' }}</td></tr>
            }
          </tbody>
        </table>
      </div>
    }
  `,
})
export class Clientes {
  private readonly http = inject(HttpClient);
  private readonly url = `${URL_API}/clientes`;

  readonly clientes = httpResource<Cliente[]>(() => this.url, { defaultValue: [] });
  readonly editando = signal<number | null>(null);
  readonly error = signal('');
  readonly formulario = inject(FormBuilder).nonNullable.group({
    nombreCompleto: ['', [Validators.required, Validators.maxLength(120)]],
    direccion: ['', [Validators.required, Validators.maxLength(250)]],
    fechaNacimiento: ['', Validators.required],
    telefono: ['', [Validators.required, Validators.pattern(/^\d{10}$/)]],
  });

  guardar(): void {
    const datos = this.formulario.getRawValue();
    const id = this.editando();
    const peticion = id ? this.http.put(`${this.url}/${id}`, datos) : this.http.post(this.url, datos);
    peticion.subscribe({
      next: () => {
        this.limpiar();
        this.clientes.reload();
      },
      error: (e: HttpErrorResponse) => this.error.set(mensajeError(e)),
    });
  }

  editar(cliente: Cliente): void {
    this.editando.set(cliente.id);
    this.formulario.patchValue(cliente);
    this.error.set('');
  }

  eliminar(cliente: Cliente): void {
    if (!confirm(`¿Eliminar a ${cliente.nombreCompleto}?`)) return;
    this.http.delete(`${this.url}/${cliente.id}`).subscribe({
      next: () => {
        this.limpiar();
        this.clientes.reload();
      },
      error: (e: HttpErrorResponse) => this.error.set(mensajeError(e)),
    });
  }

  limpiar(): void {
    this.editando.set(null);
    this.formulario.reset();
    this.error.set('');
  }
}
