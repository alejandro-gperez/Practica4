package com.example.practica4.dto;

import java.io.Serializable;
import java.util.List;

/**
 * Representa la respuesta al usuario al terminar de procesar satisfactoriamente
 * el Excel.
 * 
 * @author Alejandro Pérez
 * @version 1.0
 */

public class CargaResponseDTO implements Serializable {

    private static final long serialVersionUID = 1411258933L;

    private String mensaje;
    private int totalRegistros;
    private int registrosGuardados;
    private int registrosRechazados;
    private List<ErrorRegistroDTO> errores;

    public String getMensaje() {
        return this.mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public int getTotalRegistros() {
        return this.totalRegistros;
    }

    public void setTotalRegistros(int totalRegistros) {
        this.totalRegistros = totalRegistros;
    }

    public int getRegistrosGuardados() {
        return this.registrosGuardados;
    }

    public void setRegistrosGuardados(int registrosGuardados) {
        this.registrosGuardados = registrosGuardados;
    }

    public int getRegistrosRechazados() {
        return this.registrosRechazados;
    }

    public void setRegistrosRechazados(int registrosRechazados) {
        this.registrosRechazados = registrosRechazados;
    }

    public List<ErrorRegistroDTO> getErrores() {
        return this.errores;
    }

    public void setErrores(List<ErrorRegistroDTO> errores) {
        this.errores = errores;
    }

}
