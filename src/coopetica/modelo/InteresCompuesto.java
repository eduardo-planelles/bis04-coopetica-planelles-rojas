/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.modelo;

/**
 * Interes compuesto: cada mes el interes se suma al monto y tambien gana
 * interes.
 *
 * @author Eduardo Planelles
 */
public class InteresCompuesto implements TasaInteres {

    public static final String CODIGO = "COMPUESTO";

    /**
     * Calcula el total como monto * (1 + tasaAnual / 12) elevado a plazoMeses.
     *
     * @param monto monto del prestamo
     * @param plazoMeses plazo en meses
     * @param tasaAnual tasa de interes anual
     * @return el total a pagar
     */
    @Override
    public double calcularTotal(double monto, int plazoMeses, double tasaAnual) {
        double tasaMensual = tasaAnual / 12;
        return monto * Math.pow(1 + tasaMensual, plazoMeses);
    }

    /**
     * Devuelve el codigo del interes compuesto.
     *
     * @return "COMPUESTO"
     */
    @Override
    public String getCodigo() {
        return CODIGO;
    }

    /**
     * Devuelve el nombre para mostrar en pantalla.
     *
     * @return "Interes compuesto"
     */
    @Override
    public String toString() {
        return "Interes compuesto";
    }
}
