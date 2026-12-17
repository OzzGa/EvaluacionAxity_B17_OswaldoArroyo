package com.ozzg.renta.servicio;

import com.ozzg.renta.dto.RespuestaRenta;
import com.ozzg.renta.dto.SolicitudDevolucion;
import com.ozzg.renta.dto.SolicitudRenta;
import com.ozzg.renta.entidad.Cliente;
import com.ozzg.renta.entidad.Empleado;
import com.ozzg.renta.entidad.EstadoRenta;
import com.ozzg.renta.entidad.EstadoVehiculo;
import com.ozzg.renta.entidad.Renta;
import com.ozzg.renta.entidad.Vehiculo;
import com.ozzg.renta.excepcion.RecursoNoEncontradoExcepcion;
import com.ozzg.renta.excepcion.ReglaNegocioExcepcion;
import com.ozzg.renta.repositorio.ClienteRepositorio;
import com.ozzg.renta.repositorio.EmpleadoRepositorio;
import com.ozzg.renta.repositorio.RentaRepositorio;
import com.ozzg.renta.repositorio.VehiculoRepositorio;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RentaServicio {

    private final RentaRepositorio rentas;
    private final ClienteRepositorio clientes;
    private final VehiculoRepositorio vehiculos;
    private final EmpleadoRepositorio empleados;

    public RentaServicio(RentaRepositorio rentas, ClienteRepositorio clientes, VehiculoRepositorio vehiculos,
            EmpleadoRepositorio empleados) {
        this.rentas = rentas;
        this.clientes = clientes;
        this.vehiculos = vehiculos;
        this.empleados = empleados;
    }

    @Transactional(readOnly = true)
    public List<RespuestaRenta> listar(EstadoRenta estado) {
        List<Renta> lista = estado == null
                ? rentas.findAllByOrderByFechaInicioDesc()
                : rentas.findByEstadoOrderByFechaInicioDesc(estado);
        return lista.stream().map(RespuestaRenta::desde).toList();
    }

    @Transactional(readOnly = true)
    public RespuestaRenta obtener(Long id) {
        return RespuestaRenta.desde(buscar(id));
    }

    public RespuestaRenta registrar(SolicitudRenta solicitud, String numeroEmpleado) {
        LocalDate hoy = LocalDate.now();
        if (solicitud.fechaDevolucionPrevista().isBefore(hoy)) {
            throw new ReglaNegocioExcepcion("La fecha de devolución no puede ser anterior a hoy");
        }
        Cliente cliente = clientes.findById(solicitud.clienteId())
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Cliente no encontrado"));
        Vehiculo vehiculo = vehiculos.findById(solicitud.vehiculoId())
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Vehículo no encontrado"));
        if (vehiculo.getEstado() != EstadoVehiculo.DISPONIBLE) {
            throw new ReglaNegocioExcepcion("El vehículo no está disponible: " + vehiculo.getEstado());
        }
        Empleado empleado = empleados.findByNumeroEmpleado(numeroEmpleado)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Empleado no encontrado"));

        Renta renta = new Renta();
        renta.setCliente(cliente);
        renta.setVehiculo(vehiculo);
        renta.setEmpleado(empleado);
        renta.setFechaInicio(hoy);
        renta.setFechaDevolucionPrevista(solicitud.fechaDevolucionPrevista());
        renta.setTarifaDiaria(vehiculo.getTarifaDiaria());
        vehiculo.setEstado(EstadoVehiculo.RENTADO);
        return RespuestaRenta.desde(rentas.save(renta));
    }

    public RespuestaRenta registrarDevolucion(Long id, SolicitudDevolucion solicitud) {
        Renta renta = buscar(id);
        if (renta.getEstado() != EstadoRenta.ACTIVA) {
            throw new ReglaNegocioExcepcion("La renta ya fue finalizada");
        }
        LocalDate hoy = LocalDate.now();
        // Se cobran los días transcurridos (incluye retrasos), con un mínimo de 1
        long dias = Math.max(1, ChronoUnit.DAYS.between(renta.getFechaInicio(), hoy));

        renta.setFechaDevolucionReal(hoy);
        renta.setTotal(renta.getTarifaDiaria().multiply(BigDecimal.valueOf(dias)));
        renta.setEstado(EstadoRenta.FINALIZADA);
        renta.setObservacionesDevolucion(solicitud.observaciones());
        renta.getVehiculo().setEstado(
                solicitud.conFallas() ? EstadoVehiculo.EN_MANTENIMIENTO : EstadoVehiculo.DISPONIBLE);
        return RespuestaRenta.desde(renta);
    }

    private Renta buscar(Long id) {
        return rentas.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Renta no encontrada"));
    }
}
