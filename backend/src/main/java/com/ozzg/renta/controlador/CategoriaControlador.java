package com.ozzg.renta.controlador;

import com.ozzg.renta.dto.RespuestaCategoria;
import com.ozzg.renta.servicio.VehiculoServicio;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaControlador {

    private final VehiculoServicio servicio;

    public CategoriaControlador(VehiculoServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<RespuestaCategoria> listar() {
        return servicio.listarCategorias();
    }
}
