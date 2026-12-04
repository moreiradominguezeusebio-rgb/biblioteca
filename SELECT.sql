SELECT 
    nombre, 
    apellidos, 
    date(fecha_nacimiento / 1000, 'unixepoch') AS fecha_legible
FROM autores;