/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.modelo;

import java.util.Objects;

/**
 * Cuenta de un asociado; cada tipo de cuenta define como se retira.
 *
 * @author Eduardo Planelles
 */
public abstract class Cuenta {

    private final String numero;
    private final String cedulaAsociado;
    private double saldo;

    /**
     * Crea la cuenta y quita los espacios del numero y de la cedula.
     *
     * @param numero numero de la cuenta
     * @param cedulaAsociado cedula del asociado titular
     * @param saldo saldo inicial
     * @throws IllegalArgumentException si el numero o la cedula vienen vacios o
     * con coma, o si el saldo no es un numero valido
     */
    protected Cuenta(String numero, String cedulaAsociado, double saldo) {
        if (numero == null || numero.isBlank() || numero.contains(",") || cedulaAsociado == null || cedulaAsociado.isBlank() || cedulaAsociado.contains(",") || !Double.isFinite(saldo)) {
            throw new IllegalArgumentException("Datos de cuenta invalidos.");
        }
        this.numero = numero.trim();
        this.cedulaAsociado = cedulaAsociado.trim();
        this.saldo = saldo;
    }

    /**
     * Devuelve el numero de la cuenta.
     *
     * @return el numero
     */
    public String getNumero() {
        return numero;
    }

    /**
     * Devuelve la cedula del asociado titular.
     *
     * @return la cedula
     */
    public String getCedulaAsociado() {
        return cedulaAsociado;
    }

    /**
     * Devuelve el saldo actual.
     *
     * @return el saldo
     */
    public double getSaldo() {
        return saldo;
    }

    /**
     * Cambia el saldo; lo usan las subclases al retirar.
     *
     * @param saldo saldo nuevo
     */
    protected void setSaldo(double saldo) {
        this.saldo = saldo;
    }

    /**
     * Revisa que el monto sea un numero valido y mayor a cero.
     *
     * @param monto monto a revisar
     * @return true si el monto es valido
     */
    protected boolean montoValido(double monto) {
        return Double.isFinite(monto) && monto > 0;
    }

    /**
     * Suma el monto al saldo.
     *
     * @param monto monto a depositar
     * @throws IllegalArgumentException si el monto no es valido o el saldo
     * resultante es demasiado grande
     */
    public void depositar(double monto) {
        if (!montoValido(monto) || !Double.isFinite(saldo + monto)) {
            throw new IllegalArgumentException("Monto invalido.");
        }
        saldo = saldo + monto;
    }

    /**
     * Resta el monto del saldo si cumple la regla del tipo de cuenta.
     *
     * @param monto monto a retirar
     * @return true si se pudo retirar
     */
    public abstract boolean retirar(double monto);

    /**
     * Devuelve el nombre del tipo de cuenta.
     *
     * @return el tipo de cuenta
     */
    public abstract String getTipo();

    /**
     * Compara dos cuentas por el numero.
     *
     * @param otro objeto a comparar
     * @return true si es una cuenta con el mismo numero
     */
    @Override
    public final boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Cuenta)) {
            return false;
        }
        Cuenta c = (Cuenta) otro;
        return this.numero.equals(c.numero);
    }

    /**
     * Calcula el hash a partir del numero de la cuenta.
     *
     * @return el hash de la cuenta
     */
    @Override
    public final int hashCode() {
        return Objects.hash(numero);
    }

    /**
     * Devuelve los datos de la cuenta en una linea.
     *
     * @return tipo, numero, cedula del asociado y saldo
     */
    @Override
    public String toString() {
        return getTipo() + " " + numero + " - asociado " + cedulaAsociado + " - saldo " + saldo;
    }
}
