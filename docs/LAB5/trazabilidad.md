# LAB5 · Trazabilidad diseño → implementación y decisiones del prototipo

InkFlow · FISO 2-2026 · Simón Farías, Franklin Miranda

Este documento sirve para que otro equipo pueda continuar el desarrollo. Indica dónde quedó implementado cada elemento del diseño (LAB2 a LAB4), qué decisiones se tomaron al programar y qué falta.

## 1. Alcance implementado

| RF | Requerimientos del sistema cubiertos | CU | Pantallas | Servicio |
|---|---|---|---|---|
| RF01 Solicitar cotización | RF01.1, RF01.2, RF01.3 | CU01 | `cotizaciones/nueva` | `ServicioCotizacion.solicitar` |
| RF02 Responder cotización | RF02.1, RF02.2, RF02.3 | CU02 | `cotizaciones/solicitudes`, `cotizaciones/responder` | `ServicioCotizacion.responder` |
| RF15 Aceptar o rechazar | RF15.1, RF15.2, RF15.3 | CU15 | `trabajos/ficha`, `cotizaciones/rechazar` | `ServicioCotizacion.aceptar` / `rechazar` |
| RF06 Disponibilidad | RF06.1, RF06.2, RF06.3 | CU06 | `disponibilidad/semana` | `ServicioDisponibilidad` |
| RF07 Reservar sesión | RF07.1 a RF07.5 | CU07, CU16, CU18 | `reservas/elegir`, `reservas/confirmar` | `ServicioReserva.reservar` |
| RF03 Validar abono | RF03.1 a RF03.5 | CU03 | `abonos/pendientes`, `abonos/registrar` | `ServicioAbono` |
| RF08 Cancelar o reagendar | RF08.1 a RF08.4 | CU08, CU16 | `reservas/cancelar`, `reservas/reagendar` | `ServicioReserva.cancelar` / `reagendar` / `marcarInasistencia` |
| RF13 Ficha del trabajo | RF13.1 a RF13.5 (parcial, ver §5) | CU13 | `trabajos/lista`, `trabajos/ficha`, `trabajos/cuestionario` | `ServicioTrabajo` |

Reglas de negocio implementadas: RN01, RN02, RN03, RN04, RN05, RN06, RN09 (en `Cliente.esMayorDeEdad`, para cuando se implemente RF14) y RN11. Requerimientos no funcionales: RNF01, RNF02, RNF03, RNF04, RNF06 y RNF07 (detalle en §3).

## 2. Clases del LAB4 → código

Todas las rutas son relativas a `src/main/java/cl/usach/inkflow/`.

| Clase del diagrama refinado (LAB4) | Archivo | Notas |
|---|---|---|
| ControladorReserva (cambio 1) | `presentacion/ControladorReserva.java` | Solo traduce la solicitud web; no usa repositorios ni crea sesiones |
| ServicioReserva (cambio 1) | `servicio/ServicioReserva.java` | `reservar()` es `@Transactional` y obtiene el bloque con `BloqueRepositorio.buscarPorIdParaActualizar()` |
| Consentimiento y CuestionarioSalud (cambio 2) | `dominio/Consentimiento.java`, `dominio/CuestionarioSalud.java` | Composición; `CuestionarioSalud.puedeVerlo()` decide el acceso (RNF01) |
| RegistroAcceso y ServicioAuditoria (cambio 3) | `dominio/RegistroAcceso.java`, `servicio/ServicioAuditoria.java` | `ServicioTrabajo.cuestionarioPara()` registra cada acceso |
| Bloque sin atributo estado (cambio 4) | `dominio/Bloque.java` | `estaLibre()` se calcula desde las sesiones vigentes; índice único `Sesion.bloqueVigente` (RN03, RNF02) |
| Usuario, Cliente, Personal | `dominio/Usuario.java`, `Cliente.java`, `Personal.java` | Herencia en una sola tabla; `Personal.tieneRol()`; contraseña con BCrypt (`hashClave`) |
| Trabajo | `dominio/Trabajo.java` | Experto: `saldoPendiente()`, `tieneAbonoVigente()`. Creador: `reservarSesion()`, `registrarAbonoPendiente()` |
| Sesion, Abono | `dominio/Sesion.java`, `dominio/Abono.java` | Las transiciones de estado son métodos del dominio |
| Cotizacion, Estudio, PoliticaEstudio | `dominio/Cotizacion.java`, `Estudio.java`, `PoliticaEstudio.java` | `PoliticaEstudio.conservaAbono()` y `permiteReagendar()` implementan RN06 |
| TrabajoRepositorio, BloqueRepositorio, RegistroAccesoRepositorio | `persistencia/*Repositorio.java` | Interfaces Spring Data (patrón Repositorio) |
| AlmacenArchivos | `persistencia/AlmacenArchivos.java`, `AlmacenArchivosLocal.java` | Archivos fuera de la carpeta pública, con nombres aleatorios (RNF07) |

Diferencias con el diagrama del LAB4, decididas al programar:

1. **`Trabajo.reservarSesion(b, aceptacion)`** recibe la fecha de aceptación de las condiciones en vez del estado de la sesión. Así el propio `Trabajo` decide si queda confirmada o prerreservada según tenga abono vigente (RN02). Es la regla del Experto en información: el servicio ya no puede equivocarse de estado.
2. **`Personal.bloquesLibres(duracion)` pasó a `ServicioReserva.bloquesDisponibles()`** con una consulta de `BloqueRepositorio` por tatuador y semana. Recorrer todos los bloques del tatuador en memoria no escala, y el LAB4 ya pedía consultas por tatuador y semana para RNF05.
3. **Clases de apoyo nuevas**:
   - `ServicioCotizacion`, `ServicioAbono`, `ServicioDisponibilidad` y `ServicioEstudio` siguen el mismo patrón de fachada, con un servicio por caso de uso.
   - `ReglasDeAcceso` reúne los permisos que antes iban a repetirse en cada servicio (RNF04).
   - `ValidadorArchivos` revisa el formato y el tamaño de los archivos.
   - `Guia` y `Formato` sirven a las vistas.
4. **`Consentimiento.descargarPdf()` no se implementó** porque RF09 y RNF08 quedan para después. El prototipo sí guarda el consentimiento y el cuestionario de los datos de demostración, para poder probar RF13.5.

## 3. Requerimientos no funcionales en el código

| RNF | Cómo quedó | Dónde se prueba |
|---|---|---|
| RNF01 Privacidad del cuestionario | Solo lo abren el tatuador asignado y el dueño. Cada acceso guarda un `RegistroAcceso` con usuario, recurso, fecha y hora | `ServicioTrabajoTest`, `PantallasTest` |
| RNF02 Una sola reserva por bloque | Bloqueo pesimista del bloque en la transacción, más un índice único `bloque_vigente` en `sesion`. Si el índice salta, se traduce a "Esa hora ya no está disponible" | `ConcurrenciaReservaTest` (dos hilos, repetida 5 veces) |
| RNF03 Uso desde el celular | Diseño *mobile first* desde 360 px, sin desplazamiento horizontal. Validar un abono toma 2 pasos (Abonos → Validar) y registrar uno, 3 (ficha → Registrar abono → Guardar) | Revisión manual a 360 px (ver plan de pruebas) |
| RNF04 Acceso por rol | Spring Security con formulario de ingreso y BCrypt. Las rutas se filtran por rol en `config/Seguridad.java` y cada servicio revisa además que el trabajo sea del usuario (`ReglasDeAcceso`) | `PantallasTest.cadaRolQuedaFueraDeLoQueNoLeCorresponde`, pruebas "otro cliente / otro tatuador" de cada servicio |
| RNF06 Tecnología | Java 17, Spring Boot, Thymeleaf; perfil `postgres` para PostgreSQL | Revisión del repositorio |
| RNF07 Imágenes del cliente | Los archivos solo se sirven por `/trabajos/{id}/archivos/{nombre}`, después de revisar permisos y que el archivo sea de ese trabajo. Se envían con `Cache-Control: no-store` | `ServicioTrabajoTest.elClienteNoVeArchivosDeOtroTrabajo` |

## 4. Interfaz: wireframes del LAB4 → pantallas

| Wireframe | Plantilla | Coincidencias y diferencias |
|---|---|---|
| A. Mi trabajo | `trabajos/ficha.html` | Línea de estados (RN11), aviso "Siguiente paso", cotización, abono y saldo, diseño aprobado y "Reservar sesión", como en el wireframe. Agrega la lista de sesiones con "Reagendar" y "Cancelar sesión". El personal ve además el contacto del cliente y las acciones de su rol |
| B. Elegir hora | `reservas/elegir.html` | Horas agrupadas por día con su duración y avance por semana (CU16). Las condiciones vienen de la política del estudio y "Continuar" se activa solo al aceptarlas |
| C. Subir comprobante | `reservas/confirmar.html` | Tu hora, monto y datos para transferir con "Copiar datos", subida de la foto o el PDF con los formatos permitidos, aviso de prerreserva, "Confirmar reserva" y "Volver y elegir otra hora". Si ya hay un abono vigente no se pide comprobante (RF07.2) |
| D. Cancelar sesión | `reservas/cancelar.html` | Cuántas horas faltan y qué pasa con el abono, con "Mantener mi sesión" como opción destacada y "Cancelar de todos modos" en rojo. Se calcula para los tres casos: se pierde, se conserva o es una prerreserva |

Los tres principios del LAB4 se aplicaron en todas las pantallas, no solo en las del flujo de reserva. Cada plantilla indica en un comentario qué principio y qué CU implementa.

- **Familiaridad.** Se usan las palabras del estudio: "hora", "abono", "reagendar" y el nombre corto del tatuador. "Bloque" no aparece en ningún texto visible, mensajes de error incluidos. Los montos se escriben en pesos chilenos ($40.000) y las fechas en castellano.
- **Guía al usuario.** Cada ficha calcula su "Siguiente paso" según el rol y el estado (`presentacion/Guia.java`). Los formularios avisan los límites antes de enviar, por ejemplo "de 1 a 100 cm" o "JPG, PNG o PDF, de hasta 10 MB", y las listas vacías explican qué hacer.
- **Recuperabilidad.**
  - Todas las pantallas tienen "Volver".
  - Rechazar una cotización y cancelar una sesión piden confirmación.
  - Si un formulario tiene un error, vuelve con los datos ya escritos y el mensaje arriba.
  - Si alguien toma la hora mientras el cliente reserva, el cliente vuelve a la lista de horas con el aviso (CU07 6a).
  - Los errores 403 y 404 muestran una página propia con salidas, en vez de la página de error de Spring.

Otras decisiones de usabilidad:

- **Menú inferior según el rol.** Cada rol ve solo sus opciones (RNF04):
  - Cliente: Mis trabajos y Cotizar.
  - Tatuador: Trabajos, Solicitudes, Mi horario y Abonos.
  - Recepción: Trabajos y Abonos.

  El wireframe tenía "Agenda" y "Perfil", que dependen de RF11 y RF14 y no entran en el prototipo.
- **Una prerreserva a la vez.** Mientras un trabajo tiene una hora prerreservada, la ficha no ofrece "Reservar sesión" y el dominio rechaza una segunda prerreserva. Así una hora no queda tomada mientras el cliente aparta otras.
- **Accesibilidad básica.**
  - Las etiquetas están asociadas a sus campos y las alertas usan `role="alert"`.
  - Los botones de eliminar tienen texto para lectores de pantalla.
  - Los botones principales y el menú miden al menos 48 px de alto, para tocarlos con el dedo.
  - El contraste es alto: tinta #1c1c1c y acento #c62828.

## 5. Decisiones de reglas tomadas al implementar

Estas decisiones no estaban cerradas en el ERS. Conviene validarlas con el estudio en el LAB6.

| Tema | Decisión | Dónde |
|---|---|---|
| Cancelación por el estudio | Si la sesión la cancela o reagenda el estudio (casilla visible solo para el personal), el cliente conserva el abono y no se gasta su reagendamiento | `ServicioReserva.cancelar/reagendar(…, porElEstudio)` |
| Cancelar con 48 h o más | El abono se conserva para una próxima hora | `PoliticaEstudio.conservaAbono` |
| Plazo exacto | 48 h justas conservan el abono; 47 h 59 min no | `PoliticaEstudioTest` |
| Reagendar con menos de 48 h | No se permite: la pantalla ofrece mantener o cancelar | `reservas/reagendar.html` |
| Reagendar una prerreserva | Libre, porque todavía no hay abono en juego | `ServicioReserva.reagendar` |
| Una sesión por hora | Una sesión ocupa la hora entera aunque dure menos | `Bloque.estaLibre` |
| Límites de la cotización | Tamaño de 1 a 100 cm, de 1 a 20 sesiones y más de 0 y hasta 10 h por sesión. En precio cerrado, el abono no puede superar el valor | `Trabajo`, `Cotizacion` |
| Archivos | Referencias: JPG o PNG. Comprobantes: JPG, PNG o PDF. Hasta 10 MB cada uno, y el formato se reconoce por el contenido, no por la extensión | `ValidadorArchivos` |
| Fecha del abono registrado | No puede ser futura | `ServicioAbono.registrar` |
| Inasistencia | Solo se marca después de la hora de inicio; el abono se pierde | `ServicioReserva.marcarInasistencia` |
| Política del estudio | Abono mínimo de $20.000, plazo de 48 h y 1 reagendamiento por abono, fijados en los datos iniciales hasta que exista RF12 | `config/DatosIniciales.java` |

Alcance parcial de RF13: la ficha muestra todo lo de RF13.1 salvo el historial con fotos (depende de RF10). RF13.6 (indicaciones de cuidado) y RF13.7 (fotos de cicatrización) quedan para después.

## 6. Cómo continuar (para el LAB6 y siguientes)

1. **Plan de pruebas completo (LAB6).**
   - Partir de `docs/LAB5/plan-de-pruebas.md`.
   - Agregar las pruebas de RNF05 (tiempos con red 4G) y RNF03 en celulares reales.
   - Probar el perfil `postgres` contra un servidor PostgreSQL real.
2. **Siguientes RF, en orden de dependencia:**
   - RF14 (registro, con RN09 ya implementada en `Cliente`).
   - RF09 (consentimiento; las clases ya existen).
   - RF10 y CU17 (sesiones realizadas y cierre; RN08 usa `Trabajo.getConsentimiento()`).
   - RF04 y RF05 (versiones del diseño; la ficha ya tiene el espacio "Diseño aprobado").
   - RF11 (agenda del estudio).
   - RF12 (editar `PoliticaEstudio`).
3. **Cada caso de uso nuevo sigue el mismo patrón:** método en un servicio `@Transactional` que revisa permisos con `ReglasDeAcceso`, regla en la entidad del dominio, controlador que solo traduce, plantilla que comenta su CU y principio, y prueba de servicio con `@PruebaDeIntegracion`.
4. **Al agregar una plantilla,** sumar su URL a `PantallasTest`. Thymeleaf solo falla al dibujar la página, así que esa prueba es la que detecta los errores de las vistas.
