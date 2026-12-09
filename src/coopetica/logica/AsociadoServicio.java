/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.logica;

import coopetica.datos.AsociadoArchivoDAO;
import coopetica.excepciones.CoopeTicaException;
import coopetica.excepciones.MontoInvalidoException;
import coopetica.excepciones.SaldoInsuficienteException;
import coopetica.modelo.Asociado;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Eduardo Planelles
 */
public class AsociadoServicio {

    private final AsociadoArchivoDAO dao;
    private final SucursalServicio sucursales;

    public AsociadoServicio(AsociadoArchivoDAO dao, SucursalServicio sucursales) {
        this.dao = dao;
        this.sucursales = sucursales;
    }

    public List<Asociado> listar() throws IOException {
        return dao.listar();
    }

    public String registrar(Asociado a) throws IOException {
        if (a == null
                || a.getCedula() == null
                || a.getCedula().isBlank()
                || a.getNombre() == null
                || a.getNombre().isBlank()) {
            throw new IllegalArgumentException("La cedula y el nombre son obligatorios");
        }
        if (a.getCedula().contains(",") || a.getNombre().contains(",")) {
            throw new IllegalArgumentException("La cedula y el nombre no pueden llevar comas");
        }
        if (a.getNumeroAsociado() == null || !a.getNumeroAsociado().matches("\\d+")) {
            throw new IllegalArgumentException("El numero de asociado es obligatorio y solo lleva digitos");
        }
        double saldo = a.getSaldoAportes();
        if (saldo < 0) {
            throw new IllegalArgumentException("El saldo de aportes no puede ser negativo");
        }
        if (sucursales.buscar(a.getSucursal().getCodigo()) == null) {
            throw new IllegalArgumentException("La sucursal " + a.getSucursal().getCodigo() + " no existe");
        }
        for (Asociado existente : dao.listar()) {
            if (a.getCedula().equalsIgnoreCase(existente.getCedula())) {
                throw new IllegalArgumentException("La cedula ya existe");
            }
            if (a.getNumeroAsociado().equals(existente.getNumeroAsociado())) {
                throw new IllegalArgumentException("El numero de asociado ya existe");
            }
        }

        dao.agregar(a);
        return "OK";
    }

    public Asociado buscarPorCedula(String cedula) throws IOException {
        for (Asociado existente : dao.listar()) {
            if (existente.getCedula().equalsIgnoreCase(cedula)) {
                return existente;
            }
        }
        return null;
    }

    public Asociado buscarPorNumero(String numeroAsociado) throws IOException {
        for (Asociado existente : dao.listar()) {
            if (existente.getNumeroAsociado().equals(numeroAsociado)) {
                return existente;
            }
        }
        return null;
    }

    public String siguienteNumero() throws IOException {
        int mayor = 1000;
        for (Asociado a : dao.listar()) {
            try {
                int numero = Integer.parseInt(a.getNumeroAsociado());
                if (numero > mayor) {
                    mayor = numero;
                }
            } catch (NumberFormatException e) {
                // un numero con otro formato no cuenta para el consecutivo
            }
        }
        mayor++;
        return String.valueOf(mayor);
    }

    public boolean existe(String cedula) throws IOException {
        return buscarPorCedula(cedula) != null;
    }

    public List<Asociado> listarPorSucursal(String codigoSucursal) throws IOException {
        List<Asociado> lista = new ArrayList<>();
        for (Asociado a : dao.listar()) {
            if (a.getSucursal().getCodigo().equals(codigoSucursal)) {
                lista.add(a);
            }
        }
        return lista;
    }

    public void depositarAporte(String cedula, double monto) throws IOException, CoopeTicaException {
        List<Asociado> lista = dao.listar();
        Asociado a = buscarEn(lista, cedula);
        a.depositarAporte(monto);
        dao.guardarTodos(lista);
    }

    public void retirarAporte(String cedula, double monto) throws IOException, CoopeTicaException {
        List<Asociado> lista = dao.listar();
        Asociado a = buscarEn(lista, cedula);
        a.retirarAporte(monto);
        dao.guardarTodos(lista);
    }

    private Asociado buscarEn(List<Asociado> lista, String cedula) throws CoopeTicaException {
        for (Asociado a : lista) {
            if (a.getCedula().equalsIgnoreCase(cedula)) {
                return a;
            }
        }
        throw new CoopeTicaException("No existe un asociado con la cedula " + cedula);
    }
}
