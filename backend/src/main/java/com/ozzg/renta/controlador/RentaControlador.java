package com.ozzg.renta.controlador;

import com.ozzg.renta.dto.RespuestaRenta;
import com.ozzg.renta.dto.SolicitudDevolucion;
import com.ozzg.renta.dto.SolicitudRenta;
import com.ozzg.renta.entidad.EstadoRenta;
import com.ozzg.renta.servicio.RentaServicio;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rentas")
public class RentaControlador {

    private final RentaServicio servicio;

    public RentaControlador(RentaServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<RespuestaRenta> listar(@RequestParam(required = false) EstadoRenta estado) {
        return servicio.listar(estado);
    }

    @GetMapping("/{id}")
    public RespuestaRenta obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaRenta registrar(@Valid @RequestBody SolicitudRenta solicitud, Principal principal) {
        return servicio.registrar(solicitud, principal.getName());
    }

    @PostMapping("/{id}/devolucion")
    public RespuestaRenta registrarDevolucion(@PathVariable Long id,
            @Valid @RequestBody SolicitudDevolucion solicitud) {
        return servicio.registrarDevolucion(id, solicitud);
    }
}
