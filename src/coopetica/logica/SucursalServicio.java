/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.logica;

import coopetica.datos.SucursalArchivoDAO;
import coopetica.modelo.Sucursal;
import java.io.IOException;
import java.util.ArrayList;

/**
 *
 * @author Eduardo Planelles
 */
public class SucursalServicio {

    private final SucursalArchivoDAO dao;

    public SucursalServicio(SucursalArchivoDAO dao) {
        this.dao = dao;
    }

    public ArrayList<Sucursal> listar() throws IOException {
        return dao.listar();
    }

    public String registrar(Sucursal s) throws IOException {
        if (s == null) {
            throw new IllegalArgumentException("La sucursal es obligatoria");
        }
        ArrayList<Sucursal> lista = dao.listar();
        if (lista.contains(s)) {
            throw new IllegalArgumentException("Ya existe una sucursal con el codigo " + s.getCodigo());
        }
        lista.add(s);
        dao.guardarTodas(lista);
        return "OK";
    }

    public String modificar(Sucursal s) throws IOException {
        if (s == null) {
            throw new IllegalArgumentException("La sucursal es obligatoria");
        }
        ArrayList<Sucursal> lista = dao.listar();
        int posicion = lista.indexOf(s);
        if (posicion < 0) {
            throw new IllegalArgumentException("No existe una sucursal con el codigo " + s.getCodigo());
        }
        lista.set(posicion, s);
        dao.guardarTodas(lista);
        return "OK";
    }

    public Sucursal buscar(String codigo) throws IOException {
        for (Sucursal s : dao.listar()) {
            if (s.getCodigo().equalsIgnoreCase(codigo)) {
                return s;
            }
        }
        return null;
    }
}
