-- =====================================================================
-- Script de base de datos: Catalogo de Tarjetas Graficas
-- Motor: MySQL 8+
-- =====================================================================

CREATE DATABASE IF NOT EXISTS tienda_tarjetas
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE tienda_tarjetas;

-- ---------------------------------------------------------------------
-- Usuario de aplicacion (no se usa root desde el codigo Java). Debe existir
-- tanto para conexiones por TCP (host '%') como localhost, segun como cada
-- integrante tenga configurado su MySQL.
-- ---------------------------------------------------------------------
CREATE USER IF NOT EXISTS 'tarjetas_user'@'%' IDENTIFIED BY 'tarjetas123';
CREATE USER IF NOT EXISTS 'tarjetas_user'@'localhost' IDENTIFIED BY 'tarjetas123';
GRANT ALL PRIVILEGES ON tienda_tarjetas.* TO 'tarjetas_user'@'%';
GRANT ALL PRIVILEGES ON tienda_tarjetas.* TO 'tarjetas_user'@'localhost';
FLUSH PRIVILEGES;

-- ---------------------------------------------------------------------
-- Tabla unica con columna discriminadora "tipo" (GAMER / PROFESIONAL /
-- COMPACTA). Las columnas propias de cada subtipo quedan NULL cuando no
-- corresponden. Esta es una decision de diseno valida y normalizada para
-- jerarquias de herencia simples (single table inheritance); se documenta
-- en el MER adjunto (MER.md).
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS tarjetas_graficas;
      CREATE TABLE IF NOT EXISTS tarjetas_graficas (
    id                 INT AUTO_INCREMENT PRIMARY KEY,
    tipo               VARCHAR(20)     NOT NULL,              -- 'GAMER' | 'PROFESIONAL' | 'COMPACTA'
    marca              VARCHAR(50)     NOT NULL,
    modelo             VARCHAR(80)     NOT NULL,
    memoria_gb         INT             NOT NULL,
    precio_base        DECIMAL(10,2)   NOT NULL,
    stock              INT             NOT NULL DEFAULT 0,
    fecha_ingreso      DATE            NOT NULL,

    -- columnas especificas de TarjetaGamer
    iluminacion_rgb    BOOLEAN         NULL,
    velocidad_reloj    INT             NULL,                  -- MHz

    -- columnas especificas de TarjetaProfesional
    certificacion_isv  VARCHAR(50)     NULL,
    soporta_ecc        BOOLEAN         NULL,

    -- columnas especificas de TarjetaCompacta
    consumo_watts      INT             NULL,

    CONSTRAINT chk_tipo CHECK (tipo IN ('GAMER', 'PROFESIONAL', 'COMPACTA')),
    CONSTRAINT chk_memoria_positiva CHECK (memoria_gb > 0),
    CONSTRAINT chk_precio_positivo CHECK (precio_base >= 0),
    CONSTRAINT chk_stock_no_negativo CHECK (stock >= 0)
);

-- ---------------------------------------------------------------------
-- Datos de ejemplo
-- ---------------------------------------------------------------------
INSERT INTO tarjetas_graficas
    (tipo, marca, modelo, memoria_gb, precio_base, stock, fecha_ingreso, iluminacion_rgb, velocidad_reloj, certificacion_isv, soporta_ecc, consumo_watts)
VALUES
    ('GAMER',       'NVIDIA', 'RTX 4070',        12, 650000, 8,  CURDATE(), TRUE,  2475, NULL,         NULL,  NULL),
    ('GAMER',       'AMD',    'RX 7800 XT',      16, 580000, 3,  CURDATE(), TRUE,  2430, NULL,         NULL,  NULL),
    ('PROFESIONAL', 'NVIDIA', 'RTX A4000',       16, 980000, 4,  CURDATE(), NULL,  NULL, 'Autodesk',   TRUE,  NULL),
    ('PROFESIONAL', 'AMD',    'Radeon Pro W7800', 32, 1450000, 2, CURDATE(), NULL, NULL, 'Solidworks', TRUE,  NULL),
    ('COMPACTA',    'NVIDIA', 'GT 1030',          2, 65000,  12, CURDATE(), NULL, NULL, NULL,          NULL,  30),
    ('COMPACTA',    'AMD',    'Radeon RX 550',    4, 85000,  6,  CURDATE(), NULL, NULL, NULL,          NULL,  50);
