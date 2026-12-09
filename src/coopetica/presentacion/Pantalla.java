/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.presentacion;

import java.awt.Component;
import java.util.Locale;
import javax.swing.JOptionPane;

/**
 *
 * @author Eduardo Planelles
 */
public final class Pantalla {

    private static final String TITULO = "CoopeTica";

    private Pantalla() {
    }

    public static String monto(double valor) {
        return String.format(Locale.US, "%,.2f", valor);
    }

    public static String porcentaje(double tasa) {
        return String.format(Locale.US, "%.2f %%", tasa * 100);
    }

    public static double leerNumero(String texto, String campo) {
        String limpio = "";
        if (texto != null) {
            limpio = texto.trim();
        }
        if (limpio.isEmpty()) {
            throw new IllegalArgumentException(campo + ": el dato es obligatorio.");
        }
        if (limpio.contains(",")) {
            throw new IllegalArgumentException(campo + ": use punto decimal y sin separadores de miles, por ejemplo 1500.50.");
        }
        try {
            double valor = Double.parseDouble(limpio);
            if (!Double.isFinite(valor)) {
                throw new NumberFormatException();
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(campo + ": escriba un numero, por ejemplo 1500.50.");
        }
    }

    public static void aviso(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, TITULO, JOptionPane.WARNING_MESSAGE);
    }

    public static void error(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, TITULO, JOptionPane.ERROR_MESSAGE);
    }
}
