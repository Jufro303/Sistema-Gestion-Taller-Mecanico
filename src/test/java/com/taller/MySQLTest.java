package com.taller;

import com.taller.modelo.Auto;
import com.taller.modelo.Cliente;
import com.taller.modelo.DetalleServicio;
import com.taller.modelo.EstadoOrden;
import com.taller.modelo.OrdenReparacion;
import com.taller.persistencia.ClienteDAO;
import com.taller.persistencia.ConexionMySQL;
import com.taller.persistencia.OrdenDAO;
import com.taller.persistencia.VehiculoDAO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** Guarda y lee en MySQL de verdad. Si MySQL no está disponible, la prueba se omite. */
class MySQLTest {
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final VehiculoDAO vehiculoDAO = new VehiculoDAO();
    private final OrdenDAO ordenDAO = new OrdenDAO();

    @BeforeEach
    void preparar() throws Exception {
        boolean disponible;
        try (Connection c = ConexionMySQL.obtener()) {
            disponible = true;
        } catch (SQLException e) {
            disponible = false;
        }
        assumeTrue(disponible, "MySQL no disponible");
        limpiar();
    }

    @AfterEach
    void limpiar() throws Exception {
        try (Connection c = ConexionMySQL.obtener()) {
            c.createStatement().executeUpdate("DELETE FROM ordenes_reparacion WHERE patente = 'ZZ9999'");
        } catch (SQLException ignorada) {
            return;
        }
        vehiculoDAO.eliminar("ZZ9999");
        clienteDAO.eliminar("99-9");
    }

    @Test
    void guardaYLeeOrdenConDetallesYLaBorra() throws Exception {
        Cliente cliente = new Cliente("99-9", "Prueba", "1", "p@mail.cl", "Calle");
        clienteDAO.guardar(cliente);
        Auto auto = new Auto("ZZ9999", "Kia", "Rio", 2018, 4);
        cliente.agregarVehiculo(auto);
        vehiculoDAO.guardar(auto);

        OrdenReparacion orden = new OrdenReparacion(auto);
        orden.agregarDetalle(new DetalleServicio("Aceite", 20000));
        orden.agregarDetalle(new DetalleServicio("Filtro", 30000));
        ordenDAO.guardar(orden);

        OrdenReparacion leida = ordenDAO.buscarPorId(orden.getId()).orElseThrow();
        assertEquals(2, leida.getDetalles().size());
        assertEquals(59500, leida.calcularTotal(), 0.001);

        orden.cambiarEstado(EstadoOrden.FINALIZADO);
        ordenDAO.actualizar(orden);
        assertEquals(EstadoOrden.FINALIZADO, ordenDAO.buscarPorId(orden.getId()).orElseThrow().getEstado());

        ordenDAO.eliminar(orden.getId());
        assertTrue(ordenDAO.buscarPorId(orden.getId()).isEmpty());
    }

    @Test
    void alBorrarElClienteSusVehiculosSiguenExistiendo() throws Exception {
        Cliente cliente = new Cliente("99-9", "Prueba", "1", "p@mail.cl", "Calle");
        clienteDAO.guardar(cliente);
        Auto auto = new Auto("ZZ9999", "Kia", "Rio", 2018, 4);
        cliente.agregarVehiculo(auto);
        vehiculoDAO.guardar(auto);

        clienteDAO.eliminar("99-9");

        assertTrue(vehiculoDAO.buscarPorId("ZZ9999").isPresent());
    }
}
