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
 * Abre cuentas de ahorro y corrientes, hace depositos y retiros, y calcula
 * los totales de las cuentas.
 *
 * @author Eduardo Planelles
 */
public class CuentaServicio {

    public static final String TIPO_AHORRO = "A";
    public static final String TIPO_CORRIENTE = "C";

    private final RepositorioCuentas dao;

    private final AsociadoServicio asociados;

    /**
     * Crea el servicio sin registro de asociados. Sirve para leer y exportar
     * cuentas, pero no para abrir cuentas ni validar cedulas.
     *
     * @param repositorio repositorio de cuentas
     */
    public CuentaServicio(RepositorioCuentas repositorio) {
        this(repositorio, null);
    }

    /**
     * Crea el servicio con el repositorio de cuentas y el servicio de
     * asociados.
     *
     * @param repositorio repositorio de cuentas; no puede ser null
     * @param asociados servicio para validar la cedula del asociado
     */
    public CuentaServicio(RepositorioCuentas repositorio, AsociadoServicio asociados) {
        this.dao = Objects.requireNonNull(repositorio, "El repositorio de cuentas es obligatorio.");
        this.asociados = asociados;
    }

    /**
     * Revisa si el servicio se creo sin registro de asociados.
     *
     * @param cedula cedula que se queria validar
     * @return el mensaje de error, o null si hay registro de asociados
     */
    private String sinAsociados(String cedula) {
        if (asociados == null) {
            return "No se puede validar la cedula " + cedula + ": este servicio se creo sin registro de asociados.";
        }
        return null;
    }

    /**
     * Devuelve todas las cuentas del repositorio.
     *
     * @return la lista de cuentas
     * @throws IOException si no se puede leer el archivo
     */
    public ArrayList<Cuenta> listar() throws IOException {
        return dao.listar();
    }

    /**
     * Busca una cuenta por su numero.
     *
     * @param numero numero de la cuenta
     * @return la cuenta con ese numero, o null si no existe
     * @throws IOException si no se puede leer el archivo
     */
    public Cuenta buscar(String numero) throws IOException {
        for (Cuenta c : dao.listar()) {
            if (c.getNumero().equals(numero)) {
                return c;
            }
        }
        return null;
    }

    /**
     * Calcula el siguiente numero de cuenta del tipo, por ejemplo A-004 si la
     * mayor es A-003. Los numeros con otro formato no cuentan.
     *
     * @param tipo TIPO_AHORRO o TIPO_CORRIENTE
     * @return el siguiente numero de cuenta
     * @throws IOException si no se puede leer el archivo
     */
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

    /**
     * Valida los datos y abre una cuenta nueva para un asociado que exista.
     *
     * @param tipo TIPO_AHORRO ("A") o TIPO_CORRIENTE ("C"); otro valor se
     * rechaza
     * @param numero numero de la cuenta
     * @param cedula cedula del asociado
     * @param montoTexto monto inicial como texto
     * @param extraTexto tasa de interes (ahorro) o limite de sobregiro
     * (corriente) como texto
     * @return "OK" o el mensaje de error
     * @throws IOException si no se puede leer o escribir el archivo
     */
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

    /**
     * Revisa si el tipo es TIPO_AHORRO o TIPO_CORRIENTE.
     *
     * @param tipo tipo de cuenta
     * @return true si el tipo es valido
     */
    public boolean esTipoValido(String tipo) {
        return TIPO_AHORRO.equals(tipo) || TIPO_CORRIENTE.equals(tipo);
    }

    /**
     * Convierte el texto a monto.
     *
     * @param montoTexto monto como texto
     * @return el monto, o null si no es un numero finito mayor que cero
     */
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

    /**
     * Revisa el monto escrito y explica que tiene de malo (vacio, con coma,
     * no numerico o no mayor que cero).
     *
     * @param montoTexto monto como texto
     * @return el mensaje de error, o null si el monto sirve
     */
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

    /**
     * Retira un monto de la cuenta y guarda el archivo. Si no hay fondos
     * suficientes, el saldo no cambia.
     *
     * @param numero numero de la cuenta
     * @param montoTexto monto como texto
     * @return "OK" o el mensaje de error
     * @throws IOException si no se puede leer o escribir el archivo
     */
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

    /**
     * Deposita un monto en la cuenta y guarda el archivo.
     *
     * @param numero numero de la cuenta
     * @param montoTexto monto como texto
     * @return "OK" o el mensaje de error
     * @throws IOException si no se puede leer o escribir el archivo
     */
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

    /**
     * Deposita en la cuenta despues de revisar que el asociado exista y que la
     * cuenta sea suya.
     *
     * @param cedula cedula del asociado
     * @param numero numero de la cuenta
     * @param montoTexto monto como texto
     * @return "OK" o el mensaje de error
     * @throws IOException si no se puede leer o escribir el archivo
     */
    public String depositar(String cedula, String numero, String montoTexto) throws IOException {
        String error = validarAsociadoYCuenta("depositar en", cedula, numero);
        if (error != null) {
            return error;
        }
        return depositar(numero, montoTexto);
    }

    /**
     * Retira de la cuenta despues de revisar que el asociado exista y que la
     * cuenta sea suya.
     *
     * @param cedula cedula del asociado
     * @param numero numero de la cuenta
     * @param montoTexto monto como texto
     * @return "OK" o el mensaje de error
     * @throws IOException si no se puede leer o escribir el archivo
     */
    public String retirar(String cedula, String numero, String montoTexto) throws IOException {
        String error = validarAsociadoYCuenta("retirar de", cedula, numero);
        if (error != null) {
            return error;
        }
        return retirar(numero, montoTexto);
    }

    /**
     * Revisa que el asociado exista y que la cuenta exista y sea suya.
     *
     * @param accion texto de la operacion para el mensaje, como "depositar en"
     * @param cedula cedula del asociado
     * @param numero numero de la cuenta
     * @return el mensaje de error, o null si todo esta bien
     * @throws IOException si no se puede leer el archivo
     */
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

    /**
     * Suma el saldo de todas las cuentas.
     *
     * @return el total depositado
     * @throws IOException si no se puede leer el archivo
     */
    public double totalDepositado() throws IOException {
        double total = 0;
        for (Cuenta c : dao.listar()) {
            total = total + c.getSaldo();
        }
        return total;
    }

    /**
     * Suma el saldo de las cuentas de ahorro.
     *
     * @return el total en ahorro
     * @throws IOException si no se puede leer el archivo
     */
    public double totalAhorro() throws IOException {
        double total = 0;
        for (Cuenta c : dao.listar()) {
            if (c instanceof CuentaAhorro) {
                total = total + c.getSaldo();
            }
        }
        return total;
    }

    /**
     * Suma el saldo de las cuentas corrientes.
     *
     * @return el total en cuentas corrientes
     * @throws IOException si no se puede leer el archivo
     */
    public double totalCorriente() throws IOException {
        double total = 0;
        for (Cuenta c : dao.listar()) {
            if (c instanceof CuentaCorriente) {
                total = total + c.getSaldo();
            }
        }
        return total;
    }

    /**
     * Devuelve las cuentas de un asociado.
     *
     * @param cedula cedula del asociado
     * @return la lista de cuentas del asociado
     * @throws IOException si no se puede leer el archivo
     */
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
