/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.modelo;

/**
 * Cuenta de ahorro: gana interes y su saldo nunca queda en negativo.
 *
 * @author Eduardo Planelles
 */
public class CuentaAhorro extends Cuenta {

    private final double tasaInteres;

    /**
     * Crea una cuenta de ahorro.
     *
     * @param numero numero de la cuenta
     * @param cedulaAsociado cedula del asociado titular
     * @param saldo saldo inicial, no puede ser negativo
     * @param tasaInteres tasa de interes anual, no puede ser negativa
     * @throws IllegalArgumentException si el saldo o la tasa no son validos
     */
    public CuentaAhorro(String numero, String cedulaAsociado, double saldo, double tasaInteres) {
        super(numero, cedulaAsociado, saldo);
        if (saldo < 0 || !Double.isFinite(tasaInteres) || tasaInteres < 0) {
            throw new IllegalArgumentException("Saldo o tasa invalidos.");
        }
        this.tasaInteres = tasaInteres;
    }

    /**
     * Devuelve la tasa de interes anual de la cuenta.
     *
     * @return la tasa de interes
     */
    public double getTasaInteres() {
        return tasaInteres;
    }

    /**
     * Calcula el interes de un mes sobre el saldo actual (tasa anual / 12).
     *
     * @return el interes mensual
     */
    public double calcularInteresMensual() {
        return getSaldo() * tasaInteres / 12;
    }

    /**
     * Resta el monto del saldo si alcanza el saldo disponible.
     *
     * @param monto monto a retirar
     * @return true si se pudo retirar; false si el monto no es valido o
     * supera el saldo
     */
    @Override
    public boolean retirar(double monto) {
        if (!montoValido(monto) || monto > getSaldo()) {
            return false;
        }
        setSaldo(getSaldo() - monto);
        return true;
    }

    /**
     * Devuelve el tipo de cuenta.
     *
     * @return "Ahorro"
     */
    @Override
    public String getTipo() {
        return "Ahorro";
    }

    /**
     * Devuelve los datos de la cuenta con el interes mensual redondeado.
     *
     * @return los datos de la cuenta y su interes mensual
     */
    @Override
    public String toString() {
        return super.toString() + " - interes mensual " + Math.round(calcularInteresMensual());
    }
}
