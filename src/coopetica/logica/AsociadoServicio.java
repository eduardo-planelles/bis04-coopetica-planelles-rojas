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
 * Registra y busca asociados, y maneja los depositos y retiros de aportes.
 *
 * @author Eduardo Planelles
 */
public class AsociadoServicio {

    private final AsociadoArchivoDAO dao;
    private final SucursalServicio sucursales;

    /**
     * Crea el servicio con el archivo de asociados y el servicio de
     * sucursales.
     *
     * @param dao acceso al archivo de asociados
     * @param sucursales servicio para validar la sucursal del asociado
     */
    public AsociadoServicio(AsociadoArchivoDAO dao, SucursalServicio sucursales) {
        this.dao = dao;
        this.sucursales = sucursales;
    }

    /**
     * Devuelve todos los asociados del archivo.
     *
     * @return la lista de asociados
     * @throws IOException si no se puede leer el archivo
     */
    public List<Asociado> listar() throws IOException {
        return dao.listar();
    }

    /**
     * Valida los datos del asociado y lo agrega al archivo.
     *
     * @param a asociado nuevo
     * @return "OK" si se registro
     * @throws IOException si no se puede leer o escribir el archivo
     * @throws IllegalArgumentException si algun dato no sirve o la
     * cedula o el numero ya existen
     */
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

    /**
     * Busca un asociado por cedula, sin importar mayusculas.
     *
     * @param cedula cedula del asociado
     * @return el asociado con esa cedula, o null si no existe
     * @throws IOException si no se puede leer el archivo
     */
    public Asociado buscarPorCedula(String cedula) throws IOException {
        for (Asociado existente : dao.listar()) {
            if (existente.getCedula().equalsIgnoreCase(cedula)) {
                return existente;
            }
        }
        return null;
    }

    /**
     * Busca un asociado por su numero de asociado.
     *
     * @param numeroAsociado numero del asociado
     * @return el asociado con ese numero, o null si no existe
     * @throws IOException si no se puede leer el archivo
     */
    public Asociado buscarPorNumero(String numeroAsociado) throws IOException {
        for (Asociado existente : dao.listar()) {
            if (existente.getNumeroAsociado().equals(numeroAsociado)) {
                return existente;
            }
        }
        return null;
    }

    /**
     * Calcula el siguiente numero de asociado: el mayor que exista mas uno,
     * empezando en 1001. Los numeros que no son enteros no cuentan.
     *
     * @return el siguiente numero de asociado
     * @throws IOException si no se puede leer el archivo
     */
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

    /**
     * Revisa si hay un asociado con esa cedula.
     *
     * @param cedula cedula a buscar
     * @return true si el asociado existe
     * @throws IOException si no se puede leer el archivo
     */
    public boolean existe(String cedula) throws IOException {
        return buscarPorCedula(cedula) != null;
    }

    /**
     * Devuelve los asociados de una sucursal.
     *
     * @param codigoSucursal codigo de la sucursal
     * @return la lista de asociados de esa sucursal
     * @throws IOException si no se puede leer el archivo
     */
    public List<Asociado> listarPorSucursal(String codigoSucursal) throws IOException {
        List<Asociado> lista = new ArrayList<>();
        for (Asociado a : dao.listar()) {
            if (a.getSucursal().getCodigo().equals(codigoSucursal)) {
                lista.add(a);
            }
        }
        return lista;
    }

    /**
     * Suma un monto al saldo de aportes del asociado y guarda el archivo.
     *
     * @param cedula cedula del asociado
     * @param monto monto a depositar
     * @throws IOException si no se puede leer o escribir el archivo
     * @throws CoopeTicaException si el asociado no existe o el monto no es
     * valido
     */
    public void depositarAporte(String cedula, double monto) throws IOException, CoopeTicaException {
        List<Asociado> lista = dao.listar();
        Asociado a = buscarEn(lista, cedula);
        a.depositarAporte(monto);
        dao.guardarTodos(lista);
    }

    /**
     * Resta un monto del saldo de aportes del asociado y guarda el archivo.
     *
     * @param cedula cedula del asociado
     * @param monto monto a retirar
     * @throws IOException si no se puede leer o escribir el archivo
     * @throws CoopeTicaException si el asociado no existe, el monto no es
     * valido o supera el saldo de aportes
     */
    public void retirarAporte(String cedula, double monto) throws IOException, CoopeTicaException {
        List<Asociado> lista = dao.listar();
        Asociado a = buscarEn(lista, cedula);
        a.retirarAporte(monto);
        dao.guardarTodos(lista);
    }

    /**
     * Busca un asociado por cedula dentro de una lista ya leida.
     *
     * @param lista asociados donde se busca
     * @param cedula cedula del asociado
     * @return el asociado con esa cedula
     * @throws CoopeTicaException si no hay un asociado con esa cedula
     */
    private Asociado buscarEn(List<Asociado> lista, String cedula) throws CoopeTicaException {
        for (Asociado a : lista) {
            if (a.getCedula().equalsIgnoreCase(cedula)) {
                return a;
            }
        }
        throw new CoopeTicaException("No existe un asociado con la cedula " + cedula);
    }
}
