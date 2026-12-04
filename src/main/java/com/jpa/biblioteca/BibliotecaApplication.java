package com.jpa.biblioteca;

import java.time.LocalDate;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.jpa.biblioteca.repositorios.AutorRepository;
import com.jpa.biblioteca.repositorios.EditorialRepository;
import com.jpa.biblioteca.repositorios.LibroRepository;
import com.jpa.biblioteca.repositorios.PrestamoRepository;
import com.jpa.biblioteca.repositorios.SocioRepository;
import com.jpa.biblioteca.servicios.BibliotecaService;

@SpringBootApplication
public class BibliotecaApplication {

	public static void main(String[] args) {
		SpringApplication.run(BibliotecaApplication.class, args);
	}

	@Bean
	CommandLineRunner probarBiblioteca(
			EditorialRepository editorialRepo,
			AutorRepository autorRepo,
			LibroRepository libroRepo,
			SocioRepository socioRepo,
			PrestamoRepository prestamoRepo,
			BibliotecaService bibliotecaService) {

		return args -> {
			System.out.println("=== 1. GUARDANDO EDITORIAL, AUTOR Y LIBRO ===");
			Editorial editorial = new Editorial("Minotauro", "España");
			editorialRepo.save(editorial);

			// Si tu constructor de Autor pide 3 parámetros (nombre, nacionalidad,
			// fechaNacimiento),
			// sustituye la siguiente línea por:
			// Autor autor = new Autor("J.R.R. Tolkien", "Británica", LocalDate.of(1892, 1,
			// 3));
			Autor autor = new Autor("J.R.R.", "Tolkien", "Británica", LocalDate.of(1892, 1, 3));
			autorRepo.save(autor);

			Libro libro = new Libro("978-8445071403", "El Señor de los Anillos", 1954, 1200, 1);
			editorial.addLibro(libro);
			libro.addAutor(autor);
			libroRepo.save(libro);

			System.out.println("=== 2. GUARDANDO SOCIO + CARNET EN CASCADA (EJERCICIO 3) ===");
			Socio socioActivo = new Socio("12345678A", "Ana", "García", "ana@email.com", LocalDate.now());
			Carnet carnetActivo = new Carnet("CARNET-001", LocalDate.now(), LocalDate.now().plusYears(2), true);
			socioActivo.setCarnet(carnetActivo);
			socioRepo.save(socioActivo);

			Socio socioInactivo = new Socio("87654321B", "Luis", "Pérez", "luis@email.com", LocalDate.now());
			Carnet carnetInactivo = new Carnet("CARNET-002", LocalDate.now().minusYears(2),
					LocalDate.now().minusYears(1), false);
			socioInactivo.setCarnet(carnetInactivo);
			socioRepo.save(socioInactivo);

			System.out.println("=== 3. PROBANDO PRÉSTAMOS Y VALIDACIONES (EJERCICIO 4) ===");
			// Caso A: Préstamo válido (deja ejemplaresDisponibles en 0)
			Prestamo p1 = bibliotecaService.realizarPrestamo(socioActivo.getId(), libro.getId());
			System.out.println("Préstamo OK -> ID: " + p1.getId());

			// Caso B: Debe fallar porque ya no quedan ejemplares (stock = 0)
			try {
				bibliotecaService.realizarPrestamo(socioActivo.getId(), libro.getId());
			} catch (IllegalStateException e) {
				System.out.println("Bloqueado correctamente (sin stock): " + e.getMessage());
			}

			// Caso C: Debe fallar porque el carnet está inactivo
			Libro otroLibro = new Libro("978-8445071793", "El Hobbit", 1937, 310, 3);
			editorial.addLibro(otroLibro);
			otroLibro.addAutor(autor);
			libroRepo.save(otroLibro);

			try {
				bibliotecaService.realizarPrestamo(socioInactivo.getId(), otroLibro.getId());
			} catch (IllegalStateException e) {
				System.out.println("Bloqueado correctamente (carnet inactivo): " + e.getMessage());
			}

			System.out.println("=== 4. PROBANDO CONSULTAS JPQL (EJERCICIOS 5 Y 6) ===");
			Prestamo vencido = new Prestamo(
					LocalDate.now().minusDays(20),
					LocalDate.now().minusDays(5),
					null);
			socioActivo.addPrestamo(vencido);
			otroLibro.addPrestamo(vencido);
			prestamoRepo.save(vencido);

			List<Prestamo> vencidos = prestamoRepo.findPrestamosVencidos();
			System.out.println("Préstamos vencidos encontrados: " + vencidos.size());

			List<Libro> librosTolkien = libroRepo.findLibrosPorAutor(autor);
			System.out.println("Libros de Tolkien ordenados por año:");
			for (Libro l : librosTolkien) {
				System.out.println(" - " + l.getAnioPublicacion() + ": " + l.getTitulo());
			}
		};
	}
}