package com.ozzg.renta.dto;

import com.ozzg.renta.entidad.EstadoRenta;
import com.ozzg.renta.entidad.Renta;
import java.math.BigDecimal;
import java.time.LocalDate;

public record RespuestaRenta(Long id, Long clienteId, String cliente, Long vehiculoId, String placa,
        String vehiculo, String empleado, LocalDate fechaInicio, LocalDate fechaDevolucionPrevista,
        LocalDate fechaDevolucionReal, BigDecimal tarifaDiaria, BigDecimal total, EstadoRenta estado,
        String observacionesDevolucion) {

    public static RespuestaRenta desde(Renta r) {
        return new RespuestaRenta(r.getId(), r.getCliente().getId(), r.getCliente().getNombreCompleto(),
                r.getVehiculo().getId(), r.getVehiculo().getPlaca(),
                r.getVehiculo().getMarca() + " " + r.getVehiculo().getModelo(),
                r.getEmpleado().getNombreCompleto(), r.getFechaInicio(), r.getFechaDevolucionPrevista(),
                r.getFechaDevolucionReal(), r.getTarifaDiaria(), r.getTotal(), r.getEstado(),
                r.getObservacionesDevolucion());
    }
}
