package com.example.practica4.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.practica4.entity.Numero;

/**
 * Repository encargado de establecer la comunicación hacia la base de datos en
 * la tabla 'Numero'.
 * 
 * @author Alejandro Pérez
 * @version 1.0
 */

@Repository("numeroRepository")
public interface NumeroRepository extends JpaRepository<Numero, Long> {

}
