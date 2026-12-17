package com.ozzg.renta.dto;

import java.util.List;

public record ReporteDisponibilidad(int disponibles, int rentados, int enMantenimiento,
        List<RespuestaVehiculo> vehiculos) {
}
