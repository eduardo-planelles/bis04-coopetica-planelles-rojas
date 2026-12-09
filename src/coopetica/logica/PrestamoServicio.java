/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.logica;

import coopetica.datos.PrestamoArchivoDAO;
import coopetica.excepciones.CoopeTicaException;
import coopetica.excepciones.MontoInvalidoException;
import coopetica.excepciones.PrestamoActivoException;
import coopetica.modelo.Cuota;
import coopetica.modelo.InteresSimple;
import coopetica.modelo.Prestamo;
import coopetica.modelo.TasaInteres;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Solicita prestamos y maneja sus cuotas: pagar, anular y volver a activar.
 *
 * @author Eduardo Planelles
 */
public class PrestamoServicio {

    public static final int[] PLAZOS = {12, 36, 60};

    private final PrestamoArchivoDAO dao;
    private final AsociadoServicio asociados;

    /**
     * Crea el servicio con el archivo de prestamos y el servicio de asociados.
     *
     * @param dao acceso al archivo de prestamos
     * @param asociados servicio para validar la cedula del asociado
     */
    public PrestamoServicio(PrestamoArchivoDAO dao, AsociadoServicio asociados) {
        this.dao = dao;
        this.asociados = asociados;
    }

    /**
     * Devuelve todos los prestamos del archivo.
     *
     * @return la lista de prestamos
     * @throws IOException si no se puede leer el archivo
     */
    public ArrayList<Prestamo> listar() throws IOException {
        return dao.listar();
    }

    /**
     * Devuelve solo los prestamos activos.
     *
     * @return la lista de prestamos activos
     * @throws IOException si no se puede leer el archivo
     */
    public ArrayList<Prestamo> listarActivos() throws IOException {
        ArrayList<Prestamo> activos = new ArrayList<>();
        for (Prestamo p : dao.listar()) {
            if (p.estaActivo()) {
                activos.add(p);
            }
        }
        return activos;
    }

    /**
     * Devuelve los prestamos de un asociado, en cualquier estado.
     *
     * @param cedula cedula del asociado
     * @return la lista de prestamos del asociado
     * @throws IOException si no se puede leer el archivo
     */
    public ArrayList<Prestamo> listarPorAsociado(String cedula) throws IOException {
        ArrayList<Prestamo> propios = new ArrayList<>();
        for (Prestamo p : dao.listar()) {
            if (p.getCedulaAsociado().equals(mayuscula(cedula))) {
                propios.add(p);
            }
        }
        return propios;
    }

    /**
     * Busca un prestamo por su numero.
     *
     * @param numero numero del prestamo
     * @return el prestamo con ese numero, o null si no existe
     * @throws IOException si no se puede leer el archivo
     */
    public Prestamo buscar(String numero) throws IOException {
        for (Prestamo p : dao.listar()) {
            if (p.getNumero().equals(mayuscula(numero))) {
                return p;
            }
        }
        return null;
    }

    /**
     * Busca el prestamo activo de un asociado.
     *
     * @param cedula cedula del asociado
     * @return el prestamo activo, o null si el asociado no tiene ninguno
     * @throws IOException si no se puede leer el archivo
     */
    public Prestamo buscarActivo(String cedula) throws IOException {
        for (Prestamo p : dao.listar()) {
            if (p.getCedulaAsociado().equals(mayuscula(cedula)) && p.estaActivo()) {
                return p;
            }
        }
        return null;
    }

    /**
     * Solicita un prestamo con interes simple y fecha de hoy.
     *
     * @param cedula cedula del asociado
     * @param monto monto del prestamo
     * @param plazoMeses plazo en meses (12, 36 o 60)
     * @param tasaAnual tasa de interes anual
     * @return el prestamo nuevo
     * @throws IOException si no se puede leer o escribir el archivo
     * @throws CoopeTicaException si algun dato no es valido o el asociado ya
     * tiene un prestamo activo
     */
    public Prestamo solicitar(String cedula, double monto, int plazoMeses, double tasaAnual) throws IOException, CoopeTicaException {
        return solicitar(cedula, monto, plazoMeses, tasaAnual, new InteresSimple(), LocalDate.now());
    }

    /**
     * Solicita un prestamo con el tipo de interes indicado y fecha de hoy.
     *
     * @param cedula cedula del asociado
     * @param monto monto del prestamo
     * @param plazoMeses plazo en meses (12, 36 o 60)
     * @param tasaAnual tasa de interes anual
     * @param tipoInteres interes simple o compuesto
     * @return el prestamo nuevo
     * @throws IOException si no se puede leer o escribir el archivo
     * @throws CoopeTicaException si algun dato no es valido o el asociado ya
     * tiene un prestamo activo
     */
    public Prestamo solicitar(String cedula, double monto, int plazoMeses, double tasaAnual, TasaInteres tipoInteres) throws IOException, CoopeTicaException {
        return solicitar(cedula, monto, plazoMeses, tasaAnual, tipoInteres, LocalDate.now());
    }

    /**
     * Solicita un prestamo con interes simple en la fecha indicada.
     *
     * @param cedula cedula del asociado
     * @param monto monto del prestamo
     * @param plazoMeses plazo en meses (12, 36 o 60)
     * @param tasaAnual tasa de interes anual
     * @param fecha fecha del prestamo
     * @return el prestamo nuevo
     * @throws IOException si no se puede leer o escribir el archivo
     * @throws CoopeTicaException si algun dato no es valido o el asociado ya
     * tiene un prestamo activo
     */
    public Prestamo solicitar(String cedula, double monto, int plazoMeses, double tasaAnual, LocalDate fecha) throws IOException, CoopeTicaException {
        return solicitar(cedula, monto, plazoMeses, tasaAnual, new InteresSimple(), fecha);
    }

    /**
     * Valida los datos, crea el prestamo con el siguiente numero (P-0001,
     * P-0002...) y lo guarda. Un asociado solo puede tener un prestamo activo.
     *
     * @param cedula cedula del asociado
     * @param monto monto del prestamo; debe ser mayor que cero
     * @param plazoMeses plazo en meses (12, 36 o 60)
     * @param tasaAnual tasa de interes anual; no puede ser negativa
     * @param tipoInteres interes simple o compuesto
     * @param fecha fecha del prestamo
     * @return el prestamo nuevo
     * @throws IOException si no se puede leer o escribir el archivo
     * @throws CoopeTicaException si algun dato no es valido o el asociado ya
     * tiene un prestamo activo
     */
    public Prestamo solicitar(String cedula, double monto, int plazoMeses, double tasaAnual,
            TasaInteres tipoInteres, LocalDate fecha) throws IOException, CoopeTicaException {
        if (tipoInteres == null) {
            throw new CoopeTicaException("Debe elegir el tipo de interes");
        }
        if (cedula == null || !asociados.existe(cedula)) {
            throw new CoopeTicaException("No existe un asociado con la cedula " + cedula);
        }
        if (!Double.isFinite(monto) || monto <= 0) {
            throw new MontoInvalidoException("El monto del prestamo debe ser mayor a cero");
        }
        if (!esPlazoValido(plazoMeses)) {
            throw new CoopeTicaException("El plazo debe ser de 12, 36 o 60 meses");
        }
        if (!Double.isFinite(tasaAnual) || tasaAnual < 0) {
            throw new CoopeTicaException("La tasa de interes no puede ser negativa");
        }
        Prestamo activo = buscarActivo(cedula);
        if (activo != null) {
            throw new PrestamoActivoException("El asociado " + cedula + " ya tiene el prestamo activo " + activo.getNumero());
        }
        ArrayList<Prestamo> prestamos = dao.listar();
        String numero = String.format("P-%04d", prestamos.size() + 1);
        Prestamo nuevo = new Prestamo(numero, cedula, monto, plazoMeses, tasaAnual, tipoInteres, fecha);
        prestamos.add(nuevo);
        dao.guardarTodos(prestamos);
        return nuevo;
    }

    /**
     * Revisa si el plazo es uno de los permitidos en PLAZOS.
     *
     * @param plazoMeses plazo en meses
     * @return true si el plazo es 12, 36 o 60
     */
    public boolean esPlazoValido(int plazoMeses) {
        for (int plazo : PLAZOS) {
            if (plazo == plazoMeses) {
                return true;
            }
        }
        return false;
    }

    /**
     * Devuelve las cuotas de un prestamo.
     *
     * @param numeroPrestamo numero del prestamo
     * @return la lista de cuotas del prestamo
     * @throws IOException si no se puede leer el archivo
     * @throws CoopeTicaException si el prestamo no existe
     */
    public ArrayList<Cuota> listarCuotas(String numeroPrestamo) throws IOException, CoopeTicaException {
        return buscarEn(dao.listar(), numeroPrestamo).getCuotas();
    }

    /**
     * Marca una cuota como pagada y guarda el archivo. Al pagar la ultima
     * cuota pendiente, el prestamo queda pagado.
     *
     * @param numeroPrestamo numero del prestamo
     * @param numeroCuota numero de la cuota
     * @throws IOException si no se puede leer o escribir el archivo
     * @throws CoopeTicaException si el prestamo no existe o no esta activo, o
     * si la cuota no existe o no esta pendiente
     */
    public void pagarCuota(String numeroPrestamo, int numeroCuota) throws IOException, CoopeTicaException {
        ArrayList<Prestamo> prestamos = dao.listar();
        buscarEn(prestamos, numeroPrestamo).pagarCuota(numeroCuota);
        dao.guardarTodos(prestamos);
    }

    /**
     * Anula un prestamo activo y sus cuotas pendientes, y guarda el archivo.
     *
     * @param numeroPrestamo numero del prestamo
     * @throws IOException si no se puede leer o escribir el archivo
     * @throws CoopeTicaException si el prestamo no existe o no esta activo
     */
    public void anular(String numeroPrestamo) throws IOException, CoopeTicaException {
        ArrayList<Prestamo> prestamos = dao.listar();
        buscarEn(prestamos, numeroPrestamo).anular();
        dao.guardarTodos(prestamos);
    }

    /**
     * Vuelve a activar un prestamo anulado y guarda el archivo. No se puede si
     * el asociado ya tiene otro prestamo activo.
     *
     * @param numeroPrestamo numero del prestamo
     * @throws IOException si no se puede leer o escribir el archivo
     * @throws CoopeTicaException si el prestamo no existe, no esta anulado o
     * el asociado ya tiene un prestamo activo
     */
    public void activar(String numeroPrestamo) throws IOException, CoopeTicaException {
        ArrayList<Prestamo> prestamos = dao.listar();
        Prestamo prestamo = buscarEn(prestamos, numeroPrestamo);
        for (Prestamo p : prestamos) {
            if (p.estaActivo() && p.getCedulaAsociado().equals(prestamo.getCedulaAsociado())) {
                throw new PrestamoActivoException("El asociado " + p.getCedulaAsociado() + " ya tiene el prestamo activo "
                        + p.getNumero() + "; no se puede activar " + numeroPrestamo + ".");
            }
        }
        prestamo.activar();
        dao.guardarTodos(prestamos);
    }

    /**
     * Busca un prestamo por numero dentro de una lista ya leida.
     *
     * @param prestamos prestamos donde se busca
     * @param numero numero del prestamo
     * @return el prestamo con ese numero
     * @throws CoopeTicaException si no hay un prestamo con ese numero
     */
    private Prestamo buscarEn(ArrayList<Prestamo> prestamos, String numero) throws CoopeTicaException {
        for (Prestamo p : prestamos) {
            if (p.getNumero().equals(mayuscula(numero))) {
                return p;
            }
        }
        throw new CoopeTicaException("No existe el prestamo " + numero);
    }

    /**
     * Pasa el texto a mayuscula y sin espacios a los lados, para comparar
     * cedulas y numeros de prestamo sin importar como se escribieron.
     *
     * @param texto cedula o numero escrito por el usuario
     * @return el texto en mayuscula, o null si viene null
     */
    private String mayuscula(String texto) {
        if (texto == null) {
            return null;
        }
        return texto.trim().toUpperCase();
    }
}
