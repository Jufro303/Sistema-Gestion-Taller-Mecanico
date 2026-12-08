package com.taller.modelo;

import com.taller.excepciones.PresupuestoInvalidoException;

/** Un arreglo o repuesto con su precio. COMPOSICIÓN: solo existe dentro de una OrdenReparacion. */
public class DetalleServicio {
    private final String descripcion;
    private final double precio;

    public DetalleServicio(String descripcion, double precio) throws PresupuestoInvalidoException {
        if (precio <= 0) {
            throw new PresupuestoInvalidoException("El precio debe ser mayor a cero.");
        }
        if (descripcion == null || descripcion.isBlank()) {
            throw new PresupuestoInvalidoException("Escribe qué trabajo o repuesto es.");
        }
        this.descripcion = descripcion.trim();
        this.precio = precio;
    }

    public String getDescripcion() { return descripcion; }

    public double getPrecio() { return precio; }
}
