package com.ozzg.renta.repositorio;

import com.ozzg.renta.entidad.Renta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RentaRepositorio extends JpaRepository<Renta, Long> {
}
