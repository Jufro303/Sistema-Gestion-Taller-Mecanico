package com.taller.modelo;

import java.util.ArrayList;
import java.util.List;

/** AGREGACIÓN: el cliente tiene una lista de vehículos, pero los vehículos existen sin él. */
public class Cliente extends Persona {
    private final String direccion;
    private final List<Vehiculo> vehiculos = new ArrayList<>();

    public Cliente(String rut, String nombre, String telefono, String correo, String direccion) {
        super(rut, nombre, telefono, correo);
        this.direccion = direccion;
    }

    public void agregarVehiculo(Vehiculo v) {
        v.setRutDueno(getRut());
        vehiculos.add(v);
    }

    public List<Vehiculo> getVehiculos() { return vehiculos; }

    public String getDireccion() { return direccion; }

    @Override
    public String obtenerRol() {
        return "Cliente";
    }
}
