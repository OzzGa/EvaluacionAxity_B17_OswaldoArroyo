package com.ozzg.renta.dto;

import com.ozzg.renta.entidad.EstadoVehiculo;
import jakarta.validation.constraints.NotNull;

public record SolicitudEstadoVehiculo(@NotNull(message = "El estado es obligatorio") EstadoVehiculo estado) {
}
