package com.taller.excepciones;

/** Se busca una orden con un número que no existe. */
public class OrdenNoEncontradaException extends Exception {
    public OrdenNoEncontradaException(int id) {
        super("No existe una orden con el número " + id + ".");
    }
}
