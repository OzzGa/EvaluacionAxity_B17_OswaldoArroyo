package com.ozzg.renta.controlador;

import com.ozzg.renta.dto.RespuestaCliente;
import com.ozzg.renta.dto.SolicitudCliente;
import com.ozzg.renta.servicio.ClienteServicio;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/clientes")
public class ClienteControlador {

    private final ClienteServicio servicio;

    public ClienteControlador(ClienteServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<RespuestaCliente> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public RespuestaCliente obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaCliente crear(@Valid @RequestBody SolicitudCliente solicitud) {
        return servicio.crear(solicitud);
    }

    @PutMapping("/{id}")
    public RespuestaCliente actualizar(@PathVariable Long id, @Valid @RequestBody SolicitudCliente solicitud) {
        return servicio.actualizar(id, solicitud);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
