package com.ozzg.renta.dto;

import jakarta.validation.constraints.NotBlank;

public record SolicitudLogin(
        @NotBlank(message = "El número de empleado es obligatorio") String numeroEmpleado,
        @NotBlank(message = "La contraseña es obligatoria") String contrasena) {
}
