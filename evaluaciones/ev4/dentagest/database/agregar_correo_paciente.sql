USE dentagest_db;

ALTER TABLE paciente
    ADD COLUMN correo VARCHAR(100) NULL AFTER telefono;