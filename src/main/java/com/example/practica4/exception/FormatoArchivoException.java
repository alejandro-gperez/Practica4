package com.example.practica4.exception;

/**
 * Clase dedicada a representar una excepción producida cuando el formato de un
 * archivo no es admitido.
 * 
 * @author Alejandro Pérez
 * @version 1.0
 */

public class FormatoArchivoException extends RuntimeException {

    private static final long serialVersionUID = -8231417285L;

    /**
     * Construye una excepción de formato de archivo conservando el mensaje mediante
     * el constructor padre.
     * 
     * @param mensaje Texto que se utilizará para explicar el error ocurrido.
     */

    public FormatoArchivoException(String mensaje) {
        super(mensaje);
    }

    /**
     * Construye una excepción de formato de archivo conservando el mensaje y la
     * causa original mediante el constructor padre.
     * 
     * @param mensaje Texto que se utilizará para explicar el error ocurrido.
     * @param causa   Representa la excepción que originó el error.
     */

    public FormatoArchivoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

}
