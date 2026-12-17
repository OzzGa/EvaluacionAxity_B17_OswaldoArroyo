package com.ozzg.renta.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.ozzg.renta.dto.RespuestaRenta;
import com.ozzg.renta.dto.SolicitudDevolucion;
import com.ozzg.renta.dto.SolicitudRenta;
import com.ozzg.renta.entidad.Cliente;
import com.ozzg.renta.entidad.Empleado;
import com.ozzg.renta.entidad.EstadoVehiculo;
import com.ozzg.renta.entidad.Renta;
import com.ozzg.renta.entidad.Vehiculo;
import com.ozzg.renta.excepcion.ReglaNegocioExcepcion;
import com.ozzg.renta.repositorio.ClienteRepositorio;
import com.ozzg.renta.repositorio.EmpleadoRepositorio;
import com.ozzg.renta.repositorio.RentaRepositorio;
import com.ozzg.renta.repositorio.VehiculoRepositorio;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class RentaServicioTest {

    private final RentaRepositorio rentas = mock(RentaRepositorio.class);
    private final ClienteRepositorio clientes = mock(ClienteRepositorio.class);
    private final VehiculoRepositorio vehiculos = mock(VehiculoRepositorio.class);
    private final RentaServicio servicio =
            new RentaServicio(rentas, clientes, vehiculos, mock(EmpleadoRepositorio.class));

    @Test
    void noRentaUnVehiculoEnMantenimiento() {
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setEstado(EstadoVehiculo.EN_MANTENIMIENTO);
        when(clientes.findById(1L)).thenReturn(Optional.of(new Cliente()));
        when(vehiculos.findById(2L)).thenReturn(Optional.of(vehiculo));
        SolicitudRenta solicitud = new SolicitudRenta(1L, 2L, LocalDate.now().plusDays(2));

        assertThrows(ReglaNegocioExcepcion.class, () -> servicio.registrar(solicitud, "EMP001"));
    }

    @Test
    void calculaElTotalYEnviaAMantenimientoSiHayFallas() {
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setEstado(EstadoVehiculo.RENTADO);
        Renta renta = new Renta();
        renta.setCliente(new Cliente());
        renta.setVehiculo(vehiculo);
        renta.setEmpleado(new Empleado());
        renta.setFechaInicio(LocalDate.now().minusDays(3));
        renta.setTarifaDiaria(new BigDecimal("500.00"));
        when(rentas.findById(1L)).thenReturn(Optional.of(renta));

        RespuestaRenta respuesta = servicio.registrarDevolucion(1L, new SolicitudDevolucion(true, "Frenos"));

        assertEquals(new BigDecimal("1500.00"), respuesta.total());
        assertEquals(EstadoVehiculo.EN_MANTENIMIENTO, vehiculo.getEstado());
    }
}
