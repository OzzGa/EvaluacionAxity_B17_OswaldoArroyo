package com.ozzg.renta.servicio;

import com.ozzg.renta.dto.RespuestaCategoria;
import com.ozzg.renta.dto.RespuestaVehiculo;
import com.ozzg.renta.dto.SolicitudVehiculo;
import com.ozzg.renta.entidad.Categoria;
import com.ozzg.renta.entidad.EstadoVehiculo;
import com.ozzg.renta.entidad.Vehiculo;
import com.ozzg.renta.excepcion.RecursoNoEncontradoExcepcion;
import com.ozzg.renta.excepcion.ReglaNegocioExcepcion;
import com.ozzg.renta.repositorio.CategoriaRepositorio;
import com.ozzg.renta.repositorio.RentaRepositorio;
import com.ozzg.renta.repositorio.VehiculoRepositorio;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class VehiculoServicio {

    private final VehiculoRepositorio vehiculos;
    private final CategoriaRepositorio categorias;
    private final RentaRepositorio rentas;

    public VehiculoServicio(VehiculoRepositorio vehiculos, CategoriaRepositorio categorias,
            RentaRepositorio rentas) {
        this.vehiculos = vehiculos;
        this.categorias = categorias;
        this.rentas = rentas;
    }

    @Transactional(readOnly = true)
    public List<RespuestaCategoria> listarCategorias() {
        return categorias.findAll().stream()
                .map(c -> new RespuestaCategoria(c.getId(), c.getNombre(), c.getDescripcion()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RespuestaVehiculo> listar(EstadoVehiculo estado) {
        List<Vehiculo> lista = estado == null ? vehiculos.findAll() : vehiculos.findByEstado(estado);
        return lista.stream().map(RespuestaVehiculo::desde).toList();
    }

    @Transactional(readOnly = true)
    public RespuestaVehiculo obtener(Long id) {
        return RespuestaVehiculo.desde(buscar(id));
    }

    public RespuestaVehiculo crear(SolicitudVehiculo solicitud) {
        if (vehiculos.existsByPlacaIgnoreCase(solicitud.placa().trim())) {
            throw new ReglaNegocioExcepcion("Ya existe un vehículo con esa placa");
        }
        Vehiculo vehiculo = new Vehiculo();
        copiar(solicitud, vehiculo);
        return RespuestaVehiculo.desde(vehiculos.save(vehiculo));
    }

    public RespuestaVehiculo actualizar(Long id, SolicitudVehiculo solicitud) {
        Vehiculo vehiculo = buscar(id);
        if (vehiculos.existsByPlacaIgnoreCaseAndIdNot(solicitud.placa().trim(), id)) {
            throw new ReglaNegocioExcepcion("Ya existe un vehículo con esa placa");
        }
        copiar(solicitud, vehiculo);
        return RespuestaVehiculo.desde(vehiculo);
    }

    // El estado RENTADO solo lo asignan las operaciones de renta y devolución
    public RespuestaVehiculo cambiarEstado(Long id, EstadoVehiculo estado) {
        Vehiculo vehiculo = buscar(id);
        if (vehiculo.getEstado() == EstadoVehiculo.RENTADO || estado == EstadoVehiculo.RENTADO) {
            throw new ReglaNegocioExcepcion("El estado RENTADO solo cambia al registrar rentas o devoluciones");
        }
        vehiculo.setEstado(estado);
        return RespuestaVehiculo.desde(vehiculo);
    }

    public void eliminar(Long id) {
        Vehiculo vehiculo = buscar(id);
        if (rentas.existsByVehiculoId(id)) {
            throw new ReglaNegocioExcepcion("No se puede eliminar un vehículo con rentas registradas");
        }
        vehiculos.delete(vehiculo);
    }

    private Vehiculo buscar(Long id) {
        return vehiculos.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Vehículo no encontrado"));
    }

    private void copiar(SolicitudVehiculo solicitud, Vehiculo vehiculo) {
        Categoria categoria = categorias.findById(solicitud.categoriaId())
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Categoría no encontrada"));
        vehiculo.setCategoria(categoria);
        vehiculo.setPlaca(solicitud.placa().trim().toUpperCase());
        vehiculo.setMarca(solicitud.marca().trim());
        vehiculo.setModelo(solicitud.modelo().trim());
        vehiculo.setAnio(solicitud.anio());
        vehiculo.setColor(solicitud.color().trim());
        vehiculo.setTarifaDiaria(solicitud.tarifaDiaria());
    }
}
