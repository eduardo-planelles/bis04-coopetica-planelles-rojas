/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.excepciones;

/**
 *
 * @author EDUARDOJOSEPLANELLES
 */
public class CoopeTicaException extends Exception {

    /**
     * @param mensaje explicacion del error para el usuario
     */
    public CoopeTicaException(String mensaje) {
        super(mensaje);
    }
}
