package com.ozzg.renta.servicio;

import com.ozzg.renta.dto.RespuestaLogin;
import com.ozzg.renta.dto.SolicitudLogin;
import com.ozzg.renta.entidad.Empleado;
import com.ozzg.renta.excepcion.CredencialesInvalidasExcepcion;
import com.ozzg.renta.repositorio.EmpleadoRepositorio;
import java.time.Duration;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class AutenticacionServicio {

    private final EmpleadoRepositorio empleados;
    private final PasswordEncoder codificadorContrasenas;
    private final JwtEncoder codificadorJwt;
    private final Duration duracion;

    public AutenticacionServicio(EmpleadoRepositorio empleados, PasswordEncoder codificadorContrasenas,
            JwtEncoder codificadorJwt, @Value("${jwt.duracion}") Duration duracion) {
        this.empleados = empleados;
        this.codificadorContrasenas = codificadorContrasenas;
        this.codificadorJwt = codificadorJwt;
        this.duracion = duracion;
    }

    public RespuestaLogin iniciarSesion(SolicitudLogin solicitud) {
        Empleado empleado = empleados.findByNumeroEmpleado(solicitud.numeroEmpleado())
                .filter(e -> codificadorContrasenas.matches(solicitud.contrasena(), e.getContrasenaHash()))
                .orElseThrow(CredencialesInvalidasExcepcion::new);

        Instant ahora = Instant.now();
        JwtClaimsSet datos = JwtClaimsSet.builder()
                .subject(empleado.getNumeroEmpleado())
                .claim("rol", empleado.getRol())
                .issuedAt(ahora)
                .expiresAt(ahora.plus(duracion))
                .build();
        JwsHeader encabezado = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = codificadorJwt.encode(JwtEncoderParameters.from(encabezado, datos)).getTokenValue();

        return new RespuestaLogin(token, empleado.getNombreCompleto());
    }
}
