/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.modelo;

import java.util.Objects;

/**
 * Parametro de la cooperativa: el limite de sobregiro o una tasa de interes.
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

    /**
     * Crea un parametro activo.
     *
     * @param tipo LIMITE_SOBREGIRO, TASA_SIMPLE, TASA_COMPUESTO o TASA_AHORRO
     * @param valor valor del parametro
     * @throws IllegalArgumentException si el tipo no existe o el valor es
     * negativo o no es un numero
     */
    public Parametro(String tipo, double valor) {
        this(tipo, valor, true);
    }

    /**
     * Crea un parametro con su estado.
     *
     * @param tipo LIMITE_SOBREGIRO, TASA_SIMPLE, TASA_COMPUESTO o TASA_AHORRO
     * @param valor valor del parametro
     * @param activo true si el parametro esta activo
     * @throws IllegalArgumentException si el tipo no existe o el valor es
     * negativo o no es un numero
     */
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

    /**
     * Devuelve el tipo del parametro.
     *
     * @return el tipo
     */
    public String getTipo() {
        return tipo;
    }

    /**
     * Devuelve el valor del parametro.
     *
     * @return el valor
     */
    public double getValor() {
        return valor;
    }

    /**
     * Indica si el parametro esta activo.
     *
     * @return true si esta activo
     */
    public boolean isActivo() {
        return activo;
    }

    /**
     * Cambia el estado del parametro.
     *
     * @param activo true para activarlo, false para desactivarlo
     */
    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    /**
     * Indica si el parametro es una tasa de interes y no el limite de
     * sobregiro.
     *
     * @return true si es una tasa
     */
    public boolean esTasa() {
        return !LIMITE_SOBREGIRO.equals(tipo);
    }

    /**
     * Devuelve el nombre del parametro para mostrarlo en pantalla.
     *
     * @return la descripcion segun el tipo
     */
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

    /**
     * Devuelve el tipo de parametro de tasa que corresponde a un tipo de
     * interes.
     *
     * @param tipoInteres tipo de interes del prestamo
     * @return TASA_COMPUESTO si es interes compuesto; si no, TASA_SIMPLE
     */
    public static String tipoDeTasa(TasaInteres tipoInteres) {
        if (tipoInteres instanceof InteresCompuesto) {
            return TASA_COMPUESTO;
        }
        return TASA_SIMPLE;
    }

    /**
     * Compara dos parametros por su tipo y su valor.
     *
     * @param otro objeto a comparar
     * @return true si tienen el mismo tipo y el mismo valor
     */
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

    /**
     * Calcula el hash con el tipo y el valor, igual que equals.
     *
     * @return el hash del parametro
     */
    @Override
    public int hashCode() {
        return Objects.hash(tipo, valor);
    }

    /**
     * Devuelve la descripcion del parametro seguida de su valor.
     *
     * @return el parametro como texto
     */
    @Override
    public String toString() {
        return getDescripcion() + ": " + valor;
    }
}
