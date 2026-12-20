package com.example.practica4.dto;

import java.io.Serializable;

/**
 * Representa el error de un registro al procesar un Excel. Indica la fila y el
 * mensaje del error.
 * 
 * @author Alejandro Pérez
 * @version 1.0
 */

public class ErrorRegistroDTO implements Serializable {

    private static final long serialVersionUID = 727028899L;

    private int fila;
    private String mensaje;

    public ErrorRegistroDTO(int fila, String mensaje) {
        this.fila = fila;
        this.mensaje = mensaje;
    }

    public int getFila() {
        return this.fila;
    }

    public void setFila(int fila) {
        this.fila = fila;
    }

    public String getMensaje() {
        return this.mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

}
