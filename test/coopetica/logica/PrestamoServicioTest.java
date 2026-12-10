/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package coopetica.logica;

import coopetica.datos.AsociadoArchivoDAO;
import coopetica.datos.PrestamoArchivoDAO;
import coopetica.datos.SucursalArchivoDAO;
import coopetica.excepciones.CoopeTicaException;
import coopetica.excepciones.MontoInvalidoException;
import coopetica.excepciones.PrestamoActivoException;
import coopetica.modelo.Asociado;
import coopetica.modelo.Cuota;
import coopetica.modelo.EstadoCuota;
import coopetica.modelo.EstadoPrestamo;
import coopetica.modelo.InteresCompuesto;
import coopetica.modelo.Prestamo;
import coopetica.modelo.Sucursal;
import coopetica.modelo.TasaInteres;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;

/**
 *
 * @author Eduardo Planelles
 */
public class PrestamoServicioTest {

    @Rule
    public TemporaryFolder carpeta = new TemporaryFolder();

    private static final LocalDate FECHA = LocalDate.of(2026, 1, 15);

    private File archivoPrestamos;
    private File archivoCuotas;
    private PrestamoServicio instance;
    private AsociadoServicio asociados;
    private Sucursal central;

    public PrestamoServicioTest() {
    }

    @BeforeClass
    public static void setUpClass() {
    }

    @AfterClass
    public static void tearDownClass() {
    }

    @Before
    public void setUp() throws IOException {
        SucursalArchivoDAO daoSucursales = new SucursalArchivoDAO(new File(carpeta.getRoot(), "sucursales.txt").getPath());
        SucursalServicio sucursales = new SucursalServicio(daoSucursales);
        central = new Sucursal("S01", "San Jose Central");
        sucursales.registrar(central);

        AsociadoArchivoDAO daoAsociados = new AsociadoArchivoDAO(new File(carpeta.getRoot(), "asociados.txt").getPath(), daoSucursales);
        asociados = new AsociadoServicio(daoAsociados, sucursales);
        asociados.registrar(new Asociado("118450236", "1001", "Juana Pereira Gomez", central, 350000.0));
        asociados.registrar(new Asociado("206730415", "1002", "Jose Luis Perez", central, 128500.0));

        archivoPrestamos = new File(carpeta.getRoot(), "prestamos.txt");
        archivoCuotas = new File(carpeta.getRoot(), "cuotas.txt");
        instance = new PrestamoServicio(new PrestamoArchivoDAO(archivoPrestamos.getPath(), archivoCuotas.getPath()), asociados);
    }

    @After
    public void tearDown() {
        instance = null;
    }

    /**
     * Test of solicitar method, of class PrestamoServicio.
     */
    @Test
    public void testSolicitar() throws Exception {
        System.out.println("solicitar");
        Prestamo result = instance.solicitar("206730415", 1200000.0, 12, 0.12, FECHA);
        assertEquals("P-0001", result.getNumero());
        assertEquals(12, result.getCuotas().size());
        assertEquals(112000.0, result.calcularMontoCuota(), 0.001);
        assertEquals(EstadoPrestamo.ACTIVO, result.getEstado());

        Prestamo segundo = instance.solicitar("118450236", 3600000.0, 36, 0.10, FECHA);
        assertEquals("P-0002", segundo.getNumero());
        assertEquals(2, instance.listar().size());
    }

    /**
     * Un asociado solo puede tener un prestamo activo a la vez.
     */
    @Test
    public void testSolicitarConPrestamoActivo() throws Exception {
        System.out.println("solicitar con prestamo activo");
        instance.solicitar("206730415", 1200000.0, 12, 0.12, FECHA);
        PrestamoActivoException e = assertThrows(PrestamoActivoException.class,
                () -> instance.solicitar("206730415", 500000.0, 12, 0.12, FECHA));
        assertEquals("El asociado 206730415 ya tiene el prestamo activo P-0001", e.getMessage());
        assertEquals(1, instance.listar().size());
    }

    /**
     * La cedula escrita con otras mayusculas (A100 / a100) es el mismo
     * asociado: no puede sacar un segundo prestamo activo.
     */
    @Test
    public void testSolicitarConPrestamoActivoOtrasMayusculas() throws Exception {
        System.out.println("solicitar con prestamo activo y otras mayusculas");
        asociados.registrar(new Asociado("A100", "1003", "Ana Mora Solis", central, 50000.0));
        Prestamo primero = instance.solicitar("A100", 1200000.0, 12, 0.12, FECHA);
        assertEquals("A100", primero.getCedulaAsociado());
        assertThrows(PrestamoActivoException.class,
                () -> instance.solicitar("a100", 500000.0, 12, 0.12, FECHA));
        assertEquals(1, instance.listar().size());
        assertEquals("P-0001", instance.buscarActivo("a100").getNumero());
        assertEquals("P-0001", instance.buscar("p-0001").getNumero());
        assertEquals(1, instance.listarPorAsociado("a100").size());
    }

    /**
     * Lo que se guarda en el archivo queda en mayuscula, aunque venga en
     * minuscula, y al leerlo se compara en mayuscula.
     */
    @Test
    public void testGuardaYLeeEnMayuscula() throws Exception {
        System.out.println("guarda y lee en mayuscula");
        asociados.registrar(new Asociado("b200", "1004", "Luis Rojas Vega", central, 50000.0));
        instance.solicitar("b200", 300000.0, 12, 0.12, FECHA);
        Prestamo leido = new PrestamoServicio(new PrestamoArchivoDAO(archivoPrestamos.getPath(),
                archivoCuotas.getPath()), asociados).buscarActivo("B200");
        assertEquals("B200", leido.getCedulaAsociado());
    }

    /**
     * Con el prestamo anterior anulado si puede solicitar otro.
     */
    @Test
    public void testSolicitarDespuesDeAnular() throws Exception {
        System.out.println("solicitar despues de anular");
        instance.solicitar("206730415", 1200000.0, 12, 0.12, FECHA);
        instance.anular("P-0001");
        Prestamo nuevo = instance.solicitar("206730415", 500000.0, 12, 0.12, FECHA);
        assertEquals("P-0002", nuevo.getNumero());
        assertEquals("P-0002", instance.buscarActivo("206730415").getNumero());
    }

    /**
     * Validaciones de la solicitud.
     */
    @Test
    public void testSolicitarDatosInvalidos() throws Exception {
        System.out.println("solicitar con datos invalidos");
        CoopeTicaException e = assertThrows(CoopeTicaException.class,
                () -> instance.solicitar("999999999", 1000.0, 12, 0.12, FECHA));
        assertEquals("No existe un asociado con la cedula 999999999", e.getMessage());
        assertThrows(MontoInvalidoException.class, () -> instance.solicitar("206730415", 0, 12, 0.12, FECHA));
        e = assertThrows(CoopeTicaException.class, () -> instance.solicitar("206730415", 1000.0, 24, 0.12, FECHA));
        assertEquals("El plazo debe ser de 12, 36 o 60 meses", e.getMessage());
        assertThrows(CoopeTicaException.class, () -> instance.solicitar("206730415", 1000.0, 12, -0.12, FECHA));
        assertEquals(0, instance.listar().size());
    }

    /**
     * Test of esPlazoValido method, of class PrestamoServicio.
     */
    @Test
    public void testEsPlazoValido() {
        System.out.println("esPlazoValido");
        assertTrue(instance.esPlazoValido(12));
        assertTrue(instance.esPlazoValido(36));
        assertTrue(instance.esPlazoValido(60));
        assertFalse(instance.esPlazoValido(24));
        assertFalse(instance.esPlazoValido(0));
    }

    /**
     * Test of listarCuotas and pagarCuota methods: lo pagado queda guardado.
     */
    @Test
    public void testPagarCuota() throws Exception {
        System.out.println("pagarCuota");
        instance.solicitar("206730415", 1200000.0, 12, 0.12, FECHA);
        instance.pagarCuota("P-0001", 1);
        instance.pagarCuota("P-0001", 2);

        ArrayList<Cuota> cuotas = instance.listarCuotas("P-0001");
        assertEquals(EstadoCuota.PAGADA, cuotas.get(0).getEstado());
        assertEquals(EstadoCuota.PAGADA, cuotas.get(1).getEstado());
        assertEquals(EstadoCuota.PENDIENTE, cuotas.get(2).getEstado());
        assertEquals(10 * 112000.0, instance.buscar("P-0001").saldoPendiente(), 0.001);

        assertThrows(CoopeTicaException.class, () -> instance.pagarCuota("P-0001", 1));
        assertThrows(CoopeTicaException.class, () -> instance.pagarCuota("P-0099", 1));
        assertThrows(CoopeTicaException.class, () -> instance.listarCuotas("P-0099"));
    }

    /**
     * Test of anular method, of class PrestamoServicio.
     */
    @Test
    public void testAnular() throws Exception {
        System.out.println("anular");
        instance.solicitar("206730415", 1200000.0, 12, 0.12, FECHA);
        instance.pagarCuota("P-0001", 1);
        instance.anular("P-0001");

        Prestamo p = instance.buscar("P-0001");
        assertEquals(EstadoPrestamo.ANULADO, p.getEstado());
        assertEquals(1, p.cantidadCuotas(EstadoCuota.PAGADA));
        assertEquals(11, p.cantidadCuotas(EstadoCuota.ANULADA));
        assertNull(instance.buscarActivo("206730415"));
        assertThrows(CoopeTicaException.class, () -> instance.anular("P-0001"));
    }

    /**
     * Test of activar method, of class PrestamoServicio.
     */
    @Test
    public void testActivar() throws Exception {
        System.out.println("activar");
        instance.solicitar("206730415", 1200000.0, 12, 0.12, FECHA);
        assertThrows(CoopeTicaException.class, () -> instance.activar("P-0001"));
        instance.pagarCuota("P-0001", 1);
        instance.anular("P-0001");
        instance.activar("P-0001");

        Prestamo p = instance.buscar("P-0001");
        assertEquals(EstadoPrestamo.ACTIVO, p.getEstado());
        assertEquals(1, p.cantidadCuotas(EstadoCuota.PAGADA));
        assertEquals(11, p.cantidadCuotas(EstadoCuota.PENDIENTE));
        assertEquals("P-0001", instance.buscarActivo("206730415").getNumero());

        instance.anular("P-0001");
        instance.solicitar("206730415", 500000.0, 12, 0.12, FECHA);
        PrestamoActivoException e = assertThrows(PrestamoActivoException.class, () -> instance.activar("P-0001"));
        assertEquals("El asociado 206730415 ya tiene el prestamo activo P-0002; no se puede activar P-0001.", e.getMessage());
        assertEquals(EstadoPrestamo.ANULADO, instance.buscar("P-0001").getEstado());
        assertThrows(CoopeTicaException.class, () -> instance.activar("P-0099"));
    }

    /**
     * Test of listarActivos method, of class PrestamoServicio.
     */
    @Test
    public void testListarActivos() throws Exception {
        System.out.println("listarActivos");
        instance.solicitar("206730415", 1200000.0, 12, 0.12, FECHA);
        instance.solicitar("118450236", 600000.0, 12, 0.12, FECHA);
        instance.anular("P-0002");
        ArrayList<Prestamo> activos = instance.listarActivos();
        assertEquals(1, activos.size());
        assertEquals("P-0001", activos.get(0).getNumero());
    }

    /**
     * Test of listarPorAsociado method, of class PrestamoServicio.
     */
    @Test
    public void testListarPorAsociado() throws Exception {
        System.out.println("listarPorAsociado");
        instance.solicitar("206730415", 1200000.0, 12, 0.12, FECHA);
        instance.anular("P-0001");
        instance.solicitar("118450236", 600000.0, 12, 0.12, FECHA);
        instance.solicitar("206730415", 500000.0, 12, 0.12, FECHA);
        ArrayList<Prestamo> propios = instance.listarPorAsociado("206730415");
        assertEquals(2, propios.size());
        assertEquals("P-0001", propios.get(0).getNumero());
        assertEquals("P-0003", propios.get(1).getNumero());
        assertTrue(instance.listarPorAsociado("999999999").isEmpty());
    }

    /**
     * Los archivos guardan el prestamo y sus cuotas en el formato esperado.
     */
    @Test
    public void testArchivos() throws Exception {
        System.out.println("archivos de prestamos y cuotas");
        instance.solicitar("206730415", 1200000.0, 12, 0.12, FECHA);
        instance.pagarCuota("P-0001", 1);

        List<String> prestamos = Files.readAllLines(archivoPrestamos.toPath());
        assertEquals(1, prestamos.size());
        assertEquals("P-0001,206730415,1200000.0,12,0.12,2026-01-15,ACTIVO,SIMPLE", prestamos.get(0));

        List<String> cuotas = Files.readAllLines(archivoCuotas.toPath());
        assertEquals(12, cuotas.size());
        assertEquals("P-0001,1,112000.0,2026-02-15,PAGADA", cuotas.get(0));
        assertEquals("P-0001,12,112000.0,2027-01-15,PENDIENTE", cuotas.get(11));
    }

    /**
     * Un archivo con un estado que no coincide con las cuotas se rechaza.
     */
    @Test
    public void testArchivoInconsistente() throws Exception {
        System.out.println("archivo inconsistente");
        Files.write(archivoPrestamos.toPath(), List.of("P-0001,206730415,1200000.0,12,0.12,2026-01-15,PAGADO,SIMPLE"));
        IOException e = assertThrows(IOException.class, () -> instance.listar());
        assertEquals("El estado del prestamo P-0001 no coincide con sus cuotas.", e.getMessage());

        Files.write(archivoPrestamos.toPath(), List.of("P-0001,206730415,mil,12,0.12,2026-01-15,ACTIVO,SIMPLE"));
        assertThrows(IOException.class, () -> instance.listar());

        Files.write(archivoPrestamos.toPath(), List.of("P-0001,206730415,1200000.0,12,0.12,2026-01-15,ACTIVO,MIXTO"));
        assertThrows(IOException.class, () -> instance.listar());
    }

    /**
     * Un prestamo con interes compuesto guarda su tipo y lo recupera al leer el
     * archivo.
     */
    @Test
    public void testSolicitarInteresCompuesto() throws Exception {
        System.out.println("solicitar con interes compuesto");
        Prestamo result = instance.solicitar("206730415", 1200000.0, 12, 0.12, new InteresCompuesto(), FECHA);
        assertEquals(112682.50, result.calcularMontoCuota(), 0.001);

        List<String> prestamos = Files.readAllLines(archivoPrestamos.toPath());
        assertEquals("P-0001,206730415,1200000.0,12,0.12,2026-01-15,ACTIVO,COMPUESTO", prestamos.get(0));

        Prestamo leido = instance.buscar("P-0001");
        assertTrue(leido.getTipoInteres() instanceof InteresCompuesto);
        assertEquals(112682.50, leido.getCuota(1).getMonto(), 0.001);

        CoopeTicaException e = assertThrows(CoopeTicaException.class,
                () -> instance.solicitar("118450236", 1000.0, 12, 0.12, (TasaInteres) null, FECHA));
        assertEquals("Debe elegir el tipo de interes", e.getMessage());
    }

}
