# Contexto SIEDE - Sistema de gestión para restaurante

Documento de contexto para retomar el trabajo en una próxima sesión de OpenCode.
Repositorio: `C:\Users\pania\OneDrive\Escritorio\restaurante\restaurante`

---

## 1. Proyecto y stack

- **Nombre**: SIEDE (siede) - `com.siede:restaurante:0.0.1-SNAPSHOT`
- **Clase principal**: `com.siede.SiedeApplication`
- **Stack**: Spring Boot 4.1.1, Java 17, Maven (wrapper `.\mvnw.cmd`), PostgreSQL 16, Spring Data JPA (Hibernate 7.4.5), Bean Validation, Flyway 12.4.0, Spring Security (sin autenticación por ahora), Actuator, Lombok 1.18.46, Spring AI 2.0.1 (`spring-ai-bom` + `spring-ai-client-chat`, sin proveedor configurado).
- **BD local**: contenedor Docker `siede-postgres` (postgres:16-alpine), puerto `5432`, db/user/pass = `siede`/`siede`/`siede`, volumen `siede-postgres-data`, red `siede-network`. Valores sobreescribibles por env `DB_HOST/DB_PORT/DB_NAME/DB_USERNAME/DB_PASSWORD`. `.env` está en `.gitignore`; usar `.env.example` de plantilla.

## 2. Cómo correr y verificar

```powershell
docker compose up -d                                     # levanta Postgres
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev   # arranca app (persistir con timeout o dejar corriendo)
.\mvnw.cmd test                                          # tests (Testcontainers levanta su propio Postgres)
.\mvnw.cmd clean compile                                 # compilar solo
.\mvnw.cmd package -DskipTests                           # jar
java -jar target\restaurante-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
```

- Health: `http://localhost:8080/actuator/health`.
- Perfiles YAML: `application.yml` + `application-dev.yml` / `test` / `prod`. `ddl-auto: validate` — el esquema se controla SOLO por Flyway.
- DBeaver para ver tablas: `localhost:5432`, db `siede`, user `siede`, pass `siede` → Schema `public` → Tables.
- Ver esquema por consola: `docker exec -it siede-postgres psql -U siede -d siede`.
- **Postman (probar Empleado/Rol)**: importar `postman/SIEDE-Empleado-Rol.postman_collection.json` y `postman/SIEDE-Local.postman_environment.json`; seleccionar el environment **SIEDE - Local**; correr la colección con **Collection Runner** (27 requests, orden `00`→`04`, autogenera DNI/nombres únicos y es re-ejecutable). Requiere la app en perfil `dev`.
- **Limpiar datos de prueba en dev** (deja solo los 4 roles seed y resetea secuencias):
  ```sql
  BEGIN;
  DELETE FROM empleado_rol;
  DELETE FROM empleado;
  DELETE FROM rol WHERE nombre NOT IN ('ADMIN','MOZO','COCINERO','CAJA');
  DELETE FROM reserva;
  DELETE FROM cliente;
  DELETE FROM mesa;
  DELETE FROM turno WHERE nombre NOT IN ('MEDIODIA','NOCHE');
  SELECT setval('empleado_empleado_id_seq', 1, false);
  SELECT setval('rol_rol_id_seq', 4, true);
  SELECT setval('cliente_cliente_id_seq', 1, false);
  SELECT setval('mesa_mesa_id_seq', 1, false);
  SELECT setval('turno_turno_id_seq', (SELECT MAX(turno_id) FROM turno), true);
  SELECT setval('reserva_reserva_id_seq', 1, false);
  COMMIT;
  ```
  Ejecutar con `docker exec siede-postgres psql -U siede -d siede -c "..."` (las FKs de `reserva` son `ON DELETE RESTRICT`, y `empleado_rol` no tiene `ON DELETE CASCADE`, por eso se borran primero las tablas hijas).

## 3. Arquitectura

- **Monolito modular por dominio**. Paquetes bajo `com.siede`:
  `categoria`, `inventario`, `producto`, `promocion`, `empleado`, `rol`, `cliente`, `mesa`, `turno`, `reserva` (implementados) · `comanda`, `pedido`, `pago` (vacíos, con `.gitkeep`) · `ai` (placeholders: config/controller/service/tool) · `shared` (config/exception/security/enums).
- Cada dominio con subpaquetes: `controller`, `dto`, `entity`, `mapper`, `repository`, `service`.
- `shared/exception`: `BusinessException`, `ResourceNotFoundException`, `ConflictException`, `ValidationException`, `ErrorResponse`, `GlobalExceptionHandler` (@RestControllerAdvice).
- `shared/security/SecurityConfig`: stateless, CSRF off, todo `permitAll` (aún sin auth).
- `shared/enums/Estado`: `ACTIVO` / `INACTIVO`.

### Restricciones del usuario
- **NO implementar aún**: comanda (incl. comanda_producto), pedido, pago.
- Entidades JPA con solo `@Getter`/`@Setter` (Lombok), mappers **manuales** (sin MapStruct), sin `@ManyToMany`.

## 4. Dominio implementado: Producto (categoría → producto → inventario → promoción)

Tablas (migración `V1__init_schema.sql`):

| Tabla | Columnas clave |
|---|---|
| `inventario` | inventario_id PK, nombre(100), descripcion(255), ubicacion(100), estado |
| `categoria_producto` | categoria_id PK, nombre(100) UNIQUE, descripcion(255), estado |
| `producto` | producto_id PK, nombre(100), disponible BOOL, fecha_expiracion DATE NULL, precio NUMERIC(10,2), categoria_id FK NOT NULL, inventario_id FK NOT NULL |
| `promocion` | promocion_id PK, nombre(100), descripcion(255), fecha_inicio/fin DATE, tipo_descuento, valor_descuento NUMERIC(10,2), estado |
| `promocion_producto` | PK compuesta (producto_id, promocion_id), cantidad INT |

- CHECKs: `estado IN ('ACTIVO','INACTIVO')`, `tipo_descuento IN ('PORCENTAJE','MONTO')`, `precio >= 0`, `valor_descuento >= 0`, `fecha_fin >= fecha_inicio`, `cantidad > 0`. Índices en FKs.
- Enums: `shared/enums/Estado` (compartido), `promocion/enums/TipoDescuento` (`PORCENTAJE`/`MONTO`), mapeados `@Enumerated(STRING)` + CHECK en BD.
- `PromocionProducto` usa `@EmbeddedId` (`PromocionProductoId`) + `@MapsId`; colección en `Promocion` con `CascadeType.ALL` + `orphanRemoval`; helper `addPromocionProducto` / `reemplazarPromocionProductos`.

### Capas
- **Repos**: `ProductoRepository` sobrescribe `findAll`/`findById` con `@EntityGraph({categoria, inventario})`; `PromocionRepository` con `@EntityGraph({promocionProductos, promocionProductos.producto})` (evita N+1); `PromocionProductoRepository.countByProductoId` vía `@Query` (no derivado por ambigüedad del `@MapsId`); `existsByNombreIgnoreCase` en los demás; `countByCategoriaId`/`countByInventarioId` en Producto.
- **DTOs**: records Request/Response. Response aplanan nombres (`categoriaNombre`, `inventarioNombre`, `nombreProducto`).
- **Mappers**: manuales, `@Component`.
- **Services**: `@Service` + `@RequiredArgsConstructor` (inyección por constructor), `@Transactional`.
- **Controllers**: CRUD completo en `/api/categorias`, `/api/inventarios`, `/api/productos`, `/api/promociones`. POST → 201, DELETE → 204.

### Reglas de negocio / errores
- 404 `ResourceNotFoundException`; 409 `ConflictException` (nombre duplicado case-insensitive, o borrado con referencias); 422 `BusinessException`; 400 validación de Bean Validation.
- Reglas: `fecha_fin >= fecha_inicio`; si `PORCENTAJE`, `valor_descuento <= 100`; ≥1 producto por promoción; sin productos repetidos; borrado de producto bloqueado si está en promoción; borrado de categoría/inventario bloqueado si tienen productos.
- `disponible` y `estado` opcionales en Request: defaults `true` / `ACTIVO`.

### Endpoints
- `GET|POST /api/categorias`, `GET|PUT|DELETE /api/categorias/{id}`
- `GET|POST /api/inventarios`, `GET|PUT|DELETE /api/inventarios/{id}`
- `GET|POST /api/productos`, `GET|PUT|DELETE /api/productos/{id}`
- `GET|POST /api/promociones`, `GET|PUT|DELETE /api/promociones/{id}`

## 4b. Dominio implementado: Empleado y Rol

Migraciones: `V2__empleado_rol.sql` (esquema) y `V3__seed_roles.sql` (carga inicial).

| Tabla | Columnas clave |
|---|---|
| `rol` | rol_id PK, nombre(50) UNIQUE, descripcion(100) |
| `empleado` | empleado_id PK, dni(20) UNIQUE, nombre_completo(100), fecha_ingreso DATE, estado, telefono(50) |
| `empleado_rol` | PK compuesta (empleado_id, rol_id), FKs a empleado y rol, índice en rol_id |

- Roles iniciales (solo estos): `ADMIN`, `MOZO`, `COCINERO`, `CAJA`.
- `EmpleadoRol` usa `@EmbeddedId` (`EmpleadoRolId`) + `@MapsId`; `Empleado` con `cascade = ALL` + `orphanRemoval`; `Rol` 1:N sin cascada. Borrar empleado borra solo sus filas `empleado_rol`; borrar rol con asignaciones → 409. Sin `@ManyToMany`.
- Repos: `EmpleadoRepository` con `@EntityGraph({empleadoRoles, empleadoRoles.rol})`; `EmpleadoRolRepository.countByRolId` vía `@Query`.
- DTOs: `EmpleadoRequestDTO`/`EmpleadoResponseDTO` (incluye `roles: [{rolId,nombre,descripcion}]`); `RolRequestDTO`/`RolResponseDTO`/`RolResumenDTO`.
- Endpoints: `GET|POST /api/empleados`, `GET|PUT|DELETE /api/empleados/{id}`, `POST|DELETE /api/empleados/{empleadoId}/roles/{rolId}` (POST → 201 + Empleado actualizado), `GET|POST /api/roles`, `GET|PUT|DELETE /api/roles/{id}`.
- Reglas: DNI obligatorio/único; estado obligatorio (`ACTIVO`/`INACTIVO`); nombre de rol único case-insensitive; asignación duplicada y borrado de rol asignado → 409; referencias inexistentes → 404.
- Seguridad: estos endpoints siguen abiertos (`permitAll`); protegerlos cuando se implemente autenticación.

## 4c. Dominio implementado: Cliente, Mesa, Turno y Reserva

Migraciones: `V4__cliente_mesa_turno_reserva.sql` (esquema) y `V5__seed_turnos.sql` (turnos iniciales `MEDIODIA` orden 1 y `NOCHE` orden 2).

| Tabla | Columnas clave |
|---|---|
| `turno` | turno_id PK, nombre(20) UNIQUE, orden INT (CHECK >= 0) |
| `cliente` | cliente_id PK, nombre(100), telefono(100), email(100) |
| `mesa` | mesa_id PK, capacidad INT (>0), estado, numero INT (>0, sin UNIQUE), ubicacion(20) |
| `reserva` | reserva_id PK, estado, cantidad_personas (>0), cliente_id/mesa_id/turno_id FK NOT NULL, fecha_creacion DATE, fecha_reserva DATE, observacion(100) |

- Enums: `mesa/enums/EstadoMesa` (`DISPONIBLE`/`OCUPADA`/`RESERVADA`, default `DISPONIBLE`) y `reserva/enums/EstadoReserva` (`PENDIENTE`/`CONFIRMADA`/`CANCELADA`/`COMPLETADA`, default `PENDIENTE`), ambos con CHECK en BD.
- FKs de `reserva` con `ON DELETE RESTRICT`; índices en cliente_id/mesa_id/estado; **índice único parcial** `uk_reserva_mesa_fecha_turno (mesa_id, fecha_reserva, turno_id) WHERE estado <> 'CANCELADA'` (cancelar libera el cupo). Sin UNIQUE en `mesa.numero`; relaciones unidireccionales y sin cascade.
- Repos: `TurnoRepository.findAllByOrderByOrdenAscIdAsc` y `existsByNombreIgnoreCase(...)`; `ReservaRepository` con `findWithFilters` (cliente/mesa/estado opcionales), `countCupoOcupado` (excluye CANCELADA y permite excluir la propia reserva), `existsByCliente_Id/Mesa_Id/Turno_Id` y `@EntityGraph(attributePaths={"turno"})` en `findAll`/`findById`.
- DTOs: `ClienteRequestDTO/ResponseDTO`, `MesaRequestDTO/ResponseDTO`, `TurnoRequestDTO/ResponseDTO`, `ReservaCreateRequestDTO`, `ReservaUpdateRequestDTO` (reprogramación), `ReservaEstadoRequestDTO`, `ReservaResponseDTO` (incluye `turnoNombre`).
- Endpoints: `GET|POST /api/clientes`, `GET|PUT|DELETE /api/clientes/{id}`; `GET|POST /api/mesas` (+ `?estado=`), `GET|PUT|DELETE /api/mesas/{id}`; `GET|POST /api/turnos`, `GET|PUT|DELETE /api/turnos/{id}`; `GET|POST /api/reservas` (+ filtros `?clienteId=&mesaId=&estado=`), `GET|PUT /api/reservas/{id}`, `PATCH /api/reservas/{id}/estado`.
- Reglas: `capacidad > 0` y `cantidadPersonas <= mesa.capacidad`; una sola reserva activa por `mesa+fecha+turno`; `fechaReserva` con `@FutureOrPresent`; nombre de turno único case-insensitive y ordenado por `orden`; borrar cliente/mesa/turno con reservas → 409; transiciones `PENDIENTE→CONFIRMADA|CANCELADA`, `CONFIRMADA→COMPLETADA|CANCELADA`, terminales `CANCELADA`/`COMPLETADA`; `PUT` reprograma mesa/turno/fecha/cantidad/observación y revalida capacidad/cupo, pero no cambia `clienteId` ni `fechaCreacion`; el estado solo se cambia por `PATCH`.
- Códigos: 400 validación/parámetro o JSON inválido; 404 inexistente; 409 cupo ocupado/nombre duplicado/borrado con reservas; 422 `BusinessException` (capacidad excedida, transición inválida, edición de reserva CANCELADA/COMPLETADA).
- Limitaciones: el control de cupo es por turno (no por hora exacta); al implementar `pedido`, revisar las guardas de borrado de `cliente`/`mesa`.

## 5. Tests

- `src/test/java/com/siede/AbstractIntegrationTest.java`: base con Testcontainers (postgres:16-alpine, db `siede_test`), `@ActiveProfiles("test")`, `@SpringBootTest(RANDOM_PORT)`. Usa **contenedor singleton** (arrancado en bloque `static`, sin `@Testcontainers`/`@Container`) para que todas las clases compartan el mismo contexto sin apuntar a un contenedor detenido.
- `src/test/java/com/siede/producto/ProductoFlowIntegrationTest.java`: 3 tests del flujo Producto (categoría → inventario → producto → promo; listados; validaciones). Usa `@AutoConfigureTestRestTemplate`.
- `src/test/java/com/siede/empleado/EmpleadoRolIntegrationTest.java`: 10 tests (alta/listado/por ID, DNI duplicado, alta y nombre de rol duplicado, roles seed, asignar/consultar/quitar rol, referencias inexistentes, asignación duplicada, borrado de rol asignado bloqueado, borrado de empleado sin borrar rol).
- `src/test/java/com/siede/cliente/ClienteIntegrationTest.java`: 5 tests (alta/listado/por ID, validaciones, modificación, eliminación, borrado bloqueado con reservas).
- `src/test/java/com/siede/mesa/MesaIntegrationTest.java`: 7 tests (alta/estado inicial, validaciones, estado inválido, filtro por estado, modificación, eliminación, borrado bloqueado con reservas).
- `src/test/java/com/siede/turno/TurnoIntegrationTest.java`: 6 tests (alta + orden, nombre duplicado case-insensitive, validaciones, modificación, eliminación, borrado bloqueado con reservas).
- `src/test/java/com/siede/reserva/ReservaIntegrationTest.java`: 13 tests (alta, referencias inexistentes, capacidad, validaciones, filtros, reprogramación, cupo/liberación al cancelar, transiciones, integridad referencial).
- `SiedeApplicationTests.contextLoads`.
- Resultado actual: **45 tests OK** (5 cliente + 10 empleado + 7 mesa + 3 producto + 13 reserva + 1 contextLoads + 6 turno). Antes de tocar el dominio, correr `.\mvnw.cmd test`; Docker Desktop debe estar corriendo.

## 6. Gotchas técnicos (importantes; específicos de Boot 4.1.1)

- **Flyway**: Spring Boot 4 NO auto-configura Flyway con solo `flyway-core` en el classpath → requiere `spring-boot-starter-flyway` (+ `flyway-database-postgresql` runtime).
- **Testcontainers 2.x**: artefactos renombrados (`testcontainers`, `testcontainers-junit-jupiter`, `testcontainers-postgresql`). En el proyecto se usa `org.testcontainers.containers.PostgreSQLContainer` (deprecado en 2.x pero funcional) con **contenedor singleton**.
- **Contexto cacheado entre clases de test**: varias clases con `@AutoConfigureTestRestTemplate` comparten el `ApplicationContext`; si cada clase detiene su contenedor, la siguiente usa un datasource muerto (500). Solución aplicada: un único contenedor estático iniciado en `static {}` en `AbstractIntegrationTest`.
- **TestRestTemplate**: en Boot 4 vive en `org.springframework.boot.resttestclient.TestRestTemplate` (no existe `org.springframework.boot.test.web.client`). Para inyectarlo: `@AutoConfigureTestRestTemplate` sobre el test + dependencia **test** `org.springframework.boot:spring-boot-restclient` (añadida al pom); sin ella falla con `NoClassDefFoundError: org.springframework.boot.restclient.RestTemplateBuilder`.
- **Spring 7**: el enum 422 se llama `HttpStatus.UNPROCESSABLE_CONTENT` (antes `UNPROCESSABLE_ENTITY`, quedó deprecado). Usar `UNPROCESSABLE_CONTENT` tanto en `GlobalExceptionHandler` como en los tests (RestTemplate devuelve ese nombre; comparar contra `UNPROCESSABLE_ENTITY` falla aunque el código sea 422).
- **Versiones BOM Boot 4.1.1** de referencia: Flyway 12.4.0, Testcontainers 2.0.5, Hibernate 7.4.5, Spring Security 7.1.1, Tomcat 11.0.24, Spring Framework 7.0.9.
- Los tests con `@EntityGraph` y respuestas con nombres de relaciones evitan `LazyInitializationException` porque `create`/`update` re-leen la entidad con el graph antes de mapear a DTO.

## 7. Estado actual y próximos pasos

**Ya hecho y verificado**: infraestructura completa; dominios Producto, Empleado/Rol y Cliente/Mesa/Turno/Reserva implementados; migraciones V1–V5 validadas (Testcontainers + `ddl-auto=validate`); **45 tests verdes**. La colección de Postman (27 requests, solo Empleado/Rol) se ejecutó antes con éxito contra la BD dev. Tras reiniciar el perfil `dev`, Flyway aplicará V4/V5 (tablas nuevas + seed `MEDIODIA`/`NOCHE`); la BD dev seguirá limpia de clientes/mesas/reservas.

**Próximos pasos sugeridos** (en orden lógico, respetando lo que el usuario vaya indicando):
1. Implementar el siguiente dominio vertical (`comanda`, `pedido` o `pago`) siguiendo el mismo patrón (migración V(n) → entidades → repos → DTOs → mappers → services → controllers → tests de integración).
2. Ampliar la colección de Postman con requests de Cliente/Mesa/Turno/Reserva (o crear una `SIEDE-Reservas`).
3. Cuando toque: agregar autenticación/autorización real en `shared/security` (hoy todo `permitAll`, contraseña de seguridad generada en consola).
4. Integrar Spring AI (los placeholders en `ai/` están vacíos; el config expone componente sin proveedor).
5. Documentar luego en un README si el usuario lo pide (hoy solo existe `HELP.md` del inicializador).

**Recuerda**: preguntar antes de implementar dominios nuevos; el usuario decide el alcance. Trabajar siempre con `.\mvnw.cmd test` y `docker compose up -d` para validar.