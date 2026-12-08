-- Ejecutar completo en MySQL Workbench. Borra y vuelve a crear las 5 tablas del taller.
CREATE DATABASE IF NOT EXISTS taller_mecanico_db;
USE taller_mecanico_db;

DROP TABLE IF EXISTS detalles_servicio;
DROP TABLE IF EXISTS ordenes_reparacion;
DROP TABLE IF EXISTS vehiculos;
DROP TABLE IF EXISTS mecanicos;
DROP TABLE IF EXISTS clientes;

CREATE TABLE clientes (
    rut       VARCHAR(12) PRIMARY KEY,
    nombre    VARCHAR(100) NOT NULL,
    telefono  VARCHAR(20),
    correo    VARCHAR(100),
    direccion VARCHAR(150)
);

CREATE TABLE mecanicos (
    rut          VARCHAR(12) PRIMARY KEY,
    nombre       VARCHAR(100) NOT NULL,
    telefono     VARCHAR(20),
    correo       VARCHAR(100),
    especialidad VARCHAR(80)
);

-- Agregación: si se borra el cliente, el vehículo se queda (cliente_rut pasa a NULL).
CREATE TABLE vehiculos (
    patente     VARCHAR(6) PRIMARY KEY,
    tipo        VARCHAR(10) NOT NULL,
    marca       VARCHAR(50),
    modelo      VARCHAR(50),
    anio        INT NOT NULL,
    puertas     INT NULL,
    cilindrada  INT NULL,
    cliente_rut VARCHAR(12) NULL,
    FOREIGN KEY (cliente_rut) REFERENCES clientes(rut) ON DELETE SET NULL
);

CREATE TABLE ordenes_reparacion (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    fecha_ingreso TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    estado        VARCHAR(12) NOT NULL DEFAULT 'PENDIENTE',
    patente       VARCHAR(6) NOT NULL,
    FOREIGN KEY (patente) REFERENCES vehiculos(patente)
);

-- Composición: si se borra la orden, se borran sus detalles.
CREATE TABLE detalles_servicio (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    orden_id    INT NOT NULL,
    descripcion VARCHAR(200) NOT NULL,
    precio      DECIMAL(12,2) NOT NULL,
    FOREIGN KEY (orden_id) REFERENCES ordenes_reparacion(id) ON DELETE CASCADE
);

INSERT INTO mecanicos VALUES ('11.111.111-1', 'Mecánico de Ejemplo', '+56911111111', 'mecanico@taller.cl', 'Mecánica general');
