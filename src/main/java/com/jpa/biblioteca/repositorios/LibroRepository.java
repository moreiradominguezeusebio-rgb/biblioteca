package com.jpa.biblioteca.repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.jpa.biblioteca.Autor;
import com.jpa.biblioteca.Libro;

public interface LibroRepository extends JpaRepository<Libro,Long>{
    @Query("SELECT l FROM Libro l JOIN l.autores a WHERE a = :autor ORDER BY l.anioPublicacion")
    List<Libro> findLibrosPorAutor(@Param("autor") Autor autor);
}