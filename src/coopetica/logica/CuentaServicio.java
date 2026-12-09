/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.logica;

import coopetica.datos.RepositorioCuentas;
import coopetica.modelo.Cuenta;
import coopetica.modelo.CuentaAhorro;
import coopetica.modelo.CuentaCorriente;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Objects;

/**
 *
 * @author Eduardo Planelles
 */
public class CuentaServicio {

    public static final String TIPO_AHORRO = "A";
    public static final String TIPO_CORRIENTE = "C";

    private final RepositorioCuentas dao;

    private final AsociadoServicio asociados;

    public CuentaServicio(RepositorioCuentas repositorio) {
        this(repositorio, null);
    }

    public CuentaServicio(RepositorioCuentas repositorio, AsociadoServicio asociados) {
        this.dao = Objects.requireNonNull(repositorio, "El repositorio de cuentas es obligatorio.");
        this.asociados = asociados;
    }

    private String sinAsociados(String cedula) {
        if (asociados == null) {
            return "No se puede validar la cedula " + cedula + ": este servicio se creo sin registro de asociados.";
        }
        return null;
    }

    public ArrayList<Cuenta> listar() throws IOException {
        return dao.listar();
    }

    public Cuenta buscar(String numero) throws IOException {
        for (Cuenta c : dao.listar()) {
            if (c.getNumero().equals(numero)) {
                return c;
            }
        }
        return null;
    }

    public String siguienteNumero(String tipo) throws IOException {
        String prefijo = tipo + "-";
        int mayor = 0;
        for (Cuenta c : dao.listar()) {
            String numero = c.getNumero();
            if (numero.startsWith(prefijo)) {
                try {
                    int consecutivo = Integer.parseInt(numero.substring(prefijo.length()));
                    if (consecutivo > mayor) {
                        mayor = consecutivo;
                    }
                } catch (NumberFormatException e) {
                    // un numero con otro formato no cuenta para el consecutivo
                }
            }
        }
        return String.format("%s%03d", prefijo, mayor + 1);
    }

    public String abrir(String tipo, String numero, String cedula, String montoTexto, String extraTexto) throws IOException {
        if (numero.isEmpty() || cedula.isEmpty()) {
            return "El numero de cuenta y la cedula son obligatorios.";
        }

        if (!esTipoValido(tipo)) {
            return "No se puede registrar para la cedula " + cedula + " un tipo de cuenta inexistente (" + tipo + ")." + " Los tipos validos son " + TIPO_AHORRO + " (ahorro) y " + TIPO_CORRIENTE + " (corriente).";
        }
        double monto, extra;
        try {
            monto = Double.parseDouble(montoTexto);
            extra = Double.parseDouble(extraTexto);
        } catch (NumberFormatException e) {
            return "El monto y el dato adicional deben ser numeros.";
        }
        if (monto < 0) {
            return "El monto inicial no puede ser negativo.";
        }
        if (extra < 0) {
            if (tipo.equals(TIPO_AHORRO)) {
                return "La tasa de interes no puede ser negativa.";
            }
            return "El limite de sobregiro no puede ser negativo.";
        }

        String sinRegistro = sinAsociados(cedula);
        if (sinRegistro != null) {
            return sinRegistro;
        }
        if (!asociados.existe(cedula)) {
            return "No se puede abrir la cuenta " + numero + ": no existe un asociado con la cedula " + cedula + ".";
        }
        if (buscar(numero) != null) {
            return "Ya existe una cuenta con ese numero.";
        }
        ArrayList<Cuenta> cuentas = dao.listar();
        if (tipo.equals(TIPO_AHORRO)) {
            cuentas.add(new CuentaAhorro(numero, cedula, monto, extra));
        } else {
            if (tipo.equals(TIPO_CORRIENTE)) {
                cuentas.add(new CuentaCorriente(numero, cedula, monto, extra));
            }
        }
        dao.guardarTodas(cuentas);
        return "OK";
    }

    public boolean esTipoValido(String tipo) {
        return TIPO_AHORRO.equals(tipo) || TIPO_CORRIENTE.equals(tipo);
    }

    private Double leerMonto(String montoTexto) {
        try {
            double monto = Double.parseDouble(montoTexto == null ? "" : montoTexto.trim());
            if (!Double.isFinite(monto) || monto <= 0) {
                return null;
            }
            return monto;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public String errorMonto(String montoTexto) {
        String texto = montoTexto == null ? "" : montoTexto.trim();
        if (texto.isEmpty()) {
            return "Escriba el monto con punto decimal, por ejemplo 1500.50.";
        }
        if (texto.contains(",")) {
            return "Use punto decimal y sin separadores de miles, por ejemplo 1500.50.";
        }
        try {
            Double.parseDouble(texto);
        } catch (NumberFormatException e) {
            return "El monto debe ser un numero con punto decimal, por ejemplo 1500.50.";
        }
        if (leerMonto(texto) == null) {
            return "El monto debe ser finito y mayor que cero.";
        }
        return null;
    }

    public String retirar(String numero, String montoTexto) throws IOException {
        if (numero == null || numero.isBlank()) {
            return "El numero de cuenta es obligatorio.";
        }
        String error = errorMonto(montoTexto);
        if (error != null) {
            return error;
        }
        double monto = leerMonto(montoTexto);
        ArrayList<Cuenta> cuentas = dao.listar();
        for (Cuenta c : cuentas) {
            if (c.getNumero().equals(numero.trim())) {
                if (!c.retirar(monto)) {
                    return "Fondos insuficientes: el saldo de la cuenta " + c.getNumero() + " no cambio.";
                }
                dao.guardarTodas(cuentas);
                return "OK";
            }
        }
        return "No existe esa cuenta.";
    }

    public String depositar(String numero, String montoTexto) throws IOException {
        if (numero == null || numero.isBlank()) {
            return "El numero de cuenta es obligatorio.";
        }

        String error = errorMonto(montoTexto);
        if (error != null) {
            return error;
        }
        double monto = leerMonto(montoTexto);
        ArrayList<Cuenta> cuentas = dao.listar();
        for (Cuenta c : cuentas) {
            if (c.getNumero().equals(numero.trim())) {
                try {
                    c.depositar(monto);
                } catch (IllegalArgumentException e) {
                    return "El monto produce un saldo invalido.";
                }

                dao.guardarTodas(cuentas);
                return "OK";
            }
        }
        return "No existe esa cuenta.";
    }

    public String depositar(String cedula, String numero, String montoTexto) throws IOException {
        String error = validarAsociadoYCuenta("depositar en", cedula, numero);
        if (error != null) {
            return error;
        }
        return depositar(numero, montoTexto);
    }

    public String retirar(String cedula, String numero, String montoTexto) throws IOException {
        String error = validarAsociadoYCuenta("retirar de", cedula, numero);
        if (error != null) {
            return error;
        }
        return retirar(numero, montoTexto);
    }

    private String validarAsociadoYCuenta(String accion, String cedula, String numero)
            throws IOException {
        if (cedula == null || cedula.isEmpty() || numero == null || numero.isEmpty()) {
            return "La cedula y el numero de cuenta son obligatorios.";
        }
        String sinRegistro = sinAsociados(cedula);
        if (sinRegistro != null) {
            return sinRegistro;
        }
        if (!asociados.existe(cedula)) {
            return "No se puede " + accion + " la cuenta " + numero + ": no existe un asociado con la cedula " + cedula + ".";
        }
        Cuenta c = buscar(numero);
        if (c == null) {
            return "No se puede " + accion + " la cuenta " + numero + " para la cedula " + cedula + ": la cuenta no existe.";
        }
        if (!c.getCedulaAsociado().equals(cedula)) {
            return "No se puede " + accion + " la cuenta " + numero + ": la cuenta no pertenece al asociado con la cedula " + cedula + ".";
        }
        return null;
    }

    public double totalDepositado() throws IOException {
        double total = 0;
        for (Cuenta c : dao.listar()) {
            total = total + c.getSaldo();
        }
        return total;
    }

    public double totalAhorro() throws IOException {
        double total = 0;
        for (Cuenta c : dao.listar()) {
            if (c instanceof CuentaAhorro) {
                total = total + c.getSaldo();
            }
        }
        return total;
    }

    public double totalCorriente() throws IOException {
        double total = 0;
        for (Cuenta c : dao.listar()) {
            if (c instanceof CuentaCorriente) {
                total = total + c.getSaldo();
            }
        }
        return total;
    }

    public ArrayList<Cuenta> listarPorAsociado(String cedula) throws IOException {
        ArrayList<Cuenta> propias = new ArrayList<>();
        for (Cuenta c : dao.listar()) {
            if (c.getCedulaAsociado().equals(cedula)) {
                propias.add(c);
            }
        }
        return propias;
    }
}
