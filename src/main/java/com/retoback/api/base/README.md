# Carpeta Base - Clases y Utilidades Fundamentales

## 📁 Estructura

```
base/
├── controller/
│   └── GenericCrudController.java    [Controlador genérico para CRUD]
├── dto/
│   ├── BaseRequest.java              [Interfaz para request DTOs]
│   ├── BaseResponse.java             [Interfaz para response DTOs]
│   └── BasePatchRequest.java         [Interfaz para patch DTOs]
├── entity/
│   ├── BaseEntity.java               [Entidad base con auditoría]
│   └── SoftDeleteableEntity.java     [Entidad con soft delete]
├── mapper/
│   └── BaseMapper.java               [Interfaz base para mappers]
├── service/
│   ├── BaseService.java              [Servicio base genérico]
│   ├── ValidationUtil.java           [Utilidad de validaciones]
│   └── PatchUtil.java                [Utilidad para operaciones PATCH]
└── README.md                         [Este archivo]
```

---

## 🔧 Componentes Detallados

### 1. Controller: GenericCrudController

**Ubicación**: `base/controller/GenericCrudController.java`

**Propósito**: Proporcionar un controlador REST genérico para operaciones CRUD sin necesidad de extender en cada controlador específico.

**Endpoints proporcionados**:
- `GET /` - Listar todos (list)
- `GET /{id}` - Obtener por ID (get)
- `POST /` - Crear (post)
- `PUT /{id}` - Actualizar completo (put)
- `PATCH /{id}` - Actualizar parcial (patch)
- `DELETE /{id}` - Eliminar (delete)

**Cómo usar**:
```java
@RestController
@RequestMapping("/recursos")
public class RecursoController extends GenericCrudController<RecursoRequest, RecursoResponse, RecursoPatchRequest> {
    public RecursoController(RecursoService service) {
        super(
            service::getAll,
            service::getById,
            service::create,
            service::update,
            service::patch,
            service::delete
        );
    }
}
```

**Tipos genéricos**:
- `RQ` - Tipo de Request DTO
- `RS` - Tipo de Response DTO
- `PR` - Tipo de Patch Request DTO

---

### 2. DTOs: Interfaces Base

#### BaseRequest
**Ubicación**: `base/dto/BaseRequest.java`

**Propósito**: Interfaz marcadora para identificar Request DTOs.

**Uso**: Implementar en todos los request DTOs
```java
public record ClienteRequest(...) implements BaseRequest {}
```

#### BaseResponse
**Ubicación**: `base/dto/BaseResponse.java`

**Propósito**: Interfaz marcadora para identificar Response DTOs.

**Uso**: Implementar en todos los response DTOs
```java
public record ClienteResponse(...) implements BaseResponse {}
```

#### BasePatchRequest
**Ubicación**: `base/dto/BasePatchRequest.java`

**Propósito**: Interfaz marcadora para identificar Patch Request DTOs.

**Uso**: Implementar en todos los patch request DTOs
```java
public record ClientePatchRequest(...) implements BasePatchRequest {}
```

---

### 3. Entidades Base

#### BaseEntity
**Ubicación**: `base/entity/BaseEntity.java`

**Propósito**: Proporcionar campos comunes a todas las entidades con auditoría automática.

**Campos que proporciona**:
- `Long id` - Identificador único (PK)
- `LocalDateTime createdAt` - Timestamp de creación (auto)
- `LocalDateTime updatedAt` - Timestamp última modificación (auto)

**Anotaciones Hibernate**:
- `@MappedSuperclass` - Base de herencia (no tabla propia)
- `@CreationTimestamp` - Auditoría automática en creación
- `@UpdateTimestamp` - Auditoría automática en actualización

**Cómo usar**:
```java
@Entity
public class MiEntidad extends BaseEntity {
    @Column(nullable = false)
    private String nombre;
    // ... otros campos
}
```

**Acceso**: 
```java
miEntidad.getId();
miEntidad.getCreatedAt();
miEntidad.getUpdatedAt();
```

#### SoftDeleteableEntity
**Ubicación**: `base/entity/SoftDeleteableEntity.java`

**Propósito**: Proporcionar soft delete (desactivación lógica) a entidades.

**Herencia**: Extiende BaseEntity

**Campos que proporciona**:
- `Boolean estado` - Indica si la entidad está activa (default: true)
- `boolean isActive()` - Método helper

**Cómo usar**:
```java
@Entity
public class Cliente extends SoftDeleteableEntity {
    @Column(nullable = false)
    private String nombre;
    // ... otros campos
}
```

**Operaciones**:
```java
cliente.setEstado(false);  // Soft delete
boolean activo = cliente.isActive();  // Verificar si está activo
```

**Base de datos**: Para soft delete, se filtra por `estado = true` en queries

---

### 4. Mapper Base

#### BaseMapper
**Ubicación**: `base/mapper/BaseMapper.java`

**Propósito**: Interfaz base que define el contrato para mappers genéricos.

**Métodos**:
- `RS toResponse(E entity)` - Convierte entidad a DTO de respuesta
- `E toEntity(RQ request)` - Convierte DTO de solicitud a entidad
- `void updateEntity(RQ request, @MappingTarget E entity)` - Actualiza entidad con datos de request

**Tipos genéricos**:
- `E` - Tipo de entidad
- `RQ` - Tipo de Request DTO
- `RS` - Tipo de Response DTO

**Cómo usar**:
```java
@Mapper(componentModel = "spring")
public interface ClienteMapper extends BaseMapper<Cliente, ClienteRequest, ClienteResponse> {
    // MapStruct generará automáticamente las implementaciones
}
```

---

### 5. Servicios Base y Utilidades

#### BaseService
**Ubicación**: `base/service/BaseService.java`

**Propósito**: Proporcionar operaciones CRUD genéricas reutilizables.

**Métodos proporcionados (ya implementados)**:
- `List<R> getAll()` - Retorna lista de DTOs activos
- `R getById(ID id)` - Retorna DTO por ID (lanza NotFoundException si no existe)
- `T getEntity(ID id)` - Retorna entidad por ID (filtrada por isActive)

**Métodos abstractos (implementar en subclases)**:
- `List<T> getActiveList()` - Retorna lista de entidades activas
- `boolean isActive(T entity)` - Determina si entidad está activa
- `R toResponse(T entity)` - Convierte entidad a DTO
- `String getNotFoundMessage()` - Mensaje de error personalizado

**Tipos genéricos**:
- `T` - Tipo de entidad
- `ID` - Tipo de identificador (generalmente Long)
- `R` - Tipo de Response DTO

**Cómo usar**:
```java
@Service
public class ClienteService extends BaseService<Cliente, Long, ClienteResponse> {
    public ClienteService(ClienteRepository repository, ClienteMapper mapper) {
        super(repository);
        // ... otros campos
    }

    @Transactional
    public ClienteResponse create(ClienteRequest request) {
        // Lógica específica de ClienteService
        // Hereda getAll(), getById(), getEntity() de BaseService
    }

    @Override
    protected List<Cliente> getActiveList() {
        return repository.findByEstadoTrue();
    }

    @Override
    protected boolean isActive(Cliente entity) {
        return entity.isActive();
    }

    @Override
    protected ClienteResponse toResponse(Cliente entity) {
        return mapper.toResponse(entity);
    }

    @Override
    protected String getNotFoundMessage() {
        return "Cliente no encontrado";
    }
}
```

#### ValidationUtil
**Ubicación**: `base/service/ValidationUtil.java`

**Propósito**: Proporcionar validaciones genéricas reutilizables.

**Métodos**:

**1. validateUnique**
```java
ValidationUtil.validateUnique(
    value,                           // Valor a validar
    existsPredicate,                 // Función que verifica si existe
    errorMessage                     // Mensaje de error
);
```

Ejemplo:
```java
ValidationUtil.validateUnique(
    request.identificacion(),
    clienteRepository::existsByIdentificacion,
    "Identificación ya existe"
);
```

**2. validateUniqueIfChanged**
```java
ValidationUtil.validateUniqueIfChanged(
    currentValue,        // Valor actual
    newValue,           // Nuevo valor
    existsPredicate,    // Función que verifica si existe
    errorMessage        // Mensaje de error
);
```

Ejemplo:
```java
ValidationUtil.validateUniqueIfChanged(
    cliente.getIdentificacion(),
    request.identificacion(),
    clienteRepository::existsByIdentificacion,
    "Identificación ya existe"
);
```

**Ventajas**:
- Elimina validaciones duplicadas en cada servicio
- Código más legible
- Fácil de testear

#### PatchUtil
**Ubicación**: `base/service/PatchUtil.java`

**Propósito**: Proporcionar utilidades para operaciones PATCH (actualización parcial).

**Métodos**:

**1. patchField**
```java
PatchUtil.patchField(newValue, setter);
```

Aplica un cambio solo si newValue no es nulo.

Ejemplo:
```java
@Transactional
public ClienteResponse patch(Long id, ClientePatchRequest request) {
    Cliente cliente = getEntity(id);
    PatchUtil.patchField(request.nombre(), cliente::setNombre);
    PatchUtil.patchField(request.estado(), cliente::setEstado);
    return mapper.toResponse(repository.save(cliente));
}
```

**2. patchFieldWithValidation**
```java
PatchUtil.patchFieldWithValidation(
    newValue,               // Nuevo valor
    validator,             // Predicado de validación
    setter,                // Función para establecer valor
    errorMessage           // Mensaje de error
);
```

Ejemplo:
```java
PatchUtil.patchFieldWithValidation(
    request.edad(),
    edad -> edad >= 18 && edad <= 120,
    cliente::setEdad,
    "Edad debe estar entre 18 y 120"
);
```

**Ventajas**:
- Elimina cadenas de if-checks
- Código más legible
- Validación centralizada

---

## 🔄 Flujo de Uso Típico

### 1. Crear Nueva Entidad

```java
@Entity
@Table(name = "produc tos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Producto extends SoftDeleteableEntity {
    @Column(nullable = false)
    private String nombre;
    
    @Column(nullable = false)
    private BigDecimal precio;
    
    // Hereda: id, estado, createdAt, updatedAt
}
```

### 2. Crear DTOs

```java
public record ProductoRequest(
    String nombre,
    BigDecimal precio
) implements BaseRequest {}

public record ProductoResponse(
    Long id,
    String nombre,
    BigDecimal precio,
    Boolean estado,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) implements BaseResponse {}

public record ProductoPatchRequest(
    String nombre,
    BigDecimal precio
) implements BasePatchRequest {}
```

### 3. Crear Mapper

```java
@Mapper(componentModel = "spring")
public interface ProductoMapper extends BaseMapper<Producto, ProductoRequest, ProductoResponse> {}
```

### 4. Crear Servicio

```java
@Service
public class ProductoService extends BaseService<Producto, Long, ProductoResponse> {
    private final ProductoRepository repository;
    private final ProductoMapper mapper;

    public ProductoService(ProductoRepository repository, ProductoMapper mapper) {
        super(repository);
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public ProductoResponse create(ProductoRequest request) {
        ValidationUtil.validateUnique(
            request.nombre(),
            repository::existsByNombre,
            "Nombre de producto ya existe"
        );
        Producto producto = mapper.toEntity(request);
        return mapper.toResponse(repository.save(producto));
    }

    @Transactional
    public ProductoResponse update(Long id, ProductoRequest request) {
        Producto producto = getEntity(id);
        ValidationUtil.validateUniqueIfChanged(
            producto.getNombre(),
            request.nombre(),
            repository::existsByNombre,
            "Nombre de producto ya existe"
        );
        mapper.updateEntity(request, producto);
        return mapper.toResponse(repository.save(producto));
    }

    @Transactional
    public ProductoResponse patch(Long id, ProductoPatchRequest request) {
        Producto producto = getEntity(id);
        PatchUtil.patchField(request.nombre(), producto::setNombre);
        PatchUtil.patchField(request.precio(), producto::setPrecio);
        return mapper.toResponse(repository.save(producto));
    }

    @Transactional
    public void delete(Long id) {
        Producto producto = getEntity(id);
        producto.setEstado(false);
        repository.save(producto);
    }

    @Override
    protected List<Producto> getActiveList() {
        return repository.findByEstadoTrue();
    }

    @Override
    protected boolean isActive(Producto entity) {
        return entity.isActive();
    }

    @Override
    protected ProductoResponse toResponse(Producto entity) {
        return mapper.toResponse(entity);
    }

    @Override
    protected String getNotFoundMessage() {
        return "Producto no encontrado";
    }
}
```

### 5. Crear Controlador

```java
@RestController
@RequestMapping("/productos")
public class ProductoController extends GenericCrudController<ProductoRequest, ProductoResponse, ProductoPatchRequest> {
    public ProductoController(ProductoService service) {
        super(
            service::getAll,
            service::getById,
            service::create,
            service::update,
            service::patch,
            service::delete
        );
    }
}
```

### 6. Crear Repository (estándar Spring Data JPA)

```java
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    boolean existsByNombre(String nombre);
    List<Producto> findByEstadoTrue();
}
```

---

## 📊 Ejemplo Comparativo

### SIN usar clases base (Antiguo)
- Entidad: 40 líneas + código boilerplate
- DTOs: 30 líneas + boilerplate
- Mapper: 20 líneas + boilerplate
- Servicio: 100+ líneas (50% duplicado)
- Controlador: 50+ líneas (100% delegación manual)
- **TOTAL: ~240+ líneas**

### USANDO clases base (Nuevo)
- Entidad: 15 líneas (solo campos específicos)
- DTOs: 25 líneas (solo con BaseRequest/Response/Patch)
- Mapper: 5 líneas (solo extends BaseMapper)
- Servicio: 40-50 líneas (solo lógica específica)
- Controlador: 15-20 líneas (solo constructor)
- **TOTAL: ~100 líneas (-58%)**

---

## ✅ Checklist para Nuevo Recurso

- [ ] ¿Extiende SoftDeleteableEntity?
- [ ] ¿DTOs implementan BaseRequest/Response/PatchRequest?
- [ ] ¿Mapper extiende BaseMapper?
- [ ] ¿Servicio extiende BaseService?
- [ ] ¿Controlador extiende GenericCrudController?
- [ ] ¿Repository tiene `findByEstadoTrue()`?
- [ ] ¿Tests cubren al menos el 80%?

---

## 🔗 Referencias

- [BaseService](./service/BaseService.java) - Servicio base
- [ValidationUtil](./service/ValidationUtil.java) - Validaciones
- [PatchUtil](./service/PatchUtil.java) - Operaciones PATCH
- [GenericCrudController](./controller/GenericCrudController.java) - Controlador genérico
- [BaseEntity](./entity/BaseEntity.java) - Entidad base
- [SoftDeleteableEntity](./entity/SoftDeleteableEntity.java) - Soft delete

---

## 📚 Ver También

- `ANALISIS_OPTIMIZACION.md` - Análisis completo de duplicación
- `GUIA_MIGRACION.md` - Guía paso a paso de refactorización
- `DIAGRAMA_ARQUITECTURA.md` - Diagramas de la arquitectura
- `PLAN_ACCION.md` - Plan de implementación
- `EJEMPLOS_TESTING.md` - Ejemplos de testing

