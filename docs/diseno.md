# Diseño previo a la codificación

## Casos de uso

```mermaid
flowchart LR
  E([Empleado])
  E --> L(Iniciar sesión)
  E --> C(Gestionar clientes)
  E --> V(Gestionar vehículos)
  E --> D(Consultar disponibilidad)
  E --> R(Registrar renta)
  E --> DV(Registrar devolución)
  E --> RP(Consultar reportes)
  R -. incluye .-> D
  DV -. incluye .-> AE(Actualizar estado del vehículo)
```

## Modelo entidad-relación

```mermaid
erDiagram
  CATEGORIA ||--o{ VEHICULO : clasifica
  VEHICULO ||--o{ RENTA : participa
  CLIENTE ||--o{ RENTA : solicita
  EMPLEADO ||--o{ RENTA : registra
  CATEGORIA {
    bigint id PK
    varchar nombre UK
    varchar descripcion
  }
  VEHICULO {
    bigint id PK
    bigint categoria_id FK
    varchar placa UK
    varchar marca
    varchar modelo
    int anio
    varchar color
    numeric tarifa_diaria
    varchar estado
  }
  CLIENTE {
    bigint id PK
    varchar nombre_completo
    varchar direccion
    date fecha_nacimiento
    varchar telefono
  }
  EMPLEADO {
    bigint id PK
    varchar numero_empleado UK
    varchar nombre_completo
    date fecha_nacimiento
    varchar telefono
    varchar contrasena_hash
    varchar rol
  }
  RENTA {
    bigint id PK
    bigint cliente_id FK
    bigint vehiculo_id FK
    bigint empleado_id FK
    date fecha_inicio
    date fecha_devolucion_prevista
    date fecha_devolucion_real
    numeric tarifa_diaria
    numeric total
    varchar estado
    varchar observaciones_devolucion
  }
```

## Estados del vehículo

```mermaid
stateDiagram-v2
  [*] --> DISPONIBLE
  DISPONIBLE --> RENTADO : registrar renta
  RENTADO --> DISPONIBLE : devolución sin fallas
  RENTADO --> EN_MANTENIMIENTO : devolución con fallas
  DISPONIBLE --> EN_MANTENIMIENTO : se detecta falla
  EN_MANTENIMIENTO --> DISPONIBLE : reparado
```

## Secuencia: login, renta y devolución

```mermaid
sequenceDiagram
  actor E as Empleado
  participant W as Angular
  participant API as Spring Boot
  participant DB as PostgreSQL
  E->>W: número y contraseña
  W->>API: POST /api/autenticacion/iniciar-sesion
  API->>DB: buscar empleado
  API-->>W: token JWT
  E->>W: elegir cliente, vehículo y fecha
  W->>API: POST /api/rentas
  API->>DB: validar estado DISPONIBLE
  alt disponible
    API->>DB: crear renta ACTIVA y marcar RENTADO
    API-->>W: 201 Created
  else no disponible
    API-->>W: 409 Conflict
  end
  E->>W: registrar devolución
  W->>API: POST /api/rentas/{id}/devolucion
  API->>DB: cerrar renta, calcular total y actualizar vehículo
  API-->>W: 200 OK
```

## Pseudocódigo

### Iniciar sesión

```
empleado = buscar por numeroEmpleado
SI no existe O la contraseña no coincide con el hash
    responder 401
token = firmar(numeroEmpleado, rol, vigencia 8 horas)
responder token y nombre
```

### Registrar renta (una transacción)

```
SI fechaPrevista < hoy: rechazar
buscar cliente y vehículo; SI falta alguno: 404
SI vehiculo.estado != DISPONIBLE: 409
crear renta (ACTIVA, inicio = hoy, tarifa = vehiculo.tarifa, empleado autenticado)
vehiculo.estado = RENTADO
guardar
```

### Registrar devolución (una transacción)

```
buscar renta; SI no existe: 404
SI renta.estado != ACTIVA: 409
dias = MAXIMO(1, hoy - renta.fechaInicio)
renta.total = dias * renta.tarifa
renta.fechaReal = hoy
renta.estado = FINALIZADA
SI hayFallas: vehiculo.estado = EN_MANTENIMIENTO
SI NO: vehiculo.estado = DISPONIBLE
```
