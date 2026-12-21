package com.example.practica4.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.practica4.entity.Cliente;

/**
 * Repository encargado de establecer la comunicación hacia la base de datos en
 * la tabla 'Cliente'.
 * 
 * @author Alejandro Pérez
 * @version 1.0
 */

@Repository("clienteRepository")
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    /**
     * Método encargado de consultar en BD si existe un registro con determinado
     * NIT.
     * 
     * @param nit número de NIT a consultar.
     * @return true si existe en BD
     */

    boolean existsByNit(String nit);

    /**
     * Método encargado de consultar en BD si existe un registro con determinado
     * DPI.
     * 
     * @param dpi número de DPI a consultar.
     * @return true si existe en BD
     */

    boolean existsByDpi(String dpi);

}
