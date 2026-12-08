package com.taller.modelo;

/** Clase abstracta: de aquí heredan Cliente y Mecanico. */
public abstract class Persona {
    private final String rut;
    private final String nombre;
    private final String telefono;
    private final String correo;

    protected Persona(String rut, String nombre, String telefono, String correo) {
        if (rut == null || rut.isBlank() || nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El RUT y el nombre son obligatorios.");
        }
        this.rut = rut.trim();
        this.nombre = nombre.trim();
        this.telefono = telefono;
        this.correo = correo;
    }

    public abstract String obtenerRol();

    public String getRut() { return rut; }

    public String getNombre() { return nombre; }

    public String getTelefono() { return telefono; }

    public String getCorreo() { return correo; }

    @Override
    public String toString() {
        return rut + " - " + nombre;
    }
}
