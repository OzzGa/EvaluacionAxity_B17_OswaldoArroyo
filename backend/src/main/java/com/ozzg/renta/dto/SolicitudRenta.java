package com.ozzg.renta.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record SolicitudRenta(
        @NotNull(message = "El cliente es obligatorio") Long clienteId,
        @NotNull(message = "El vehículo es obligatorio") Long vehiculoId,
        @NotNull(message = "La fecha de devolución es obligatoria") LocalDate fechaDevolucionPrevista) {
}
