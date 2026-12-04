package com.jpa.biblioteca.repositorios;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jpa.biblioteca.Autor;

public interface AutorRepository extends JpaRepository<Autor,Long>{
    
}