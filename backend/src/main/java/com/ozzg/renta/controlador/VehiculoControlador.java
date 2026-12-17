package com.ozzg.renta.controlador;

import com.ozzg.renta.dto.RespuestaVehiculo;
import com.ozzg.renta.dto.SolicitudEstadoVehiculo;
import com.ozzg.renta.dto.SolicitudVehiculo;
import com.ozzg.renta.entidad.EstadoVehiculo;
import com.ozzg.renta.servicio.VehiculoServicio;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vehiculos")
public class VehiculoControlador {

    private final VehiculoServicio servicio;

    public VehiculoControlador(VehiculoServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<RespuestaVehiculo> listar(@RequestParam(required = false) EstadoVehiculo estado) {
        return servicio.listar(estado);
    }

    @GetMapping("/{id}")
    public RespuestaVehiculo obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaVehiculo crear(@Valid @RequestBody SolicitudVehiculo solicitud) {
        return servicio.crear(solicitud);
    }

    @PutMapping("/{id}")
    public RespuestaVehiculo actualizar(@PathVariable Long id, @Valid @RequestBody SolicitudVehiculo solicitud) {
        return servicio.actualizar(id, solicitud);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }

    @PutMapping("/{id}/estado")
    public RespuestaVehiculo cambiarEstado(@PathVariable Long id,
            @Valid @RequestBody SolicitudEstadoVehiculo solicitud) {
        return servicio.cambiarEstado(id, solicitud.estado());
    }
}
