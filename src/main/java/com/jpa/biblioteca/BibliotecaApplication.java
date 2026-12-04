package com.jpa.biblioteca;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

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
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootApplication
public class BibliotecaApplication {

	public static void main(String[] args) {
		SpringApplication.run(BibliotecaApplication.class, args);
	}

	@Bean
	public CommandLineRunner menuConsola(
			EditorialRepository editorialRepo,
			AutorRepository autorRepo,
			LibroRepository libroRepo,
			SocioRepository socioRepo,
			PrestamoRepository prestamoRepo,
			BibliotecaService bibliotecaService,
			TransactionTemplate txTemplate) {

		return args -> {
			Scanner sc = new Scanner(System.in);
			int opcion = -1;

			while (opcion != 0) {
				System.out.println("\n========= GESTIÓN DE BIBLIOTECA =========");
				System.out.println("1. Añadir Editorial");
				System.out.println("2. Añadir Autor");
				System.out.println("3. Añadir Libro");
				System.out.println("4. Añadir Socio (con Carnet en cascada)");
				System.out.println("5. Realizar Préstamo");
				System.out.println("6. Listar Libros y Préstamos Vencidos");
				System.out.println("0. Salir");
				System.out.print("Elige una opción: ");

				try {
					opcion = Integer.parseInt(sc.nextLine());
				} catch (NumberFormatException e) {
					System.out.println("Introduce un número válido.");
					continue;
				}

				switch (opcion) {
					case 1 -> {
						System.out.print("Nombre de la editorial: ");
						String nombre = sc.nextLine();
						System.out.print("País: ");
						String pais = sc.nextLine();

						Editorial editorial = new Editorial();
						editorial.setNombre(nombre);
						editorial.setPais(pais);
						editorialRepo.save(editorial);
						System.out.println("Editorial guardada con ID: " + editorial.getId());
					}

					case 2 -> {
						System.out.print("Nombre del autor: ");
						String nombre = sc.nextLine();
						System.out.print("Apellidos: ");
						String apellidos = sc.nextLine();
						System.out.print("Nacionalidad: ");
						String nacionalidad = sc.nextLine();
						System.out.print("Fecha de nacimiento (YYYY-MM-DD): ");
						LocalDate fechaNac = LocalDate.parse(sc.nextLine());

						Autor autor = new Autor(nombre, apellidos, nacionalidad, fechaNac);
						autorRepo.save(autor);
						System.out.println("Autor guardado con ID: " + autor.getId());
					}

					case 3 -> {
						txTemplate.executeWithoutResult(status -> {
							List<Editorial> editoriales = editorialRepo.findAll();
							if (editoriales.isEmpty()) {
								System.out.println("Primero debes crear al menos una editorial (Opción 1).");
								return;
							}

							System.out.print("ISBN: ");
							String isbn = sc.nextLine();
							System.out.print("Título: ");
							String titulo = sc.nextLine();
							System.out.print("Año de publicación: ");
							int anio = Integer.parseInt(sc.nextLine());
							System.out.print("Número de páginas: ");
							int paginas = Integer.parseInt(sc.nextLine());
							System.out.print("Ejemplares disponibles: ");
							int stock = Integer.parseInt(sc.nextLine());

							Libro libro = new Libro(isbn, titulo, anio, paginas, stock);

							System.out.println("Editoriales disponibles:");
							editoriales.forEach(e -> System.out.println("  ID " + e.getId() + ": " + e.getNombre()));
							System.out.print("Elige el ID de la editorial: ");
							Long idEd = Long.parseLong(sc.nextLine());
							Editorial editorial = editorialRepo.findById(idEd).orElse(null);
							if (editorial == null) {
								System.out.println("ID de editorial no válido. Operación cancelada.");
								return;
							}
							editorial.addLibro(libro);

							List<Autor> autores = autorRepo.findAll();
							if (!autores.isEmpty()) {
								System.out.println("Autores disponibles:");
								autores.forEach(a -> System.out
										.println("  ID " + a.getId() + ": " + a.getNombre() + " " + a.getApellidos()));
								System.out.print("Elige el ID del autor (o 0 para omitir): ");
								Long idAu = Long.parseLong(sc.nextLine());
								if (idAu != 0) {
									autorRepo.findById(idAu).ifPresent(libro::addAutor);
								}
							}

							libroRepo.save(libro);
							System.out.println("Libro guardado con ID: " + libro.getId());
						});
					}

					case 4 -> {
						System.out.print("DNI del socio: ");
						String dni = sc.nextLine();
						System.out.print("Nombre del socio: ");
						String nombre = sc.nextLine();
						System.out.print("Apellidos: ");
						String apellidos = sc.nextLine();
						System.out.print("Email: ");
						String email = sc.nextLine();

						System.out.print("Número de carnet (ej. CARNET-006): ");
						String numCarnet = sc.nextLine();
						System.out.print("¿Carnet activo? (true/false): ");
						boolean activo = Boolean.parseBoolean(sc.nextLine());

						Socio socio = new Socio(dni, nombre, apellidos, email, LocalDate.now());
						Carnet carnet = new Carnet(numCarnet, LocalDate.now(), LocalDate.now().plusYears(1), activo);
						socio.setCarnet(carnet);

						socioRepo.save(socio);
						System.out.println("Socio y carnet guardados en cascada. ID Socio: " + socio.getId());
					}

					case 5 -> {
						System.out.println("Socios registrados:");
						socioRepo.findAll().forEach(s -> System.out
								.println("  ID " + s.getId() + ": " + s.getNombre() + " " + s.getApellidos()));
						System.out.print("ID del socio: ");
						Long socioId = Long.parseLong(sc.nextLine());

						System.out.println("Libros registrados:");
						libroRepo.findAll().forEach(l -> System.out.println("  ID " + l.getId() + ": " + l.getTitulo()
								+ " (Stock: " + l.getEjemplaresDisponibles() + ")"));
						System.out.print("ID del libro: ");
						Long libroId = Long.parseLong(sc.nextLine());

						try {
							Prestamo p = bibliotecaService.realizarPrestamo(socioId, libroId);
							System.out.println("Préstamo realizado con éxito. ID Préstamo: " + p.getId());
						} catch (Exception e) {
							System.out.println("ERROR al prestar: " + e.getMessage());
						}
					}

					case 6 -> {
						System.out.println("\n--- LIBROS EN CATÁLOGO ---");
						libroRepo.findAll().forEach(l -> System.out.println("ID " + l.getId() + " | " + l.getTitulo()
								+ " | Stock: " + l.getEjemplaresDisponibles()));

						System.out.println("\n--- PRÉSTAMOS VENCIDOS ---");
						List<Prestamo> vencidos = prestamoRepo.findPrestamosVencidos();
						if (vencidos.isEmpty()) {
							System.out.println("No hay préstamos vencidos.");
						} else {
							vencidos.forEach(p -> System.out.println(
									"Préstamo ID " + p.getId() + " - Prevista: " + p.getFechaDevolucionPrevista()));
						}
					}

					case 0 -> System.out.println("Cerrando aplicación...");
					default -> System.out.println("Opción no válida.");
				}
			}
			sc.close();
		};
	}
}