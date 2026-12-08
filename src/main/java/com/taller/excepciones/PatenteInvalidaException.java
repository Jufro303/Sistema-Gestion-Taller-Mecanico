package com.taller.excepciones;

/** Patente vacía o con formato incorrecto. */
public class PatenteInvalidaException extends Exception {
    public PatenteInvalidaException(String mensaje) {
        super(mensaje);
    }
}
