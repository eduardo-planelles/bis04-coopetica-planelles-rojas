/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.modelo;

import java.util.Objects;

/**
 *
 * @author Eduardo Planelles
 */
public class Sucursal {

    private final String codigo;
    private String nombre;

    public Sucursal(String codigo, String nombre) {
        if (codigo == null || codigo.isBlank() || codigo.contains(",")) {
            throw new IllegalArgumentException("El codigo de la sucursal es obligatorio y no puede llevar comas.");
        }
        this.codigo = codigo.trim();
        setNombre(nombre);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public final void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank() || nombre.contains(",")) {
            throw new IllegalArgumentException("El nombre de la sucursal es obligatorio y no puede llevar comas.");
        }
        this.nombre = nombre.trim();
    }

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

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
