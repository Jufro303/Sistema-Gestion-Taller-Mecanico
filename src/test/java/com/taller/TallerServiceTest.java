package com.taller;

import com.taller.excepciones.OrdenNoEncontradaException;
import com.taller.modelo.Auto;
import com.taller.modelo.DetalleServicio;
import com.taller.modelo.EstadoOrden;
import com.taller.modelo.Moto;
import com.taller.modelo.OrdenReparacion;
import com.taller.modelo.Vehiculo;
import com.taller.servicio.TallerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Las consultas con Streams trabajan sobre listas, así que no necesitan MySQL. */
class TallerServiceTest {
    private final TallerService servicio = new TallerService(null, null, null);
    private List<OrdenReparacion> ordenes;

    private static OrdenReparacion orden(int id, EstadoOrden estado, double precio) throws Exception {
        return new OrdenReparacion(id, new Auto("AB1234", "Kia", "Rio", 2018, 4), estado,
                List.of(new DetalleServicio("Trabajo", precio)));
    }

    @BeforeEach
    void preparar() throws Exception {
        ordenes = List.of(orden(1, EstadoOrden.PENDIENTE, 10000), orden(2, EstadoOrden.EN_PROCESO, 90000),
                orden(3, EstadoOrden.FINALIZADO, 20000), orden(4, EstadoOrden.FINALIZADO, 40000));
    }

    @Test
    void buscarOrdenInexistenteLanzaOrdenNoEncontradaException() {
        OrdenNoEncontradaException ex = assertThrows(OrdenNoEncontradaException.class,
                () -> servicio.buscarOrden(ordenes, 99));
        assertTrue(ex.getMessage().contains("99"));
    }

    @Test
    void buscarOrdenExistenteLaDevuelve() throws Exception {
        assertEquals(3, servicio.buscarOrden(ordenes, 3).getId());
    }

    @Test
    void streamFiltraSoloOrdenesActivas() {
        List<OrdenReparacion> activas = servicio.filtrarOrdenesActivas(ordenes);
        assertEquals(2, activas.size());
        assertTrue(activas.stream().noneMatch(o -> o.getEstado() == EstadoOrden.FINALIZADO));
    }

    @Test
    void streamSumaIngresosSoloDeOrdenesFinalizadasConIva() {
        assertEquals(60000 * 1.19, servicio.calcularIngresos(ordenes), 0.001);
    }

    @Test
    void streamOrdenaDeMasCaraAMasBarata() {
        List<Integer> ids = servicio.ordenarPorCosto(ordenes).stream().map(OrdenReparacion::getId).toList();
        assertEquals(List.of(2, 4, 3, 1), ids);
    }

    @Test
    void streamBuscaVehiculosPorPatente() throws Exception {
        List<Vehiculo> vehiculos = List.of(new Auto("AB1234", "Kia", "Rio", 2018, 4),
                new Moto("CD5678", "Honda", "CB125", 2019, 125));
        List<Vehiculo> encontrados = servicio.buscarVehiculosPorPatente(vehiculos, "cd-56");
        assertEquals(1, encontrados.size());
        assertEquals("CD5678", encontrados.get(0).getPatente());
    }

    @Test
    void resumenIncluyeElTotalConIva() throws Exception {
        String resumen = servicio.resumenOrden(orden(7, EstadoOrden.PENDIENTE, 100000));
        assertTrue(resumen.contains("AB1234"));
        assertTrue(resumen.contains("119"), "Debe mostrar el total con IVA (119 mil)");
    }
}
