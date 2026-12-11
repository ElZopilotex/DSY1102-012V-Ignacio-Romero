DROP
DATABASE IF EXISTS dentagest_db;
CREATE
DATABASE dentagest_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE
dentagest_db;

CREATE TABLE paciente
(
    id_paciente     INT AUTO_INCREMENT PRIMARY KEY,
    rut             VARCHAR(12)  NOT NULL UNIQUE,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono        VARCHAR(20)  NOT NULL
) ENGINE=InnoDB;

CREATE TABLE tratamiento
(
    id_tratamiento     INT AUTO_INCREMENT PRIMARY KEY,
    codigo             VARCHAR(10) NOT NULL UNIQUE,
    id_paciente        INT         NOT NULL,
    tipo_tratamiento   ENUM('LIMPIEZA', 'ORTODONCIA') NOT NULL,
    pieza_dental       INT         NOT NULL,
    fecha              DATE        NOT NULL,
    estado             VARCHAR(25) NOT NULL,
    costo_base DOUBLE NOT NULL,
    incluye_fluoracion BOOLEAN NULL,
    nivel_sarro        VARCHAR(20) NULL,
    tipo_aparato       VARCHAR(40) NULL,
    duracion_meses     INT NULL,
    CONSTRAINT fk_tratamiento_paciente
        FOREIGN KEY (id_paciente) REFERENCES paciente (id_paciente)
            ON UPDATE CASCADE
            ON DELETE RESTRICT
) ENGINE=InnoDB;

INSERT INTO paciente (rut, nombre_completo, telefono)
VALUES ('19.571.133-K', 'Ignacio Alonso Romero Gutierrez', '+56967673326'),
       ('19.534.135-4', 'Constanza Maria Alejandra Gomez Meneses', '+56964024023'),
       ('13.275.485-3', 'Mirta Alejandra Gutierrez Gonzalez', '+56930587448');

INSERT INTO tratamiento (codigo, id_paciente, tipo_tratamiento, pieza_dental, fecha, estado, costo_base,
                         incluye_fluoracion, nivel_sarro, tipo_aparato, duracion_meses)
VALUES ('TRTO-0001', 1, 'LIMPIEZA', 11, '2026-12-10', 'Diagnosticado', 35000, TRUE, 'Moderado', NULL, NULL),
       ('TRTO-0002', 2, 'ORTODONCIA', 21, '2026-12-08', 'En tratamiento', 120000, NULL, NULL, 'Brackets Metálicos', 18),
       ('TRTO-0003', 1, 'LIMPIEZA', 36, '2026-12-05', 'Finalizado', 35000, FALSE, 'Severo', NULL, NULL),
       ('TRTO-0004', 3, 'ORTODONCIA', 14, '2026-12-11', 'Diagnosticado', 180000, NULL, NULL, 'Alineadores Invisibles',
        12);
