# Modelo 01 · Biblioteca municipal

**Nivel:** básico
**Diagrama:** [biblioteca.puml](biblioteca.puml)

## Contexto

Una biblioteca municipal quiere informatizar su catálogo y sus préstamos. Cada libro pertenece a una editorial y lo puede haber escrito uno o varios autores. Las personas que se dan de alta como socias reciben un carnet. Con ese carnet pueden llevarse libros prestados durante un tiempo.

## Entidades y atributos

### Editorial → tabla `editoriales`
Empresa que publica los libros.

| Atributo | Tipo | Significado |
|---|---|---|
| id | Long | Identificador interno, autogenerado. |
| nombre | String | Nombre comercial de la editorial. No puede repetirse. |
| pais | String | País donde tiene su sede. |
| web | String | Dirección de su página web (opcional). |

### Autor → tabla `autores`
Persona que escribe libros.

| Atributo | Tipo | Significado |
|---|---|---|
| id | Long | Identificador interno. |
| nombre, apellidos | String | Nombre completo del autor. |
| nacionalidad | String | País de origen. |
| fechaNacimiento | LocalDate | Fecha de nacimiento (opcional, a veces no se conoce). |

### Libro → tabla `libros`
Una obra del catálogo. Para simplificar, el modelo no distingue entre la obra y cada ejemplar físico: guarda solo cuántos ejemplares quedan disponibles.

| Atributo | Tipo | Significado |
|---|---|---|
| id | Long | Identificador interno. |
| isbn | String | Código internacional del libro (ISBN-13). Es único. |
| titulo | String | Título de la obra. |
| anioPublicacion | Integer | Año de publicación de la edición. |
| numPaginas | Integer | Número de páginas. |
| ejemplaresDisponibles | Integer | Ejemplares que se pueden prestar en este momento. Baja al prestar y sube al devolver. |

### Socio → tabla `socios`
Persona registrada que puede llevarse libros.

| Atributo | Tipo | Significado |
|---|---|---|
| id | Long | Identificador interno. |
| dni | String | Documento de identidad. Es único. |
| nombre, apellidos | String | Nombre completo. |
| email | String | Correo de contacto. Si se indica, es único. |
| fechaAlta | LocalDate | Día en que se dio de alta en la biblioteca. |

### Carnet → tabla `carnets`
Tarjeta física que identifica al socio en el mostrador.

| Atributo | Tipo | Significado |
|---|---|---|
| id | Long | Identificador interno. |
| numero | String | Número impreso en la tarjeta (código de barras). |
| fechaEmision | LocalDate | Fecha en que se emitió. |
| fechaCaducidad | LocalDate | Fecha a partir de la cual hay que renovarlo. |
| activo | boolean | `false` si se ha perdido o se ha bloqueado. |

### Prestamo → tabla `prestamos`
Guarda el hecho de que un socio se lleva un libro.

| Atributo | Tipo | Significado |
|---|---|---|
| id | Long | Identificador interno. |
| fechaPrestamo | LocalDate | Día en que se lleva el libro. |
| fechaDevolucionPrevista | LocalDate | Último día para devolverlo (normalmente 15 días después). |
| fechaDevolucionReal | LocalDate | Día en que lo devolvió. **Es `null` mientras el préstamo sigue abierto.** |

## Relaciones

| Relación | Cardinalidad | Anotación JPA sugerida | Lado propietario (FK) |
|---|---|---|---|
| Editorial – Libro | 1 : N | `@OneToMany(mappedBy)` en Editorial / `@ManyToOne` en Libro | Libro (`editorial_id`) |
| Autor – Libro | N : M | `@ManyToMany` + `@JoinTable(name="libros_autores")` | Libro (tabla intermedia) |
| Socio – Carnet | 1 : 1 | `@OneToOne` | Carnet (`socio_id`, único) |
| Socio – Prestamo | 1 : N | `@OneToMany` / `@ManyToOne` | Prestamo (`socio_id`) |
| Libro – Prestamo | 1 : N | `@OneToMany` / `@ManyToOne` | Prestamo (`libro_id`) |

> **Fíjate:** `Prestamo` relaciona Socio y Libro, que en el fondo es una relación N:M. No se modela con `@ManyToMany` porque la relación tiene **atributos propios** (las fechas). Por eso se convierte en una entidad con dos `@ManyToOne`.

## Conceptos JPA que se practican

- `@Entity`, `@Id`, `@GeneratedValue`, `@Column(unique, nullable, length)`
- `@OneToOne`, `@OneToMany` / `@ManyToOne` bidireccional, `@ManyToMany` sencillo
- `mappedBy` y lado propietario de una relación
- Tipos de fecha (`LocalDate`)

## Ejercicios propuestos

1. Implementa las 6 entidades. Haz que las relaciones Editorial–Libro y Socio–Prestamo sean **bidireccionales** y añade métodos auxiliares (`addLibro`, `addPrestamo`) que mantengan sincronizados los dos lados.
2. Decide qué lado de Autor–Libro es el propietario y justifícalo.
3. Configura la relación Socio–Carnet para que, al guardar un socio, su carnet se guarde también (`cascade`).
4. Crea un método que registre un préstamo: tiene que comprobar que `ejemplaresDisponibles > 0` y que el carnet está activo.
5. Consulta JPQL: préstamos no devueltos cuya `fechaDevolucionPrevista` ya ha pasado.
6. Consulta JPQL: libros de un autor concreto ordenados por año de publicación.
