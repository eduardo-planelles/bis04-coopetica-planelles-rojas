/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package coopetica.logica;

import coopetica.datos.AsociadoArchivoDAO;
import coopetica.datos.CuentaArchivoDAO;
import coopetica.datos.PrestamoArchivoDAO;
import coopetica.datos.SucursalArchivoDAO;
import coopetica.excepciones.CoopeTicaException;
import coopetica.modelo.Asociado;
import coopetica.modelo.Sucursal;
import java.io.File;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;

/**
 *
 * @author Eduardo Planelles
 */
public class ReporteServicioTest {

    @Rule
    public TemporaryFolder carpeta = new TemporaryFolder();

    private ReporteServicio instance;

    public ReporteServicioTest() {
    }

    @Before
    public void setUp() throws Exception {
        SucursalArchivoDAO daoSucursales = new SucursalArchivoDAO(new File(carpeta.getRoot(), "sucursales.txt").getPath());
        SucursalServicio sucursales = new SucursalServicio(daoSucursales);
        Sucursal central = new Sucursal("S01", "San Jose Central");
        sucursales.registrar(central);
        sucursales.registrar(new Sucursal("S02", "Heredia", false));

        AsociadoServicio asociados = new AsociadoServicio(new AsociadoArchivoDAO(
                new File(carpeta.getRoot(), "asociados.txt").getPath(), daoSucursales), sucursales);
        asociados.registrar(new Asociado("118450236", "1001", "Juana Pereira Gomez", central, 350000.0));
        asociados.registrar(new Asociado("206730415", "1002", "Jose Luis Perez", central, 128500.0));

        CuentaServicio cuentas = new CuentaServicio(new CuentaArchivoDAO(
                new File(carpeta.getRoot(), "cuentas.txt").getPath()), asociados);
        assertEquals("OK", cuentas.abrir(CuentaServicio.TIPO_AHORRO, "A-001", "118450236", "100000", "0.03"));
        assertEquals("OK", cuentas.abrir(CuentaServicio.TIPO_CORRIENTE, "C-001", "206730415", "10000", "50000"));
        assertEquals("OK", cuentas.retirar("C-001", "30000"));

        PrestamoServicio prestamos = new PrestamoServicio(new PrestamoArchivoDAO(
                new File(carpeta.getRoot(), "prestamos.txt").getPath(),
                new File(carpeta.getRoot(), "cuotas.txt").getPath()), asociados);
        prestamos.solicitar("206730415", 1200000.0, 12, 0.12, LocalDate.of(2026, 1, 15));
        prestamos.pagarCuota("P-0001", 1);
        prestamos.solicitar("118450236", 600000.0, 12, 0.12, LocalDate.of(2026, 1, 15));
        prestamos.anular("P-0002");

        instance = new ReporteServicio(sucursales, asociados, cuentas, prestamos);
    }

    @After
    public void tearDown() {
        instance = null;
    }

    /**
     * Test of reporteSucursales method, of class ReporteServicio.
     */
    @Test
    public void testReporteSucursales() throws Exception {
        System.out.println("reporteSucursales");
        String result = instance.reporteSucursales();
        assertTrue(result.startsWith("COOPETICA R.L.\nREPORTE DE SUCURSALES\n"));
        assertTrue(result.contains("S01      San Jose Central"));
        assertTrue(result.contains("S02      Heredia"));
        assertTrue(result.contains("478,500.00"));
        assertTrue(result.contains("Total: 2 sucursales"));
    }

    /**
     * Test of reporteAsociadosPorSucursal method, of class ReporteServicio.
     */
    @Test
    public void testReporteAsociadosPorSucursal() throws Exception {
        System.out.println("reporteAsociadosPorSucursal");
        String result = instance.reporteAsociadosPorSucursal();
        assertTrue(result.contains("Sucursal S01 - San Jose Central"));
        assertTrue(result.contains("Juana Pereira Gomez"));
        assertTrue(result.contains("Subtotal (2 asociados):"));
        assertTrue(result.contains("Sucursal S02 - Heredia\n   (sin asociados)"));
        assertTrue(result.contains("Total general (2 asociados):"));
        assertTrue(result.contains("478,500.00"));
    }

    /**
     * Test of reporteAsociadosPorSucursal method, of class ReporteServicio, con
     * una sola sucursal.
     */
    @Test
    public void testReporteAsociadosDeUnaSucursal() throws Exception {
        System.out.println("reporteAsociadosPorSucursal una");
        String result = instance.reporteAsociadosPorSucursal("S01");
        assertTrue(result.contains("DE LA SUCURSAL S01"));
        assertTrue(result.contains("Juana Pereira Gomez"));
        assertFalse(result.contains("Heredia"));
        assertTrue(result.contains("Subtotal (2 asociados):"));

        result = instance.reporteAsociadosPorSucursal("s02");
        assertTrue(result.contains("Sucursal S02 - Heredia\n   (sin asociados)"));
        assertTrue(result.contains("Total general (0 asociados):"));

        result = instance.reporteAsociadosPorSucursal("");
        assertTrue(result.contains("Sucursal S01 - San Jose Central"));
        assertTrue(result.contains("Sucursal S02 - Heredia"));

        CoopeTicaException e = assertThrows(CoopeTicaException.class, () -> instance.reporteAsociadosPorSucursal("S99"));
        assertEquals("No existe la sucursal S99.", e.getMessage());
    }

    /**
     * Test of listarSucursales method, of class ReporteServicio.
     */
    @Test
    public void testListarSucursales() throws Exception {
        System.out.println("listarSucursales");
        List<Sucursal> result = instance.listarSucursales();
        assertEquals(2, result.size());
        assertEquals("S01", result.get(0).getCodigo());
        assertFalse(result.get(1).isActivo());
    }

    /**
     * Test of reporteCuentas method, of class ReporteServicio.
     */
    @Test
    public void testReporteCuentas() throws Exception {
        System.out.println("reporteCuentas");
        String result = instance.reporteCuentas();
        assertTrue(result.contains("A-001"));
        assertTrue(result.contains("C-001"));
        assertTrue(result.contains("Total en ahorro: 100,000.00"));
        assertTrue(result.contains("Total en corriente: -20,000.00"));
        assertTrue(result.contains("Total depositado: 80,000.00"));
    }

    /**
     * Test of reportePrestamosActivos method, of class ReporteServicio.
     */
    @Test
    public void testReportePrestamosActivos() throws Exception {
        System.out.println("reportePrestamosActivos");
        String result = instance.reportePrestamosActivos();
        assertTrue(result.contains("P-0001"));
        assertFalse(result.contains("P-0002"));
        assertTrue(result.contains("1/12"));
        assertTrue(result.contains("2026-03-15"));
        assertTrue(result.contains("Prestamos activos: 1"));
        assertTrue(result.contains("Saldo pendiente total: 1,232,000.00"));
    }

    /**
     * Test of reporteDeudasPorAsociado method, of class ReporteServicio, con
     * todos los asociados.
     */
    @Test
    public void testReporteDeudasTodos() throws Exception {
        System.out.println("reporteDeudasPorAsociado todos");
        String result = instance.reporteDeudasPorAsociado("");
        assertTrue(result.contains("(TODOS)"));
        assertTrue(result.contains("Asociado 118450236 - Juana Pereira Gomez"));
        assertTrue(result.contains("Asociado 206730415 - Jose Luis Perez"));
        assertTrue(result.contains("Cuenta corriente C-001 (en sobregiro)"));
        assertTrue(result.contains("1,252,000.00"));
        assertTrue(result.contains("Asociados: 2"));
        assertTrue(result.contains("Deuda total: 1,252,000.00"));
        assertTrue(instance.reporteDeudasPorAsociado(null).contains("(TODOS)"));
    }

    /**
     * Test of reporteDeudasPorAsociado method, of class ReporteServicio, con un
     * solo asociado.
     */
    @Test
    public void testReporteDeudasUnAsociado() throws Exception {
        System.out.println("reporteDeudasPorAsociado uno");
        String result = instance.reporteDeudasPorAsociado("118450236");
        assertTrue(result.contains("DEL ASOCIADO 118450236"));
        assertTrue(result.contains("Juana Pereira Gomez"));
        assertFalse(result.contains("Jose Luis Perez"));
        assertTrue(result.contains("Sin prestamos activos"));
        assertTrue(result.contains("Deuda total: 0.00"));

        CoopeTicaException e = assertThrows(CoopeTicaException.class, () -> instance.reporteDeudasPorAsociado("999"));
        assertEquals("No existe un asociado con la cedula 999.", e.getMessage());
    }

    /**
     * Test of guardar method, of class ReporteServicio.
     */
    @Test
    public void testGuardar() throws Exception {
        System.out.println("guardar");
        File destino = new File(carpeta.getRoot(), "salida/reporte.txt");
        String reporte = instance.reporteSucursales();
        instance.guardar(reporte, destino);
        List<String> lineas = Files.readAllLines(destino.toPath());
        assertEquals("COOPETICA R.L.", lineas.get(0));
        assertEquals("REPORTE DE SUCURSALES", lineas.get(1));
        assertEquals(reporte.split("\n", -1).length, lineas.size());
        assertThrows(IllegalArgumentException.class, () -> instance.guardar("", destino));
    }
}
