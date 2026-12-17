import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AutenticacionService } from '../../nucleo/autenticacion.service';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule],
  template: `
    <main class="acceso">
      <form class="tarjeta" [formGroup]="formulario" (ngSubmit)="entrar()">
        <h1>Renta de Vehículos</h1>
        <label>
          Número de empleado
          <input formControlName="numeroEmpleado" autocomplete="username" />
        </label>
        <label>
          Contraseña
          <input type="password" formControlName="contrasena" autocomplete="current-password" />
        </label>
        @if (error()) {
          <p class="error" role="alert">{{ error() }}</p>
        }
        <button type="submit" [disabled]="formulario.invalid || cargando()">
          {{ cargando() ? 'Entrando…' : 'Iniciar sesión' }}
        </button>
      </form>
    </main>
  `,
})
export class Login {
  private readonly autenticacion = inject(AutenticacionService);
  private readonly router = inject(Router);

  readonly formulario = inject(FormBuilder).nonNullable.group({
    numeroEmpleado: ['', Validators.required],
    contrasena: ['', Validators.required],
  });
  readonly error = signal('');
  readonly cargando = signal(false);

  entrar(): void {
    if (this.formulario.invalid) return;
    const { numeroEmpleado, contrasena } = this.formulario.getRawValue();
    this.cargando.set(true);
    this.error.set('');
    this.autenticacion.iniciarSesion(numeroEmpleado.trim(), contrasena).subscribe({
      next: () => void this.router.navigate(['/']),
      error: (respuesta: HttpErrorResponse) => {
        this.error.set(respuesta.error?.detail ?? 'No se pudo conectar con el servidor');
        this.cargando.set(false);
      },
    });
  }
}
