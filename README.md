# InkFlow

Sistema de gestión para un estudio de tatuajes. Proyecto semestral de Fundamentos de Ingeniería de Software (FISO), USACH, segundo semestre 2026, vespertino.

## Integrantes

- Simón Farías
- Franklin Miranda

## Contenido del repositorio

| Carpeta | Qué hay |
|---|---|
| `docs/` | Documento técnico (L1 + ERS del L2), L1, LAB3 y la entrevista con el tatuador |
| `LAB4/` | Arquitectura, diagrama de clases refinado y wireframes (fuentes en `LAB4/fuentes`) |
| `docs/LAB5/` | Esbozo del plan de pruebas (también en .docx), trazabilidad diseño → implementación del prototipo y presentación del video |
| `docs/LAB6/` | **Documento técnico final** (`InkFlow_Documento_Tecnico_Final.docx` y `.pdf`), que integra L1 a L6; plan de pruebas con su evidencia de ejecución (`plan-de-pruebas.md`, `evidencia/`), pauta para celulares reales, y presentación del LAB6 con su pauta para exponer. Las fuentes del documento están en `docs/LAB6/fuentes/` |
| `docs/LAB7/` | Presentación final del proyecto (`InkFlow_L7_presentacion_final.pptx`) y pauta para exponerla. Se generan con `deck7.py` y `pauta7.py`, en `docs/LAB6/fuentes/` |
| `src/` | Código del prototipo (desde el LAB5) y pruebas (desde el LAB6, también de sistema) |

## Prototipo (LAB5)

El prototipo implementa el flujo principal del estudio, de la cotización a la sesión reservada, con los cuatro roles:

| RF | Qué hace el prototipo | CU |
|---|---|---|
| RF01 | El cliente pide una cotización con idea, zona, tamaño, tatuador y hasta 5 referencias | CU01 |
| RF02 | El tatuador responde con precio cerrado o por sesión, sesiones, duración y abono | CU02 |
| RF15 | El cliente acepta o rechaza la cotización (con confirmación) | CU15 |
| RF06 | El tatuador publica y elimina sus horas libres ("Mi horario") | CU06 |
| RF07 | El cliente elige una hora donde cabe su sesión, acepta las condiciones y, sin abono vigente, sube el comprobante: la hora queda prerreservada | CU07, CU16, CU18 |
| RF03 | Recepción o el tatuador asignado validan o rechazan comprobantes, registran abonos recibidos por otro medio y ven el saldo | CU03 |
| RF08 | Cancelar, reagendar y registrar inasistencia, con el aviso de RN06 antes de confirmar | CU08 |
| RF13 | Lista de trabajos con búsqueda y filtro, ficha según el rol y cuestionario de salud protegido y auditado | CU13 |

Quedan fuera del prototipo (próximas etapas): RF04 y RF05 (versiones del diseño), RF09 (consentimiento en línea), RF10 (registro de sesiones y cierre), RF11 (agenda del estudio), RF12 (configuración de la política, que hoy viene fija en los datos iniciales) y RF14 (registro de clientes; se usan cuentas precargadas).

Las decisiones tomadas, la correspondencia con el diseño del LAB4 y lo que falta están en [`docs/LAB5/trazabilidad.md`](docs/LAB5/trazabilidad.md). El esbozo del plan de pruebas está en [`docs/LAB5/plan-de-pruebas.md`](docs/LAB5/plan-de-pruebas.md).

## Cómo ejecutarlo

Requisitos: JDK 17 o superior. No hace falta instalar Maven: el repositorio trae el wrapper.

```bash
./mvnw spring-boot:run          # Linux / macOS / Git Bash
mvnw.cmd spring-boot:run        # Windows (cmd o PowerShell)
```

Luego abrir <http://localhost:8080>. Para usar otro puerto: variable de entorno `PORT`.

Por defecto usa una base H2 en memoria que se crea y se llena con datos de demostración cada vez que parte la aplicación (los cambios se pierden al detenerla). Los archivos subidos se guardan en `datos/archivos/` (ignorada por git).

### Con PostgreSQL (RNF06)

```bash
export INKFLOW_DB_URL=jdbc:postgresql://localhost:5432/inkflow
export INKFLOW_DB_USER=inkflow
export INKFLOW_DB_PASSWORD=...
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```

El perfil `postgres` crea las tablas (`ddl-auto=update`) y no carga datos de demostración. Las pruebas de unidad e integración pasan contra PostgreSQL 16 (ver más abajo).

### Pruebas

```bash
./mvnw test                                                          # todo, incluidas las de sistema con navegador
./mvnw test -DexcludedGroups=sistema                                 # sin las de sistema, más rápido
./mvnw test -Dinkflow.pruebas.bd=postgres -DexcludedGroups=sistema   # contra PostgreSQL 16 embebido
```

175 pruebas JUnit 5 en tres niveles: unidad (dominio), integración (servicios con Spring, concurrencia, pantallas con MockMvc y esquema en PostgreSQL) y sistema (Playwright con Chromium a 360 px: flujos entre roles, seguridad, uso en celular y tiempos con 4G). La primera vez se descargan Chromium y el binario de PostgreSQL; no hace falta instalar nada. Todas usan un reloj fijo (lunes 7 de diciembre de 2026, 10:00) para que los plazos de 48 horas no dependan del día en que se corren. El plan, los resultados y los defectos encontrados están en [`docs/LAB6/plan-de-pruebas.md`](docs/LAB6/plan-de-pruebas.md).

## Cuentas de demostración

Todas con la contraseña `inkflow123`. La pantalla de ingreso también las lista.

| Cuenta | Rol | Qué probar |
|---|---|---|
| `camila@inkflow.cl` | Cliente | Manga japonesa: reservar la primera sesión y subir el comprobante. Mandala: hora prerreservada esperando validación. Pedir una cotización nueva |
| `diego@inkflow.cl` | Cliente | Rosa: sesión de mañana (menos de 48 h: cancelar avisa que pierde el abono). Lettering: aceptar o rechazar la cotización |
| `juanpablo@alterego.cl` | Tatuador | Responder la solicitud de la golondrina, "Mi horario", ver el cuestionario de salud de Diego |
| `valentina@alterego.cl` | Tatuadora | Validar el comprobante del mandala (es su trabajo) |
| `recepcion@alterego.cl` | Recepción | Validar o rechazar comprobantes, registrar un abono recibido por otro medio; no ve cuestionarios de salud |
| `dueno@alterego.cl` | Dueño | Ver todas las fichas y los cuestionarios de salud |

Las horas libres de demostración se generan para las próximas tres semanas a partir del día en que se inicia la aplicación (Juan Pablo: martes, jueves y sábado; Valentina: lunes, miércoles y viernes).

## Estructura del código

Capas del LAB4 (cliente-servidor por capas, Spring Boot), en el paquete `cl.usach.inkflow`:

| Paquete | Capa | Contenido |
|---|---|---|
| `presentacion` | Presentación (MVC) | Controladores web, `UsuarioActual`, formato de fechas y montos (`Formato`), siguiente paso de la ficha (`Guia`), manejo de errores (`ModeloComun`). Vistas Thymeleaf en `src/main/resources/templates` |
| `servicio` | Servicios (fachada) | Un servicio por caso de uso: transacción y permisos (`ReglasDeAcceso`), auditoría (`ServicioAuditoria`) y validación de archivos |
| `dominio` | Dominio | Entidades JPA con las reglas de negocio (RN02 a RN06, RN11) y sus excepciones |
| `persistencia` | Persistencia | Repositorios Spring Data y almacenamiento de archivos fuera de la carpeta pública (`AlmacenArchivos`) |
| `config` | Configuración | Seguridad (Spring Security, BCrypt), reloj y datos iniciales |

Regla de dependencias: presentación → servicio → dominio y persistencia. Los controladores no usan repositorios ni reglas del dominio directamente (cambio 1 del LAB4).

## Tecnología

Java 17, Spring Boot 4.2 (Web MVC, Data JPA, Security, Validation), Thymeleaf, H2 para desarrollo y PostgreSQL para el despliegue, JUnit 5 y AssertJ.
