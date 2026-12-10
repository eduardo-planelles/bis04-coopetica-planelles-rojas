/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.logica;

import coopetica.datos.ReporteArchivoDAO;
import coopetica.excepciones.CoopeTicaException;
import coopetica.modelo.Asociado;
import coopetica.modelo.Cuenta;
import coopetica.modelo.CuentaAhorro;
import coopetica.modelo.CuentaCorriente;
import coopetica.modelo.Cuota;
import coopetica.modelo.EstadoCuota;
import coopetica.modelo.InteresCompuesto;
import coopetica.modelo.Prestamo;
import coopetica.modelo.Sucursal;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Arma los reportes del sistema como texto con columnas, listo para mostrarse
 * en pantalla o guardarse en un archivo.
 *
 * @author Eduardo Planelles
 */
public class ReporteServicio {

    private static final String LINEA = "-".repeat(100);
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final SucursalServicio sucursales;
    private final AsociadoServicio asociados;
    private final CuentaServicio cuentas;
    private final PrestamoServicio prestamos;
    private final ReporteArchivoDAO archivo;

    /**
     * Crea el servicio con los servicios de donde salen los datos.
     *
     * @param sucursales servicio de sucursales
     * @param asociados servicio de asociados
     * @param cuentas servicio de cuentas
     * @param prestamos servicio de prestamos
     */
    public ReporteServicio(SucursalServicio sucursales, AsociadoServicio asociados, CuentaServicio cuentas,
            PrestamoServicio prestamos) {
        this.sucursales = sucursales;
        this.asociados = asociados;
        this.cuentas = cuentas;
        this.prestamos = prestamos;
        this.archivo = new ReporteArchivoDAO();
    }

    /**
     * Reporte de sucursales con la cantidad de asociados y el total de sus
     * aportes.
     *
     * @return el reporte como texto
     * @throws IOException si no se pueden leer los archivos de datos
     */
    public String reporteSucursales() throws IOException {
        StringBuilder sb = encabezado("REPORTE DE SUCURSALES");
        sb.append(String.format("%-8s %-32s %-7s %10s %20s\n", "Codigo", "Nombre", "Activa", "Asociados", "Aportes"));
        sb.append(LINEA).append('\n');
        int totalAsociados = 0;
        double totalAportes = 0;
        ArrayList<Sucursal> lista = sucursales.listar();
        for (Sucursal s : lista) {
            List<Asociado> deLaSucursal = asociados.listarPorSucursal(s.getCodigo());
            double aportes = sumarAportes(deLaSucursal);
            String activa = "No";
            if (s.isActivo()) {
                activa = "Si";
            }
            sb.append(String.format("%-8s %-32s %-7s %10d %20s\n", s.getCodigo(), corto(s.getNombre(), 32), activa,
                    deLaSucursal.size(), monto(aportes)));
            totalAsociados = totalAsociados + deLaSucursal.size();
            totalAportes = totalAportes + aportes;
        }
        sb.append(LINEA).append('\n');
        sb.append(String.format("%-49s %10d %20s\n", "Total: " + cantidad(lista.size(), "sucursal", "sucursales"), totalAsociados,
                monto(totalAportes)));
        return sb.toString();
    }

    /**
     * Devuelve todas las sucursales (activas e inactivas), para escoger la del
     * reporte de asociados.
     *
     * @return la lista de sucursales
     * @throws IOException si no se puede leer el archivo de sucursales
     */
    public List<Sucursal> listarSucursales() throws IOException {
        return sucursales.listar();
    }

    /**
     * Reporte de asociados de todas las sucursales, agrupados por sucursal, con
     * su saldo de aportes y el subtotal de cada sucursal.
     *
     * @return el reporte como texto
     * @throws IOException si no se pueden leer los archivos de datos
     */
    public String reporteAsociadosPorSucursal() throws IOException {
        return asociadosPorSucursal(sucursales.listar(), "REPORTE DE ASOCIADOS POR SUCURSAL (SALDO DE APORTES)");
    }

    /**
     * Reporte de asociados de una sucursal, con su saldo de aportes. Si el
     * codigo viene vacio se hace el de todas las sucursales.
     *
     * @param codigo codigo de la sucursal, o vacio para todas
     * @return el reporte como texto
     * @throws IOException si no se pueden leer los archivos de datos
     * @throws CoopeTicaException si el codigo no corresponde a ninguna sucursal
     */
    public String reporteAsociadosPorSucursal(String codigo) throws IOException, CoopeTicaException {
        if (codigo == null || codigo.isBlank()) {
            return reporteAsociadosPorSucursal();
        }
        Sucursal sucursal = sucursales.buscar(codigo.trim());
        if (sucursal == null) {
            throw new CoopeTicaException("No existe la sucursal " + codigo.trim() + ".");
        }
        List<Sucursal> una = new ArrayList<>();
        una.add(sucursal);
        return asociadosPorSucursal(una, "REPORTE DE ASOCIADOS DE LA SUCURSAL " + sucursal.getCodigo()
                + " (SALDO DE APORTES)");
    }

    /**
     * Arma el reporte de asociados de las sucursales de la lista, con el
     * subtotal de cada sucursal y el total general.
     *
     * @param lista sucursales que entran en el reporte
     * @param titulo titulo del reporte
     * @return el reporte como texto
     * @throws IOException si no se pueden leer los archivos de datos
     */
    private String asociadosPorSucursal(List<Sucursal> lista, String titulo) throws IOException {
        StringBuilder sb = encabezado(titulo);
        int totalAsociados = 0;
        double totalAportes = 0;
        for (Sucursal s : lista) {
            List<Asociado> deLaSucursal = asociados.listarPorSucursal(s.getCodigo());
            sb.append("Sucursal ").append(s.getCodigo()).append(" - ").append(s.getNombre()).append('\n');
            if (deLaSucursal.isEmpty()) {
                sb.append("   (sin asociados)\n\n");
                continue;
            }
            sb.append(String.format("   %-12s %-8s %-40s %20s\n", "Cedula", "Numero", "Nombre", "Saldo de aportes"));
            for (Asociado a : deLaSucursal) {
                sb.append(String.format("   %-12s %-8s %-40s %20s\n", a.getCedula(), a.getNumeroAsociado(),
                        corto(a.getNombre(), 40), monto(a.getSaldoAportes())));
            }
            double aportes = sumarAportes(deLaSucursal);
            sb.append(String.format("   %-62s %20s\n\n", "Subtotal (" + cantidad(deLaSucursal.size(), "asociado", "asociados") + "):",
                    monto(aportes)));
            totalAsociados = totalAsociados + deLaSucursal.size();
            totalAportes = totalAportes + aportes;
        }
        sb.append(LINEA).append('\n');
        sb.append(String.format("   %-62s %20s\n", "Total general (" + cantidad(totalAsociados, "asociado", "asociados") + "):",
                monto(totalAportes)));
        return sb.toString();
    }

    /**
     * Reporte de todas las cuentas de ahorro y corrientes, con su saldo y los
     * totales por tipo.
     *
     * @return el reporte como texto
     * @throws IOException si no se pueden leer los archivos de datos
     */
    public String reporteCuentas() throws IOException {
        StringBuilder sb = encabezado("REPORTE DE CUENTAS DE AHORRO Y CORRIENTES");
        sb.append(String.format("%-8s %-12s %-28s %-10s %18s %18s\n", "Numero", "Cedula", "Asociado", "Tipo",
                "Saldo", "Tasa / Limite"));
        sb.append(LINEA).append('\n');
        double ahorro = 0;
        double corriente = 0;
        ArrayList<Cuenta> lista = cuentas.listar();
        for (Cuenta c : lista) {
            String extra = "";
            if (c instanceof CuentaAhorro cuentaAhorro) {
                extra = porcentaje(cuentaAhorro.getTasaInteres());
                ahorro = ahorro + c.getSaldo();
            } else {
                if (c instanceof CuentaCorriente cuentaCorriente) {
                    extra = monto(cuentaCorriente.getLimiteSobregiro());
                }
                corriente = corriente + c.getSaldo();
            }
            sb.append(String.format("%-8s %-12s %-28s %-10s %18s %18s\n", c.getNumero(), c.getCedulaAsociado(),
                    corto(nombreDe(c.getCedulaAsociado()), 28), c.getTipo(), monto(c.getSaldo()), extra));
        }
        sb.append(LINEA).append('\n');
        sb.append(String.format("Cuentas: %d\nTotal en ahorro: %s\nTotal en corriente: %s\nTotal depositado: %s\n",
                lista.size(), monto(ahorro), monto(corriente), monto(ahorro + corriente)));
        return sb.toString();
    }

    /**
     * Reporte del estado de los prestamos activos: cuotas pagadas y pendientes,
     * saldo y proximo vencimiento.
     *
     * @return el reporte como texto
     * @throws IOException si no se pueden leer los archivos de datos
     */
    public String reportePrestamosActivos() throws IOException {
        StringBuilder sb = encabezado("REPORTE DE ESTADO DE LOS PRESTAMOS ACTIVOS");
        sb.append(String.format("%-7s %-11s %-22s %14s %6s %8s %-9s %12s %8s %14s %-10s\n", "Numero", "Cedula",
                "Asociado", "Monto", "Plazo", "Tasa", "Interes", "Cuota", "Pagadas", "Saldo", "Proxima"));
        sb.append(LINEA).append('\n');
        double totalSaldo = 0;
        ArrayList<Prestamo> activos = prestamos.listarActivos();
        for (Prestamo p : activos) {
            String interes = "Simple";
            if (p.getTipoInteres() instanceof InteresCompuesto) {
                interes = "Compuesto";
            }
            sb.append(String.format("%-7s %-11s %-22s %14s %6d %8s %-9s %12s %8s %14s %-10s\n", p.getNumero(),
                    p.getCedulaAsociado(), corto(nombreDe(p.getCedulaAsociado()), 22), monto(p.getMonto()),
                    p.getPlazoMeses(), porcentaje(p.getTasaAnual()), interes, monto(p.calcularMontoCuota()),
                    p.cantidadCuotas(EstadoCuota.PAGADA) + "/" + p.getPlazoMeses(), monto(p.saldoPendiente()),
                    proximoVencimiento(p)));
            totalSaldo = totalSaldo + p.saldoPendiente();
        }
        sb.append(LINEA).append('\n');
        sb.append(String.format("Prestamos activos: %d\nSaldo pendiente total: %s\n", activos.size(),
                monto(totalSaldo)));
        return sb.toString();
    }

    /**
     * Reporte de lo que cada asociado tiene y debe en la cooperativa: aportes,
     * cuentas de ahorro, cuentas corrientes (con el sobregiro usado) y
     * prestamos activos.
     *
     * @param cedula cedula del asociado; vacia o nula para incluir a todos los
     * asociados
     * @return el reporte como texto
     * @throws IOException si no se pueden leer los archivos de datos
     * @throws CoopeTicaException si la cedula no corresponde a ningun asociado
     */
    public String reporteDeudasPorAsociado(String cedula) throws IOException, CoopeTicaException {
        List<Asociado> lista = new ArrayList<>();
        String titulo = "REPORTE DE DEUDAS Y SALDOS POR ASOCIADO (TODOS)";
        if (cedula == null || cedula.isBlank()) {
            lista = asociados.listar();
        } else {
            Asociado asociado = asociados.buscarPorCedula(cedula.trim());
            if (asociado == null) {
                throw new CoopeTicaException("No existe un asociado con la cedula " + cedula.trim() + ".");
            }
            lista.add(asociado);
            titulo = "REPORTE DE DEUDAS Y SALDOS DEL ASOCIADO " + asociado.getCedula();
        }
        StringBuilder sb = encabezado(titulo);
        double totalAportes = 0;
        double totalAhorro = 0;
        double totalCorriente = 0;
        double totalDeuda = 0;
        for (Asociado a : lista) {
            sb.append("Asociado ").append(a.getCedula()).append(" - ").append(a.getNombre())
                    .append(" (numero ").append(a.getNumeroAsociado()).append(", sucursal ")
                    .append(a.getSucursal().getCodigo()).append(")\n");
            sb.append(String.format("   %-58s %20s\n", "Aportes (capital social)", monto(a.getSaldoAportes())));
            double ahorro = 0;
            double corriente = 0;
            double sobregiro = 0;
            ArrayList<Cuenta> suyas = cuentas.listarPorAsociado(a.getCedula());
            for (Cuenta c : suyas) {
                if (c instanceof CuentaAhorro cuentaAhorro) {
                    ahorro = ahorro + c.getSaldo();
                    sb.append(String.format("   %-58s %20s\n", "Cuenta de ahorro " + c.getNumero() + " (tasa "
                            + porcentaje(cuentaAhorro.getTasaInteres()) + ")", monto(c.getSaldo())));
                } else {
                    corriente = corriente + c.getSaldo();
                    String detalle = "Cuenta corriente " + c.getNumero();
                    if (c.getSaldo() < 0) {
                        sobregiro = sobregiro - c.getSaldo();
                        detalle = detalle + " (en sobregiro)";
                    }
                    sb.append(String.format("   %-58s %20s\n", detalle, monto(c.getSaldo())));
                }
            }
            if (suyas.isEmpty()) {
                sb.append("   Sin cuentas de ahorro ni corrientes\n");
            }
            double deudaPrestamos = 0;
            for (Prestamo p : prestamos.listarPorAsociado(a.getCedula())) {
                if (p.estaActivo()) {
                    deudaPrestamos = deudaPrestamos + p.saldoPendiente();
                    sb.append(String.format("   %-58s %20s\n", "Prestamo " + p.getNumero() + " ("
                            + p.cantidadCuotas(EstadoCuota.PENDIENTE) + " cuotas pendientes, saldo pendiente)",
                            monto(p.saldoPendiente())));
                }
            }
            if (deudaPrestamos == 0) {
                sb.append("   Sin prestamos activos\n");
            }
            double deuda = deudaPrestamos + sobregiro;
            sb.append(String.format("   %-58s %20s\n\n", "DEUDA TOTAL (prestamos + sobregiro)", monto(deuda)));
            totalAportes = totalAportes + a.getSaldoAportes();
            totalAhorro = totalAhorro + ahorro;
            totalCorriente = totalCorriente + corriente;
            totalDeuda = totalDeuda + deuda;
        }
        sb.append(LINEA).append('\n');
        sb.append(String.format("Asociados: %d\nTotal de aportes: %s\nTotal en ahorro: %s\nTotal en corriente: %s\n"
                + "Deuda total: %s\n", lista.size(), monto(totalAportes), monto(totalAhorro), monto(totalCorriente),
                monto(totalDeuda)));
        return sb.toString();
    }

    /**
     * Guarda un reporte ya generado en el archivo indicado.
     *
     * @param contenido texto del reporte
     * @param destino archivo donde se guarda
     * @throws IOException si no se puede escribir el archivo
     * @throws IllegalArgumentException si todavia no se ha generado
     * un reporte
     */
    public void guardar(String contenido, File destino) throws IOException {
        if (contenido == null || contenido.isBlank()) {
            throw new IllegalArgumentException("Primero genere un reporte.");
        }
        archivo.guardar(destino, contenido);
    }

    /**
     * Arma el encabezado comun de los reportes: nombre de la cooperativa,
     * titulo y fecha de generacion.
     *
     * @param titulo titulo del reporte
     * @return el texto con el encabezado, para seguir agregando el reporte
     */
    private StringBuilder encabezado(String titulo) {
        StringBuilder sb = new StringBuilder();
        sb.append("COOPETICA R.L.\n");
        sb.append(titulo).append('\n');
        sb.append("Generado: ").append(LocalDateTime.now().format(FORMATO_FECHA)).append('\n');
        sb.append(LINEA).append('\n');
        return sb;
    }

    /**
     * Escribe una cantidad con la palabra en singular o plural, por ejemplo
     * "1 asociado" o "3 asociados".
     *
     * @param numero cantidad
     * @param singular palabra en singular
     * @param plural palabra en plural
     * @return la cantidad con su palabra
     */
    private String cantidad(int numero, String singular, String plural) {
        if (numero == 1) {
            return "1 " + singular;
        }
        return numero + " " + plural;
    }

    /**
     * Suma el saldo de aportes de los asociados de la lista.
     *
     * @param lista asociados a sumar
     * @return el total de aportes
     */
    private double sumarAportes(List<Asociado> lista) {
        double total = 0;
        for (Asociado a : lista) {
            total = total + a.getSaldoAportes();
        }
        return total;
    }

    /**
     * Busca el nombre del asociado con esa cedula.
     *
     * @param cedula cedula del asociado
     * @return el nombre, o "(no registrado)" si el asociado no existe
     * @throws IOException si no se puede leer el archivo de asociados
     */
    private String nombreDe(String cedula) throws IOException {
        Asociado a = asociados.buscarPorCedula(cedula);
        if (a == null) {
            return "(no registrado)";
        }
        return a.getNombre();
    }

    /**
     * Busca la fecha de vencimiento de la primera cuota pendiente.
     *
     * @param p prestamo
     * @return la fecha como texto, o "-" si no quedan cuotas pendientes
     */
    private String proximoVencimiento(Prestamo p) {
        for (Cuota c : p.getCuotas()) {
            if (c.getEstado() == EstadoCuota.PENDIENTE) {
                return c.getFechaVencimiento().toString();
            }
        }
        return "-";
    }

    /**
     * Recorta el texto para que quepa en la columna; si es mas largo, lo
     * termina con un punto.
     *
     * @param texto texto a recortar
     * @param largo ancho maximo de la columna
     * @return el texto recortado
     */
    private String corto(String texto, int largo) {
        if (texto.length() <= largo) {
            return texto;
        }
        return texto.substring(0, largo - 1) + ".";
    }

    /**
     * Da formato a un monto con separador de miles y dos decimales.
     *
     * @param valor monto
     * @return el monto con formato, por ejemplo 1,500.50
     */
    private String monto(double valor) {
        return String.format(Locale.US, "%,.2f", valor);
    }

    /**
     * Da formato de porcentaje a una tasa, por ejemplo 0.12 como 12.00 %.
     *
     * @param tasa tasa en decimal
     * @return la tasa como porcentaje
     */
    private String porcentaje(double tasa) {
        return String.format(Locale.US, "%.2f %%", tasa * 100);
    }
}
