package com.ozzg.renta.servicio;

import com.ozzg.renta.dto.ReporteDisponibilidad;
import com.ozzg.renta.dto.ReporteRentas;
import com.ozzg.renta.dto.RespuestaRenta;
import com.ozzg.renta.dto.RespuestaVehiculo;
import com.ozzg.renta.entidad.EstadoRenta;
import com.ozzg.renta.entidad.EstadoVehiculo;
import com.ozzg.renta.entidad.Renta;
import com.ozzg.renta.excepcion.ReglaNegocioExcepcion;
import com.ozzg.renta.repositorio.RentaRepositorio;
import com.ozzg.renta.repositorio.VehiculoRepositorio;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ReporteServicio {

    private final RentaRepositorio rentas;
    private final VehiculoRepositorio vehiculos;

    public ReporteServicio(RentaRepositorio rentas, VehiculoRepositorio vehiculos) {
        this.rentas = rentas;
        this.vehiculos = vehiculos;
    }

    public ReporteRentas rentasRealizadas(LocalDate desde, LocalDate hasta) {
        if (desde.isAfter(hasta)) {
            throw new ReglaNegocioExcepcion("La fecha inicial no puede ser posterior a la final");
        }
        return resumir(rentas.findByFechaInicioBetweenOrderByFechaInicioDesc(desde, hasta));
    }

    public ReporteRentas rentasActivas() {
        return resumir(rentas.findByEstadoOrderByFechaInicioDesc(EstadoRenta.ACTIVA));
    }

    public ReporteDisponibilidad disponibilidad() {
        List<RespuestaVehiculo> lista = vehiculos.findAll().stream().map(RespuestaVehiculo::desde).toList();
        return new ReporteDisponibilidad(
                contar(lista, EstadoVehiculo.DISPONIBLE),
                contar(lista, EstadoVehiculo.RENTADO),
                contar(lista, EstadoVehiculo.EN_MANTENIMIENTO),
                lista);
    }

    private int contar(List<RespuestaVehiculo> lista, EstadoVehiculo estado) {
        return (int) lista.stream().filter(v -> v.estado() == estado).count();
    }

    private ReporteRentas resumir(List<Renta> lista) {
        BigDecimal ingresos = lista.stream()
                .map(Renta::getTotal)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new ReporteRentas(lista.size(), ingresos, lista.stream().map(RespuestaRenta::desde).toList());
    }
}
