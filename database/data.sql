-- Sistema de Renta de Vehículos - DML (datos de prueba ficticios)
-- Ejecutar una sola vez, después de schema.sql
SET client_encoding = 'UTF8';
BEGIN;

INSERT INTO categoria (nombre, descripcion) VALUES
    ('Económico', 'Compactos de bajo consumo'),
    ('Sedán', 'Autos medianos con cajuela amplia'),
    ('SUV', 'Camionetas para familia o carretera');

INSERT INTO vehiculo (categoria_id, placa, marca, modelo, anio, color, tarifa_diaria, estado) VALUES
    (1, 'ABC-101-A', 'Nissan',     'March',   2024, 'Blanco', 550.00,  'DISPONIBLE'),
    (1, 'ABC-102-A', 'Chevrolet',  'Aveo',    2025, 'Rojo',   600.00,  'RENTADO'),
    (2, 'DEF-201-B', 'Volkswagen', 'Virtus',  2025, 'Gris',   750.00,  'DISPONIBLE'),
    (2, 'DEF-202-B', 'Toyota',     'Corolla', 2024, 'Negro',  900.00,  'EN_MANTENIMIENTO'),
    (3, 'GHI-301-C', 'Mazda',      'CX-5',    2025, 'Azul',   1300.00, 'DISPONIBLE');

INSERT INTO cliente (nombre_completo, direccion, fecha_nacimiento, telefono) VALUES
    ('Ana López Ramírez',     'Calle Uno 10, Toluca, Edo. de México', DATE '1992-03-14', '7220000001'),
    ('Carlos Méndez Ruiz',    'Calle Dos 25, Naucalpan, Edo. de México', DATE '1988-11-02', '5500000002'),
    ('Laura Hernández Soto',  'Calle Tres 8, Huixquilucan, Edo. de México', DATE '2000-07-21', '5500000003');

-- Contraseña de prueba para ambos empleados: Empleado123*
INSERT INTO empleado (numero_empleado, nombre_completo, fecha_nacimiento, telefono, contrasena_hash) VALUES
    ('EMP001', 'María Torres Vega', DATE '1995-05-10', '5500000101', '$2a$10$79vQ1xxGIY/u1c3D0ekocO4NwCcnqvqW2mdubVI4oF5ORCvA5xVoa'),
    ('EMP002', 'Jorge Salas Cruz',  DATE '1990-09-30', '5500000102', '$2a$10$79vQ1xxGIY/u1c3D0ekocO4NwCcnqvqW2mdubVI4oF5ORCvA5xVoa');

INSERT INTO renta (cliente_id, vehiculo_id, empleado_id, fecha_inicio, fecha_devolucion_prevista,
                    fecha_devolucion_real, tarifa_diaria, total, estado, observaciones_devolucion) VALUES
    (1, 1, 1, CURRENT_DATE - 10, CURRENT_DATE - 7, CURRENT_DATE - 7, 550.00, 1650.00, 'FINALIZADA', 'Sin fallas'),
    (2, 2, 2, CURRENT_DATE - 1,  CURRENT_DATE + 3, NULL,             600.00, NULL,    'ACTIVA',    NULL);

COMMIT;