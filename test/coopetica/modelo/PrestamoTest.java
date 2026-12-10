/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package coopetica.modelo;

import coopetica.excepciones.CoopeTicaException;
import java.time.LocalDate;
import java.util.ArrayList;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author Eduardo Planelles
 */
public class PrestamoTest {

    private Prestamo instance;

    public PrestamoTest() {
    }

    @BeforeClass
    public static void setUpClass() {
    }

    @AfterClass
    public static void tearDownClass() {
    }

    @Before
    public void setUp() {
        instance = new Prestamo("P-0001", "206730415", 1200000.0, 12, 0.12, LocalDate.of(2026, 1, 15));
    }

    @After
    public void tearDown() {
        instance = null;
    }

    /**
     * Test of calcularMontoCuota method, of class Prestamo.
     */
    @Test
    public void testCalcularMontoCuota() {
        System.out.println("calcularMontoCuota");
        assertEquals(112000.0, instance.calcularMontoCuota(), 0.001);

        Prestamo sinInteres = new Prestamo("P-0002", "118450236", 360000.0, 36, 0.0, LocalDate.of(2026, 1, 15));
        assertEquals(10000.0, sinInteres.calcularMontoCuota(), 0.001);
    }

    /**
     * El mismo prestamo con interes compuesto: 1 200 000 x 1.01 ^ 12 = 1 352
     * 190.04, entre 12 cuotas = 112 682.50.
     */
    @Test
    public void testCalcularMontoCuotaCompuesto() {
        System.out.println("calcularMontoCuota con interes compuesto");
        Prestamo compuesto = new Prestamo("P-0003", "206730415", 1200000.0, 12, 0.12,
                new InteresCompuesto(), LocalDate.of(2026, 1, 15));
        assertEquals(112682.50, compuesto.calcularMontoCuota(), 0.001);
        assertEquals(112682.50, compuesto.getCuota(12).getMonto(), 0.001);
        assertEquals("COMPUESTO", compuesto.getTipoInteres().getCodigo());

        assertEquals("SIMPLE", instance.getTipoInteres().getCodigo());
        assertThrows(IllegalArgumentException.class, () -> new Prestamo("P-0004", "206730415", 1000.0, 12, 0.12,
                null, LocalDate.of(2026, 1, 15)));
    }

    /**
     * Al crear el prestamo se genera una cuota por mes, con numero, monto y
     * fecha de vencimiento.
     */
    @Test
    public void testGetCuotas() {
        System.out.println("getCuotas");
        ArrayList<Cuota> cuotas = instance.getCuotas();
        assertEquals(12, cuotas.size());

        Cuota primera = cuotas.get(0);
        assertEquals(1, primera.getNumero());
        assertEquals(112000.0, primera.getMonto(), 0.001);
        assertEquals(LocalDate.of(2026, 2, 15), primera.getFechaVencimiento());
        assertEquals(EstadoCuota.PENDIENTE, primera.getEstado());

        Cuota ultima = cuotas.get(11);
        assertEquals(12, ultima.getNumero());
        assertEquals(LocalDate.of(2027, 1, 15), ultima.getFechaVencimiento());
    }

    /**
     * La lista que devuelve getCuotas es una copia: no cambia el prestamo.
     */
    @Test
    public void testGetCuotasEsCopia() {
        System.out.println("getCuotas es copia");
        instance.getCuotas().clear();
        assertEquals(12, instance.getCuotas().size());
    }

    /**
     * Test of getCuota method, of class Prestamo.
     */
    @Test
    public void testGetCuota() {
        System.out.println("getCuota");
        assertEquals(5, instance.getCuota(5).getNumero());
        assertNull(instance.getCuota(0));
        assertNull(instance.getCuota(13));
    }

    /**
     * Test of pagarCuota method, of class Prestamo.
     */
    @Test
    public void testPagarCuota() throws Exception {
        System.out.println("pagarCuota");
        instance.pagarCuota(1);
        assertEquals(EstadoCuota.PAGADA, instance.getCuota(1).getEstado());
        assertEquals(1, instance.cantidadCuotas(EstadoCuota.PAGADA));
        assertEquals(11 * 112000.0, instance.saldoPendiente(), 0.001);
        assertTrue(instance.estaActivo());
    }

    /**
     * Al pagar la ultima cuota pendiente, el prestamo queda PAGADO.
     */
    @Test
    public void testPagarTodasLasCuotas() throws Exception {
        System.out.println("pagar todas las cuotas");
        for (int i = 1; i <= 12; i++) {
            instance.pagarCuota(i);
        }
        assertEquals(EstadoPrestamo.PAGADO, instance.getEstado());
        assertEquals(0.0, instance.saldoPendiente(), 0.001);
        assertThrows(CoopeTicaException.class, () -> instance.pagarCuota(1));
    }

    /**
     * No se paga una cuota que no existe ni una que ya esta pagada.
     */
    @Test
    public void testPagarCuotaInvalida() throws Exception {
        System.out.println("pagarCuota invalida");
        instance.pagarCuota(3);
        CoopeTicaException e = assertThrows(CoopeTicaException.class, () -> instance.pagarCuota(3));
        assertEquals("La cuota 3 del prestamo P-0001 ya esta PAGADA.", e.getMessage());
        e = assertThrows(CoopeTicaException.class, () -> instance.pagarCuota(13));
        assertEquals("El prestamo P-0001 no tiene la cuota 13.", e.getMessage());
    }

    /**
     * Test of anular method, of class Prestamo: las pendientes se anulan y las
     * pagadas se conservan.
     */
    @Test
    public void testAnular() throws Exception {
        System.out.println("anular");
        instance.pagarCuota(1);
        instance.pagarCuota(2);
        instance.anular();
        assertEquals(EstadoPrestamo.ANULADO, instance.getEstado());
        assertEquals(2, instance.cantidadCuotas(EstadoCuota.PAGADA));
        assertEquals(10, instance.cantidadCuotas(EstadoCuota.ANULADA));
        assertEquals(0, instance.cantidadCuotas(EstadoCuota.PENDIENTE));
        assertFalse(instance.estaActivo());

        assertThrows(CoopeTicaException.class, () -> instance.anular());
        assertThrows(CoopeTicaException.class, () -> instance.pagarCuota(5));
    }

    /**
     * Test of activar method, of class Prestamo.
     */
    @Test
    public void testActivar() throws Exception {
        System.out.println("activar");
        CoopeTicaException e = assertThrows(CoopeTicaException.class, () -> instance.activar());
        assertTrue(e.getMessage().startsWith("Solo se puede activar un prestamo anulado"));
        instance.pagarCuota(1);
        instance.anular();
        instance.activar();
        assertEquals(EstadoPrestamo.ACTIVO, instance.getEstado());
        assertEquals(1, instance.cantidadCuotas(EstadoCuota.PAGADA));
        assertEquals(11, instance.cantidadCuotas(EstadoCuota.PENDIENTE));
        assertEquals(0, instance.cantidadCuotas(EstadoCuota.ANULADA));
        instance.pagarCuota(2);
        assertEquals(10, instance.cantidadCuotas(EstadoCuota.PENDIENTE));
    }

    /**
     * El constructor rechaza datos invalidos.
     */
    @Test
    public void testConstructorDatosInvalidos() {
        System.out.println("constructor con datos invalidos");
        LocalDate hoy = LocalDate.of(2026, 1, 15);
        assertThrows(IllegalArgumentException.class, () -> new Prestamo("", "206730415", 1000, 12, 0.12, hoy));
        assertThrows(IllegalArgumentException.class, () -> new Prestamo("P-0009", "206730415", 0, 12, 0.12, hoy));
        assertThrows(IllegalArgumentException.class, () -> new Prestamo("P-0009", "206730415", 1000, 0, 0.12, hoy));
        assertThrows(IllegalArgumentException.class, () -> new Prestamo("P-0009", "206730415", 1000, 12, -0.1, hoy));
        assertThrows(IllegalArgumentException.class, () -> new Prestamo("P-0009", "206730415", 1000, 12, 0.12, null));
    }

    /**
     * Test of equals method, of class Prestamo.
     */
    @Test
    public void testEquals() {
        System.out.println("equals");
        Prestamo mismoNumero = new Prestamo("P-0001", "118450236", 5000, 36, 0.1, LocalDate.of(2026, 3, 1));
        assertTrue(instance.equals(mismoNumero));
        assertEquals(instance.hashCode(), mismoNumero.hashCode());
        assertFalse(instance.equals(new Prestamo("P-0002", "206730415", 1200000.0, 12, 0.12, LocalDate.of(2026, 1, 15))));
    }

    /**
     * Test of toString method, of class Prestamo y de Cuota.
     */
    @Test
    public void testToString() {
        System.out.println("toString");
        assertEquals("Prestamo P-0001 - asociado 206730415 - monto 1200000.0 - 12 meses - Interes simple - cuota 112000.0 - ACTIVO",
                instance.toString());
        assertEquals("Cuota 1 - 112000.0 - vence 2026-02-15 - PENDIENTE", instance.getCuota(1).toString());
    }

}
