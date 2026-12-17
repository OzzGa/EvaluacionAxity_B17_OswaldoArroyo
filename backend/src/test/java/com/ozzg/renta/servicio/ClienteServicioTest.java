package com.ozzg.renta.servicio;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import com.ozzg.renta.dto.SolicitudCliente;
import com.ozzg.renta.excepcion.ReglaNegocioExcepcion;
import com.ozzg.renta.repositorio.ClienteRepositorio;
import com.ozzg.renta.repositorio.RentaRepositorio;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ClienteServicioTest {

    @Test
    void rechazaUnClienteMenorDeEdad() {
        ClienteServicio servicio = new ClienteServicio(
                mock(ClienteRepositorio.class), mock(RentaRepositorio.class), 18);
        SolicitudCliente menor = new SolicitudCliente(
                "Cliente Prueba", "Calle 1", LocalDate.now().minusYears(17), "5500000000");

        assertThrows(ReglaNegocioExcepcion.class, () -> servicio.crear(menor));
    }
}
