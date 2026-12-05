CREATE DATABASE IF NOT EXISTS viviendas
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

USE viviendas;

CREATE TABLE IF NOT EXISTS tipos_vivienda (
                                              id_tipo INT AUTO_INCREMENT PRIMARY KEY,
                                              nombre VARCHAR(30) NOT NULL UNIQUE
    );

INSERT IGNORE INTO tipos_vivienda (id_tipo, nombre) VALUES
    (1, 'Departamento'),
    (2, 'Casa');

CREATE TABLE IF NOT EXISTS viviendas (
                                         id INT AUTO_INCREMENT PRIMARY KEY,
                                         id_tipo INT NOT NULL,
                                         codigo VARCHAR(50) NOT NULL,
    superficie DOUBLE NOT NULL,
    habitaciones INT NOT NULL,
    CONSTRAINT fk_viviendas_tipo
    FOREIGN KEY (id_tipo) REFERENCES tipos_vivienda(id_tipo)
    );

CREATE TABLE IF NOT EXISTS departamentos (
                                             id_vivienda INT PRIMARY KEY,
                                             piso INT NOT NULL,
                                             gasto_comun_al_dia BOOLEAN NOT NULL,
                                             estacionamiento_asignado BOOLEAN NOT NULL,
                                             CONSTRAINT fk_departamentos_vivienda
                                             FOREIGN KEY (id_vivienda) REFERENCES viviendas(id)
    ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS casas (
                                     id_vivienda INT PRIMARY KEY,
                                     tiene_patio BOOLEAN NOT NULL,
                                     CONSTRAINT fk_casas_vivienda
                                     FOREIGN KEY (id_vivienda) REFERENCES viviendas(id)
    ON DELETE CASCADE
    );