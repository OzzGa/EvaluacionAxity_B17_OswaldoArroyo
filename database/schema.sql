-- Sistema de Renta de Vehículos - DDL (PostgreSQL 17)
-- Atención: al ejecutarlo se borran y recrean las tablas.
BEGIN;

DROP TABLE IF EXISTS renta, vehiculo, categoria, cliente, empleado;

CREATE TABLE categoria (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre        VARCHAR(50)  NOT NULL UNIQUE,
    descripcion VARCHAR(200)
);

CREATE TABLE vehiculo (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    categoria_id BIGINT        NOT NULL REFERENCES categoria (id),
    placa       VARCHAR(10)   NOT NULL UNIQUE,
    marca       VARCHAR(50)   NOT NULL,
    modelo       VARCHAR(50)   NOT NULL,
    anio  INTEGER       NOT NULL CHECK (anio BETWEEN 1990 AND 2100),
    color       VARCHAR(30)   NOT NULL,
    tarifa_diaria  NUMERIC(10,2) NOT NULL CHECK (tarifa_diaria > 0),
    estado      VARCHAR(20)   NOT NULL DEFAULT 'DISPONIBLE'
                CHECK (estado IN ('DISPONIBLE', 'RENTADO', 'EN_MANTENIMIENTO'))
);

CREATE TABLE cliente (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre_completo  VARCHAR(120) NOT NULL,
    direccion    VARCHAR(250) NOT NULL,
    fecha_nacimiento DATE         NOT NULL,
    telefono      VARCHAR(20)  NOT NULL
);

CREATE TABLE empleado (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    numero_empleado VARCHAR(20)  NOT NULL UNIQUE,
    nombre_completo       VARCHAR(120) NOT NULL,
    fecha_nacimiento      DATE         NOT NULL,
    telefono           VARCHAR(20)  NOT NULL,
    contrasena_hash   VARCHAR(100) NOT NULL,
    rol            VARCHAR(20)  NOT NULL DEFAULT 'EMPLOYEE' CHECK (rol = 'EMPLOYEE')
);

CREATE TABLE renta (
    id                   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    cliente_id          BIGINT        NOT NULL REFERENCES cliente (id),
    vehiculo_id           BIGINT        NOT NULL REFERENCES vehiculo (id),
    empleado_id          BIGINT        NOT NULL REFERENCES empleado (id),
    fecha_inicio           DATE          NOT NULL,
    fecha_devolucion_prevista DATE          NOT NULL,
    fecha_devolucion_real   DATE,
    tarifa_diaria           NUMERIC(10,2) NOT NULL CHECK (tarifa_diaria > 0),
    total         NUMERIC(12,2) CHECK (total >= 0),
    estado               VARCHAR(20)   NOT NULL DEFAULT 'ACTIVA'
                         CHECK (estado IN ('ACTIVA', 'FINALIZADA')),
    observaciones_devolucion         VARCHAR(500),
    CHECK (fecha_devolucion_prevista >= fecha_inicio),
    CHECK (fecha_devolucion_real >= fecha_inicio), -- se cumple si es NULL
    CHECK ((estado = 'ACTIVA' AND fecha_devolucion_real IS NULL AND total IS NULL)
        OR (estado = 'FINALIZADA' AND fecha_devolucion_real IS NOT NULL AND total IS NOT NULL))
);

-- Un vehículo solo puede tener una renta activa
CREATE UNIQUE INDEX ux_renta_activa_vehiculo ON renta (vehiculo_id) WHERE estado = 'ACTIVA';
CREATE INDEX ix_vehiculo_categoria ON vehiculo (categoria_id);
CREATE INDEX ix_renta_cliente ON renta (cliente_id);
CREATE INDEX ix_renta_estado ON renta (estado);
CREATE INDEX ix_vehiculo_estado ON vehiculo (estado);

COMMIT;