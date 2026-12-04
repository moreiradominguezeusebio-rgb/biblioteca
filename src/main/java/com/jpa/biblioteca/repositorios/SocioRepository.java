package com.jpa.biblioteca.repositorios;

import org.springframework.data.jpa.repository.JpaRepository;
import com.jpa.biblioteca.Socio;

public interface SocioRepository extends JpaRepository<Socio,Long>{
    
}