-- EcoPrint DSY1102. MySQL / MariaDB (XAMPP).
-- No elimina tablas ni registros. Ejecutar primero en phpMyAdmin.
CREATE DATABASE IF NOT EXISTS ecoprint CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ecoprint;

CREATE TABLE IF NOT EXISTS cliente (
    codigo VARCHAR(8) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(150) NOT NULL,
    CONSTRAINT ck_cliente_codigo CHECK (CAST(LEFT(codigo, 4) AS BINARY) = 'CLI-' AND codigo REGEXP '^CLI-[0-9]{4}$'),
    CONSTRAINT ck_cliente_nombre CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
    CONSTRAINT ck_cliente_correo CHECK (correo REGEXP '^[^[:space:]@]+@[^[:space:]@]+[.][^[:space:]@]+$')
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS tipo_orden (
    id INT PRIMARY KEY,
    nombre VARCHAR(20) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS orden_impresion (
    codigo VARCHAR(8) PRIMARY KEY,
    tipo_id INT NOT NULL,
    cliente_codigo VARCHAR(8) NOT NULL,
    descripcion VARCHAR(250) NOT NULL,
    copias INT NOT NULL,
    estado VARCHAR(15) NOT NULL DEFAULT 'PENDIENTE',
    paginas INT NULL,
    modalidad VARCHAR(20) NULL,
    tamano VARCHAR(2) NULL,
    acabado VARCHAR(10) NULL,
    CONSTRAINT fk_orden_cliente FOREIGN KEY (cliente_codigo) REFERENCES cliente(codigo),
    CONSTRAINT fk_orden_tipo FOREIGN KEY (tipo_id) REFERENCES tipo_orden(id),
    CONSTRAINT ck_orden_codigo CHECK (CAST(LEFT(codigo, 4) AS BINARY) = 'IMP-' AND codigo REGEXP '^IMP-[0-9]{4}$'),
    CONSTRAINT ck_orden_descripcion CHECK (CHAR_LENGTH(TRIM(descripcion)) > 0),
    CONSTRAINT ck_orden_copias CHECK (copias BETWEEN 1 AND 100),
    CONSTRAINT ck_orden_estado CHECK (CAST(estado AS BINARY) IN ('PENDIENTE', 'EN_PROCESO', 'FINALIZADA')),
    CONSTRAINT ck_orden_subtipo CHECK (
        (tipo_id = 1 AND paginas IS NOT NULL AND paginas BETWEEN 1 AND 500
            AND modalidad IS NOT NULL AND CAST(modalidad AS BINARY) IN ('BLANCO_Y_NEGRO', 'COLOR')
            AND tamano IS NULL AND acabado IS NULL)
        OR
        (tipo_id = 2 AND paginas IS NULL AND modalidad IS NULL
            AND tamano IS NOT NULL AND CAST(tamano AS BINARY) IN ('A3', 'A2')
            AND acabado IS NOT NULL AND CAST(acabado AS BINARY) IN ('MATE', 'BRILLANTE'))
    )
) ENGINE=InnoDB;

-- Datos de prueba ficticios. Los dos ejemplos corresponden al PDF.
INSERT IGNORE INTO tipo_orden (id, nombre) VALUES (1, 'Documento'), (2, 'Afiche');
INSERT IGNORE INTO cliente (codigo, nombre, correo) VALUES
    ('CLI-0001', 'Cliente Demo Uno', 'demo1@example.com'),
    ('CLI-0002', 'Cliente Demo Dos', 'demo2@example.com');
INSERT IGNORE INTO orden_impresion
    (codigo, tipo_id, cliente_codigo, descripcion, copias, estado, paginas, modalidad, tamano, acabado)
VALUES
    ('IMP-0001', 1, 'CLI-0001', 'Documento de prueba a color', 2, 'PENDIENTE', 10, 'COLOR', NULL, NULL),
    ('IMP-0002', 2, 'CLI-0002', 'Afiche de prueba A2', 3, 'PENDIENTE', NULL, NULL, 'A2', 'BRILLANTE');
