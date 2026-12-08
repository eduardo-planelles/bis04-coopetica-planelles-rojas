/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package coopetica.datos;

import coopetica.modelo.Cuenta;
import coopetica.modelo.CuentaAhorro;
import coopetica.modelo.CuentaCorriente;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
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
public class CuentaArchivoDAOTest {

    @Rule
    public TemporaryFolder carpeta = new TemporaryFolder();

    private File archivo;
    private CuentaArchivoDAO instance;

    public CuentaArchivoDAOTest() {
    }

    @BeforeClass
    public static void setUpClass() {
    }

    @AfterClass
    public static void tearDownClass() {
    }

    @Before
    public void setUp() throws IOException {
        archivo = new File(carpeta.getRoot(), "cuentas.txt");
        instance = new CuentaArchivoDAO(archivo.getPath());
    }

    @After
    public void tearDown() {
        instance = null;
    }

    /**
     * Test of listar method, of class CuentaArchivoDAO.
     */
    @Test
    public void testListar() throws Exception {
        System.out.println("listar");
        Files.write(archivo.toPath(), List.of(
                "A,A-001,118450236,120000.0,0.05",
                "",
                "C,C-001,206730415,50000.0,20000.0"));
        ArrayList<Cuenta> result = instance.listar();
        assertEquals(2, result.size());

        CuentaAhorro ahorro = (CuentaAhorro) result.get(0);
        assertEquals("A-001", ahorro.getNumero());
        assertEquals("118450236", ahorro.getCedulaAsociado());
        assertEquals(120000.0, ahorro.getSaldo(), 0.001);
        assertEquals(0.05, ahorro.getTasaInteres(), 0.0001);

        CuentaCorriente corriente = (CuentaCorriente) result.get(1);
        assertEquals("C-001", corriente.getNumero());
        assertEquals(20000.0, corriente.getLimiteSobregiro(), 0.001);
    }

    /**
     * Un archivo nuevo se crea vacio y no tiene cuentas.
     */
    @Test
    public void testListarArchivoNuevo() throws Exception {
        System.out.println("listar archivo nuevo");
        File nuevo = new File(carpeta.getRoot(), "nueva/cuentas.txt");
        CuentaArchivoDAO dao = new CuentaArchivoDAO(nuevo.toPath());
        assertTrue(nuevo.exists());
        assertEquals(0, dao.listar().size());
    }

    /**
     * Una linea con un tipo desconocido detiene la lectura e indica la linea.
     */
    @Test
    public void testListarLineaInvalida() throws Exception {
        System.out.println("listar con linea invalida");
        Files.write(archivo.toPath(), List.of(
                "A,A-001,118450236,120000.0,0.05",
                "X,X-001,118450236,100.0,0.0"));
        IOException e = assertThrows(IOException.class, () -> instance.listar());
        assertTrue(e.getMessage().startsWith("Linea 2 invalida en cuentas.txt"));
    }

    /**
     * Dos lineas con el mismo numero de cuenta no se aceptan.
     */
    @Test
    public void testListarCuentaRepetida() throws Exception {
        System.out.println("listar con cuenta repetida");
        Files.write(archivo.toPath(), List.of(
                "A,A-001,118450236,120000.0,0.05",
                "C,A-001,206730415,50000.0,20000.0"));
        assertThrows(IOException.class, () -> instance.listar());
    }

    /**
     * Test of guardarTodas method, of class CuentaArchivoDAO.
     */
    @Test
    public void testGuardarTodas() throws Exception {
        System.out.println("guardarTodas");
        ArrayList<Cuenta> cuentas = new ArrayList<>();
        cuentas.add(new CuentaAhorro("A-001", "118450236", 120000.0, 0.05));
        cuentas.add(new CuentaCorriente("C-001", "206730415", -5000.0, 20000.0));
        instance.guardarTodas(cuentas);

        List<String> lineas = Files.readAllLines(archivo.toPath());
        assertEquals(2, lineas.size());
        assertEquals("A,A-001,118450236,120000.0,0.05", lineas.get(0));
        assertEquals("C,C-001,206730415,-5000.0,20000.0", lineas.get(1));

        ArrayList<Cuenta> leidas = instance.listar();
        assertEquals(cuentas, leidas);
        assertEquals(-5000.0, leidas.get(1).getSaldo(), 0.001);
    }

    /**
     * Un tipo de cuenta que el archivo no conoce no se guarda.
     */
    @Test
    public void testGuardarTodasTipoNoSoportado() throws Exception {
        System.out.println("guardarTodas con tipo no soportado");
        ArrayList<Cuenta> cuentas = new ArrayList<>();
        cuentas.add(new Cuenta("P-001", "118450236", 100.0) {
            @Override
            public boolean retirar(double monto) {
                return false;
            }

            @Override
            public String getTipo() {
                return "Plazo";
            }
        });
        IOException e = assertThrows(IOException.class, () -> instance.guardarTodas(cuentas));
        assertEquals("Tipo de cuenta no soportado por el archivo: Plazo", e.getMessage());
    }

}
