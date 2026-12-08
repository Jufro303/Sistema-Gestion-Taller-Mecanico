package com.taller.excepciones;

/** Precio menor o igual a cero, o cerrar una orden sin trabajos. */
public class PresupuestoInvalidoException extends Exception {
    public PresupuestoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
