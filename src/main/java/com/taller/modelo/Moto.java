package com.taller.modelo;

import com.taller.excepciones.PatenteInvalidaException;

public class Moto extends Vehiculo {
    private final int cilindrada;

    public Moto(String patente, String marca, String modelo, int anio, int cilindrada) throws PatenteInvalidaException {
        super(patente, marca, modelo, anio);
        this.cilindrada = cilindrada;
    }

    public int getCilindrada() { return cilindrada; }

    @Override
    public double calcularTarifaBaseRevision() {
        return cilindrada <= 250 ? 12000 : 18000;
    }

    @Override
    public String getTipo() {
        return "MOTO";
    }
}
