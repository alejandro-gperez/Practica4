package com.example.practica4.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

/**
 * Representa la entidad Numero y su mapeo con la tabla NUMERO de la base de
 * datos.
 * 
 * @author Alejandro Pérez
 * @version 1.0
 */

@Entity
@Table(name = "NUMERO")
public class Numero implements Serializable {

    private static final long serialVersionUID = -9018171233L;

    @SequenceGenerator(
        name = "Numero", 
        sequenceName = "SEQ_NUMERO", 
        allocationSize = 1
    )

    @GeneratedValue(
        strategy = GenerationType.SEQUENCE, 
        generator = "Numero"
    )

    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "numero")
    private String numeroCliente;

    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumeroCliente() {
        return this.numeroCliente;
    }

    public void setNumeroCliente(String numeroCliente) {
        this.numeroCliente = numeroCliente;
    }

    public Cliente getCliente() {
        return this.cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

}
