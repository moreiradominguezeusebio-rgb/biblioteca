package com.jpa.biblioteca.servicios;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.jpa.biblioteca.Prestamo;
import com.jpa.biblioteca.Socio;
import com.jpa.biblioteca.Libro;
import com.jpa.biblioteca.repositorios.LibroRepository;
import com.jpa.biblioteca.repositorios.PrestamoRepository;
import com.jpa.biblioteca.repositorios.SocioRepository;

import jakarta.transaction.Transactional;

@Service
public class BibliotecaService {
    private SocioRepository socioRepository;
    private LibroRepository libroRepository;
    private PrestamoRepository prestamoRepository;

    public BibliotecaService(SocioRepository socioRepository, LibroRepository libroRepository,
            PrestamoRepository prestamoRepository) {
        this.socioRepository = socioRepository;
        this.libroRepository = libroRepository;
        this.prestamoRepository = prestamoRepository;
    }

    @Transactional
    public Prestamo realizarPrestamo(Long socioId, Long libroId) {

        Optional<Socio> socioOpc = socioRepository.findById(socioId);
        if (socioOpc.isEmpty()) {
            throw new IllegalArgumentException("Socio no encontrado");
        }
        Socio socio = socioOpc.get();

        Optional<Libro> libroOpc = libroRepository.findById(libroId);
        if (libroOpc.isEmpty()) {
            throw new IllegalArgumentException("Libro no encontrado");
        }
        Libro libro = libroOpc.get();

        if (libro.getEjemplaresDisponibles() <= 0) {
            throw new IllegalStateException("No hay ejemplares disponibles");
        }
        if (socio.getCarnet() == null || !socio.getCarnet().isActivo()) {
            throw new IllegalStateException("El socio no tiene un carnet activo");
        }

        libro.setEjemplaresDisponibles(libro.getEjemplaresDisponibles() - 1);

        Prestamo prestamo = new Prestamo(LocalDate.now(), LocalDate.now().plusDays(15), null);
        socio.addPrestamo(prestamo);
        libro.addPrestamo(prestamo);

        return prestamoRepository.save(prestamo);
    }
}
