package com.ozzg.renta.repositorio;

import com.ozzg.renta.entidad.EstadoVehiculo;
import com.ozzg.renta.entidad.Vehiculo;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehiculoRepositorio extends JpaRepository<Vehiculo, Long> {

    List<Vehiculo> findByEstado(EstadoVehiculo estado);

    boolean existsByPlacaIgnoreCase(String placa);

    boolean existsByPlacaIgnoreCaseAndIdNot(String placa, Long id);
}
