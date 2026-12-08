# Jefté Grand — Control de acceso con QR para condominios

Proyecto final de Web Services (prof. Victor Hugo Martínez Bravo).

Sistema web para la caseta de un condominio: el guardia escanea el pase QR de cada persona con la
cámara y el sistema dice si puede pasar o no, le avisa al residente por correo cuando llega su visita
y guarda una bitácora de cada entrada y salida. Es una API REST en **Spring Boot** con un panel web,
base de datos **PostgreSQL**, todo en **Docker** y desplegado en **Railway**.

## Integrantes (BlackWatch)

- Aguirre Rivera Uriel Jefté
- Rivera Rodríguez Jesús Armando

## Versión en línea

| Qué | Dirección |
|---|---|
| Panel web | https://proyecto-avance-1-production.up.railway.app |
| Swagger (API) | https://proyecto-avance-1-production.up.railway.app/swagger-ui.html |
| Buzón de correos de prueba (Mailpit) | https://mailpit-production-4d36f90b.up.railway.app |

## Qué hace

**Quién lo usa:** el guardia de la caseta, la administración del condominio y los residentes (que reciben correos).

### Pases QR

- Registra departamentos, residentes y trabajadores (con su horario permitido).
- Genera un pase QR para cada residente y trabajador, y pases temporales para visitas.
- El QR solo lleva un **código al azar** (UUID), no datos personales. Las reglas se revisan en el servidor.
- Regresa la **imagen PNG del QR** de cada pase (ZXing). Al crear un pase nuevo, el anterior se desactiva solo.

### Caseta

- El guardia escanea el QR **con la cámara** del celular o la webcam (JavaScript, html5-qrcode), escribiendo el
  código o subiendo **una foto del QR**. Después de cada escaneo la cámara se vuelve a abrir para el siguiente.
- El sistema responde **PERMITIDO o DENEGADO con el motivo**:
  - código que no existe o pase desactivado,
  - pase vencido o que todavía no empieza,
  - pase agotado (ya usó todas sus entradas),
  - día no permitido,
  - trabajador fuera de su horario.
- Si la persona ya estaba adentro, el siguiente escaneo cuenta como **salida**.

### Visitas sin pase

- El guardia registra a quien llega sin QR (visita, proveedor o repartidor) **con foto** tomada con la cámara.
  La foto se guarda en la carpeta `imagenes` y en la base solo queda su ruta.
- Al residente le llega un **correo con plantilla HTML** y la foto de quien lo busca.
- Al aprobar se escoge el **tipo de estancia** (catálogo en la base) y se genera un pase temporal:

  | Estancia | Duración | Entradas |
  |---|---|---|
  | Visita rápida | 1 hora | Una sola |
  | Visita normal | 4 horas | Entra y sale las veces que quiera |
  | Todo el día | 12 horas | Entra y sale las veces que quiera |

- Cuando la visita entra, el residente recibe otro correo.

### Administración

- **Capacidad por departamento**: no deja registrar más residentes de los que caben.
- **Bitácora** de todos los intentos de acceso, permitidos o no.
- **Reportes de la bitácora en PDF (OpenPDF) y Excel (Apache POI).**
- **Panel web** (Thymeleaf) con inicio, residentes, pases QR, caseta, escáner, visitas y bitácora.
- Validaciones con mensajes claros (por ejemplo, correo con dominio) y errores 400, 404 y 409 en la API.

### Tecnologías

Java 17, Spring Boot 3, Spring Data JPA, PostgreSQL 16, Thymeleaf, ZXing, html5-qrcode, Spring Mail,
OpenPDF, Apache POI, springdoc (Swagger), Docker, Railway, Postman/newman y K6.

## Diagramas

### 1. Componentes

```mermaid
flowchart LR
    U[Guardia / Residente / Admin] --> F[Panel web<br/>Thymeleaf]
    U --> P[Postman / K6]
    F --> API[Spring Boot<br/>/api/v1 y /panel]
    P -->|HTTP JSON| API
    API --> DB[(PostgreSQL<br/>Neon o Railway)]
    API --> QR[ZXing<br/>genera y lee QR]
    API --> MAIL[Correo SMTP<br/>Mailpit en local]
    API --> ARCH[Carpeta imagenes<br/>fotos de visitas]
    API --> REP[Reportes<br/>PDF y Excel]
```

### 2. Casos de uso por rol

```mermaid
flowchart LR
    ADMIN((Administrador))
    GUARDIA((Guardia))
    RES((Residente))

    ADMIN --> A1[Registrar departamentos]
    ADMIN --> A2[Registrar residentes y trabajadores]
    ADMIN --> A3[Generar pases permanentes]
    ADMIN --> A4[Desactivar pases]
    ADMIN --> A5[Consultar bitácora y reportes]

    GUARDIA --> G1[Escanear QR: entrada / salida]
    GUARDIA --> G2[Registrar visita sin QR]
    GUARDIA --> A5

    RES --> R1[Generar pase para su visita]
    RES --> R2[Aprobar o rechazar visita sin QR]
```

### 3. Modelo de datos

```mermaid
erDiagram
    DEPARTAMENTO ||--o{ RESIDENTE : tiene
    RESIDENTE ||--o{ VISITA : recibe
    RESIDENTE ||--o{ PASE_QR : "es titular de"
    TRABAJADOR ||--o{ PASE_QR : "es titular de"
    VISITA ||--o{ PASE_QR : "es titular de"
    PASE_QR ||--o{ REGISTRO_ACCESO : genera
    VISITA ||--o{ SOLICITUD_VISITA : "llega sin QR"
    RESIDENTE ||--o{ SOLICITUD_VISITA : resuelve
    SOLICITUD_VISITA |o--o| PASE_QR : "al aprobar"
    DURACION_VISITA ||--o{ SOLICITUD_VISITA : "tipo de estancia"

    DEPARTAMENTO { long id string numero string torre int capacidad }
    DURACION_VISITA { long id string nombre int horas bool entradasIlimitadas }
    RESIDENTE { long id string nombre string correo }
    TRABAJADOR { long id string nombre string puesto time horaInicio time horaFin }
    VISITA { long id string nombre string correo enum tipo string fotoUrl }
    PASE_QR { long id string codigo enum tipo datetime vigenteDesde datetime vigenteHasta int usosMaximos int usosActuales string diasPermitidos bool activo }
    REGISTRO_ACCESO { long id string codigoLeido enum movimiento enum resultado string motivo datetime fechaHora }
    SOLICITUD_VISITA { long id string motivo enum estado datetime creadaEn datetime resueltaEn }
```

## Cómo correrlo

### Opción 1: todo con Docker (recomendada)

Solo necesitas Docker Desktop abierto.

```cmd
docker compose up --build
```

Esto levanta Postgres, el API y **Mailpit** (buzón de correo de prueba). Con la base vacía se cargan datos de ejemplo:
6 departamentos, 5 residentes, 3 trabajadores con sus pases, los 3 tipos de estancia y una visita con su pase.

- Panel web: http://localhost:8080/panel
- Correos que manda el sistema: http://localhost:8025
- Fotos subidas: carpeta `imagenes/` del proyecto
- Swagger: http://localhost:8080/swagger-ui.html
- Salud del servidor: http://localhost:8080/actuator/health

Para apagarlo: `docker compose down` (con `-v` también se borra la base).

### Opción 2: Maven + Postgres en Docker

```cmd
docker compose up -d db
mvn spring-boot:run
```

### Opción 3: con la base de Neon

Copia `src/main/resources/local.properties.example` como `local.properties` y pon la URL, usuario y contraseña de Neon. Ese archivo no se sube a GitHub.

### Variables de entorno

| Variable | Para qué | Valor por defecto |
|---|---|---|
| `DB_URL` | URL JDBC de Postgres | `jdbc:postgresql://localhost:5432/condominios` |
| `DB_USER` | Usuario | `postgres` |
| `DB_PASSWORD` | Contraseña | `postgres` |
| `PORT` | Puerto del API | `8080` |
| `DATOS_SEMILLA` | Cargar datos de ejemplo | `true` |
| `CARPETA_IMAGENES` | Carpeta donde se guardan las fotos | `imagenes` |
| `CORREO_ACTIVO` | Mandar correos (si es `false` solo se escriben en el log) | `false` |
| `MAIL_HOST`, `MAIL_PORT` | Servidor de correo | `localhost`, `1025` |
| `MAIL_USER`, `MAIL_PASSWORD`, `MAIL_AUTH`, `MAIL_TLS` | Para un correo real (por ejemplo Gmail) | vacíos |
| `URL_PANEL` | Dirección del panel que va en los correos | `http://localhost:8080` |

Para mandar correos reales con Gmail: `MAIL_HOST=smtp.gmail.com`, `MAIL_PORT=587`, `MAIL_AUTH=true`, `MAIL_TLS=true`,
`MAIL_USER=tu correo` y `MAIL_PASSWORD=` una *contraseña de aplicación* de Google.

### Escanear con el celular

La cámara del navegador solo funciona en `https` o en `localhost`. En la compu basta con `http://localhost:8080/panel/escanear`.
En el celular se usa la versión de Railway (ya trae https). Para probar en la red local sin https, en Chrome del celular
se puede abrir `chrome://flags`, buscar **Insecure origins treated as secure** y agregar `http://IP-DE-LA-COMPU:8080`.

## Despliegue en Railway

Está desplegado en Railway (links arriba). El proyecto tiene tres servicios: el **API** (desde este repositorio,
con el mismo `Dockerfile`), **Postgres** y **mailpit** (imagen `axllent/mailpit`).

Pasos para desplegarlo:

1. Entra a [railway.com](https://railway.com) con tu cuenta de GitHub.
2. **New Project → GitHub Repository** y elige este repositorio. Railway detecta el `Dockerfile` solo.
3. En el mismo proyecto: **Add → Database → PostgreSQL**.
4. **Add → Docker Image → `axllent/mailpit`**, con estas variables:
   ```
   MP_SMTP_BIND_ADDR=[::]:1025
   MP_UI_BIND_ADDR=[::]:8025
   PORT=8025
   ```
5. En el servicio del API, pestaña **Variables**:
   ```
   DB_URL=jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}
   DB_USER=${{Postgres.PGUSER}}
   DB_PASSWORD=${{Postgres.PGPASSWORD}}
   CORREO_ACTIVO=true
   MAIL_HOST=${{mailpit.RAILWAY_PRIVATE_DOMAIN}}
   MAIL_PORT=1025
   CARPETA_IMAGENES=/app/imagenes
   URL_PANEL=https://${{RAILWAY_PUBLIC_DOMAIN}}
   PORT=8080
   ```
6. **Settings → Networking → Generate Domain** en el API (puerto 8080) y en mailpit (puerto 8025).
7. Revisar que responda: `https://TU-APP.up.railway.app/actuator/health`.

Las contraseñas no están en el código: el API las toma de las variables que apuntan a los otros servicios.
Cada `git push` a `main` vuelve a desplegar.

## Endpoints

Todos empiezan con `/api/v1`. La lista completa con ejemplos está en Swagger.

| Método | Ruta | Descripción |
|---|---|---|
| POST / GET | `/departamentos` | Alta y listado |
| POST / GET | `/residentes` | Alta y listado (`GET /residentes/{id}`) |
| POST / GET | `/trabajadores` | Alta y listado |
| POST | `/pases/residente/{id}` | Pase permanente de residente |
| POST | `/pases/trabajador/{id}` | Pase permanente de trabajador |
| POST | `/pases/visita` | Pase temporal de visita |
| GET | `/pases`, `/pases/{id}` | Lista y detalle de pases |
| GET | `/pases/{id}/qr` | Imagen PNG del QR |
| PUT | `/pases/{id}/desactivar` | Desactiva un pase |
| POST | `/accesos/validar` | Escanea un QR (`{"codigo": "..."}`) |
| POST | `/accesos/validar-imagen` | Escanea la foto del QR (form-data, campo `imagen`) |
| GET | `/accesos` | Bitácora de accesos |
| POST | `/accesos/visita-sin-qr` | Guardia registra visita sin QR |
| GET | `/solicitudes?estado=PENDIENTE` | Solicitudes de visitas |
| POST | `/archivos/fotos` | Sube la foto de una visita (form-data, campo `foto`) |
| GET | `/reportes/bitacora.pdf` | Bitácora en PDF |
| GET | `/reportes/bitacora.xlsx` | Bitácora en Excel |
| PUT | `/solicitudes/{id}/resolver` | Residente aprueba o rechaza (`{"aprobada": true, "duracionId": 2}`) |
| GET | `/catalogos/duraciones` | Tipos de estancia (catálogo) |

## Pruebas

Están en la carpeta `pruebas/`. Los reportes HTML se guardan en `pruebas/reportes/`.

### Postman

La colección `pruebas/postman/condominios.postman_collection.json` tiene 44 peticiones en 7 carpetas
(salud, registro, pases, accesos, visita sin QR, errores, y fotos y reportes), cada una con sus tests.
Se corre completa en orden porque cada petición guarda datos para la siguiente.

- En Postman: **Import** la colección y el entorno `local`, luego **Run collection**.
- Con newman (reporte HTML):
  ```cmd
  cd pruebas
  npm install
  npm run postman
  ```
- Contra la versión en línea: entorno `railway` en Postman, o `npm run postman:railway`.

### K6 (carga)

Simula hasta 50 guardias escaneando QR al mismo tiempo durante 80 segundos.

```cmd
winget install k6
cd pruebas
k6 run k6/carga.js
k6 run -e BASE_URL=https://proyecto-avance-1-production.up.railway.app k6/carga.js
```

Las dos pruebas crean datos de prueba (departamentos, residentes y accesos) en la base contra la que se corren.

## Estructura

```
src/main/java/com/condominios/acceso
├── config       # datos de ejemplo, CORS y Swagger
├── controller   # endpoints REST (/api/v1)
├── web          # pantallas del panel (@Controller + plantillas)
├── service      # reglas de negocio (validación del QR, solicitudes, ZXing)
├── repository   # acceso a datos (Spring Data JPA)
├── entity       # entidades y enums
├── dto          # objetos de entrada y salida
└── exception    # errores y manejador global
pruebas/
├── postman      # colección y entornos
├── k6           # prueba de carga
└── reportes     # reportes HTML generados
```

## Siguiente fase

- Inicio de sesión con JWT y roles: el residente solo ve lo suyo, el guardia solo la caseta y la administración todo.
- Vista del residente para aprobar sus visitas desde el celular.
- Avisos por WhatsApp además del correo.
- Reportes por fecha o por persona.
