# Reto Back - API REST

API REST construida con Spring Boot para gestionar clientes, cuentas, movimientos y reporte de estado de cuenta.

## Stack
- Java 17
- Spring Boot 3
- Spring Data JPA
- PostgreSQL
- JUnit 5 + MockMvc
- Docker / Docker Compose

## Endpoints principales
- `GET|POST|PUT|PATCH|DELETE /clientes`
- `GET|POST|PUT|PATCH|DELETE /cuentas`
- `GET|POST|PUT|PATCH|DELETE /movimientos`
- `GET /reportes?clienteId={id}&desde=yyyy-MM-dd&hasta=yyyy-MM-dd`

### Ejemplo de respuesta de `/reportes`
```json
[
  {
	"Fecha": "10/2/2022",
	"Cliente": "Marianela Montalvo",
	"Numero Cuenta": "225487",
	"Tipo": "Corriente",
	"Saldo Inicial": 100,
	"Estado": true,
	"Movimiento": 600,
	"Saldo Disponible": 700
  }
]
```

## Reglas relevantes
- Retiros sin saldo suficiente retornan error con mensaje: `Saldo no disponible`.
- Eliminación lógica implementada para Cliente, Cuenta y Movimiento.

## Ejecutar local (sin Docker)
```bash
mvn spring-boot:run
```

## Ejecutar pruebas
```bash
mvn test
```

## Ejecutar con Docker
```bash
docker compose up --build
```

## Despliegue en Kubernetes con Helm

El proyecto incluye Helm Charts completos en la carpeta `helm/` con todas las configuraciones y secretos parametrizables.

### Instalación rápida en desarrollo
```bash
cd helm
./deploy.bat dev install
```

### Instalación en producción
```bash
# 1. Copiar y editar archivo de secretos
cp helm/secrets-example.yaml helm/secrets-prod.yaml
# Editar helm/secrets-prod.yaml con valores reales

# 2. Desplegar
cd helm
./deploy.bat prod install
```

Ver documentación completa en [helm/README.md](helm/README.md)

## Documentación de la API

### 📘 OpenAPI / Swagger

La API está completamente documentada con OpenAPI 3.0.3:

- **Especificación**: [`openapi.yaml`](openapi.yaml)
- **Documentación**: [`docs/API-DOCUMENTATION.md`](docs/API-DOCUMENTATION.md)

#### Visualizar con Swagger UI

```bash
# Opción 1: Docker
docker run -p 8081:8080 -e SWAGGER_JSON=/openapi.yaml -v C:\retoBack\openapi.yaml:/openapi.yaml swaggerapi/swagger-ui
```

#### Validar especificación

```bash
# Online: https://editor.swagger.io/
# Pegar contenido de openapi.yaml
```

### 📮 Colección Postman

Casos de uso completos listos para importar:

- **Colección**: [`postman/Reto-Back-API.postman_collection.json`](postman/Reto-Back-API.postman_collection.json)
- **Environment Dev**: [`postman/Reto-Back-Dev.postman_environment.json`](postman/Reto-Back-Dev.postman_environment.json)
- **Guía**: [`postman/README.md`](postman/README.md)

Incluye los 5 casos de uso del ejercicio más ejemplos de manejo de errores.

## Variables de entorno para contenedor app
- `DB_HOST` (default `db`)
- `DB_PORT` (default `5432`)
- `DB_NAME` (default `reto_db`)
- `DB_USER` (default `reto_user`)
- `DB_PASSWORD` (default `reto_pass`)

## Notas de diseño
- `Persona` es entidad base con herencia `JOINED`.
- `Cliente` hereda de `Persona` y usa `identificacion` como único.
- `Cuenta` y `Movimiento` se relacionan por `ManyToOne`.
- El reporte consolida cuentas activas del cliente y movimientos por rango de fechas.


