# Pauta de prueba en celulares reales (CP-MAN-02 y CP-MAN-03)

InkFlow · LAB6 · Plan de pruebas, sección 6.4

**Para qué.** Las pruebas automáticas usan un navegador que imita un celular de 360 px. Esta pauta revisa lo que solo se ve en un teléfono real: el teclado, el selector de archivos y la cámara, el zoom automático y el tamaño real de los botones.

**Quién y dónde.** Una persona por dispositivo, de unos 15 minutos cada una:

- **CP-MAN-02:** un Android con Chrome.
- **CP-MAN-03:** un iPhone con Safari.

## Antes de empezar

1. **Levantar la aplicación en el computador**, desde la carpeta `inkflow`:

   ```
   ./mvnw spring-boot:run
   ```

2. **Conectar los dos equipos a la misma red wifi.**
3. **Buscar la IP del computador.**
   - **Windows:** en PowerShell, ejecutar `ipconfig` y mirar "Dirección IPv4" del adaptador wifi, por ejemplo `192.168.1.20`.
   - **Mac:** Ajustes del sistema → Wi-Fi → Detalles.
4. **Abrir la aplicación en el celular**, en `http://<IP>:8080`. Si no carga, Windows probablemente está bloqueando la conexión: hay que permitir Java en el firewall para redes privadas.
5. **Tener a mano en el celular un comprobante**, una captura de pantalla de una transferencia o cualquier foto.

Todas las cuentas usan la contraseña `inkflow123`. Cada vez que se levanta la aplicación, los datos de demostración vuelven a su estado inicial.

## Pasos

Marca ✓ si funciona como se espera y ✗ si no. En el caso ✗, anota lo que pasó.

| N.º | Cuenta | Paso | Qué debe pasar | ✓ / ✗ | Observaciones |
|---|---|---|---|---|---|
| 1 | — | Abrir el inicio de sesión y tocar el campo de correo | Aparece el teclado de correo (con @). La pantalla no se agranda sola al tocar el campo | | |
| 2 | camila@inkflow.cl | Ingresar | Se ve "Mis trabajos" sin tener que deslizar hacia los lados | | |
| 3 | Camila | Cotizar: escribir la idea, elegir tatuador y zona, poner el tamaño 12 y adjuntar una foto de la galería **o de la cámara** | El campo tamaño abre el teclado numérico. Se puede elegir la foto. Al enviar: "Tu solicitud quedó enviada" | | |
| 4 | Camila | Abrir el manga, tocar "Reservar sesión", elegir una hora y marcar "Leí y acepto" | Las horas y la casilla se tocan al primer intento, sin errar | | |
| 5 | Camila | Continuar, subir la captura del comprobante y confirmar | "Tu hora quedó prerreservada" | | |
| 6 | Camila | Salir | Vuelve al inicio de sesión | | |
| 7 | recepcion@alterego.cl | Abrir "Abonos" y validar el abono del manga | Validar toma **2 toques**: abrir "Abonos" y "Validar abono". El comprobante se ve completo | | |
| 8 | Recepción | En el mandala, tocar "No llegó o no coincide", escribir un motivo y rechazar | "La hora prerreservada quedó libre" | | |
| 9 | Recepción | Salir e ingresar como juanpablo@alterego.cl | — | | |
| 10 | Juan Pablo | Abrir "Solicitudes", luego la golondrina, y responder: precio cerrado, valor 80000, 1 sesión de 2 horas | El teclado es numérico. Se envía al primer intento: "Cotización enviada" | | |
| 11 | Juan Pablo | En "Mi horario", agregar una hora con los selectores de fecha y hora del celular | Los selectores nativos funcionan. "Hora agregada" | | |
| 12 | Juan Pablo | Salir e ingresar como diego@alterego.cl → abrir la rosa → "Cancelar sesión" | Antes de confirmar se lee cuántas horas faltan y que se pierde el abono | | |
| 13 | Todas | Girar el teléfono en algún paso | La pantalla se acomoda sin cortarse | | |

## Resultado

**Dispositivo:**

| Dato | Valor |
|---|---|
| Modelo | |
| Sistema | |
| Navegador | |
| Ancho de pantalla | |

**Ejecución:**

| Dato | Valor |
|---|---|
| Ejecutado por | |
| Fecha | |
| Resultado | Pasa / Pasa con observaciones / Falla |

Si algo falla, regístralo en el plan de pruebas (sección 8) como DEF-04, DEF-05, etc. Usa el mismo formato: síntoma, causa, corrección y nueva ejecución. Luego completa la tabla de la sección 6.4 del plan.
