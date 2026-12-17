# Sistema de Renta de Vehículos

Aplicación web para administrar clientes, vehículos, rentas y devoluciones, con autenticación JWT y reportes básicos.

- [Requerimientos y funcionalidad](docs/requerimientos.md)
- [Diseño previo a la codificación: diagramas y pseudocódigo](docs/diseno.md)

## Herramientas utilizadas

| Herramienta | Versión |
| --- | --- |
| Sistema operativo | Windows 11 |
| Java (Eclipse Temurin) | 21.0.13 |
| Maven | 3.10.0 |
| Spring Boot | 4.2.0 |
| PostgreSQL (en Docker) | 17.12 |
| Docker | 29.9.3 |
| Angular | 22.3.3 (CLI 22.3.2) |
| TypeScript | 6.0.3 |
| Node.js | 26.13.1 (Angular 22 también admite 24.15 o superior) |
| npm | 11.20.0 |
| Editor y control de versiones | Visual Studio Code, Git |

## Estructura

```
backend/    API REST (Java, Spring Boot, Maven)
frontend/   Aplicación web (Angular)
database/   schema.sql (DDL) y data.sql (DML)
docs/       Documentación técnica
compose.yaml
```

## Configuración y ejecución

Los comandos están escritos para PowerShell, desde la raíz del proyecto.

### 1. Base de datos

```powershell
docker compose up -d
docker compose ps    # esperar el estado "healthy"

docker cp database/schema.sql java-python-final-project:/tmp/schema.sql
docker cp database/data.sql java-python-final-project:/tmp/data.sql
docker exec java-python-final-project psql -U postgres -d postgres -v ON_ERROR_STOP=1 -f /tmp/schema.sql
docker exec java-python-final-project psql -U postgres -d postgres -v ON_ERROR_STOP=1 -f /tmp/data.sql
```

`schema.sql` borra y vuelve a crear las tablas. Para reiniciar los datos, ejecutar ambos scripts en orden.

### 2. Backend (puerto 8080)

```powershell
cd backend
mvn test
mvn spring-boot:run
```

La configuración está en `backend/src/main/resources/application.properties`:

| Propiedad | Uso |
| --- | --- |
| `spring.datasource.*` | Conexión a PostgreSQL |
| `jwt.secreto` | Clave de firma; se puede sustituir con la variable `JWT_SECRETO` |
| `jwt.duracion` | Vigencia del token (8 horas) |
| `negocio.edad-minima` | Edad mínima del cliente (18) |

### 3. Frontend (puerto 4200)

En otra terminal:

```powershell
cd frontend
npm install
npm start
```

Abrir <http://localhost:4200>.

### Usuarios de prueba

| Número de empleado | Contraseña |
| --- | --- |
| EMP001 | Empleado123* |
| EMP002 | Empleado123* |

Las credenciales y claves del repositorio son solo para desarrollo local.

## Cómo probar el aplicativo

| Paso | Acción | Resultado esperado |
| --- | --- | --- |
| 1 | Iniciar sesión con EMP001 | Pantalla de disponibilidad |
| 2 | Clientes: agregar y editar un cliente | La lista se actualiza |
| 3 | Clientes: agregar un menor de 18 años | Se rechaza |
| 4 | Vehículos: agregar uno con placa repetida | Se rechaza |
| 5 | Vehículos: "Reportar falla" y "Marcar reparado" | Cambia el estado |
| 6 | Rentas: registrar una renta | Renta `ACTIVA` y vehículo `RENTADO` |
| 7 | Rentas: devolver marcando fallas | Muestra el total y el vehículo queda `EN_MANTENIMIENTO` |
| 8 | Eliminar un cliente con rentas | Se rechaza |
| 9 | Reportes: consultar un periodo | Lista de rentas e ingresos cobrados |
| 10 | Cerrar sesión y abrir `/clientes` | Redirige al login |

Pruebas automatizadas: `mvn test` en `backend` y `npm test` en `frontend`.

## Explicación general del sistema

El empleado inicia sesión y recibe un token JWT, que el frontend envía en cada petición. Desde ahí administra clientes y vehículos, registra rentas y devoluciones, y consulta reportes. Las reglas de negocio se validan en el backend y la base de datos las refuerza con restricciones.

| Ruta | Descripción |
| --- | --- |
| `POST /api/autenticacion/iniciar-sesion` | Obtener token (única ruta pública) |
| `GET /api/autenticacion/sesion` | Empleado autenticado |
| `GET, POST /api/clientes` y `GET, PUT, DELETE /api/clientes/{id}` | Clientes |
| `GET, POST /api/vehiculos` y `GET, PUT, DELETE /api/vehiculos/{id}` | Vehículos |
| `PUT /api/vehiculos/{id}/estado` | Falla o reparación |
| `GET /api/categorias` | Categorías |
| `GET, POST /api/rentas` y `GET /api/rentas/{id}` | Rentas |
| `POST /api/rentas/{id}/devolucion` | Devolución |
| `GET /api/reportes/rentas?desde=&hasta=` | Rentas realizadas |
| `GET /api/reportes/rentas-activas` | Rentas activas |
| `GET /api/reportes/disponibilidad` | Disponibilidad |

## Patrones de diseño

```mermaid
flowchart LR
  V[Componentes Angular] --> I[Interceptor y guard]
  I --> F[Filtro JWT]
  F --> C[Controladores]
  C -->|DTO| S[Servicios]
  S --> R[Repositorios]
  R --> E[(PostgreSQL)]
```

| Patrón | Dónde se usa | Para qué |
| --- | --- | --- |
| Arquitectura en capas | `controlador`, `servicio`, `repositorio` | Separar responsabilidades |
| Repository | Interfaces `*Repositorio` | Aislar el acceso a datos |
| DTO | Records del paquete `dto` | No exponer las entidades |
| Inyección de dependencias | Constructores en Spring, `inject()` en Angular | Desacoplar y facilitar pruebas |
| Singleton | Beans de Spring y servicios `providedIn: 'root'` | Una instancia compartida |
| Builder | `JwtClaimsSet.builder()` | Construir el token |
| Cadena de responsabilidad | Filtros de Spring Security e interceptor HTTP | Procesar la petición por etapas |
| Observer | Observables y signals | Actualizar la interfaz al cambiar los datos |

## Limitaciones conocidas

- No hay reservaciones: la renta inicia el día en que se registra.
- No hay administración de empleados ni roles distintos de `EMPLOYEE`.
- No hay pruebas de integración; las pruebas unitarias cubren las reglas principales.
- Las listas no tienen paginación.
- Está pensado para ejecución local (sin HTTPS; token en `sessionStorage`).
