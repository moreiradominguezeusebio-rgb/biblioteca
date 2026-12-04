package com.jpa.biblioteca;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

@Entity
@Table(name = "socios")
public class Socio {
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;
    @Column (nullable = false,unique = true)
    private String dni;
    @Column (nullable = false)
    private String nombre;
    @Column (nullable = false)
    private String apellidos;
    @Column (nullable = true,unique = true)
    private String email;
    @Column(name = "fecha_alta", nullable = false)
    private LocalDate fechaAlta;
    @OneToOne (mappedBy = "socio",cascade = CascadeType.ALL)
    private Carnet carnet;

    @OneToMany (mappedBy = "socio")
    private List<Prestamo> prestamos = new ArrayList<>();

    


    public Socio(){}

    public Socio(String dni, String nombre, String apellidos, String email, LocalDate fechaAlta) {
        this.dni = dni;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.email = email;
        this.fechaAlta = fechaAlta;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDate getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(LocalDate fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public Carnet getCarnet() {
        return carnet;
    }

    public void setCarnet(Carnet carnet) {
        this.carnet = carnet;
        if (carnet != null) {
            carnet.setSocio(this);
        }
    }

    public List<Prestamo> getPrestamos() {
        return prestamos;
    }

    public void setPrestamos(List<Prestamo> prestamo) {
        this.prestamos = prestamo;
    }

    public void addPrestamo(Prestamo prestamo){
        prestamos.add(prestamo);
        prestamo.setSocio(this);
    }

    
}
