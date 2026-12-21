package com.example.practica4.component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Component;

import com.example.practica4.dto.ClienteDTO;

/**
 * Clase dedicada a verificar que un registro de cliente proporcionado cumpla
 * con
 * determinadas validaciones.
 * 
 * @author Alejandro Pérez
 * @version 1.0
 */

@Component
public class ClienteValidator {

    /**
     * Método encargado de verificar que los campos obligatorios no estén vacíos y
     * enlistar los que lo estén
     * 
     * @param cliente se recibe un cliente con su información.
     * @return Devuelve una lista con cada uno de los campos obligatorios que están
     *         vacíos.
     */

    public List<String> validarCamposObligatorios(ClienteDTO cliente) {

        List<String> errores = new ArrayList<>();

        if (cliente.getNit().isBlank() || cliente == null) {
            errores.add("El campo 'NIT' es obligatorio.");
        }

        if (cliente.getDpi().isBlank() || cliente == null) {
            errores.add("El campo 'DPI' es obligatorio.");
        }

        if (cliente.getPrimerNombre().isBlank() || cliente == null) {
            errores.add("El campo 'Primer Nombre' es obligatorio.");
        }

        if (cliente.getPrimerApellido().isBlank() || cliente == null) {
            errores.add("El campo 'Primer Apellido' es obligatorio.");
        }

        if (cliente.getFechaNacimiento().isBlank() || cliente == null) {
            errores.add("El campo 'Fecha Nacimiento' es obligatorio.");
        }

        return errores;
    }

    /**
     * Verifica el formato y el dígito verificador de un NIT
     * guatemalteco tradicional mediante el algoritmo módulo 11.
     *
     * @param nit número de identificación tributaria.
     * @return true si el NIT es matemáticamente válido.
     */

    public boolean validarNit(String nit) {

        if (nit == null || nit.isBlank()) {
            return false;
        }

        String nitNormalizado = nit.trim().toUpperCase(Locale.ROOT);

        if (!nitNormalizado.matches("[0-9]{1,11}-?[0-9K]")) {
            return false;
        }

        nitNormalizado = nitNormalizado.replace("-", "");

        int longitud = nitNormalizado.length();

        char digitoVerificador = nitNormalizado.charAt(longitud - 1);

        int suma = 0;
        int factor = longitud;

        for (char digito : nitNormalizado.substring(0, longitud - 1).toCharArray()) {

            suma += Character.getNumericValue(digito) * factor;
            factor--;

        }

        int resultado = (11 - (suma % 11)) % 11;

        char digitoCalculado = resultado == 10
                ? 'K'
                : Character.forDigit(resultado, 10);

        return digitoVerificador == digitoCalculado;

    }

}
