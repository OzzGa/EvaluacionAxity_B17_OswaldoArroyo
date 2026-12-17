package com.ozzg.renta.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SolicitudDevolucion(
        @NotNull(message = "Indica si el vehículo presenta fallas") Boolean conFallas,
        @Size(max = 500, message = "Las observaciones son demasiado largas") String observaciones) {
}
