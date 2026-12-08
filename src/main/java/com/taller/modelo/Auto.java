package com.taller.modelo;

import com.taller.excepciones.PatenteInvalidaException;

public class Auto extends Vehiculo {
    private final int puertas;

    public Auto(String patente, String marca, String modelo, int anio, int puertas) throws PatenteInvalidaException {
        super(patente, marca, modelo, anio);
        this.puertas = puertas;
    }

    public int getPuertas() { return puertas; }

    @Override
    public double calcularTarifaBaseRevision() {
        return 25000;
    }

    @Override
    public String getTipo() {
        return "AUTO";
    }
}
