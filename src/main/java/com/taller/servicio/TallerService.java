package com.taller.servicio;

import com.taller.excepciones.OrdenNoEncontradaException;
import com.taller.modelo.Cliente;
import com.taller.modelo.EstadoOrden;
import com.taller.modelo.OrdenReparacion;
import com.taller.modelo.Vehiculo;
import com.taller.persistencia.ClienteDAO;
import com.taller.persistencia.OrdenDAO;
import com.taller.persistencia.VehiculoDAO;

import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;

/** Lógica del taller. Las consultas sobre listas usan Java Streams. */
public class TallerService {
    private final ClienteDAO clienteDAO;
    private final VehiculoDAO vehiculoDAO;
    private final OrdenDAO ordenDAO;

    public TallerService(ClienteDAO clienteDAO, VehiculoDAO vehiculoDAO, OrdenDAO ordenDAO) {
        this.clienteDAO = clienteDAO;
        this.vehiculoDAO = vehiculoDAO;
        this.ordenDAO = ordenDAO;
    }

    // ---------- Base de datos ----------
    public void guardarCliente(Cliente c) throws SQLException { clienteDAO.guardar(c); }

    public void eliminarCliente(String rut) throws SQLException { clienteDAO.eliminar(rut); }

    public List<Cliente> listarClientes() throws SQLException { return clienteDAO.listarTodos(); }

    public void guardarVehiculo(Vehiculo v) throws SQLException { vehiculoDAO.guardar(v); }

    public void eliminarVehiculo(String patente) throws SQLException { vehiculoDAO.eliminar(patente); }

    public List<Vehiculo> listarVehiculos() throws SQLException { return vehiculoDAO.listarTodos(); }

    public void crearOrden(Vehiculo v) throws SQLException { ordenDAO.guardar(new OrdenReparacion(v)); }

    public void actualizarOrden(OrdenReparacion o) throws SQLException { ordenDAO.actualizar(o); }

    public void eliminarOrden(int id) throws SQLException { ordenDAO.eliminar(id); }

    public List<OrdenReparacion> listarOrdenes() throws SQLException { return ordenDAO.listarTodos(); }

    // ---------- Consultas con Streams ----------
    /** Busca una orden por número; si no existe lanza OrdenNoEncontradaException. */
    public OrdenReparacion buscarOrden(List<OrdenReparacion> ordenes, int id) throws OrdenNoEncontradaException {
        return ordenes.stream()
                .filter(o -> o.getId() == id)
                .findFirst()
                .orElseThrow(() -> new OrdenNoEncontradaException(id));
    }

    /** Órdenes PENDIENTE o EN_PROCESO. */
    public List<OrdenReparacion> filtrarOrdenesActivas(List<OrdenReparacion> ordenes) {
        return ordenes.stream()
                .filter(o -> o.getEstado() != EstadoOrden.FINALIZADO)
                .toList();
    }

    /** Total cobrado (con IVA) por las órdenes finalizadas. */
    public double calcularIngresos(List<OrdenReparacion> ordenes) {
        return ordenes.stream()
                .filter(o -> o.getEstado() == EstadoOrden.FINALIZADO)
                .mapToDouble(OrdenReparacion::calcularTotal)
                .sum();
    }

    /** De la reparación más cara a la más barata. */
    public List<OrdenReparacion> ordenarPorCosto(List<OrdenReparacion> ordenes) {
        return ordenes.stream()
                .sorted(Comparator.comparingDouble(OrdenReparacion::calcularTotal).reversed())
                .toList();
    }

    public List<Vehiculo> buscarVehiculosPorPatente(List<Vehiculo> vehiculos, String texto) {
        String buscado = texto.replaceAll("[\\s-]", "").toUpperCase();
        return vehiculos.stream()
                .filter(v -> v.getPatente().contains(buscado))
                .toList();
    }

    // ---------- Dependencia: la orden llega solo como parámetro, no se guarda ----------
    public String resumenOrden(OrdenReparacion o) {
        return String.format("Orden %d (%s) - Subtotal $%,.0f + IVA $%,.0f = Total $%,.0f",
                o.getId(), o.getVehiculo().getPatente(), o.calcularSubtotal(), o.calcularIVA(), o.calcularTotal());
    }
}
