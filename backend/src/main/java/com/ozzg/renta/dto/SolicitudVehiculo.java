package com.ozzg.renta.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record SolicitudVehiculo(
        @NotNull(message = "La categoría es obligatoria") Long categoriaId,
        @NotBlank(message = "La placa es obligatoria") @Size(max = 10, message = "La placa es demasiado larga")
        String placa,
        @NotBlank(message = "La marca es obligatoria") @Size(max = 50, message = "La marca es demasiado larga")
        String marca,
        @NotBlank(message = "El modelo es obligatorio") @Size(max = 50, message = "El modelo es demasiado largo")
        String modelo,
        @NotNull(message = "El año es obligatorio") @Min(value = 1990, message = "El año mínimo es 1990")
        @Max(value = 2100, message = "El año no es válido")
        Integer anio,
        @NotBlank(message = "El color es obligatorio") @Size(max = 30, message = "El color es demasiado largo")
        String color,
        @NotNull(message = "La tarifa es obligatoria")
        @DecimalMin(value = "0.01", message = "La tarifa debe ser mayor que cero")
        @Digits(integer = 8, fraction = 2, message = "La tarifa admite máximo 2 decimales")
        BigDecimal tarifaDiaria) {
}
