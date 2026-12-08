/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package coopetica.logica;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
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
public class ArchivosCuentasTest {

    @Rule
    public TemporaryFolder carpeta = new TemporaryFolder();

    private Path origen;

    public ArchivosCuentasTest() {
    }

    @BeforeClass
    public static void setUpClass() {
    }

    @AfterClass
    public static void tearDownClass() {
    }

    @Before
    public void setUp() throws IOException {
        origen = carpeta.newFile("cuentas.txt").toPath();
        Files.write(origen, List.of(
                "A,A-001,118450236,120000.0,0.05",
                "C,C-001,206730415,50000.0,20000.0"));
    }

    @After
    public void tearDown() {
        origen = null;
    }

    /**
     * Test of abrir method, of class ArchivosCuentas.
     */
    @Test
    public void testAbrir() throws Exception {
        System.out.println("abrir");
        CuentaServicio result = ArchivosCuentas.abrir(origen);
        assertNotNull(result);
        assertEquals(2, result.listar().size());
        assertEquals(170000.0, result.totalDepositado(), 0.001);
    }

    /**
     * abrir rechaza una ruta nula, un archivo que no existe, una carpeta y un
     * archivo con lineas invalidas.
     */
    @Test
    public void testAbrirArchivoInvalido() throws Exception {
        System.out.println("abrir archivo invalido");
        IOException e = assertThrows(IOException.class, () -> ArchivosCuentas.abrir(null));
        assertEquals("Seleccione un archivo de cuentas existente.", e.getMessage());
        assertThrows(IOException.class, () -> ArchivosCuentas.abrir(origen.resolveSibling("no-existe.txt")));
        assertThrows(IOException.class, () -> ArchivosCuentas.abrir(carpeta.getRoot().toPath()));

        Path malo = carpeta.newFile("malo.txt").toPath();
        Files.write(malo, List.of("Z,Z-001,118450236,100.0,0.0"));
        assertThrows(IOException.class, () -> ArchivosCuentas.abrir(malo));
    }

    /**
     * Test of conExtension method, of class ArchivosCuentas.
     */
    @Test
    public void testConExtension() {
        System.out.println("conExtension");
        Path ruta = Paths.get("datos", "cuentas");
        Path expResult = Paths.get("datos", "cuentas.txt");
        Path result = ArchivosCuentas.conExtension(ruta);
        assertEquals(expResult, result);

        Path conTxt = Paths.get("datos", "cuentas.txt");
        assertSame(conTxt, ArchivosCuentas.conExtension(conTxt));
        Path mayusculas = Paths.get("datos", "CUENTAS.TXT");
        assertSame(mayusculas, ArchivosCuentas.conExtension(mayusculas));
        assertEquals(Paths.get("datos", "cuentas.csv.txt"), ArchivosCuentas.conExtension(Paths.get("datos", "cuentas.csv")));
    }

    /**
     * Test of mismoArchivo method, of class ArchivosCuentas.
     */
    @Test
    public void testMismoArchivo() throws Exception {
        System.out.println("mismoArchivo");
        assertFalse(ArchivosCuentas.mismoArchivo(null, origen));
        assertFalse(ArchivosCuentas.mismoArchivo(origen, null));
        assertTrue(ArchivosCuentas.mismoArchivo(origen, origen));
        assertTrue(ArchivosCuentas.mismoArchivo(origen, origen.resolveSibling("cuentas")));
        assertFalse(ArchivosCuentas.mismoArchivo(origen, origen.resolveSibling("copia.txt")));
    }

    /**
     * Test of exportar method, of class ArchivosCuentas.
     */
    @Test
    public void testExportar() throws Exception {
        System.out.println("exportar");
        CuentaServicio servicio = ArchivosCuentas.abrir(origen);
        Path destino = origen.resolveSibling("copia");
        boolean reemplazar = false;
        ArchivosCuentas.exportar(servicio, origen, destino, reemplazar);

        Path copia = origen.resolveSibling("copia.txt");
        assertTrue(Files.exists(copia));
        assertEquals(Files.readAllLines(origen), Files.readAllLines(copia));
        assertEquals(2, ArchivosCuentas.abrir(copia).listar().size());
    }

    /**
     * exportar no reemplaza un archivo sin confirmacion y no escribe sobre el
     * archivo activo.
     */
    @Test
    public void testExportarDestinoInvalido() throws Exception {
        System.out.println("exportar con destino invalido");
        CuentaServicio servicio = ArchivosCuentas.abrir(origen);
        Path copia = origen.resolveSibling("copia.txt");
        ArchivosCuentas.exportar(servicio, origen, copia, false);

        IOException e = assertThrows(IOException.class, () -> ArchivosCuentas.exportar(servicio, origen, copia, false));
        assertEquals("El destino existe. Confirme antes de reemplazarlo.", e.getMessage());
        ArchivosCuentas.exportar(servicio, origen, copia, true);

        e = assertThrows(IOException.class, () -> ArchivosCuentas.exportar(servicio, origen, origen, true));
        assertEquals("Elija un destino distinto del archivo activo.", e.getMessage());
    }

}
