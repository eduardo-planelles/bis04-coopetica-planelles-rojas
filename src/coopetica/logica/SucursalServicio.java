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
 * Registra, modifica y busca las sucursales de la cooperativa.
 *
 * @author Eduardo Planelles
 */
public class SucursalServicio {

    private final SucursalArchivoDAO dao;

    /**
     * Crea el servicio con el archivo de sucursales.
     *
     * @param dao acceso al archivo de sucursales
     */
    public SucursalServicio(SucursalArchivoDAO dao) {
        this.dao = dao;
    }

    /**
     * Devuelve todas las sucursales del archivo.
     *
     * @return la lista de sucursales
     * @throws IOException si no se puede leer el archivo
     */
    public ArrayList<Sucursal> listar() throws IOException {
        return dao.listar();
    }

    /**
     * Agrega una sucursal nueva y guarda el archivo.
     *
     * @param s sucursal nueva
     * @return "OK" si se registro
     * @throws IOException si no se puede leer o escribir el archivo
     * @throws IllegalArgumentException si es null o el codigo ya
     * existe
     */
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

    /**
     * Reemplaza la sucursal que tiene el mismo codigo y guarda el archivo.
     *
     * @param s sucursal con los datos nuevos
     * @return "OK" si se modifico
     * @throws IOException si no se puede leer o escribir el archivo
     * @throws IllegalArgumentException si es null o el codigo no
     * existe
     */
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

    /**
     * Busca una sucursal por codigo, sin importar mayusculas.
     *
     * @param codigo codigo de la sucursal
     * @return la sucursal con ese codigo, o null si no existe
     * @throws IOException si no se puede leer el archivo
     */
    public Sucursal buscar(String codigo) throws IOException {
        for (Sucursal s : dao.listar()) {
            if (s.getCodigo().equalsIgnoreCase(codigo)) {
                return s;
            }
        }
        return null;
    }
}
