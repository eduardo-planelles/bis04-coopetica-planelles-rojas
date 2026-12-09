/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.modelo;

/**
 * Cuenta corriente: se puede retirar hasta el limite de sobregiro.
 *
 * @author Eduardo Planelles
 */
public class CuentaCorriente extends Cuenta {

    private final double limiteSobregiro;

    /**
     * Crea una cuenta corriente.
     *
     * @param numero numero de la cuenta
     * @param cedulaAsociado cedula del asociado titular
     * @param saldo saldo inicial, puede ser negativo hasta el limite
     * @param limiteSobregiro monto maximo que el saldo puede quedar en negativo
     * @throws IllegalArgumentException si el limite es negativo o no es valido,
     * o si el saldo esta por debajo del limite
     */
    public CuentaCorriente(String numero, String cedulaAsociado, double saldo, double limiteSobregiro) {
        super(numero, cedulaAsociado, saldo);
        if (!Double.isFinite(limiteSobregiro) || limiteSobregiro < 0
                || saldo < -limiteSobregiro) {
            throw new IllegalArgumentException("Saldo o limite invalidos.");
        }
        this.limiteSobregiro = limiteSobregiro;
    }

    /**
     * Devuelve el limite de sobregiro de la cuenta.
     *
     * @return el limite de sobregiro
     */
    public double getLimiteSobregiro() {
        return limiteSobregiro;
    }

    /**
     * Resta el monto del saldo si no se pasa del limite de sobregiro.
     *
     * @param monto monto a retirar
     * @return true si se pudo retirar; false si el monto no es valido o
     * deja el saldo por debajo del limite
     */
    @Override
    public boolean retirar(double monto) {
        if (!montoValido(monto) || getSaldo() - monto < -limiteSobregiro) {
            return false;
        }
        setSaldo(getSaldo() - monto);
        return true;
    }

    /**
     * Devuelve el tipo de cuenta.
     *
     * @return "Corriente"
     */
    @Override
    public String getTipo() {
        return "Corriente";
    }

    /**
     * Devuelve los datos de la cuenta con su limite de sobregiro.
     *
     * @return los datos de la cuenta y el limite de sobregiro
     */
    @Override
    public String toString() {
        return super.toString() + " - sobregiro " + limiteSobregiro;
    }

}
