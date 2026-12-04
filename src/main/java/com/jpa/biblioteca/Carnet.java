package com.jpa.biblioteca;

import java.time.LocalDate;

import jakarta.persistence.*;

@Entity 
@Table (name = "carnets")
public class Carnet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column (unique = true, nullable = false)
    private String numero;
    @Column(nullable = false,name = "fecha_emision")
    private LocalDate fechaEmision;
    @Column(nullable = false,name = "fecha_caducidad")
    private LocalDate fechaCaducidad;
    @Column(nullable = false)
    private boolean activo;
    @OneToOne 
    @JoinColumn (name = "socio_id", unique = true)
    private Socio socio;


    public Carnet(){}

    public Carnet(String numero, LocalDate fechaEmision, LocalDate fechaCaducidad, boolean activo) {
        this.numero = numero;
        this.fechaEmision = fechaEmision;
        this.fechaCaducidad = fechaCaducidad;
        this.activo = activo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public LocalDate getFechaEmision() {
        return fechaEmision;
    }

    public void setFechaEmision(LocalDate fechaEmision) {
        this.fechaEmision = fechaEmision;
    }

    public LocalDate getFechaCaducidad() {
        return fechaCaducidad;
    }

    public void setFechaCaducidad(LocalDate fechaCaducidad) {
        this.fechaCaducidad = fechaCaducidad;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public Socio getSocio() {
        return socio;
    }

    public void setSocio(Socio socio) {
        this.socio = socio;
    }

    
}
