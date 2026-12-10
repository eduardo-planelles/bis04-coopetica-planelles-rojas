/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.modelo;

import java.util.Objects;

/**
 * Sucursal de la cooperativa, identificada por su codigo.
 *
 * @author Eduardo Planelles
 */
public class Sucursal {

    private final String codigo;
    private String nombre;
    private boolean activo;

    /**
     * Crea una sucursal activa.
     *
     * @param codigo codigo de la sucursal, sin comas
     * @param nombre nombre de la sucursal, sin comas
     * @throws IllegalArgumentException si el codigo o el nombre vienen vacios
     * o llevan comas
     */
    public Sucursal(String codigo, String nombre) {
        this(codigo, nombre, true);
    }

    /**
     * Crea una sucursal con su estado.
     *
     * @param codigo codigo de la sucursal, sin comas
     * @param nombre nombre de la sucursal, sin comas
     * @param activo true si la sucursal esta activa
     * @throws IllegalArgumentException si el codigo o el nombre vienen vacios
     * o llevan comas
     */
    public Sucursal(String codigo, String nombre, boolean activo) {
        if (codigo == null || codigo.isBlank() || codigo.contains(",")) {
            throw new IllegalArgumentException("El codigo de la sucursal es obligatorio y no puede llevar comas.");
        }
        this.codigo = codigo.trim();
        setNombre(nombre);
        this.activo = activo;
    }

    /**
     * Devuelve el codigo de la sucursal.
     *
     * @return el codigo
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Devuelve el nombre de la sucursal.
     *
     * @return el nombre
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Cambia el nombre de la sucursal, sin espacios al inicio ni al final.
     *
     * @param nombre nombre nuevo
     * @throws IllegalArgumentException si el nombre viene vacio o lleva comas
     */
    public final void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank() || nombre.contains(",")) {
            throw new IllegalArgumentException("El nombre de la sucursal es obligatorio y no puede llevar comas.");
        }
        this.nombre = nombre.trim();
    }

    /**
     * Indica si la sucursal esta activa.
     *
     * @return true si esta activa
     */
    public boolean isActivo() {
        return activo;
    }

    /**
     * Cambia el estado de la sucursal.
     *
     * @param activo true para activarla, false para desactivarla
     */
    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    /**
     * Compara dos sucursales por su codigo.
     *
     * @param otro objeto a comparar
     * @return true si tienen el mismo codigo
     */
    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Sucursal)) {
            return false;
        }
        Sucursal s = (Sucursal) otro;
        return codigo.equals(s.codigo);
    }

    /**
     * Calcula el hash con el codigo, igual que equals.
     *
     * @return el hash de la sucursal
     */
    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    /**
     * Devuelve el codigo y el nombre de la sucursal.
     *
     * @return la sucursal como texto
     */
    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
