/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.logica;

import coopetica.datos.ParametrosArchivoDAO;
import coopetica.modelo.Parametro;
import coopetica.modelo.TasaInteres;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Lee y guarda los parametros del sistema (limite de sobregiro y tasas de
 * interes), cuidando que cada tipo tenga al menos un valor activo.
 *
 * @author Eduardo Planelles
 */
public class ParametroServicio {

    public static final double LIMITE_SOBREGIRO_INICIAL = 100000.0;
    public static final double TASA_INICIAL = 0.12;
    public static final double TASA_AHORRO_INICIAL = 0.03;

    private final ParametrosArchivoDAO dao;

    /**
     * Crea el servicio con el archivo de parametros.
     *
     * @param dao acceso al archivo de parametros
     */
    public ParametroServicio(ParametrosArchivoDAO dao) {
        this.dao = dao;
    }

    /**
     * Devuelve los parametros del archivo. Si un tipo no tiene ningun valor
     * activo, agrega o reactiva su valor inicial en la lista (sin guardarla).
     *
     * @return la lista de parametros
     * @throws IOException si no se puede leer el archivo
     */
    public ArrayList<Parametro> listar() throws IOException {
        ArrayList<Parametro> lista = dao.listar();
        asegurarActivo(lista, Parametro.LIMITE_SOBREGIRO, LIMITE_SOBREGIRO_INICIAL);
        asegurarActivo(lista, Parametro.TASA_SIMPLE, TASA_INICIAL);
        asegurarActivo(lista, Parametro.TASA_COMPUESTO, TASA_INICIAL);
        asegurarActivo(lista, Parametro.TASA_AHORRO, TASA_AHORRO_INICIAL);
        return lista;
    }

    /**
     * Revisa que el tipo tenga un valor activo en la lista; si no, reactiva el
     * valor inicial o lo agrega.
     *
     * @param lista parametros leidos del archivo
     * @param tipo tipo de parametro a revisar
     * @param valorInicial valor que se usa si el tipo no tiene ninguno activo
     */
    private void asegurarActivo(ArrayList<Parametro> lista, String tipo, double valorInicial) {
        for (Parametro p : lista) {
            if (p.getTipo().equals(tipo) && p.isActivo()) {
                return;
            }
        }
        Parametro inicial = new Parametro(tipo, valorInicial);
        int posicion = lista.indexOf(inicial);
        if (posicion >= 0) {
            lista.get(posicion).setActivo(true);
        } else {
            lista.add(inicial);
        }
    }

    /**
     * Devuelve los valores activos de un tipo de parametro, de menor a mayor.
     *
     * @param tipo tipo de parametro
     * @return la lista de valores activos ordenada
     * @throws IOException si no se puede leer el archivo
     */
    public ArrayList<Double> listarValores(String tipo) throws IOException {
        ArrayList<Double> valores = new ArrayList<>();
        for (Parametro p : listar()) {
            if (p.getTipo().equals(tipo) && p.isActivo()) {
                valores.add(p.getValor());
            }
        }
        Collections.sort(valores);
        return valores;
    }

    /**
     * Devuelve las tasas activas del tipo de interes (simple o compuesto), de
     * menor a mayor.
     *
     * @param tipoInteres tipo de interes del prestamo
     * @return la lista de tasas activas ordenada
     * @throws IOException si no se puede leer el archivo
     */
    public ArrayList<Double> listarTasas(TasaInteres tipoInteres) throws IOException {
        return listarValores(Parametro.tipoDeTasa(tipoInteres));
    }

    /**
     * Agrega un parametro nuevo y guarda el archivo.
     *
     * @param p parametro nuevo
     * @return "OK" si se agrego
     * @throws IOException si no se puede leer o escribir el archivo
     * @throws IllegalArgumentException si es null o ese valor ya
     * existe para el tipo
     */
    public String agregar(Parametro p) throws IOException {
        if (p == null) {
            throw new IllegalArgumentException("El parametro es obligatorio");
        }
        ArrayList<Parametro> lista = listar();
        if (lista.contains(p)) {
            throw new IllegalArgumentException("Ya existe ese valor en " + p.getDescripcion()
                    + ". Seleccionelo en la tabla para modificarlo.");
        }
        lista.add(p);
        guardar(lista, p.getTipo());
        return "OK";
    }

    /**
     * Cambia un parametro por otro del mismo tipo y guarda el archivo.
     *
     * @param original parametro como esta en el archivo
     * @param nuevo parametro con los datos nuevos
     * @return "OK" si se modifico
     * @throws IOException si no se puede leer o escribir el archivo
     * @throws IllegalArgumentException si el tipo cambia, el
     * original no existe o el nuevo valor ya esta
     */
    public String modificar(Parametro original, Parametro nuevo) throws IOException {
        if (original == null || nuevo == null) {
            throw new IllegalArgumentException("El parametro es obligatorio");
        }
        if (!original.getTipo().equals(nuevo.getTipo())) {
            throw new IllegalArgumentException("No se puede cambiar el tipo del parametro.");
        }
        ArrayList<Parametro> lista = listar();
        int posicion = lista.indexOf(original);
        if (posicion < 0) {
            throw new IllegalArgumentException("No existe ese valor en " + original.getDescripcion() + ".");
        }
        if (!original.equals(nuevo) && lista.contains(nuevo)) {
            throw new IllegalArgumentException("Ya existe ese valor en " + nuevo.getDescripcion() + ".");
        }
        lista.set(posicion, nuevo);
        guardar(lista, nuevo.getTipo());
        return "OK";
    }

    /**
     * Guarda la lista en el archivo si el tipo conserva al menos un valor
     * activo.
     *
     * @param lista parametros a guardar
     * @param tipo tipo de parametro que se cambio
     * @throws IOException si no se puede escribir el archivo
     * @throws IllegalArgumentException si no queda ningun valor
     * activo de ese tipo
     */
    private void guardar(ArrayList<Parametro> lista, String tipo) throws IOException {
        boolean hayActivo = false;
        String descripcion = "";
        for (Parametro p : lista) {
            if (p.getTipo().equals(tipo)) {
                descripcion = p.getDescripcion();
                if (p.isActivo()) {
                    hayActivo = true;
                }
            }
        }
        if (!hayActivo) {
            throw new IllegalArgumentException("Debe quedar al menos un valor activo en " + descripcion + ".");
        }
        dao.guardarTodos(lista);
    }
}
