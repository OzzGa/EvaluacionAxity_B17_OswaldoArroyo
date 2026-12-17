package com.ozzg.renta.repositorio;

import com.ozzg.renta.entidad.Empleado;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmpleadoRepositorio extends JpaRepository<Empleado, Long> {

    Optional<Empleado> findByNumeroEmpleado(String numeroEmpleado);
}
