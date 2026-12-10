/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package coopetica.datos;

import java.io.File;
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
public class GestorPersistenciaTest {

    @Rule
    public TemporaryFolder carpeta = new TemporaryFolder();

    private File carpetaOriginal;

    public GestorPersistenciaTest() {
    }

    @BeforeClass
    public static void setUpClass() {
    }

    @AfterClass
    public static void tearDownClass() {
    }

    @Before
    public void setUp() {
        carpetaOriginal = GestorPersistencia.getInstancia().getCarpeta();
    }

    @After
    public void tearDown() {
        GestorPersistencia.getInstancia().setCarpeta(carpetaOriginal);
    }

    /**
     * Test of getInstancia method: siempre devuelve el mismo objeto
     * (Singleton).
     */
    @Test
    public void testGetInstancia() {
        System.out.println("getInstancia");
        GestorPersistencia primera = GestorPersistencia.getInstancia();
        GestorPersistencia segunda = GestorPersistencia.getInstancia();
        assertNotNull(primera);
        assertSame(primera, segunda);
    }

    /**
     * Test of getRuta method, of class GestorPersistencia.
     */
    @Test
    public void testGetRuta() {
        System.out.println("getRuta");
        GestorPersistencia instance = GestorPersistencia.getInstancia();
        instance.setCarpeta(new File("datos"));
        assertEquals(new File("datos", "asociados.txt").getPath(), instance.getRuta(GestorPersistencia.ASOCIADOS));
    }

    /**
     * Test of prepararArchivos method: crea la carpeta y los cinco archivos.
     */
    @Test
    public void testPrepararArchivos() throws Exception {
        System.out.println("prepararArchivos");
        File datos = new File(carpeta.getRoot(), "datos");
        GestorPersistencia instance = GestorPersistencia.getInstancia();
        instance.setCarpeta(datos);
        instance.prepararArchivos();

        assertTrue(datos.isDirectory());
        String[] archivos = {"sucursales.txt", "asociados.txt", "cuentas.txt", "prestamos.txt", "cuotas.txt", "parametros.txt"};
        for (String nombre : archivos) {
            assertTrue(nombre, new File(datos, nombre).isFile());
        }
    }

    /**
     * Test of setCarpeta method: no acepta una carpeta nula.
     */
    @Test
    public void testSetCarpeta() {
        System.out.println("setCarpeta");
        GestorPersistencia instance = GestorPersistencia.getInstancia();
        assertThrows(IllegalArgumentException.class, () -> instance.setCarpeta(null));
        File otra = carpeta.getRoot();
        instance.setCarpeta(otra);
        assertEquals(otra, instance.getCarpeta());
    }

}
