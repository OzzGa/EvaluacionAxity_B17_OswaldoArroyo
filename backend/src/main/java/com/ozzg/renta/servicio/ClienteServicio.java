package com.ozzg.renta.servicio;

import com.ozzg.renta.dto.RespuestaCliente;
import com.ozzg.renta.dto.SolicitudCliente;
import com.ozzg.renta.entidad.Cliente;
import com.ozzg.renta.excepcion.RecursoNoEncontradoExcepcion;
import com.ozzg.renta.excepcion.ReglaNegocioExcepcion;
import com.ozzg.renta.repositorio.ClienteRepositorio;
import com.ozzg.renta.repositorio.RentaRepositorio;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ClienteServicio {

    private final ClienteRepositorio clientes;
    private final RentaRepositorio rentas;
    private final int edadMinima;

    public ClienteServicio(ClienteRepositorio clientes, RentaRepositorio rentas,
            @Value("${negocio.edad-minima}") int edadMinima) {
        this.clientes = clientes;
        this.rentas = rentas;
        this.edadMinima = edadMinima;
    }

    @Transactional(readOnly = true)
    public List<RespuestaCliente> listar() {
        return clientes.findAll().stream().map(RespuestaCliente::desde).toList();
    }

    @Transactional(readOnly = true)
    public RespuestaCliente obtener(Long id) {
        return RespuestaCliente.desde(buscar(id));
    }

    public RespuestaCliente crear(SolicitudCliente solicitud) {
        Cliente cliente = new Cliente();
        copiar(solicitud, cliente);
        return RespuestaCliente.desde(clientes.save(cliente));
    }

    public RespuestaCliente actualizar(Long id, SolicitudCliente solicitud) {
        Cliente cliente = buscar(id);
        copiar(solicitud, cliente);
        return RespuestaCliente.desde(cliente);
    }

    public void eliminar(Long id) {
        Cliente cliente = buscar(id);
        if (rentas.existsByClienteId(id)) {
            throw new ReglaNegocioExcepcion("No se puede eliminar un cliente con rentas registradas");
        }
        clientes.delete(cliente);
    }

    private Cliente buscar(Long id) {
        return clientes.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("Cliente no encontrado"));
    }

    private void copiar(SolicitudCliente solicitud, Cliente cliente) {
        if (Period.between(solicitud.fechaNacimiento(), LocalDate.now()).getYears() < edadMinima) {
            throw new ReglaNegocioExcepcion("El cliente debe tener al menos " + edadMinima + " años");
        }
        cliente.setNombreCompleto(solicitud.nombreCompleto().trim());
        cliente.setDireccion(solicitud.direccion().trim());
        cliente.setFechaNacimiento(solicitud.fechaNacimiento());
        cliente.setTelefono(solicitud.telefono());
    }
}
