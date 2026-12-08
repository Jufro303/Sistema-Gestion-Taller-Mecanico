package com.taller.modelo;

import com.taller.excepciones.PatenteInvalidaException;

/** Clase abstracta: de aquí heredan Auto y Moto. */
public abstract class Vehiculo {
    private final String patente;
    private final String marca;
    private final String modelo;
    private final int anio;
    private String rutDueno;

    protected Vehiculo(String patente, String marca, String modelo, int anio) throws PatenteInvalidaException {
        if (patente == null || patente.isBlank()) {
            throw new PatenteInvalidaException("La patente no puede estar vacía.");
        }
        String limpia = patente.replaceAll("[\\s-]", "").toUpperCase();
        // Formato antiguo AB1234 o nuevo BCDF12
        if (!limpia.matches("[A-Z]{2}\\d{4}|[A-Z]{4}\\d{2}")) {
            throw new PatenteInvalidaException("Patente inválida. Ejemplos válidos: AB1234 o BCDF12.");
        }
        this.patente = limpia;
        this.marca = marca;
        this.modelo = modelo;
        this.anio = anio;
    }

    /** Cada tipo de vehículo cobra distinta tarifa por la revisión. */
    public abstract double calcularTarifaBaseRevision();

    /** "AUTO" o "MOTO" (así se guarda en MySQL). */
    public abstract String getTipo();

    public String getPatente() { return patente; }

    public String getMarca() { return marca; }

    public String getModelo() { return modelo; }

    public int getAnio() { return anio; }

    public String getRutDueno() { return rutDueno; }

    public void setRutDueno(String rutDueno) { this.rutDueno = rutDueno; }

    @Override
    public String toString() {
        return patente + " - " + marca + " " + modelo;
    }
}
