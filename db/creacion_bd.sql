-- MiBDL: Mi Base de Datos de Libros y Cómics
<<<<<<< HEAD
-- Versión corregida (Entrega #1 con correcciones de la revisión)

DROP DATABASE IF EXISTS mibdl;
CREATE DATABASE mibdl;
-- psql -U postgres -f creacion_bd.sql
-- Conectarse a la base nueva (comando de psql) hacerle skip
=======

DROP DATABASE IF EXISTS mibdl;
CREATE DATABASE mibdl;
>>>>>>> e95964d1d26e12c527193492f29a1f1ee731afd3
\c mibdl

-- Entidades

CREATE TABLE usuario (
    usuarioID int generated always as identity primary key,
    nombre_usuario varchar(50) not null unique,
    nombre varchar(80) not null,
    apellidos varchar(80) not null,
    correo varchar(120) not null unique,
    contrasena varchar(255) not null,
    fecha_registro date not null default current_date
);

CREATE TABLE autor (
    autorID int generated always as identity primary key,
    nombre varchar(80) not null,
    apellidos varchar(80),
    alias varchar(80)
);

CREATE TABLE saga (
    sagaID int generated always as identity primary key,
    nombre varchar(120) not null,
    descripcion text
);

CREATE TABLE genero (
    generoID int generated always as identity primary key,
    nombre varchar(60) not null unique
);

CREATE TABLE formato (
    formatoID int generated always as identity primary key,
    nombre varchar(40) not null unique
);

<<<<<<< HEAD
-- Corrección: el tipo pasa de ser un atributo con CHECK a una entidad
=======

>>>>>>> e95964d1d26e12c527193492f29a1f1ee731afd3
-- (novela, comic, manga, ensayo). Relación muchos a uno: libro -> tipo
CREATE TABLE tipo (
    tipoID int generated always as identity primary key,
    nombre varchar(30) not null unique
);

<<<<<<< HEAD
-- Corrección: editorial y total_paginas se mueven a version (ediciones)
=======

>>>>>>> e95964d1d26e12c527193492f29a1f1ee731afd3
CREATE TABLE libro (
    libroID int generated always as identity primary key,
    titulo varchar(200) not null,
    fecha_publicacion date,
    total_capitulos int check (total_capitulos > 0),
    tipoID int not null references tipo(tipoID),
    sagaID int references saga(sagaID) on delete set null,
    volumen int check (volumen > 0),
    check (volumen is null or sagaID is not null),
    unique (sagaID, volumen)
);

<<<<<<< HEAD
-- Corrección: nueva entidad version (edición de un libro).
=======
>>>>>>> e95964d1d26e12c527193492f29a1f1ee731afd3
-- Un libro tiene una o varias versiones, y cada una puede tener distinto número de páginas
CREATE TABLE version (
    versionID int generated always as identity primary key,
    libroID int not null references libro(libroID) on delete cascade,
    editorial varchar(100),
    fecha_edicion date,
    total_paginas int check (total_paginas > 0)
);


-- RELACIONES MUCHOS A MUCHOS

-- escribe
CREATE TABLE libro_autor (
    libroID int not null references libro(libroID) on delete cascade,
    autorID int not null references autor(autorID) on delete cascade,
    primary key (libroID, autorID)
);

-- clasifica: géneros particulares de un libro
<<<<<<< HEAD
-- (los géneros generales de una saga van en saga_genero)
=======
>>>>>>> e95964d1d26e12c527193492f29a1f1ee731afd3
CREATE TABLE libro_genero (
    libroID int not null references libro(libroID) on delete cascade,
    generoID int not null references genero(generoID) on delete cascade,
    primary key (libroID, generoID)
);

-- categoriza: nueva asociación saga - género
CREATE TABLE saga_genero (
    sagaID int not null references saga(sagaID) on delete cascade,
    generoID int not null references genero(generoID) on delete cascade,
    primary key (sagaID, generoID)
);

CREATE TABLE lista_lectura_futura (
    usuarioID int not null references usuario(usuarioID) on delete cascade,
    libroID int not null references libro(libroID) on delete cascade,
    fecha_agregado date not null default current_date,
    prioridad int check (prioridad between 1 and 5),
    primary key (usuarioID, libroID)
);


-- PROGRESO Y ENTIDAD DÉBIL

<<<<<<< HEAD
-- Corrección: el progreso corresponde a una version (edición) y no al libro directamente
=======
>>>>>>> e95964d1d26e12c527193492f29a1f1ee731afd3
CREATE TABLE progreso (
    progresoID int generated always as identity primary key,
    usuarioID int not null references usuario(usuarioID),
    versionID int not null references version(versionID),
    formatoID int not null references formato(formatoID),
    fecha_inicio date,
    fecha_fin date,
    estado varchar(20) not null default 'leyendo'
        check (estado in ('leyendo', 'terminado', 'abandonado', 'pausado')),
    calificacion int check (calificacion between 1 and 5),
    check (fecha_fin is null or fecha_fin >= fecha_inicio),
    check (estado <> 'terminado' or fecha_fin is not null)
);

CREATE TABLE sesion_lectura (
    progresoID int not null references progreso(progresoID) on delete cascade,
    num_sesion int not null,
    fecha date not null,
    pagina_inicio int check (pagina_inicio >= 0),
    pagina_fin int,
    capitulo_alcanzado int,
    minutos int check (minutos > 0),
    primary key (progresoID, num_sesion),
    check (pagina_fin >= pagina_inicio)
);


-- Vistas
-- 1
-- porcentaje_leido (atributo derivado del diagrama) se calcula aquí:
-- páginas leídas / total de páginas de la versión
CREATE VIEW vw_progreso_lectura AS
WITH totales AS (
    SELECT progresoID,
        sum(pagina_fin - pagina_inicio + 1) as paginas_leidas,
        sum(minutos) as minutos_totales
    FROM sesion_lectura
    GROUP BY progresoID
)
SELECT p.progresoID,
    u.usuarioID,
    u.nombre_usuario,
    l.titulo,
    t.nombre as tipo,
    s.nombre as saga,
    l.volumen,
    v.editorial,
    v.total_paginas,
    f.nombre as formato,
    p.estado,
    p.fecha_inicio,
    p.fecha_fin,
    p.calificacion,
    coalesce(tt.paginas_leidas, 0) as paginas_leidas,
    coalesce(tt.minutos_totales, 0) as minutos_totales,
    round(least(100, 100.0 * coalesce(tt.paginas_leidas, 0) / v.total_paginas), 2) as porcentaje_leido
FROM progreso p
JOIN usuario u ON u.usuarioID = p.usuarioID
JOIN version v ON v.versionID = p.versionID
JOIN libro l ON l.libroID = v.libroID
JOIN tipo t ON t.tipoID = l.tipoID
JOIN formato f ON f.formatoID = p.formatoID
LEFT JOIN saga s ON s.sagaID = l.sagaID
LEFT JOIN totales tt ON tt.progresoID = p.progresoID;

-- 2
CREATE VIEW vw_paginas_por_mes AS
SELECT u.usuarioID,
    u.nombre_usuario,
    extract(year from sl.fecha)::int as anio,
    extract(month from sl.fecha)::int as mes,
    count(*) as num_sesiones,
    count(distinct v.libroID) as libros_distintos,
    sum(sl.pagina_fin - sl.pagina_inicio + 1) as paginas_leidas,
    sum(sl.minutos) as minutos_totales
FROM sesion_lectura sl
JOIN progreso p ON p.progresoID = sl.progresoID
JOIN version v ON v.versionID = p.versionID
JOIN usuario u ON u.usuarioID = p.usuarioID
GROUP BY u.usuarioID, u.nombre_usuario, anio, mes;
