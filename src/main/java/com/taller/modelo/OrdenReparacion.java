package com.taller.modelo;

import com.taller.excepciones.PresupuestoInvalidoException;

import java.util.ArrayList;
import java.util.List;

/** COMPOSICIÓN: la orden guarda sus DetalleServicio; si se borra la orden, se borran sus detalles. */
public class OrdenReparacion implements Facturable {
    private static final double IVA = 0.19;

    private int id;
    private final Vehiculo vehiculo;
    private EstadoOrden estado;
    private final List<DetalleServicio> detalles = new ArrayList<>();

    /** Orden nueva: parte PENDIENTE. */
    public OrdenReparacion(Vehiculo vehiculo) {
        this(0, vehiculo, EstadoOrden.PENDIENTE, List.of());
    }

    /** Orden leída desde la base de datos. */
    public OrdenReparacion(int id, Vehiculo vehiculo, EstadoOrden estado, List<DetalleServicio> detalles) {
        this.id = id;
        this.vehiculo = vehiculo;
        this.estado = estado;
        this.detalles.addAll(detalles);
    }

    public void agregarDetalle(DetalleServicio d) {
        if (estado == EstadoOrden.FINALIZADO) {
            throw new IllegalStateException("La orden ya está finalizada, no se pueden agregar trabajos.");
        }
        detalles.add(d);
    }

    public void cambiarEstado(EstadoOrden nuevo) throws PresupuestoInvalidoException {
        if (nuevo == EstadoOrden.FINALIZADO && detalles.isEmpty()) {
            throw new PresupuestoInvalidoException("No se puede cerrar una orden sin trabajos anotados.");
        }
        estado = nuevo;
    }

    @Override
    public double calcularSubtotal() {
        return detalles.stream().mapToDouble(DetalleServicio::getPrecio).sum();
    }

    @Override
    public double calcularIVA() {
        return calcularSubtotal() * IVA;
    }

    @Override
    public double calcularTotal() {
        return calcularSubtotal() + calcularIVA();
    }

    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public Vehiculo getVehiculo() { return vehiculo; }

    public EstadoOrden getEstado() { return estado; }

    public List<DetalleServicio> getDetalles() { return detalles; }
}
