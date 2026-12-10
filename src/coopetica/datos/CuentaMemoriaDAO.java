/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.datos;

import coopetica.modelo.Cuenta;
import coopetica.modelo.CuentaAhorro;
import coopetica.modelo.CuentaCorriente;
import java.util.ArrayList;

/**
 * Guarda las cuentas en una lista en memoria, sin archivo; sirve para las
 * pruebas.
 *
 * @author Eduardo Planelles
 */
public class CuentaMemoriaDAO implements RepositorioCuentas {

    private ArrayList<Cuenta> cuentas = new ArrayList<>();

    /**
     * Devuelve una copia de las cuentas guardadas en memoria.
     *
     * @return la lista de cuentas
     */
    @Override
    public ArrayList<Cuenta> listar() {
        return copiar(cuentas);
    }

    /**
     * Reemplaza las cuentas en memoria por una copia de la lista recibida.
     *
     * @param nuevas la lista completa de cuentas
     */
    @Override
    public void guardarTodas(ArrayList<Cuenta> nuevas) {
        cuentas = copiar(nuevas);
    }

    /**
     * Crea una cuenta nueva igual por cada cuenta de la lista, para que los
     * cambios afuera no toquen lo guardado.
     *
     * @param origen la lista que se copia
     * @return la lista con las copias
     * @throws IllegalArgumentException si alguna cuenta no es de
     * ahorro ni corriente
     */
    private ArrayList<Cuenta> copiar(ArrayList<Cuenta> origen) {
        ArrayList<Cuenta> copia = new ArrayList<>();
        for (Cuenta c : origen) {
            if (c instanceof CuentaAhorro) {
                copia.add(new CuentaAhorro(c.getNumero(), c.getCedulaAsociado(), c.getSaldo(), ((CuentaAhorro) c).getTasaInteres()));
            } else {
                if (c instanceof CuentaCorriente) {
                    copia.add(new CuentaCorriente(c.getNumero(), c.getCedulaAsociado(), c.getSaldo(), ((CuentaCorriente) c).getLimiteSobregiro()));
                } else {
                    throw new IllegalArgumentException("Tipo de cuenta no soportado: " + c.getTipo());
                }
            }
        }
        return copia;
    }
}
