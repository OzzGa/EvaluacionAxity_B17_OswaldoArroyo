package com.ozzg.renta.servicio;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.ozzg.renta.entidad.EstadoVehiculo;
import com.ozzg.renta.entidad.Vehiculo;
import com.ozzg.renta.excepcion.ReglaNegocioExcepcion;
import com.ozzg.renta.repositorio.CategoriaRepositorio;
import com.ozzg.renta.repositorio.RentaRepositorio;
import com.ozzg.renta.repositorio.VehiculoRepositorio;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class VehiculoServicioTest {

    @Test
    void noPermiteMarcarRentadoManualmente() {
        VehiculoRepositorio vehiculos = mock(VehiculoRepositorio.class);
        when(vehiculos.findById(1L)).thenReturn(Optional.of(new Vehiculo()));
        VehiculoServicio servicio = new VehiculoServicio(
                vehiculos, mock(CategoriaRepositorio.class), mock(RentaRepositorio.class));

        assertThrows(ReglaNegocioExcepcion.class,
                () -> servicio.cambiarEstado(1L, EstadoVehiculo.RENTADO));
    }
}
