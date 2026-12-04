package com.jpa.biblioteca.repositorios;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jpa.biblioteca.Carnet;

public interface CarnetRepository extends JpaRepository<Carnet,Long>{
    
}