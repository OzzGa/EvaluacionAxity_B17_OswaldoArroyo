package com.ozzg.renta.controlador;

import com.ozzg.renta.dto.RespuestaLogin;
import com.ozzg.renta.dto.SolicitudLogin;
import com.ozzg.renta.servicio.AutenticacionServicio;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/autenticacion")
public class AutenticacionControlador {

    private final AutenticacionServicio servicio;

    public AutenticacionControlador(AutenticacionServicio servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/iniciar-sesion")
    public RespuestaLogin iniciarSesion(@Valid @RequestBody SolicitudLogin solicitud) {
        return servicio.iniciarSesion(solicitud);
    }

    @GetMapping("/sesion")
    public Map<String, String> sesion(Principal principal) {
        return Map.of("numeroEmpleado", principal.getName());
    }
}
