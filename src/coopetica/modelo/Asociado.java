/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.modelo;

/**
 *
 * @author edupl
 */
public class Asociado {
    private String cedula;
    private String nombre;
    private double saldoAportes;

    public Asociado(String cedula, String nombre, double saldoAportes) {
        this.cedula = cedula;
        this.nombre = nombre;
        this.saldoAportes = saldoAportes;
    }

    public String getCedula() {
        return cedula;
    }

    public String getNombre() {
        return nombre;
    }

    public double getSaldoAportes() {
        return saldoAportes;
    }

    public void setSaldoAportes(double saldoAportes) {
        this.saldoAportes = saldoAportes;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    @Override
    public String toString() {
        return "Asociado{" + "cedula=" + cedula + ", nombre=" + nombre + ", saldoAportes=" + saldoAportes + '}';
    }
    
    
       public void depositarAporte(double monto){// trows MontoInvalidoException, SaldoInsuficienteException{
// suma el monto al saldo de aportes; si el monto es <= 0 no cambia nada (regla 4)
// metodo ---> public void depositarAporte(double monto) throws MontoInvalidoException

// resta el monto del saldo; el saldo nunca queda negativo
//   monto <= 0      -> MontoInvalidoException
//   monto > saldo   -> SaldoInsuficienteException(saldoAportes, monto)
//   si hay error, el saldo queda igual   
   }
}
