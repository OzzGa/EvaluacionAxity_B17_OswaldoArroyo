package com.ozzg.renta.dto;

import com.ozzg.renta.entidad.Cliente;
import java.time.LocalDate;

public record RespuestaCliente(Long id, String nombreCompleto, String direccion, LocalDate fechaNacimiento,
        String telefono) {

    public static RespuestaCliente desde(Cliente c) {
        return new RespuestaCliente(c.getId(), c.getNombreCompleto(), c.getDireccion(), c.getFechaNacimiento(),
                c.getTelefono());
    }
}
