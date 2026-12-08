/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.modelo;

/**
 *
 * @author Eduardo Planelles
 */
public class CuentaCorriente extends Cuenta {

    private final double limiteSobregiro;

    public CuentaCorriente(String numero, String cedulaAsociado, double saldo, double limiteSobregiro) {
        super(numero, cedulaAsociado, saldo);
        if (!Double.isFinite(limiteSobregiro) || limiteSobregiro < 0
                || saldo < -limiteSobregiro) {
            throw new IllegalArgumentException("Saldo o limite invalidos.");
        }
        this.limiteSobregiro = limiteSobregiro;
    }

    public double getLimiteSobregiro() {
        return limiteSobregiro;
    }

    @Override
    public boolean retirar(double monto) {
        if (!montoValido(monto) || getSaldo() - monto < -limiteSobregiro) {
            return false;
        }
        setSaldo(getSaldo() - monto);
        return true;
    }

    @Override
    public String getTipo() {
        return "Corriente";
    }

    @Override
    public String toString() {
        return super.toString() + " - sobregiro " + limiteSobregiro;
    }

}
