package com.taller;

import com.taller.excepciones.PatenteInvalidaException;
import com.taller.excepciones.PresupuestoInvalidoException;
import com.taller.modelo.Auto;
import com.taller.modelo.Cliente;
import com.taller.modelo.DetalleServicio;
import com.taller.modelo.EstadoOrden;
import com.taller.modelo.Mecanico;
import com.taller.modelo.Moto;
import com.taller.modelo.OrdenReparacion;
import com.taller.modelo.Persona;
import com.taller.modelo.Vehiculo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ModeloTest {

    @Test
    void polimorfismoAutoYMotoTienenTarifasDistintas() throws Exception {
        Vehiculo auto = new Auto("AB1234", "Kia", "Rio", 2018, 4);
        Vehiculo motoChica = new Moto("CD5678", "Honda", "CB125", 2019, 125);
        Vehiculo motoGrande = new Moto("EF9012", "Yamaha", "MT-07", 2022, 689);
        assertEquals(25000, auto.calcularTarifaBaseRevision());
        assertEquals(12000, motoChica.calcularTarifaBaseRevision());
        assertEquals(18000, motoGrande.calcularTarifaBaseRevision());
    }

    @Test
    void herenciaAutoUsaAtributosDeVehiculoYNormalizaPatente() throws Exception {
        Auto auto = new Auto("ab-12 34", "Kia", "Rio", 2018, 4);
        assertEquals("AB1234", auto.getPatente());
        assertEquals("Kia", auto.getMarca());
        assertEquals("AUTO", auto.getTipo());
    }

    @Test
    void personasTienenRolDistinto() {
        Persona cliente = new Cliente("1-9", "Ana", "", "", "");
        Persona mecanico = new Mecanico("2-7", "Luis", "", "", "Frenos");
        assertEquals("Cliente", cliente.obtenerRol());
        assertEquals("Mecánico de Frenos", mecanico.obtenerRol());
    }

    @Test
    void patenteVaciaLanzaPatenteInvalidaException() {
        assertThrows(PatenteInvalidaException.class, () -> new Auto("  ", "Kia", "Rio", 2018, 4));
    }

    @Test
    void patenteMalEscritaLanzaPatenteInvalidaException() {
        assertThrows(PatenteInvalidaException.class, () -> new Moto("123456", "Honda", "XR", 2020, 150));
    }

    @Test
    void agregacionClienteGuardaSusVehiculosSinPerderlosAlQuitarlos() throws Exception {
        Cliente cliente = new Cliente("1-9", "Ana", "", "", "");
        Auto auto = new Auto("AB1234", "Kia", "Rio", 2018, 4);
        cliente.agregarVehiculo(auto);
        assertEquals(1, cliente.getVehiculos().size());
        assertEquals("1-9", auto.getRutDueno());
        cliente.getVehiculos().clear();
        assertEquals("AB1234", auto.getPatente()); // el vehículo sigue existiendo
    }

    @Test
    void ordenCalculaSubtotalIvaYTotal() throws Exception {
        OrdenReparacion orden = new OrdenReparacion(new Auto("AB1234", "Kia", "Rio", 2018, 4));
        orden.agregarDetalle(new DetalleServicio("Aceite", 20000));
        orden.agregarDetalle(new DetalleServicio("Filtro", 30000));
        assertEquals(50000, orden.calcularSubtotal(), 0.001);
        assertEquals(9500, orden.calcularIVA(), 0.001);
        assertEquals(59500, orden.calcularTotal(), 0.001);
    }

    @Test
    void precioCeroONegativoLanzaPresupuestoInvalidoException() {
        assertThrows(PresupuestoInvalidoException.class, () -> new DetalleServicio("Gratis", 0));
        assertThrows(PresupuestoInvalidoException.class, () -> new DetalleServicio("Negativo", -500));
    }

    @Test
    void cerrarOrdenSinTrabajosLanzaPresupuestoInvalidoException() throws Exception {
        OrdenReparacion orden = new OrdenReparacion(new Auto("AB1234", "Kia", "Rio", 2018, 4));
        assertThrows(PresupuestoInvalidoException.class, () -> orden.cambiarEstado(EstadoOrden.FINALIZADO));
        assertEquals(EstadoOrden.PENDIENTE, orden.getEstado());
    }
}
