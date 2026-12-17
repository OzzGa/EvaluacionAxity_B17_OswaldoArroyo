# Requerimientos y funcionalidad

## Alcance

Sistema web para una empresa de renta de vehículos. Hay un solo rol, `EMPLOYEE`, que realiza todas las operaciones.

## Requerimientos funcionales

| ID | Requerimiento |
| --- | --- |
| RF-01 | El empleado inicia sesión con número de empleado y contraseña, y recibe un token JWT |
| RF-02 | Consultar, registrar, editar y eliminar clientes (nombre, dirección, fecha de nacimiento, teléfono) |
| RF-03 | Consultar, registrar, editar y eliminar vehículos (categoría, placa, marca, modelo, año, color, tarifa, estado) |
| RF-04 | Clasificar vehículos por categoría: Económico, Sedán y SUV |
| RF-05 | Reportar fallas y reparaciones de un vehículo |
| RF-06 | Registrar una renta con cliente, vehículo y fecha de devolución prevista |
| RF-07 | Registrar la devolución, indicando fallas y observaciones |
| RF-08 | Reportes de rentas realizadas, rentas activas y disponibilidad |

## Reglas de negocio

| ID | Regla |
| --- | --- |
| RN-01 | El cliente debe tener al menos 18 años (configurable) |
| RN-02 | La placa es única |
| RN-03 | Solo se renta un vehículo `DISPONIBLE` |
| RN-04 | Un vehículo tiene como máximo una renta activa |
| RN-05 | La tarifa diaria se copia a la renta al registrarla |
| RN-06 | Total = días transcurridos × tarifa diaria, mínimo 1 día; los días de retraso se cobran a la misma tarifa |
| RN-07 | Si el vehículo se devuelve con fallas, pasa a `EN_MANTENIMIENTO` |
| RN-08 | El estado `RENTADO` solo lo cambian las rentas y devoluciones |
| RN-09 | No se eliminan clientes ni vehículos con rentas registradas |
| RN-10 | La fecha de devolución prevista no puede ser anterior a la fecha de inicio |

## Requerimientos no funcionales

| ID | Requerimiento |
| --- | --- |
| RNF-01 | Contraseñas almacenadas con BCrypt |
| RNF-02 | Todas las rutas, salvo el inicio de sesión, requieren token válido |
| RNF-03 | Validación de datos de entrada y manejo centralizado de errores |
| RNF-04 | Ejecución local, con la base de datos en Docker |
