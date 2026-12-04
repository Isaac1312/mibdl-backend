-- MiBDL: datos de muestra
<<<<<<< HEAD
-- Versión corregida (tipo, version y saga_genero)

-- psql -U postgres -f creacion_bd.sql
-- Conectarse a la base (comando de psql) hacerle skip
=======
>>>>>>> e95964d1d26e12c527193492f29a1f1ee731afd3
\c mibdl

-- Usuarios
INSERT INTO usuario (nombre_usuario, nombre, apellidos, correo, contrasena, fecha_registro) VALUES
('lunadepapel', 'Valeria', 'Quesada Montero', 'valeria.quesada@mibdl.app', 'Macondo#1967', '2026-01-10'),
('el_cronopio', 'Andrés', 'Villalobos Rojas', 'andres.villalobos@mibdl.app', 'Rayuela_62!', '2026-02-03'),
('tinta_y_cafe', 'Daniela', 'Brenes Solís', 'daniela.brenes@mibdl.app', 'Guts&Casca1990', '2026-03-15'),
('isaac_arce', 'Isaac', 'Arce', 'isaac.arce@mibdl.app', 'Rorschach_1987', '2025-02-10'),
('maria_celeste', 'María Celeste', 'Sánchez Marín', 'mariaceleste.sanchez@mibdl.app', 'Remedios&LaBella', '2024-02-01'),
('josue_gonzalez', 'Josué David', 'González Alvarado', 'josue.gonzalez@mibdl.app', 'Dobby_es_libre2', '2024-04-10');

-- Autores
INSERT INTO autor (nombre, apellidos, alias) VALUES
('Joanne', 'Rowling', 'J. K. Rowling'),
('Gabriel', 'García Márquez', 'Gabo'),
('Alan', 'Moore', null),
('Dave', 'Gibbons', null),
('Kentaro', 'Miura', null);

-- Sagas
INSERT INTO saga (nombre, descripcion) VALUES
('Harry Potter', 'Siete novelas sobre un niño que descubre que es mago y estudia en Hogwarts'),
('Berserk', 'Manga de fantasía oscura que sigue a Guts, un mercenario marcado por su destino');

-- Generos
INSERT INTO genero (nombre) VALUES
('Fantasía'), ('Realismo mágico'), ('Superhéroes'), ('Acción'), ('Ficción');

-- Formatos
INSERT INTO formato (nombre) VALUES
('Físico'), ('Electrónico'), ('Audiolibro');

-- Tipos
INSERT INTO tipo (nombre) VALUES
('novela'), ('comic'), ('manga'), ('ensayo');

-- Libros (tipoID: 1 novela, 2 comic, 3 manga, 4 ensayo)
INSERT INTO libro (titulo, fecha_publicacion, total_capitulos, tipoID, sagaID, volumen) VALUES
('Harry Potter y la piedra filosofal', '1997-06-26', 17, 1, 1, 1),
('Harry Potter y la cámara secreta', '1998-07-02', 18, 1, 1, 2),
('Cien años de soledad', '1967-05-30', 20, 1, null, null),
('Watchmen', '1987-09-01', 12, 2, null, null),
('Berserk Vol. 1', '1990-11-26', 8, 3, 2, 1);

-- Versiones (ediciones) de cada libro. Datos de muestra.
-- Cien años de soledad tiene dos ediciones con distinto número de páginas
INSERT INTO version (libroID, editorial, fecha_edicion, total_paginas) VALUES
(1, 'Bloomsbury', '1997-06-26', 223),   -- versionID 1
(2, 'Bloomsbury', '1998-07-02', 251),   -- versionID 2
(3, 'Sudamericana', '1967-05-30', 471), -- versionID 3
(3, 'Debolsillo', '2012-01-01', 496),   -- versionID 4
(4, 'DC Comics', '1987-09-01', 416),    -- versionID 5
(5, 'Hakusensha', '1990-11-26', 224);   -- versionID 6

-- libro - autor
INSERT INTO libro_autor (libroID, autorID) VALUES
(1, 1), (2, 1), (3, 2), (4, 3), (4, 4), (5, 5);

-- saga - género (géneros generales de cada saga)
INSERT INTO saga_genero (sagaID, generoID) VALUES
(1, 1),          -- Harry Potter: Fantasía
(2, 1), (2, 4);  -- Berserk: Fantasía, Acción

-- libro - género (solo libros sin saga o con géneros particulares)
INSERT INTO libro_genero (libroID, generoID) VALUES
(3, 2), (3, 5), (4, 3), (4, 5);

-- Lista lectura futura
INSERT INTO lista_lectura_futura (usuarioID, libroID, fecha_agregado, prioridad) VALUES
(1, 4, '2026-04-01', 2),
(1, 5, '2026-04-02', 1),
(2, 3, '2026-05-10', 3),
(3, 1, '2026-05-12', 4),
(4, 5, '2025-12-01', 2),
(5, 2, '2026-07-01', 3),
(6, 4, '2026-08-05', 5);

-- Progreso (ahora sobre una versión del libro)
INSERT INTO progreso (usuarioID, versionID, formatoID, fecha_inicio, fecha_fin, estado, calificacion) VALUES
(1, 1, 1, '2026-01-15', '2026-01-28', 'terminado', 5),
(1, 3, 2, '2026-02-01', null, 'leyendo', null),
(2, 1, 3, '2026-03-01', '2026-03-20', 'terminado', 4),
(2, 5, 1, '2026-04-05', null, 'leyendo', null),
(3, 6, 2, '2026-05-02', '2026-05-09', 'terminado', 5),
(4, 5, 1, '2025-11-01', '2025-11-20', 'abandonado', 2),
(5, 4, 1, '2026-06-10', null, 'pausado', null),
(6, 2, 2, '2026-08-01', null, 'leyendo', null);

-- Sesiones de lectura
INSERT INTO sesion_lectura (progresoID, num_sesion, fecha, pagina_inicio, pagina_fin, capitulo_alcanzado, minutos) VALUES
(1, 1, '2026-01-15', 1, 60, 5, 70),
(1, 2, '2026-01-20', 61, 150, 11, 95),
(1, 3, '2026-01-28', 151, 223, 17, 80),
(2, 1, '2026-02-01', 1, 40, 2, 55),
(2, 2, '2026-02-08', 41, 95, 4, 65),
(3, 1, '2026-03-01', 1, 110, 8, 120),
(3, 2, '2026-03-20', 111, 223, 17, 130),
(4, 1, '2026-04-05', 1, 50, 2, 60),
(5, 1, '2026-05-02', 1, 110, 4, 90),
(5, 2, '2026-05-09', 111, 224, 8, 95),
(6, 1, '2025-11-01', 1, 30, 1, 40),
(6, 2, '2025-11-20', 31, 45, 2, 25),
(7, 1, '2026-06-10', 1, 80, 4, 100),
(8, 1, '2026-08-01', 1, 70, 5, 85),
(8, 2, '2026-08-03', 71, 130, 9, 75);


-- Pruebas
SELECT * FROM usuario;
SELECT * FROM autor;
SELECT * FROM version;
SELECT * FROM sesion_lectura;

-- Vista
SELECT * FROM vw_progreso_lectura;

-- Géneros de cada libro: los propios del libro más los de su saga
SELECT l.titulo, g.nombre AS genero
FROM libro l
JOIN genero g ON g.generoID IN (
    SELECT lg.generoID FROM libro_genero lg WHERE lg.libroID = l.libroID
    UNION
    SELECT sg.generoID FROM saga_genero sg WHERE sg.sagaID = l.sagaID
)
ORDER BY l.titulo, g.nombre;

-- Páginas leídas por un usuario en un mes
SELECT *
FROM vw_paginas_por_mes
WHERE nombre_usuario = 'lunadepapel' and anio = 2026 and mes = 1;

-- Páginas leídas por usuario en cada año
SELECT nombre_usuario, anio, sum(paginas_leidas) as paginas_del_anio
FROM vw_paginas_por_mes
GROUP BY nombre_usuario, anio
ORDER BY nombre_usuario, anio;

SELECT * FROM vw_paginas_por_mes;
