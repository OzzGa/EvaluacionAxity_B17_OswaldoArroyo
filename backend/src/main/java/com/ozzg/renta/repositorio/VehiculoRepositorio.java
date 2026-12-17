package com.ozzg.renta.repositorio;

import com.ozzg.renta.entidad.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehiculoRepositorio extends JpaRepository<Vehiculo, Long> {
}
