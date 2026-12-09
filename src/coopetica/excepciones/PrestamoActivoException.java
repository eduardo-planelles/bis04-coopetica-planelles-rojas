/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.excepciones;

/**
 * Se lanza cuando el asociado ya tiene un prestamo activo y pide otro.
 *
 * @author Eduardo Planelles
 */
public class PrestamoActivoException extends CoopeTicaException {

    /**
     * Crea la excepcion con el mensaje que se le muestra al usuario.
     *
     * @param mensaje el mensaje del error
     */
    public PrestamoActivoException(String mensaje) {
        super(mensaje);
    }
}
