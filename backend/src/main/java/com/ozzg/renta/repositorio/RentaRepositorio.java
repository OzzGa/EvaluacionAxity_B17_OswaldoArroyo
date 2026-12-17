package com.ozzg.renta.repositorio;

import com.ozzg.renta.entidad.EstadoRenta;
import com.ozzg.renta.entidad.Renta;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RentaRepositorio extends JpaRepository<Renta, Long> {

    boolean existsByClienteId(Long clienteId);

    boolean existsByVehiculoId(Long vehiculoId);

    List<Renta> findAllByOrderByFechaInicioDesc();

    List<Renta> findByEstadoOrderByFechaInicioDesc(EstadoRenta estado);

    List<Renta> findByFechaInicioBetweenOrderByFechaInicioDesc(LocalDate desde, LocalDate hasta);
}
