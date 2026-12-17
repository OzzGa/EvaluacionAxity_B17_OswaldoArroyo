package com.ozzg.renta.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record SolicitudCliente(
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 120, message = "El nombre es demasiado largo")
        String nombreCompleto,
        @NotBlank(message = "La dirección es obligatoria") @Size(max = 250, message = "La dirección es demasiado larga")
        String direccion,
        @NotNull(message = "La fecha de nacimiento es obligatoria") @Past(message = "La fecha de nacimiento debe ser pasada")
        LocalDate fechaNacimiento,
        @NotNull(message = "El teléfono es obligatorio") @Pattern(regexp = "\\d{10}", message = "El teléfono debe tener 10 dígitos")
        String telefono) {
}
