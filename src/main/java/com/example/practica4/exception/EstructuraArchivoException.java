package com.example.practica4.exception;

/**
 * Clase dedicada a representar una excepción producida cuando la estructura de
 * un
 * archivo de Excel (.xlsx) no cumple con la requerida.
 * 
 * @author Alejandro Pérez
 * @version 1.0
 */

public class EstructuraArchivoException extends RuntimeException {

    private static final long serialVersionUID = 9849515070L;

    /**
     * Construye una excepción de estructura de archivo conservando el mensaje
     * mediante
     * el constructor padre.
     * 
     * @param mensaje Texto que se utilizará para explicar el error ocurrido.
     */

    public EstructuraArchivoException(String mensaje) {
        super(mensaje);
    }

}
