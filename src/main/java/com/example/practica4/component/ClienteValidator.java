package com.example.practica4.component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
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

    private static final int[] MUNICIPIOS_POR_DEPARTAMENTO = {
            17, 8, 16, 16, 13, 14,
            19, 8, 24, 21, 9, 30,
            32, 21, 8, 17, 14, 5,
            11, 11, 7, 17
    };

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

        if (cliente.getNit().isBlank() || cliente.getNit() == null) {
            errores.add("El campo 'NIT' es obligatorio.");
        }

        if (cliente.getDpi().isBlank() || cliente.getDpi() == null) {
            errores.add("El campo 'DPI' es obligatorio.");
        }

        if (cliente.getPrimerNombre().isBlank() || cliente.getPrimerNombre() == null) {
            errores.add("El campo 'Primer Nombre' es obligatorio.");
        }

        if (cliente.getPrimerApellido().isBlank() || cliente.getPrimerApellido() == null) {
            errores.add("El campo 'Primer Apellido' es obligatorio.");
        }

        if (cliente.getFechaNacimiento().isBlank() || cliente.getFechaNacimiento() == null) {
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

        if (!nitNormalizado.matches("\\d{1,11}-?[0-9K]")) {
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

    /**
     * Verifica el formato, los códigos geográficos y el
     * dígito verificador de un CUI guatemalteco.
     *
     * @param dpi código único de identificación.
     * @return true si cumple con las validaciones.
     */
    public boolean validarDpi(String dpi) {

        if (dpi == null || dpi.isBlank()) {
            return false;
        }

        if (!dpi.matches("\\d{13}")) {
            return false;
        }

        int departamento = Integer.parseInt(dpi.substring(9, 11));
        int municipio = Integer.parseInt(dpi.substring(11, 13));

        if (departamento < 1 || departamento > 22) {
            return false;
        }

        if (municipio < 1
                || municipio > MUNICIPIOS_POR_DEPARTAMENTO[departamento - 1]) {
            return false;
        }

        int suma = 0;
        int factor = 2;

        for (char digito : dpi.substring(0, 8).toCharArray()) {

            suma += Character.getNumericValue(digito) * factor;
            factor++;

        }

        int digitoCalculado = suma % 11;

        int digitoVerificador = Character.getNumericValue(dpi.charAt(8));

        return digitoVerificador == digitoCalculado;

    }

    /**
     * Verifica el formato y la existencia de determinada fecha.
     *
     * @param fechaNacimiento fecha de nacimiento del usuario.
     * @return true si es una fecha existente y bien formateada.
     */

    public boolean validarFechaNacimiento(String fechaNacimiento) {

        if (fechaNacimiento == null || fechaNacimiento.isBlank()) {
            return false;
        }

        try {

            DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

            LocalDate.parse(fechaNacimiento, dateTimeFormatter);

            return true;

        } catch (DateTimeParseException e) {
            return false;
        }

    }

    /**
     * Separa múltiples números de teléfono y verifica su formato.
     *
     * @param telefonos Cadena que contiene uno o varios teléfonos separados por '|'
     * @return Devuelve true si todos los teléfonos tienen un formato válido o si no se proporcionaron teléfonos.
     */

    public boolean validarTelefonos(String telefonos) {

        if (telefonos == null || telefonos.isBlank()) {
            return true;
        }

        String[] telefonosSeparados = telefonos.split("\\|", -1);

        for (String telefono : telefonosSeparados) {
            if (!telefono.matches("\\d{8}")) {
                return false;
            }
           
        }

        return true;
    }
}
