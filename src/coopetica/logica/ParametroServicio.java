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
 *
 * @author Eduardo Planelles
 */
public class ParametroServicio {

    public static final double LIMITE_SOBREGIRO_INICIAL = 100000.0;
    public static final double TASA_INICIAL = 0.12;
    public static final double TASA_AHORRO_INICIAL = 0.03;

    private final ParametrosArchivoDAO dao;

    public ParametroServicio(ParametrosArchivoDAO dao) {
        this.dao = dao;
    }

    public ArrayList<Parametro> listar() throws IOException {
        ArrayList<Parametro> lista = dao.listar();
        asegurarActivo(lista, Parametro.LIMITE_SOBREGIRO, LIMITE_SOBREGIRO_INICIAL);
        asegurarActivo(lista, Parametro.TASA_SIMPLE, TASA_INICIAL);
        asegurarActivo(lista, Parametro.TASA_COMPUESTO, TASA_INICIAL);
        asegurarActivo(lista, Parametro.TASA_AHORRO, TASA_AHORRO_INICIAL);
        return lista;
    }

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

    public ArrayList<Double> listarTasas(TasaInteres tipoInteres) throws IOException {
        return listarValores(Parametro.tipoDeTasa(tipoInteres));
    }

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
