-- ============================================================
-- ERP POO2 - Script de creación de base de datos MySQL
-- Ejecutar una sola vez antes de arrancar el programa
-- ============================================================

CREATE DATABASE IF NOT EXISTS erp_poo2
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE erp_poo2;

-- --------------------------------------------------------
-- PAISES
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS paises (
    id     INT          NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    PRIMARY KEY (id)
);

-- --------------------------------------------------------
-- CIUDADES
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS ciudades (
    id      INT          NOT NULL,
    nombre  VARCHAR(100) NOT NULL,
    id_pais INT          NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_ciudad_pais FOREIGN KEY (id_pais) REFERENCES paises(id)
);

-- --------------------------------------------------------
-- USUARIOS  (Administrador, Gerente, Operario en una sola tabla)
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS usuarios (
    id        INT          NOT NULL,
    nombre    VARCHAR(100) NOT NULL,
    apellido  VARCHAR(100),
    telefono  VARCHAR(20),
    correo    VARCHAR(150) NOT NULL UNIQUE,
    cargo     VARCHAR(100),
    rol       ENUM('Administrador','Gerente','Operario','Desconocido') NOT NULL,
    contrasena VARCHAR(255),
    -- campos de Administrador / Gerente
    nivel     INT,
    -- campos de Operario
    salario   FLOAT,
    turno     VARCHAR(50),
    id_almacen INT,          -- FK a almacenes; se llena después de crear almacenes
    PRIMARY KEY (id)
);

-- --------------------------------------------------------
-- ALMACENES
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS almacenes (
    id         INT          NOT NULL,
    nombre     VARCHAR(150) NOT NULL,
    id_ciudad  INT          NOT NULL,
    id_gerente INT          NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_almacen_ciudad  FOREIGN KEY (id_ciudad)  REFERENCES ciudades(id),
    CONSTRAINT fk_almacen_gerente FOREIGN KEY (id_gerente) REFERENCES usuarios(id)
);

-- Ahora podemos agregar la FK de operario → almacen
ALTER TABLE usuarios
    ADD CONSTRAINT fk_usuario_almacen
    FOREIGN KEY (id_almacen) REFERENCES almacenes(id);

-- --------------------------------------------------------
-- PRODUCTOS
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS productos (
    id                  INT           NOT NULL,
    sku                 VARCHAR(50)   NOT NULL UNIQUE,
    nombre              VARCHAR(150)  NOT NULL,
    descripcion         VARCHAR(255),
    precio_unitario     FLOAT         NOT NULL,
    stock_actual        INT           NOT NULL DEFAULT 0,
    proveedor           VARCHAR(100),
    tipo                VARCHAR(50),
    id_usuario_registro INT,
    PRIMARY KEY (id),
    CONSTRAINT fk_producto_usuario FOREIGN KEY (id_usuario_registro) REFERENCES usuarios(id)
);

-- --------------------------------------------------------
-- ZONAS / PASILLOS
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS zonas (
    id               INT         NOT NULL,
    codigo_area      VARCHAR(20) NOT NULL,
    capacidad_maxima INT         NOT NULL DEFAULT 0,
    id_almacen       INT         NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_zona_almacen FOREIGN KEY (id_almacen) REFERENCES almacenes(id)
);

-- --------------------------------------------------------
-- ZONA_PRODUCTO  (relación muchos-a-muchos)
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS zona_producto (
    id_zona     INT NOT NULL,
    id_producto INT NOT NULL,
    PRIMARY KEY (id_zona, id_producto),
    CONSTRAINT fk_zp_zona    FOREIGN KEY (id_zona)    REFERENCES zonas(id),
    CONSTRAINT fk_zp_producto FOREIGN KEY (id_producto) REFERENCES productos(id)
);

-- --------------------------------------------------------
-- MOVIMIENTOS LOGÍSTICOS
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS movimientos (
    id          INT         NOT NULL,
    fecha       VARCHAR(20) NOT NULL,
    tipo        ENUM('Entrada','Salida','Traslado') NOT NULL,
    cantidad    INT         NOT NULL DEFAULT 0,
    id_producto INT         NOT NULL,
    id_operario INT         NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_mov_producto FOREIGN KEY (id_producto) REFERENCES productos(id),
    CONSTRAINT fk_mov_operario FOREIGN KEY (id_operario) REFERENCES usuarios(id)
);

-- ============================================================
-- FIN DEL SCRIPT
-- ============================================================
