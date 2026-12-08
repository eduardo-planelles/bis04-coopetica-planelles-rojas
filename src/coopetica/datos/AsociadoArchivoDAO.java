/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package coopetica.datos;

import coopetica.modelo.Asociado;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Eduardo Planelles
 */
public class AsociadoArchivoDAO {

    public String nombreArchivo = "datos/asociados.txt";

    public AsociadoArchivoDAO() throws IOException {
        File carpeta = new File("datos");
        if (!carpeta.exists()) {
            carpeta.mkdir();
        }
        File archivo = new File(nombreArchivo);
        if (!archivo.exists()) {
            archivo.createNewFile();
        }
    }

    public List<Asociado> listar() throws IOException {
        List<Asociado> lista = new ArrayList<>();
        try (BufferedReader bR = new BufferedReader(new FileReader(nombreArchivo))) {
            String linea;
            while ((linea = bR.readLine()) != null) {
                String[] datosStrings = linea.split(",");
                if (datosStrings.length == 3) {
                    lista.add(new Asociado(datosStrings[0], datosStrings[1], Double.parseDouble(datosStrings[2])));
                }
            }
        }
        return lista;
    }

    public void agregar(Asociado a) throws IOException {
        try (BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(nombreArchivo, true))) {
            bufferedWriter.append(a.getCedula() + "," + a.getNombre() + "," + a.getSaldoAportes());
            bufferedWriter.newLine();
        }
    }

}
