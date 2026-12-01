# Arquitectura de la solución

Este documento explica **gráficamente** cómo quedó construido el sistema. Cada diagrama va acompañado de una lectura en lenguaje sencillo.

## 1. Vista general

```mermaid
flowchart LR
    U(["Usuario<br/>navegador"]) -->|"HTTP :4200"| FE["Frontend Angular 22<br/>Bootstrap · NgRx · ngx-translate"]
    FE -->|"POST /auth/register<br/>POST /auth/login"| AUTH["auth-service<br/>Spring Boot · puerto 8081"]
    FE -->|"GET /medicamentos<br/>GET y POST /solicitudes<br/>header Bearer JWT"| REQ["requests-service<br/>Spring Boot · puerto 8082"]
    subgraph PG["PostgreSQL 17 en Docker · puerto 5434 · base appdb"]
        DBA[("schema auth<br/>tabla usuarios")]
        DBR[("schema requests<br/>medicamentos y solicitudes")]
    end
    AUTH -->|"JDBC"| DBA
    REQ -->|"JDBC"| DBR
    DBR -. "FK usuario_id" .-> DBA
    AUTH -. "firma el JWT" .- REQ
```

**Cómo leerlo**

- El usuario solo habla con el **frontend** (Angular), que corre en el navegador.
- El frontend llama a **dos APIs independientes**: una solo para autenticación y otra para solicitudes. Esto responde al requisito "API REST independiente" y "API separada".
- Hay **una sola base de datos** (PostgreSQL) con **dos schemas** (carpetas lógicas): cada API es dueña de las tablas de su schema.
- La línea punteada `FK usuario_id` es la llave foránea: cada solicitud apunta a un usuario real (trazabilidad para auditoría).
- La línea `firma el JWT` indica que ambas APIs comparten un secreto: `auth-service` **firma** el token al iniciar sesión y `requests-service` lo **verifica** sin llamar a `auth-service`.

| Componente | Puerto | Responsabilidad |
|---|---|---|
| Frontend Angular | 4200 | Pantallas, formularios, validación de experiencia de usuario, mensajes. |
| `auth-service` | 8081 | Registrar usuarios, iniciar sesión, emitir el token. |
| `requests-service` | 8082 | Catálogo de medicamentos, crear y listar solicitudes. |
| PostgreSQL | 5434 | Guardar usuarios, medicamentos y solicitudes. |

## 2. Dentro de cada servicio: arquitectura hexagonal

```mermaid
flowchart TB
    subgraph INF["infrastructure — detalles técnicos (Spring, HTTP, base de datos)"]
        REST["adapters.inbound.rest<br/>Controllers y DTOs"]
        PERS["adapters.outbound.persistence<br/>Adapters, Entities, repositorios JPA"]
        SEC["security<br/>SecurityConfig, JWT, BCrypt"]
        ERR["common.exception<br/>GlobalExceptionHandler"]
    end
    subgraph APP["application — casos de uso"]
        SVC["service<br/>RegisterUserService, LoginService"]
    end
    subgraph DOM["domain — negocio puro, sin Spring"]
        IN["ports.inbound<br/>RegisterUserUseCase, LoginUseCase"]
        OUT["ports.outbound<br/>UserPersistencePort, PasswordHasherPort, TokenIssuerPort"]
        MOD["models y exceptions"]
    end
    REST -->|"llama"| IN
    SVC -. "implementa" .-> IN
    SVC -->|"usa"| OUT
    PERS -. "implementa" .-> OUT
    SEC -. "implementa" .-> OUT
```

**La idea en una frase:** el *negocio* no sabe nada de la web ni de la base de datos; solo habla con **interfaces** (puertos). Los detalles técnicos se enchufan desde afuera mediante **adaptadores**.

| Capa | Qué contiene | Regla que se respeta |
|---|---|---|
| `domain` | Modelos, excepciones y **puertos** (interfaces). | No importa Spring, ni JPA, ni HTTP. |
| `application` | Servicios que ejecutan cada caso de uso. | Solo conoce el dominio; recibe sus dependencias por constructor. |
| `infrastructure` | Controladores REST, acceso a base de datos, seguridad, manejo de errores. | Aquí vive todo lo técnico; no contiene reglas de negocio. |

**Beneficio para sustentar:** se puede cambiar PostgreSQL por otra base, o REST por otro medio, sin tocar las reglas de negocio; y los servicios se prueban con simulaciones (*mocks*) sin levantar nada.

## 3. Flujo: registro e inicio de sesión

```mermaid
sequenceDiagram
    autonumber
    actor Usuario
    participant FE as Frontend Angular
    participant C as AuthController
    participant S as LoginService
    participant P as UserPersistenceAdapter
    participant DB as PostgreSQL
    participant J as JwtTokenIssuerAdapter

    Usuario->>FE: Escribe correo y contraseña
    FE->>C: POST /auth/login
    C->>C: Valida el cuerpo (Bean Validation)
    C->>S: login(correo, contraseña)
    S->>P: findByEmail(correo normalizado)
    P->>DB: SELECT en auth.usuarios
    DB-->>P: usuario con hash BCrypt
    S->>S: BCrypt compara contraseña y hash
    alt Credenciales correctas
        S->>J: issue(usuario)
        J-->>S: token JWT firmado, 60 min
        S-->>C: AuthToken
        C-->>FE: 200 token
        FE->>FE: Guarda el token y abre /solicitudes
    else Correo inexistente o contraseña errónea
        S-->>C: AuthenticationFailedException AUTH_INVALID_CREDENTIALS
        C-->>FE: 401 con el código
        FE->>Usuario: Muestra el mensaje traducido
    end
```

**Puntos clave**

- La contraseña **nunca se guarda ni se devuelve**: solo su *hash* BCrypt.
- Si el correo no existe y si la contraseña es errónea, la respuesta es **idéntica** (así nadie descubre qué correos están registrados).
- El token trae el id del usuario (`sub`), su correo, su rol y la fecha de vencimiento.

## 4. Flujo: crear una solicitud NO POS

```mermaid
sequenceDiagram
    autonumber
    actor Usuario
    participant FE as Frontend Angular
    participant SEC as Filtro de seguridad
    participant C as RequestController
    participant S as CreateRequestService
    participant P as Adaptadores de persistencia
    participant DB as PostgreSQL

    Usuario->>FE: Elige un medicamento NO POS
    FE->>FE: Muestra y exige orden, dirección, teléfono y correo
    FE->>SEC: POST /solicitudes con header Bearer token
    SEC->>SEC: Verifica firma y vencimiento del JWT
    alt Token ausente, inválido o vencido
        SEC-->>FE: 401 AUTH_TOKEN_MISSING, INVALID o EXPIRED
    else Token válido
        SEC->>C: Continúa con el id del usuario del token
        C->>C: Valida tipos y tamaños
        C->>S: create(usuarioId, medicamentoId, datos)
        S->>P: findActiveById(medicamentoId)
        P->>DB: SELECT medicamento activo
        alt El medicamento no existe o está inactivo
            S-->>FE: 404 MEDICATION_NOT_FOUND
        else Es NO POS y faltan o son inválidos los datos
            S-->>FE: 400 REQUEST_NON_POS_DATA_REQUIRED con details por campo
        else Datos correctos
            S->>P: save(solicitud RADICADA)
            P->>DB: INSERT en requests.solicitudes
            S-->>C: solicitud creada
            C-->>FE: 201 con la solicitud
            FE->>Usuario: Mensaje de éxito y listado
        end
    end
```

**Puntos clave**

- **El id del usuario sale del token, nunca del formulario**: nadie puede crear solicitudes a nombre de otro.
- La regla "si es NO POS, los 4 datos son obligatorios" se **valida en el backend** aunque el frontend ya la valide: el frontend es comodidad, el backend es la garantía.
- Si por algún motivo se escapa un dato inválido, la **base de datos** tiene una restricción `CHECK` que también lo rechaza (tercera barrera).

## 5. Flujo de errores por códigos

```mermaid
flowchart LR
    BE["Backend responde<br/>solo un código<br/>ej. AUTH_INVALID_CREDENTIALS"] --> INT["errorInterceptor<br/>convierte la respuesta en ApiError"]
    INT --> EFF["Effect de NgRx<br/>dispatch de la acción de fallo"]
    EFF --> ST["Estado NgRx<br/>guarda el error"]
    ST --> CMP["Componente muestra<br/>ErrorAlert o FieldError"]
    CMP --> EMS["ErrorMessageService<br/>busca ERRORS.CODIGO"]
    EMS --> I18N[("es.json<br/>texto en español")]
    I18N --> UI(["El usuario lee<br/>Correo o contraseña incorrectos"])
```

**Por qué así:** el backend no escribe frases para el usuario. Responde con un **código estable** y el frontend lo traduce a un mensaje desde **un solo archivo** (`public/assets/i18n/es.json`). Ventajas: se puede cambiar el texto o agregar un idioma sin tocar el backend, y las dos APIs hablan el mismo "idioma de errores".

## 6. Flujo de datos en el frontend (NgRx)

```mermaid
flowchart LR
    PG["Page o Component<br/>el usuario hace clic"] -->|"dispatch(acción)"| STORE(("Store"))
    STORE --> EFF["Effect<br/>llama al servicio HTTP"]
    EFF --> API["AuthApiService o RequestsApiService"]
    API -->|"HTTP"| BE["Backend"]
    BE -->|"respuesta"| API
    API --> EFF
    EFF -->|"acción éxito o fallo"| STORE
    STORE --> RED["Reducer<br/>calcula el nuevo estado"]
    RED --> SEL["Selector<br/>lee una parte del estado"]
    SEL -->|"signal"| PG
```

**La idea:** un solo sentido de circulación (*flujo unidireccional*). El componente **no** hace llamadas HTTP: solo "avisa" (acción) y "lee" (selector). Quien habla con el backend es el *effect*. Eso hace el comportamiento predecible y fácil de probar.

## 7. Estructura del frontend (por funcionalidades)

```
frontend/src/app/
├── core/                 piezas únicas de la aplicación
│   ├── auth/             AuthStorage (token), authGuard, guestGuard
│   ├── http/             interceptores (agregar token, convertir errores)
│   ├── i18n/             configuración de textos y ErrorMessageService
│   └── layout/           barra de navegación
├── shared/               piezas reutilizables (modelos, validadores, directivas)
└── features/             una carpeta por funcionalidad
    ├── auth/             pages, components, data-access, state (NgRx), models
    └── requests/         pages, components, data-access, state (NgRx), models
```

**Regla de dependencias:** `features → core/shared`. Una feature **no importa** a otra. Cada feature se carga solo cuando se necesita (*lazy loading*), por eso el paquete inicial pesa 482 kB.

## 8. Seguridad: cómo viaja la identidad

```mermaid
flowchart TB
    L["Login correcto"] --> T["auth-service crea el JWT<br/>sub = id del usuario<br/>firmado con HS256 y el secreto"]
    T --> S["El frontend lo guarda<br/>en sessionStorage"]
    S --> H["Cada petición a las APIs agrega<br/>Authorization: Bearer token"]
    H --> V["requests-service verifica firma y vencimiento<br/>con el mismo secreto"]
    V --> OK["Toma el id del usuario del token<br/>y lo guarda en la solicitud"]
    V --> NO["Si falla: 401 con código AUTH_TOKEN_*"]
```

| Mecanismo | Dónde | Qué protege |
|---|---|---|
| BCrypt | `auth-service` | Contraseñas almacenadas (irreversibles). |
| JWT HS256 | Ambos | Identidad sin guardar sesión en el servidor (*stateless*). |
| Secreto por variable de entorno | Ambos | Que la clave no esté en el código. |
| CORS | Ambos | Solo `http://localhost:4200` puede llamar a las APIs desde un navegador. |
| Guard de rutas | Frontend | Evita mostrar pantallas protegidas sin sesión (la seguridad real la impone el backend). |
| `ON DELETE RESTRICT` | Base de datos | No se puede borrar un usuario que tenga solicitudes. |

## 9. Modelo de datos

```mermaid
erDiagram
    direction LR

    usuarios ||--o{ solicitudes : "registra"
    medicamentos ||--o{ solicitudes : "es solicitado en"

    usuarios {
        bigint id PK "identity"
        varchar(100) nombre "NOT NULL"
        varchar(150) email UK "único por lower(email)"
        varchar(100) password_hash "BCrypt"
        varchar(20) rol "USER"
        timestamptz creado_en "default now()"
    }

    medicamentos {
        bigint id PK "identity"
        varchar(150) nombre UK "NOT NULL"
        boolean es_pos "true=POS, false=NO POS"
        boolean activo "default true"
    }

    solicitudes {
        bigint id PK "identity"
        bigint usuario_id FK "-> usuarios.id (RESTRICT)"
        bigint medicamento_id FK "-> medicamentos.id"
        boolean es_no_pos "copia de not es_pos"
        varchar(50) numero_orden "obligatorio si NO POS"
        varchar(200) direccion "obligatorio si NO POS"
        varchar(15) telefono "obligatorio si NO POS"
        varchar(150) correo_electronico "obligatorio si NO POS"
        varchar(20) estado "RADICADA"
        timestamptz creado_en "default now()"
    }
```

Detalle y justificación completos: `Diseño/propuesta-base-de-datos.md`.

## 10. Mapa de carpetas del proyecto

```
PruebaNuevaEPS/
├── Analisis/        PDF de la prueba y backlog de historias de usuario (Excel)
├── Diseño/          lineamientos backend, frontend y propuesta de base de datos
├── Construccion/
│   ├── backend/
│   │   ├── auth-service/       API de autenticación
│   │   └── requests-service/   API de solicitudes
│   ├── frontend/               aplicación Angular
│   ├── database/               scripts SQL consolidados
│   └── README.md
└── Sustentacion/    estas guías y el banco de preguntas
```
