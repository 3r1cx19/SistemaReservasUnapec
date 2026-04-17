-- ============================================================
--  Sistema de Reservación de Laboratorios – UNAPEC
--  Script de base de datos completo (mejorado)
-- ============================================================

CREATE DATABASE IF NOT EXISTS reservas_unapec
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_spanish_ci;

USE reservas_unapec;

-- ── Catálogo de Campus ───────────────────────────────────────
CREATE TABLE IF NOT EXISTS Campus (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    descripcion VARCHAR(100) NOT NULL,
    estado      ENUM('Activo','Inactivo') NOT NULL DEFAULT 'Activo'
);

-- ── Edificios ────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS Edificios (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    descripcion VARCHAR(100) NOT NULL,
    id_campus   INT NOT NULL,
    estado      ENUM('Activo','Inactivo') NOT NULL DEFAULT 'Activo',
    FOREIGN KEY (id_campus) REFERENCES Campus(id)
);

-- ── Aulas / Laboratorios ─────────────────────────────────────
CREATE TABLE IF NOT EXISTS Aulas (
    id               INT PRIMARY KEY AUTO_INCREMENT,
    descripcion      VARCHAR(100) NOT NULL,
    capacidad        INT NOT NULL DEFAULT 30,
    cupos_reservados INT NOT NULL DEFAULT 0,
    id_edificio      INT NOT NULL,
    estado           ENUM('Activo','Inactivo') NOT NULL DEFAULT 'Activo',
    CONSTRAINT chk_cupos CHECK (cupos_reservados >= 0 AND cupos_reservados <= capacidad),
    FOREIGN KEY (id_edificio) REFERENCES Edificios(id)
);

-- ── Empleados (Asistentes) ───────────────────────────────────
CREATE TABLE IF NOT EXISTS Empleados (
    id        INT PRIMARY KEY AUTO_INCREMENT,
    nombre    VARCHAR(80)  NOT NULL,
    apellido  VARCHAR(80)  NOT NULL,
    cargo     VARCHAR(100) DEFAULT 'Asistente',
    email     VARCHAR(150),
    estado    ENUM('Activo','Inactivo') NOT NULL DEFAULT 'Activo'
);

-- ── Usuarios (Solicitantes) ──────────────────────────────────
CREATE TABLE IF NOT EXISTS Usuarios (
    id        INT PRIMARY KEY AUTO_INCREMENT,
    nombre    VARCHAR(80)  NOT NULL,
    apellido  VARCHAR(80)  NOT NULL,
    email     VARCHAR(150),
    tipo      ENUM('Estudiante','Profesor','Administrativo') NOT NULL DEFAULT 'Estudiante',
    estado    ENUM('Activo','Inactivo') NOT NULL DEFAULT 'Activo'
);

-- ── Reservaciones ────────────────────────────────────────────
-- Las FKs garantizan integridad referencial.
-- La columna estado usa ENUM para evitar valores inválidos.
CREATE TABLE IF NOT EXISTS Reservaciones (
    no_reservacion INT          PRIMARY KEY AUTO_INCREMENT,
    id_empleado    INT          NOT NULL,
    id_aula        INT          NOT NULL,
    id_usuario     INT          NOT NULL,
    fecha          DATE         NOT NULL,
    horas          TINYINT      NOT NULL DEFAULT 1,
    comentario     TEXT,
    estado         ENUM('Activa','Cancelada','Completada') NOT NULL DEFAULT 'Activa',
    created_at     TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_empleado) REFERENCES Empleados(id),
    FOREIGN KEY (id_aula)     REFERENCES Aulas(id),
    FOREIGN KEY (id_usuario)  REFERENCES Usuarios(id)
);

-- ── Índices para mejorar rendimiento de consultas ────────────
CREATE INDEX idx_reservaciones_fecha    ON Reservaciones(fecha);
CREATE INDEX idx_reservaciones_aula     ON Reservaciones(id_aula);
CREATE INDEX idx_reservaciones_usuario  ON Reservaciones(id_usuario);
CREATE INDEX idx_reservaciones_empleado ON Reservaciones(id_empleado);

-- ============================================================
--  DATOS DE EJEMPLO
-- ============================================================

INSERT INTO Campus (descripcion) VALUES
    ('Campus Principal'),
    ('Campus Norte');

INSERT INTO Edificios (descripcion, id_campus) VALUES
    ('Edificio A', 1),
    ('Edificio B', 1),
    ('Edificio C', 2);

INSERT INTO Aulas (descripcion, capacidad, id_edificio) VALUES
    ('Laboratorio de Programación 1', 30, 1),
    ('Laboratorio de Redes',          25, 1),
    ('Laboratorio de Base de Datos',  20, 2),
    ('Laboratorio Multimedia',        25, 2),
    ('Aula de Proyectos Norte',       15, 3);

INSERT INTO Empleados (nombre, apellido, cargo, email) VALUES
    ('Carlos',   'Rodríguez', 'Asistente Lab', 'c.rodriguez@unapec.edu.do'),
    ('María',    'Pérez',     'Asistente Lab', 'm.perez@unapec.edu.do'),
    ('José',     'Martínez',  'Técnico',       'j.martinez@unapec.edu.do');

INSERT INTO Usuarios (nombre, apellido, email, tipo) VALUES
    ('Ana',    'García',    'a.garcia@unapec.edu.do',    'Profesor'),
    ('Luis',   'Gómez',     'l.gomez@estudiante.unapec.edu.do', 'Estudiante'),
    ('Carmen', 'López',     'c.lopez@unapec.edu.do',    'Administrativo'),
    ('Pedro',  'Fernández', 'p.fernandez@estudiante.unapec.edu.do', 'Estudiante');
