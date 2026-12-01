# Backend Guardrails

## Objetivo

Este documento define las reglas de programación para servicios backend Java/Spring Boot del proyecto.

El backend debe seguir arquitectura hexagonal, separando dominio, casos de uso e infraestructura para evitar acoplamientos innecesarios con HTTP, base de datos, frameworks o integraciones externas.

El backend **no genera mensajes de texto para el usuario**: ante cualquier error responde únicamente con un **código estable**, y el frontend (archivo i18n) es quien traduce cada código a un mensaje. Ver la sección "Contrato de errores por códigos".

## Entorno y versiones

| Herramienta | Versión | Notas |
|---|---|---|
| JDK | 21 (LTS) | Temurin 21. `maven.compiler.release` / `java.version` = 21. |
| Maven | 3.10.2 | Se recomienda Maven Wrapper (`mvnw`) para fijar la versión del build. |
| Spring Boot | 4.0.x (4.0.10) | Usar `spring-boot-starter-parent`. La 3.5.x ya no tiene soporte en Spring Initializr. Implica Spring Framework 7, Spring Security 7 y Jackson 3 (`tools.jackson.*`). No mezclar versiones manuales de dependencias gestionadas por Boot. |
| PostgreSQL | 17 | Contenedor Docker `postgres-dev`, puerto host **5434** (`jdbc:postgresql://localhost:5434/appdb`); el 5433 lo ocupa un PostgreSQL 16 nativo del equipo, no usarlo. |
| Flyway | Gestionada por Spring Boot | Migraciones en `src/main/resources/db/migration`. |

Reglas:

- El `pom.xml` debe declarar `<java.version>21</java.version>` y no usar APIs de versiones superiores.
- Las credenciales y secretos (BD, clave JWT) se leen de variables de entorno; nunca se versionan.
- Los valores locales de desarrollo pueden vivir en `application-local.yml` o `.env` ignorado por Git.

## Servicios del proyecto

El backend se compone de dos aplicaciones Spring Boot independientes, cada una con su propio `pom.xml` y arquitectura hexagonal completa:

| Servicio | Responsabilidad | Paquete base | Puerto |
|---|---|---|---|
| `auth-service` | Registro, login y emisión de JWT (`/auth/**`). Dueño de la tabla `usuarios`. | `com.prueba.solicitudes.auth` | 8081 |
| `requests-service` | Catálogo de medicamentos y solicitudes (`/medicamentos`, `/solicitudes`). Valida el JWT emitido por `auth-service`. | `com.prueba.solicitudes.requests` | 8082 |

Reglas:

- Los servicios no comparten código ni dependen uno del otro en tiempo de compilación.
- `requests-service` solo valida el JWT (firma, expiración) y toma el identificador del usuario desde el token; nunca desde el cuerpo de la petición.
- Puertos a confirmar al crear los proyectos.

## Convenciones generales de paquetes

Los paquetes Java deben escribirse en minúscula.

Dentro de `src/main/java/com/prueba/solicitudes/{servicio}` (por ejemplo `com.prueba.solicitudes.auth`) deben existir tres paquetes principales:

- `domain`
- `application`
- `infrastructure`

No se deben crear paquetes Java con mayúscula inicial como `Domain`, `Application` o `Infrastructure`.

## Regla de dependencias

Las dependencias deben apuntar hacia el dominio.

Reglas obligatorias:

- `domain` no depende de `application` ni de `infrastructure`.
- `domain` no debe importar clases de Spring, HTTP, persistencia, JDBC, JPA ni frameworks externos.
- `application` puede depender de `domain`.
- `application` no debe depender de controladores, entidades de base de datos, repositories concretos ni detalles de infraestructura.
- `infrastructure` puede depender de `application` y `domain`.
- Los controladores no deben llamar directamente adapters outbound, repositories, DAOs ni clientes externos.
- Los adapters outbound no deben invocar controladores.
- La lógica de negocio no debe vivir en controladores, repositories, mappers ni filtros.

## Estructura esperada

Estructura base:

- `domain`
  - `models`
  - `ports`
    - `inbound`
    - `outbound`
  - `exceptions`
- `application`
  - `usecase`
  - `service`
- `infrastructure`
  - `adapters`
    - `inbound`
      - `rest`
    - `outbound`
      - `persistence`
      - `client`
  - `security`
  - `common`
    - `exception`
    - `mapper`

## Paquete `domain`

El paquete `domain` contiene conceptos puros del negocio y contratos de entrada/salida de la arquitectura hexagonal.

Reglas:

- No debe contener anotaciones de Spring como `@Service`, `@Component`, `@Repository`, `@RestController` o `@Configuration`.
- No debe contener entidades JPA ni clases acopladas a tablas de base de datos.
- No debe conocer HTTP, SQL, JDBC, JPA, PostgreSQL ni frameworks de transporte.
- Puede contener modelos de dominio, DTOs de caso de uso, puertos y excepciones de negocio.

## Paquete `domain.models`

Este paquete contiene los modelos y DTOs usados como contratos de los casos de uso y puertos.

Reglas:

- Los modelos no necesariamente deben obedecer al modelo de base de datos.
- No deben ser entidades JPA.
- No deben depender de controladores, requests HTTP, responses HTTP ni clases de persistencia.
- Deben organizarse por concepto de negocio.
- La estructura esperada es `domain.models.{businessConcept}`.
- Dentro de cada concepto pueden existir requests, responses, commands, queries o modelos internos del caso de uso.

Ejemplos:

- `domain.models.seller`
- `domain.models.product`
- `domain.models.order`
- `domain.models.question`

## Paquete `domain.exceptions`

Este paquete contiene excepciones de negocio puras.

Reglas:

- Las excepciones de negocio deben definirse en `domain.exceptions`.
- Las excepciones deben representar reglas de negocio, validaciones o condiciones esperadas del caso de uso.
- **Toda excepción de negocio recibe un código** (`String`, estable, en `UPPER_SNAKE_CASE`) por constructor. No recibe ni construye mensajes de texto para el usuario.
- No deben contener códigos HTTP ni depender de `ResponseEntity`, `HttpStatus`, servlet APIs o Spring Web.
- No deben contener DTOs de respuesta HTTP.
- Los DTOs estándar de error HTTP deben vivir en `infrastructure.common.exception`.
- El mapeo tipo de excepción → estado HTTP se hace en el `@RestControllerAdvice`, no en la excepción.

Ejemplos de excepciones válidas:

- `BusinessException(code)` (clase base)
- `ResourceNotFoundException(code)`
- `InvalidBusinessRuleException(code)`
- `DuplicatedResourceException(code)` → 409
- `AuthenticationFailedException(code)` → 401 (solo en `auth-service`)

Ejemplo de uso: `throw new DuplicatedResourceException("AUTH_EMAIL_ALREADY_REGISTERED");`

## Paquete `domain.ports.inbound`

Este paquete contiene interfaces que representan casos de uso invocados por adaptadores de entrada.

Reglas:

- Los controladores en `infrastructure.adapters.inbound.rest` deben depender de estas interfaces.
- Los métodos deben recibir y retornar modelos definidos en `domain.models`.
- No deben recibir objetos HTTP como `HttpServletRequest`, `ResponseEntity`, `HttpHeaders` o similares.
- No deben depender de clases de infraestructura.

Convención de nombres recomendada:

- `CreateSellerUseCase`
- `GetSellerUseCase`
- `CreateOrderUseCase`
- `AskQuestionUseCase`

## Paquete `domain.ports.outbound`

Este paquete contiene interfaces que representan dependencias externas requeridas por la aplicación.

Reglas:

- Los casos de uso de `application` deben depender de estas interfaces.
- Los adapters outbound de `infrastructure.adapters.outbound` deben implementar estas interfaces.
- No deben depender de implementaciones concretas, repositories Spring, JDBC templates, clientes HTTP concretos ni entidades de base de datos.
- Sus entradas y salidas deben ser modelos de `domain.models` o tipos simples del dominio.

Convención de nombres recomendada:

- `SellerPersistencePort`
- `ProductPersistencePort`
- `OrderPersistencePort`
- `NotificationPort`

## Paquete `application`

El paquete `application` contiene la orquestación de casos de uso.

Reglas:

- Implementa o coordina puertos inbound definidos en `domain.ports.inbound`.
- Usa puertos outbound definidos en `domain.ports.outbound`.
- Contiene validaciones de caso de uso y reglas de aplicación.
- Puede lanzar excepciones definidas en `domain.exceptions`.
- No debe conocer HTTP, controladores, requests REST, responses REST, JDBC, JPA, SQL ni entidades de persistencia.
- No debe acceder directamente a base de datos ni a servicios externos.
- Debe recibir sus dependencias por constructor.

Convención de nombres recomendada:

- Interfaces de entrada: `CreateSellerUseCase`
- Implementaciones: `CreateSellerService`
- Servicios de aplicación: `*Service`

## Transacciones

Reglas:

- Los límites transaccionales deben definirse preferiblemente en `application`.
- `@Transactional` debe ubicarse en servicios de aplicación cuando el caso de uso requiera atomicidad.
- Los controladores no deben manejar transacciones.
- Los mappers no deben manejar transacciones.
- Los adapters outbound no deben definir reglas transaccionales de negocio.

## Paquete `infrastructure`

El paquete `infrastructure` contiene detalles técnicos y adaptadores.

Reglas:

- Puede usar Spring, HTTP, JDBC, JPA, PostgreSQL, clientes REST, seguridad y configuraciones técnicas.
- Debe adaptar entradas/salidas técnicas hacia contratos del dominio y aplicación.
- No debe contener reglas de negocio.

## Paquete `infrastructure.adapters.inbound.rest`

Este paquete contiene controladores REST y DTOs técnicos de entrada/salida HTTP si se requieren.

Reglas para controladores:

- Deben estar anotados con `@RestController`.
- Deben llamar únicamente puertos inbound ubicados en `domain.ports.inbound`.
- No deben llamar repositories, DAOs, adapters outbound, clientes externos ni servicios técnicos directamente.
- No deben contener lógica de negocio.
- No deben usar bloques `try-catch` para capturar errores de negocio.
- Deben permitir que las excepciones provenientes de `application` se propaguen.
- El manejo de excepciones debe centralizarse en `infrastructure.common.exception` mediante `@RestControllerAdvice`.
- Deben validar entradas con Bean Validation cuando aplique.
- Deben transformar requests HTTP hacia modelos de `domain.models` usando mappers cuando sea necesario.
- Deben retornar respuestas HTTP consistentes, preferiblemente mediante `ResponseEntity`.

Reglas de validación en controladores:

- Validaciones sintácticas o de formato pueden hacerse con `@Valid`, `@NotNull`, `@NotBlank`, `@Size`, `@Email`, etc.
- Validaciones de negocio deben hacerse en `application` o `domain`, no en el controlador.

## Paquete `infrastructure.adapters.outbound.persistence`

Este paquete contiene adaptadores de persistencia.

Reglas:

- Debe implementar puertos definidos en `domain.ports.outbound`.
- Puede usar Spring Data JPA (PostgreSQL) u otra tecnología de persistencia.
- Debe encapsular detalles de tablas, queries, entidades y acceso a datos.
- No debe ser llamado directamente desde controladores.
- No debe contener lógica de negocio.
- Debe mapear entre estructuras de persistencia y modelos de dominio/aplicación.

Si se usan entidades de persistencia:

- Deben vivir en `infrastructure.adapters.outbound.persistence.entity`.
- No deben ubicarse en `domain`.
- No deben ser expuestas desde puertos inbound ni controladores.

Si se usan repositories concretos:

- Deben vivir en `infrastructure.adapters.outbound.persistence.repository`.
- No deben ser usados directamente desde `application`; la aplicación usa puertos outbound.

## Paquete `infrastructure.adapters.outbound.client`

Este paquete contiene adaptadores para servicios externos.

Reglas:

- Debe implementar puertos outbound.
- Debe encapsular detalles de HTTP, SDKs, autenticación externa, timeouts y serialización.
- No debe filtrar detalles técnicos hacia `application` o `domain`.
- Errores técnicos externos deben mapearse a excepciones controladas o resultados definidos por el puerto.

## Paquete `infrastructure.security`

Este paquete contiene configuración y filtros de seguridad.

Reglas:

- Los filtros de seguridad deben ubicarse en `infrastructure.security`.
- Validación de autenticación, autorización y roles debe estar centralizada aquí.
- La lógica de seguridad no debe mezclarse con controladores ni casos de uso.
- Los filtros no deben contener lógica de negocio.
- Los errores de seguridad deben mantener el formato estándar de error (con `code`), incluyendo 401 y 403 (`AuthenticationEntryPoint` y `AccessDeniedHandler` personalizados).
- Las contraseñas se almacenan únicamente con hash BCrypt (`PasswordEncoder`); nunca se registran en logs ni se devuelven en respuestas.
- La autenticación es stateless con JWT. La clave de firma y la expiración se leen de variables de entorno / configuración, nunca del código fuente.
- Los endpoints `/auth/login` y `/auth/register` son públicos; el resto requiere token válido.
- CORS se configura solo para el origen del frontend.

## Contrato de errores por códigos

El backend responde con códigos; el frontend los traduce mediante su archivo i18n (`assets/i18n/es.json`, claves `ERRORS.<CODE>`). **Cada código nuevo creado en backend debe tener su mensaje en el i18n del frontend.**

Reglas:

- Los códigos son estables, en `UPPER_SNAKE_CASE` y con prefijo de contexto: `AUTH_*`, `MEDICATION_*`, `REQUEST_*`, `VALIDATION_*`, y genéricos (`INTERNAL_ERROR`, `RESOURCE_NOT_FOUND`, `FORBIDDEN`).
- No se envían textos legibles para el usuario en ninguna respuesta de error.
- Un código no se renombra ni se reutiliza con otro significado una vez publicado.
- Los códigos viven como constantes (por ejemplo, clase `ErrorCodes` en `domain.exceptions`) para evitar cadenas sueltas.
- Las anotaciones de Bean Validation usan el código como `message`, por ejemplo `@NotBlank(message = "FIELD_REQUIRED")`, `@Email(message = "FIELD_INVALID_EMAIL")`, `@Size(..., message = "FIELD_INVALID_SIZE")`.

Catálogo inicial (se amplía por historia de usuario):

| Código | HTTP | Cuándo |
|---|---|---|
| `AUTH_EMAIL_ALREADY_REGISTERED` | 409 | Registro con correo existente |
| `AUTH_INVALID_CREDENTIALS` | 401 | Login con correo o contraseña incorrectos |
| `AUTH_TOKEN_MISSING` / `AUTH_TOKEN_INVALID` / `AUTH_TOKEN_EXPIRED` | 401 | Token ausente, inválido o vencido |
| `FORBIDDEN` | 403 | Sin permisos |
| `MALFORMED_REQUEST` | 400 | Cuerpo JSON ilegible o parámetro con tipo inválido |
| `METHOD_NOT_ALLOWED` | 405 | Método HTTP no soportado |
| `MEDICATION_NOT_FOUND` | 404 | Medicamento inexistente o inactivo |
| `REQUEST_NON_POS_DATA_REQUIRED` | 400 | Solicitud NO POS sin datos adicionales requeridos |
| `VALIDATION_ERROR` | 400 | Falla de validación de uno o más campos (ver `details`) |
| `RESOURCE_NOT_FOUND` | 404 | Recurso no encontrado |
| `INTERNAL_ERROR` | 500 | Error inesperado (sin exponer trazas) |

Códigos de campo (`details[].code`): `FIELD_REQUIRED`, `FIELD_INVALID_EMAIL`, `FIELD_INVALID_SIZE`, `FIELD_INVALID_FORMAT`.

## Paquete `infrastructure.common.exception`

Este paquete contiene el manejo técnico de errores HTTP.

Reglas:

- Debe existir un `@RestControllerAdvice` para manejar excepciones propagadas desde controladores.
- El `RestControllerAdvice` debe transformar excepciones de dominio, aplicación, validación y errores técnicos en respuestas HTTP controladas.
- Los métodos del `RestControllerAdvice` deben responder usando un formato estándar de error.
- Los controladores no deben duplicar lógica de manejo de errores.
- Los DTOs de respuesta de error HTTP deben vivir aquí, no en `domain.exceptions`.
- Los errores inesperados se registran en el log y responden `INTERNAL_ERROR` sin exponer trazas ni detalles internos.

Formato estándar de error (sin `message`):

```json
{
  "timestamp": "2026-11-30T19:44:00Z",
  "status": 400,
  "error": "Bad Request",
  "code": "VALIDATION_ERROR",
  "path": "/solicitudes",
  "details": [
    { "field": "email", "code": "FIELD_INVALID_EMAIL" }
  ]
}
```

Reglas del formato:

- `timestamp` debe indicar cuándo ocurrió el error (ISO-8601, UTC).
- `status` debe contener el código HTTP numérico.
- `error` debe contener el nombre general del error HTTP.
- `code` debe contener un código funcional o técnico estable (ver "Contrato de errores por códigos").
- **No existe el campo `message`**: los textos los resuelve el frontend con el código.
- `path` debe indicar el endpoint que originó el error.
- `details` es una lista (vacía si no aplica) de objetos `{ field, code }`, principalmente para errores de validación.

## Paquete `infrastructure.common.mapper`

Este paquete contiene mappers técnicos.

Reglas:

- Los mappers no deben contener lógica de negocio.
- Los mappers no deben llamar repositories, servicios, puertos ni clientes externos.
- Los mappers deben ser determinísticos: mismos datos de entrada producen mismos datos de salida.
- Deben usarse para convertir entre requests HTTP, modelos de dominio/aplicación, entidades de persistencia y responses HTTP.
- Si un mapper crece demasiado, debe separarse por concepto de negocio.

## Configuración de base de datos y SQL

Reglas del proyecto:

- La base de datos es PostgreSQL 17 (contenedor Docker, puerto host 5434). No se usa H2.
- El schema y los datos semilla se versionan con **Flyway** en `src/main/resources/db/migration` (`V1__schema.sql`, `V2__seed_medicamentos.sql`, ...).
- Las migraciones aplicadas no se modifican; los cambios se hacen con una nueva versión.
- JPA no debe crear, actualizar ni modificar el schema.
- La configuración debe mantener `spring.jpa.hibernate.ddl-auto=validate` y `spring.jpa.generate-ddl=false`.
- Además de las migraciones, se mantiene un script SQL consolidado en `/database` en la raíz del repositorio (entregable de la prueba) coherente con las migraciones.
- La conexión se configura por variables de entorno (URL, usuario, contraseña).

## Reglas de anotaciones Spring

Reglas:

- `@RestController` solo debe usarse en `infrastructure.adapters.inbound.rest`.
- `@Repository` solo debe usarse en infraestructura de persistencia.
- `@Configuration` debe ubicarse en infraestructura o paquetes de configuración técnica.
- `@Service` debe usarse preferiblemente en servicios de `application` o adapters técnicos cuando aplique.
- `@Transactional` debe usarse preferiblemente en servicios de `application`.
- No usar anotaciones Spring dentro de `domain`.

## Reglas de validación

Reglas:

- Validaciones de formato deben estar cerca del borde de entrada, normalmente en requests REST.
- Validaciones de negocio deben estar en `application` o `domain`.
- Los errores de validación deben responder mediante el formato estándar definido en `infrastructure.common.exception`, con `code = VALIDATION_ERROR` y un `details[]` con `{ field, code }` por cada campo inválido.
- La validación de los campos obligatorios de una solicitud NO POS (número de orden, dirección, teléfono, correo) se hace en `application` según el tipo de medicamento; el frontend la replica solo por experiencia de usuario.
- No duplicar validaciones de negocio en controladores.

## Reglas de testing

Reglas:

- Los casos de uso de `application` deben tener pruebas unitarias.
- Los controladores deben probarse mockeando puertos inbound.
- Los adapters outbound de persistencia deben probarse con Testcontainers (PostgreSQL) u otra estrategia controlada; no se usa H2.
- El `RestControllerAdvice` debe tener pruebas para validar el formato estándar de error (código, estado y `details`, sin `message`).
- Las pruebas no deben depender del orden de ejecución.
- Las pruebas deben evitar acceso a servicios externos reales.

## Reglas de naming

Recomendaciones:

- Controladores REST: `SellerController`, `OrderController`.
- Inbound ports: `CreateSellerUseCase`, `GetOrderUseCase`.
- Application services: `CreateSellerService`, `GetOrderService`.
- Outbound ports: `SellerPersistencePort`, `OrderPersistencePort`.
- Persistence adapters: `SellerPersistenceAdapter`, `OrderPersistenceAdapter`.
- Mappers: `SellerMapper`, `OrderMapper`.
- Excepciones de negocio: `SellerNotFoundException`, `InvalidOrderStateException` (siempre con un código de `ErrorCodes`).
- Códigos de error: `UPPER_SNAKE_CASE` con prefijo de contexto (`AUTH_`, `MEDICATION_`, `REQUEST_`, `VALIDATION_`).

## Reglas generales

- Mantener bajo acoplamiento entre capas.
- Mantener alta cohesión por concepto de negocio.
- No exponer detalles de infraestructura hacia el dominio.
- No exponer entidades de persistencia en controladores ni puertos inbound.
- No colocar lógica de negocio en mappers, controladores, filtros o repositories.
- Preferir inyección por constructor.
- Evitar clases utilitarias estáticas salvo que sean estrictamente necesarias.
- Mantener respuestas de error consistentes en todo el backend.
