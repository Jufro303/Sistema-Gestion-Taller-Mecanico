package com.taller.modelo;

public class Mecanico extends Persona {
    private final String especialidad;

    public Mecanico(String rut, String nombre, String telefono, String correo, String especialidad) {
        super(rut, nombre, telefono, correo);
        this.especialidad = especialidad;
    }

    public String getEspecialidad() { return especialidad; }

    @Override
    public String obtenerRol() {
        return "Mecánico de " + especialidad;
    }
}
