/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.excepciones;

/**
 *
 * @author EDUARDOJOSEPLANELLES
 */
public class MontoInvalidoException extends CoopeTicaException {

    public void depositarAporte(double monto) throws MontoInvalidoException {
        if (!Double.isFinite(monto) || monto <= 0) {
            throw new MontoInvalidoException("El monto debe ser mayor a cero");
        }

    }
}
