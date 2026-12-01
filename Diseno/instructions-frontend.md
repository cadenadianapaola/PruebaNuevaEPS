# Frontend Guardrails

## Objetivo

Este documento define las reglas de programación para la aplicación frontend Angular del proyecto.

El frontend se organiza por **features** (organización feature-based), usa **Bootstrap** como librería de estilos, **NgRx** para el estado y **ngx-translate** para todos los textos. El backend responde únicamente con **códigos**; el frontend es el responsable de convertir cada código en un mensaje legible mediante archivos i18n.

## Entorno y versiones

| Herramienta | Versión | Notas |
|---|---|---|
| Node.js | 22 LTS (22.23.5 instalado con nvm) | `nvm use 22.23.5` |
| npm | 10.x | Incluido con Node 22. |
| Angular / Angular CLI | 22.x (22.3.0) | Componentes standalone; no usar `NgModule` en código nuevo. |
| TypeScript | 6.x (el que instala Angular 22) | `strict: true` obligatorio. |
| Bootstrap | 5.3.x | Solo CSS/SCSS. |
| @ng-bootstrap/ng-bootstrap | 21.x | Componentes Angular de Bootstrap (paginación, modales, etc.). |
| @ngx-translate/core | 18.x | Traducciones en runtime desde JSON. |
| @ngrx/store, effects, entity, store-devtools | 22.x | Versión alineada con Angular. |
| RxJS | La requerida por Angular 22 | |

Reglas:

- Las versiones de `@ngrx/*`, `@ng-bootstrap/*` y `@angular/*` deben ser compatibles entre sí; al actualizar Angular se actualizan en conjunto.
- No se agregan otras librerías de UI (Angular Material, PrimeNG, etc.) ni jQuery.
- Las URLs de las APIs se configuran en `src/environments`, nunca quemadas en servicios.

## Principios generales

- Organización por features, con dependencias claras y unidireccionales.
- Todo texto visible al usuario sale de i18n; no hay literales en plantillas ni en TypeScript.
- No hay lógica de negocio del servidor duplicada en el frontend: las validaciones de formulario son solo de experiencia de usuario; el backend siempre decide.
- Componentes pequeños, con una sola responsabilidad.
- `strict` de TypeScript y de plantillas activado; prohibido `any` salvo justificación explícita.

## Estructura de carpetas (feature-based)

```
src/
  app/
    core/                      # Singletons de la aplicación (se cargan una vez)
      auth/                    # AuthStorage, guards funcionales, token
      http/                    # Interceptores (auth, errores), ApiError
      i18n/                    # Configuración de ngx-translate, ErrorMessageService
      layout/                  # Shell: navbar, contenedor principal
    shared/                    # Reutilizable y sin dependencia de features
      ui/                      # Componentes presentacionales genéricos
      directives/
      pipes/
      models/                  # Modelos comunes (ApiError, Page<T>)
      validators/              # Validadores de formulario reutilizables
    features/
      auth/
        pages/                 # Componentes "contenedor" (rutas): login, register
        components/            # Componentes presentacionales propios del feature
        data-access/           # Servicios HTTP del feature (AuthApiService)
        state/                 # NgRx: actions, reducer, effects, selectors
        models/                # Interfaces/tipos del feature
        auth.routes.ts
      requests/
        pages/                 # request-list, request-create
        components/
        data-access/
        state/
        models/
        requests.routes.ts
    app.config.ts              # provideRouter, provideHttpClient, provideStore, i18n...
    app.routes.ts              # Rutas raíz con lazy loading por feature
  assets/
    i18n/
      es.json
  environments/
  styles/                      # SCSS global y variables de Bootstrap
```

Reglas de estructura:

- Cada carpeta de feature es autocontenida: sus páginas, componentes, servicios, estado y modelos viven dentro.
- Una feature **no importa** de otra feature. Si dos features necesitan algo, se mueve a `shared/` (UI, modelos, validadores) o a `core/` (servicios singleton).
- `shared/` no importa de `features/` ni de `core/` con estado.
- `core/` no importa de `features/`.
- Dirección de dependencias: `features → shared`, `features → core`, `core → shared`.
- No crear carpetas globales por tipo (`components/`, `services/`) en la raíz de `app/`; solo `core`, `shared` y `features`.
- Las features se cargan con **lazy loading** (`loadChildren` en `app.routes.ts`).

## Componentes

- Todos los componentes son `standalone: true` y usan `ChangeDetectionStrategy.OnPush`.
- Usar el control flow moderno de plantillas (`@if`, `@for` con `track`, `@switch`); no `*ngIf` / `*ngFor`.
- Inyección de dependencias con `inject()`.
- Separar componentes:
  - **Pages (contenedores):** se asocian a rutas, se conectan con el store/servicios y orquestan.
  - **Components (presentacionales):** reciben datos por `input()` y emiten eventos por `output()`; no conocen el store ni HTTP.
- Prefijo de selector: `app-`.
- Plantilla y estilos en archivos separados cuando superen ~30 líneas.
- No lógica pesada en plantillas; usar `computed()` o selectores de NgRx.

## Estado con NgRx

Se usa NgRx para el estado de la aplicación, organizado **por feature**.

Reglas:

- Cada feature registra su estado con `provideState` / `provideEffects` en su archivo de rutas (carga junto con el lazy loading).
- Cada feature tiene su `state/` con: `*.actions.ts`, `*.reducer.ts`, `*.effects.ts`, `*.selectors.ts`.
- Las acciones se crean con `createActionGroup`; reducers con `createReducer`; selectores con `createSelector` / `createFeature`.
- Los **effects** son los únicos que llaman a los servicios de `data-access`; los componentes no hacen HTTP directo.
- Los errores de HTTP se transforman a `ApiError` (ver "Manejo de errores") y se guardan en el estado como código, no como texto.
- Estado de sesión (token y usuario) en la feature `auth`; el almacenamiento físico se encapsula en `core/auth/AuthStorage`.
- Se guarda en el store solo lo compartido o con ciclo de vida más allá de un componente (sesión, listados, medicamentos). El estado puramente visual (por ejemplo, un dropdown abierto) usa `signal()` local.
- Los selectores se consumen en componentes con `store.selectSignal(...)`.
- No mutar el estado; usar inmutabilidad.
- Habilitar `store-devtools` solo en desarrollo.

## Routing y guards

- Rutas con lazy loading: `loadChildren: () => import('./features/requests/requests.routes')`.
- Guards y resolvers funcionales (`CanActivateFn`), ubicados en `core/auth`.
- Rutas públicas: `/login`, `/register`. Rutas protegidas: `/solicitudes`, `/solicitudes/nueva` (requieren sesión).
- Si no hay sesión, el guard redirige a `/login`.
- Ruta comodín `**` hacia una página de "no encontrado" o a la ruta por defecto.
- La seguridad real recae en el backend; el guard es solo experiencia de usuario.

## Comunicación HTTP

- Los servicios HTTP viven en `features/<feature>/data-access/` y solo exponen métodos tipados (sin `any`).
- Las URLs base provienen de `environment.ts`: `authApiUrl` (auth-service) y `requestsApiUrl` (requests-service).
- Interceptores funcionales en `core/http`:
  - **authInterceptor:** agrega `Authorization: Bearer <token>` únicamente a las URLs de las APIs propias.
  - **errorInterceptor:** convierte `HttpErrorResponse` en `ApiError` y maneja el 401 (limpia sesión y redirige a `/login`).
- Las respuestas paginadas se tipan con `Page<T>` (`content`, `page`, `size`, `totalElements`, `totalPages`).

## Manejo de errores e i18n (contrato por códigos)

El backend responde con este formato (sin mensaje de texto):

```json
{
  "timestamp": "2026-11-30T19:44:00Z",
  "status": 400,
  "error": "Bad Request",
  "code": "VALIDATION_ERROR",
  "path": "/solicitudes",
  "details": [{ "field": "email", "code": "FIELD_INVALID_EMAIL" }]
}
```

Reglas:

- El frontend **nunca** muestra texto proveniente del backend; solo traduce el `code`.
- El archivo `src/assets/i18n/es.json` contiene todos los textos. Claves en `UPPER_SNAKE_CASE`, agrupadas por prefijo:
  - `ERRORS.<CODE>`: mensajes de códigos del backend (ej. `ERRORS.AUTH_INVALID_CREDENTIALS`).
  - `FIELD_ERRORS.<CODE>`: mensajes de errores por campo (ej. `FIELD_ERRORS.FIELD_REQUIRED`).
  - `VALIDATION.*`: mensajes de validaciones del lado cliente.
  - `COMMON.*`, `AUTH.*`, `REQUESTS.*`: etiquetas, títulos y botones por feature.
- `core/i18n/ErrorMessageService` es el único punto que resuelve un `ApiError` a un texto: busca `ERRORS.<code>`; si no existe, usa `ERRORS.UNKNOWN`.
- Los errores de campo (`details[]`) se asocian al control de formulario con el mismo nombre y se muestran con `FIELD_ERRORS.<code>`.
- Las validaciones del lado cliente (`Validators.required`, etc.) usan claves de `VALIDATION.*`, no cadenas.
- Se prohíben literales de texto en plantillas y en TypeScript; usar el pipe `translate` o `TranslateService`.
- Todo código nuevo del backend debe agregarse a `es.json` en el mismo cambio. Se recomienda una prueba que verifique que cada código del catálogo (ver `instructions-backend.md`) tenga traducción.
- Idioma inicial: **español (`es`)**. La estructura (`assets/i18n/<lang>.json`) permite agregar más idiomas sin cambiar el código; idioma por defecto configurado en `app.config.ts`.

Catálogo mínimo de claves `ERRORS.*`:

```
AUTH_EMAIL_ALREADY_REGISTERED, AUTH_INVALID_CREDENTIALS, AUTH_TOKEN_MISSING,
AUTH_TOKEN_INVALID, AUTH_TOKEN_EXPIRED, FORBIDDEN, MEDICATION_NOT_FOUND,
REQUEST_NON_POS_DATA_REQUIRED, VALIDATION_ERROR, MALFORMED_REQUEST, METHOD_NOT_ALLOWED,
RESOURCE_NOT_FOUND, INTERNAL_ERROR, NETWORK_ERROR, UNKNOWN
```

`NETWORK_ERROR` y `UNKNOWN` son códigos generados por el frontend (sin respuesta del servidor / error no reconocido).

## Estilos con Bootstrap

- Bootstrap 5.3 se integra por **SCSS** en `src/styles/styles.scss` (importando solo los módulos necesarios) y se personaliza sobrescribiendo variables **antes** del import.
- Componentes interactivos (paginación, modales, alertas, dropdowns, collapse) con **ng-bootstrap**; no se carga `bootstrap.bundle.js` ni jQuery.
- Usar el sistema de grilla (`container`, `row`, `col-*`), utilidades (`d-flex`, `mt-3`, `gap-2`, etc.) y componentes de Bootstrap antes de escribir CSS propio.
- Formularios: `form-label`, `form-control`, `form-select`, `is-invalid` y `invalid-feedback` para mostrar errores.
- Los estilos propios van en el SCSS del componente (encapsulación por defecto) y solo para lo que Bootstrap no cubre.
- No usar `!important` ni estilos en línea salvo casos excepcionales justificados.
- Diseño responsive (mobile-first) con los breakpoints de Bootstrap.
- Accesibilidad: `label` asociado a cada control, `aria-*` donde aplique, foco visible y contraste suficiente.

## Formularios

- Usar **Reactive Forms tipados** (`FormBuilder` / `NonNullableFormBuilder`).
- Mostrar errores cuando el control esté `touched` o se haya intentado enviar.
- Formularios condicionales (por ejemplo, solicitud NO POS): al cambiar el medicamento se agregan o quitan controles/validadores dinámicamente y los campos ocultos no se envían.
- Deshabilitar el botón de envío mientras la petición está en curso para evitar duplicados.
- Tras un error `VALIDATION_ERROR`, asignar los errores de `details[]` a los controles correspondientes.

## Seguridad en el frontend

- El token JWT se guarda mediante `core/auth/AuthStorage` (por defecto `sessionStorage`); ningún otro código accede directamente al almacenamiento.
- Nunca registrar token ni contraseñas en consola.
- No usar `innerHTML` con datos externos; si fuera imprescindible, sanitizar con `DomSanitizer`.
- Los secretos no se incluyen en el frontend ni en los `environment`.
- Al cerrar sesión o recibir 401 se limpia el token y el estado de NgRx de la sesión.

## Reglas de naming

- Archivos en `kebab-case` con sufijo de tipo: `login.page.ts`, `request-form.component.ts`, `requests-api.service.ts`, `auth.guard.ts`, `auth.interceptor.ts`, `requests.actions.ts`, `requests.effects.ts`.
- Clases en `PascalCase`: `LoginPage`, `RequestFormComponent`, `RequestsApiService`.
- Interfaces y tipos sin prefijo `I`: `Medication`, `RequestSummary`, `ApiError`.
- Acciones NgRx con formato `[Fuente] Evento`: `[Requests Page] Load`, `[Requests API] Load Success`.
- Selectores con prefijo `select`: `selectRequestsPage`.
- Claves i18n en `UPPER_SNAKE_CASE` con puntos por agrupación: `REQUESTS.CREATE.TITLE`.

## Reglas de testing

- Se usa el runner de pruebas por defecto del Angular CLI.
- Probar: reducers y selectores (puros), effects (con servicios simulados), servicios HTTP (con `HttpTestingController`), guards, interceptores y `ErrorMessageService`.
- Los componentes presentacionales se prueban por sus `input`/`output`; las pages con un store simulado (`provideMockStore`).
- Probar el formulario condicional NO POS (alternar entre POS y NO POS).
- Las pruebas no llaman a servicios reales ni dependen del orden de ejecución.

## Calidad y herramientas

- ESLint (`angular-eslint`) y Prettier obligatorios; sin warnings al integrar.
- Comandos esperados: `npm start`, `npm run build`, `npm test`, `npm run lint`.
- Compilación de producción sin errores (`ng build`) como criterio de entrega.

## Reglas generales

- Mantener alta cohesión dentro de cada feature y bajo acoplamiento entre features.
- No duplicar lógica: si se repite en dos features, se mueve a `shared/` o `core/`.
- No exponer detalles de transporte (HTTP) a los componentes: ellos consumen el store o fachadas tipadas.
- Mantener manejo de errores consistente: siempre por código y siempre a través de `ErrorMessageService`.
- Preferir `signal`, `computed` y `input/output` modernos frente a patrones antiguos (`@Input`, `@Output`, `NgModule`).
