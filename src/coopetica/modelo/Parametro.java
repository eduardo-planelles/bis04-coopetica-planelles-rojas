/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.modelo;

import java.util.Objects;

/**
 *
 * @author Eduardo Planelles
 */
public class Parametro {

    public static final String LIMITE_SOBREGIRO = "LIMITE_SOBREGIRO";
    public static final String TASA_SIMPLE = "TASA_SIMPLE";
    public static final String TASA_COMPUESTO = "TASA_COMPUESTO";
    public static final String TASA_AHORRO = "TASA_AHORRO";

    private final String tipo;
    private final double valor;
    private boolean activo;

    public Parametro(String tipo, double valor) {
        this(tipo, valor, true);
    }

    public Parametro(String tipo, double valor, boolean activo) {
        if (!LIMITE_SOBREGIRO.equals(tipo) && !TASA_SIMPLE.equals(tipo) && !TASA_COMPUESTO.equals(tipo)
                && !TASA_AHORRO.equals(tipo)) {
            throw new IllegalArgumentException("Tipo de parametro inexistente: " + tipo);
        }
        if (!Double.isFinite(valor) || valor < 0) {
            if (LIMITE_SOBREGIRO.equals(tipo)) {
                throw new IllegalArgumentException("El limite de sobregiro no puede ser negativo.");
            }
            throw new IllegalArgumentException("La tasa de interes no puede ser negativa.");
        }
        this.tipo = tipo;
        this.valor = valor;
        this.activo = activo;
    }

    public String getTipo() {
        return tipo;
    }

    public double getValor() {
        return valor;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public boolean esTasa() {
        return !LIMITE_SOBREGIRO.equals(tipo);
    }

    public String getDescripcion() {
        if (LIMITE_SOBREGIRO.equals(tipo)) {
            return "Limite de sobregiro (cuenta corriente)";
        }
        if (TASA_SIMPLE.equals(tipo)) {
            return "Tasa anual interes simple (prestamos)";
        }
        if (TASA_AHORRO.equals(tipo)) {
            return "Tasa anual cuenta de ahorro (cuentas)";
        }
        return "Tasa anual interes compuesto (prestamos)";
    }

    public static String tipoDeTasa(TasaInteres tipoInteres) {
        if (tipoInteres instanceof InteresCompuesto) {
            return TASA_COMPUESTO;
        }
        return TASA_SIMPLE;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Parametro)) {
            return false;
        }
        Parametro p = (Parametro) otro;
        return tipo.equals(p.tipo) && Double.compare(valor, p.valor) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(tipo, valor);
    }

    @Override
    public String toString() {
        return getDescripcion() + ": " + valor;
    }
}
