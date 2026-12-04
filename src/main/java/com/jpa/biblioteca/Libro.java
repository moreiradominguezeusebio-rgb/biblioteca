package com.jpa.biblioteca;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

@Entity
@Table(name = "libros")
public class Libro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String isbn;
    @Column(nullable = false)
    private String titulo;
    @Column(name = "anio_publicacion", nullable = false)
    private Integer anioPublicacion;
    @Column(name = "num_paginas", nullable = false)
    private Integer numPaginas;
    @Column(name = "ejemplares_disponibles", nullable = false)
    private Integer ejemplaresDisponibles;
    @ManyToOne
    @JoinColumn (name = "editorial_id")
    private Editorial editorial;
    @OneToMany(mappedBy = "libro")  
    private List<Prestamo> prestamos = new ArrayList<>();
    @ManyToMany 
    @JoinTable(
    name = "libros_autores",
    joinColumns = @JoinColumn(name = "libro_id"),
    inverseJoinColumns = @JoinColumn(name = "autor_id")
)
    private List<Autor> autores = new ArrayList<>();



    public Libro(String isbn, String titulo, Integer anioPublicacion, Integer numPaginas,
            Integer ejemplaresDisponibles) {
        this.isbn = isbn;
        this.titulo = titulo;
        this.anioPublicacion = anioPublicacion;
        this.numPaginas = numPaginas;
        this.ejemplaresDisponibles = ejemplaresDisponibles;
    }

    public Libro() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public Integer getAnioPublicacion() {
        return anioPublicacion;
    }

    public void setAnioPublicacion(Integer anioPublicacion) {
        this.anioPublicacion = anioPublicacion;
    }

    public Integer getNumPaginas() {
        return numPaginas;
    }

    public void setNumPaginas(Integer numPaginas) {
        this.numPaginas = numPaginas;
    }

    public Integer getEjemplaresDisponibles() {
        return ejemplaresDisponibles;
    }

    public void setEjemplaresDisponibles(Integer ejemplaresDisponibles) {
        this.ejemplaresDisponibles = ejemplaresDisponibles;
    }

    public Editorial getEditorial() {
        return editorial;
    }

    public void setEditorial(Editorial editorial) {
        this.editorial = editorial;
    }

    public List<Prestamo> getPrestamos() {
        return prestamos;
    }

    public void setPrestamos(List<Prestamo> prestamos) {
        this.prestamos = prestamos;
    }
    
    public void addPrestamo(Prestamo prestamo) {
        prestamos.add(prestamo);
        prestamo.setLibro(this);
    }

    public List<Autor> getAutores() {
        return autores;
    }

    public void setAutores(List<Autor> autores) {
        this.autores = autores;
    }

    public void addAutor(Autor autor) {
        autores.add(autor);
        autor.getLibros().add(this);
    }
    
}
