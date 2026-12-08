/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.logica;

import coopetica.datos.AsociadoArchivoDAO;
import coopetica.modelo.Asociado;
import java.io.IOException;
import java.util.List;

/**
 *
 * @author Eduardo Planelles
 */
public class AsociadoServicio {

    private final AsociadoArchivoDAO dao;

    public AsociadoServicio(AsociadoArchivoDAO dao) throws IOException {
        this.dao = dao;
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
        double saldo = a.getSaldoAportes();
        if (saldo < 0) {
            throw new IllegalArgumentException("El saldo de aportes no puede ser negativo");
        }
        for (Asociado existente : dao.listar()) {
            if (a.getCedula().equalsIgnoreCase(existente.getCedula())) {
                throw new IllegalArgumentException("La cedula ya existe");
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

    public boolean existe(String cedula) throws IOException {
        return buscarPorCedula(cedula) != null;
    }
}
