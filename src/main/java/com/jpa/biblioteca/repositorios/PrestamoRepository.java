package com.jpa.biblioteca.repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.jpa.biblioteca.Prestamo;

public interface PrestamoRepository extends JpaRepository<Prestamo,Long>{
    @Query("SELECT p FROM Prestamo p WHERE p.fechaDevolucionReal IS NULL AND p.fechaDevolucionPrevista < CURRENT_DATE")
    List<Prestamo> findPrestamosVencidos();
}