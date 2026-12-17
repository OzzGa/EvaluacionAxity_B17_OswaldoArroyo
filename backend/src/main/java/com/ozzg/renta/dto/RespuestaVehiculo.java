package com.ozzg.renta.dto;

import com.ozzg.renta.entidad.EstadoVehiculo;
import com.ozzg.renta.entidad.Vehiculo;
import java.math.BigDecimal;

public record RespuestaVehiculo(Long id, Long categoriaId, String categoria, String placa, String marca,
        String modelo, Integer anio, String color, BigDecimal tarifaDiaria, EstadoVehiculo estado) {

    public static RespuestaVehiculo desde(Vehiculo v) {
        return new RespuestaVehiculo(v.getId(), v.getCategoria().getId(), v.getCategoria().getNombre(),
                v.getPlaca(), v.getMarca(), v.getModelo(), v.getAnio(), v.getColor(), v.getTarifaDiaria(),
                v.getEstado());
    }
}
