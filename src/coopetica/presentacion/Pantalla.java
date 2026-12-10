/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.presentacion;

import java.awt.Component;
import java.util.Locale;
import javax.swing.JOptionPane;

/**
 * Metodos de apoyo para las pantallas: formato de montos, lectura de numeros
 * y mensajes al usuario.
 *
 * @author Eduardo Planelles
 */
public final class Pantalla {

    private static final String TITULO = "CoopeTica";

    /**
     * No se crean objetos de esta clase; todos sus metodos son estaticos.
     */
    private Pantalla() {
    }

    /**
     * Da formato a un monto con separador de miles y dos decimales.
     *
     * @param valor el monto
     * @return el monto como texto, por ejemplo 1,500.50
     */
    public static String monto(double valor) {
        return String.format(Locale.US, "%,.2f", valor);
    }

    /**
     * Convierte una tasa decimal en porcentaje con dos decimales.
     *
     * @param tasa la tasa, por ejemplo 0.12
     * @return el porcentaje como texto, por ejemplo 12.00 %
     */
    public static String porcentaje(double tasa) {
        return String.format(Locale.US, "%.2f %%", tasa * 100);
    }

    /**
     * Convierte el texto de un campo en numero.
     *
     * @param texto lo que escribio el usuario
     * @param campo nombre del campo, para el mensaje de error
     * @return el numero leido
     * @throws IllegalArgumentException si el campo esta vacio,
     * lleva comas o no es un numero; el mensaje nombra el campo
     */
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

    /**
     * Muestra un mensaje de advertencia.
     *
     * @param padre la ventana o panel sobre el que se muestra
     * @param mensaje el texto del aviso
     */
    public static void aviso(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, TITULO, JOptionPane.WARNING_MESSAGE);
    }

    /**
     * Muestra un mensaje de error.
     *
     * @param padre la ventana o panel sobre el que se muestra
     * @param mensaje el texto del error
     */
    public static void error(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, TITULO, JOptionPane.ERROR_MESSAGE);
    }
}
