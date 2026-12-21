package com.example.practica4.component;

import java.util.Locale;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/**
 * Clase dedicada a verificar que un archivo proporcionado cumpla con
 * determinadas validaciones.
 * 
 * @author Alejandro Pérez
 * @version 1.0
 */

@Component
public class ArchivoValidator {

    private static final int CANTIDAD_COLUMNAS = 8;

    /**
     * Método encargado de verificar que el nombre del archivo tenga la extensión
     * .xlsx.
     * 
     * @param archivo se recibe un archivo de tipo MultipartFile.
     * @return devuelve un booleano indicando si el archivo es xlsx (true) o no
     *         (false).
     */

    public boolean validarFormato(MultipartFile archivo) {

        String nombreArchivo = archivo.getOriginalFilename();

        if (nombreArchivo == null) {
            return false;
        }

        nombreArchivo = nombreArchivo.toLowerCase(Locale.ROOT);

        return nombreArchivo.endsWith(".xlsx");

    }

    /**
     * Método encargado de verificar que el archivo contenga un encabezado no vacío
     * con el número de columnas deseado y que no contenga información fuera de las columnas permitidas.
     * 
     * @param hoja se recibe la hoja de un archivo ya abierto.
     * @return devuelve un booleano indicando si el archivo cumple con la estructura
     *         deseada o no.
     */

    public boolean validarEstructura(Sheet hoja) {

        Row encabezado = hoja.getRow(0);

        if (encabezado == null || encabezado.getPhysicalNumberOfCells() != CANTIDAD_COLUMNAS
                || encabezado.getLastCellNum() != CANTIDAD_COLUMNAS) {
            return false;
        }

        DataFormatter dataFormatter = new DataFormatter();

        for (Cell celda : encabezado) {

            String contenidoCelda = dataFormatter.formatCellValue(celda);

            if (contenidoCelda.isBlank()) {
                return false;
            }

        }

        for (Row fila : hoja) {

            if (fila.getRowNum() == 0) {
                continue;
            }

            for (Cell celda : fila) {

                if (celda.getColumnIndex() >= CANTIDAD_COLUMNAS && !dataFormatter.formatCellValue(celda).isBlank()) {
                    return false;
                }
            }

        }

        return true;

    }

}
