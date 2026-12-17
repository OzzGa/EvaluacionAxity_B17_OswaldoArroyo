package com.ozzg.renta.servicio;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.ozzg.renta.dto.SolicitudLogin;
import com.ozzg.renta.excepcion.CredencialesInvalidasExcepcion;
import com.ozzg.renta.repositorio.EmpleadoRepositorio;
import java.time.Duration;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;

class AutenticacionServicioTest {

    @Test
    void rechazaUnEmpleadoQueNoExiste() {
        EmpleadoRepositorio empleados = mock(EmpleadoRepositorio.class);
        when(empleados.findByNumeroEmpleado("NOEXISTE")).thenReturn(Optional.empty());
        AutenticacionServicio servicio = new AutenticacionServicio(
                empleados, mock(PasswordEncoder.class), mock(JwtEncoder.class), Duration.ofHours(1));

        assertThrows(CredencialesInvalidasExcepcion.class,
                () -> servicio.iniciarSesion(new SolicitudLogin("NOEXISTE", "x")));
    }
}
