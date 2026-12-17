package com.ozzg.renta.controlador;

import com.ozzg.renta.dto.ReporteDisponibilidad;
import com.ozzg.renta.dto.ReporteRentas;
import com.ozzg.renta.servicio.ReporteServicio;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reportes")
public class ReporteControlador {

    private final ReporteServicio servicio;

    public ReporteControlador(ReporteServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/rentas")
    public ReporteRentas rentasRealizadas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return servicio.rentasRealizadas(desde, hasta);
    }

    @GetMapping("/rentas-activas")
    public ReporteRentas rentasActivas() {
        return servicio.rentasActivas();
    }

    @GetMapping("/disponibilidad")
    public ReporteDisponibilidad disponibilidad() {
        return servicio.disponibilidad();
    }
}
