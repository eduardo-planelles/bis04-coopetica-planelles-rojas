/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.modelo;

/**
 * Interes simple: el interes se calcula siempre sobre el monto original.
 *
 * @author Eduardo Planelles
 */
public class InteresSimple implements TasaInteres {

    public static final String CODIGO = "SIMPLE";

    /**
     * Calcula el total como monto + monto * tasaAnual * plazoMeses / 12.
     *
     * @param monto monto del prestamo
     * @param plazoMeses plazo en meses
     * @param tasaAnual tasa de interes anual
     * @return el total a pagar
     */
    @Override
    public double calcularTotal(double monto, int plazoMeses, double tasaAnual) {
        return monto + monto * tasaAnual * plazoMeses / 12;
    }

    /**
     * Devuelve el codigo del interes simple.
     *
     * @return "SIMPLE"
     */
    @Override
    public String getCodigo() {
        return CODIGO;
    }

    /**
     * Devuelve el nombre para mostrar en pantalla.
     *
     * @return "Interes simple"
     */
    @Override
    public String toString() {
        return "Interes simple";
    }
}
