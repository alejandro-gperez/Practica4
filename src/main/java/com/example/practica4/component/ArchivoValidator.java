package com.example.practica4.component;

import java.util.Locale;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/**
 * Clase dedicada a verificar que un archivo proporcionado cumpla con
 * determinadas validaciones
 * 
 * @author Alejandro Pérez
 * @version 1.0
 */

@Component
public class ArchivoValidator {

    /**
     * Método encargado de verificar que el nombre del archivo tenga la extensión .xlsx.
     * 
     * @param archivo se recibe un archivo de tipo MultipartFile.
     * @return devuelve un booleano indicando si el archivo es xlsx (true) o no (false).
     */

    public boolean validarFormato(MultipartFile archivo) {

        String nombreArchivo = archivo.getOriginalFilename();

        if (nombreArchivo == null) {
            return false;
        }

        nombreArchivo = nombreArchivo.toLowerCase(Locale.ROOT);

        return nombreArchivo.endsWith(".xlsx");

    }

}
