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
 *
 * @author Eduardo Planelles
 */
public class CuentaMemoriaDAO implements RepositorioCuentas {

    private ArrayList<Cuenta> cuentas = new ArrayList<>();

    @Override
    public ArrayList<Cuenta> listar() {
        return copiar(cuentas);
    }

    @Override
    public void guardarTodas(ArrayList<Cuenta> nuevas) {
        cuentas = copiar(nuevas);
    }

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
