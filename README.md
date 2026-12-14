# Zaror — Microservicio de la Junta de Vecinos

Servicio REST en **Spring Boot** con los usuarios, las reservas de la sede y las finanzas de la
**Junta de Vecinos Población Zaror**. Lo consume la app Android del proyecto (repositorio `Zaror`) mediante Retrofit.

Proyecto de la asignatura **DSY1105 – Desarrollo de Aplicaciones Móviles** (DUOC UC). Datos **ficticios**.

## Tecnologías

Java 17 · Spring Boot 3.5 · Spring Web · Spring Data JPA · Bean Validation · H2 (base en archivo) · JUnit y MockMvc.

## Cómo ejecutarlo

Requisitos: JDK 17 o superior.

- **VS Code / IDE:** abrir esta carpeta completa y ejecutar la clase `FinanzasApplication` (botón *Run* sobre el `main`).
- **Maven:** `mvn spring-boot:run`

El servicio queda en `http://localhost:8080`. La primera vez carga datos de ejemplo (los mismos de la app:
4 usuarios, 2 reservas y 3 movimientos). Los datos se guardan en la carpeta `data/` (ignorada por git) y se conservan
al reiniciar. Para empezar de cero, detener el servicio y borrar esa carpeta.

Consola de la base (opcional): `http://localhost:8080/h2-console` con la URL `jdbc:h2:file:./data/zaror`, usuario `sa` y sin clave.

## Pruebas

`mvn test` ejecuta 53 pruebas de la API (MockMvc, base en memoria): validaciones (400), no encontrado (404),
conflictos de negocio (409), login (200/401), solapes de reservas, regla de la última directiva y resumen financiero.

## API

Los errores responden con `{"error": "mensaje"}`.

### Usuarios

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/usuarios` | Lista de usuarios |
| GET | `/api/usuarios/{id}` | Un usuario (404 si no existe) |
| POST | `/api/usuarios` | Crea uno (201). 409 si el nombre de usuario ya existe |
| PUT | `/api/usuarios/{id}` | Edita nombre, rol y (opcional) clave |
| DELETE | `/api/usuarios/{id}` | Elimina (204). 409 si es la última directiva |
| POST | `/api/login` | Con `{"nombreUsuario","clave"}` devuelve el usuario sin clave (200) o 401 |

```json
{ "nombreUsuario": "vecina1", "clave": "1234", "nombre": "Vecina Demo", "rol": "VECINO" }
```

Reglas: `nombreUsuario` de 4 a 20 caracteres (minúsculas, números, `.`, `_`, `-`) y único; `clave` de al menos 4;
`rol` es `VECINO`, `TESORERIA` o `DIRECTIVA`. No se puede eliminar ni degradar a la última directiva.
Para editar: `{"nombre": "...", "rol": "...", "nuevaClave": null}` (si `nuevaClave` va vacía se conserva la actual).

### Reservas

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/reservas` | Lista, por fecha y hora |
| GET | `/api/reservas/{id}` | Una reserva |
| POST | `/api/reservas` | Crea una (201). 409 si se solapa con un arriendo confirmado |
| PUT | `/api/reservas/{id}` | Edita fecha, horario y motivo; vuelve a `PENDIENTE` |
| PATCH | `/api/reservas/{id}/estado` | Con `{"estado":"CONFIRMADA"}`. 409 si se solapa |
| DELETE | `/api/reservas/{id}` | Elimina (204) |

```json
{ "nombreUsuario": "vecina1", "vecino": "Vecina Demo", "fecha": "2026-12-05",
  "horaInicio": "15:00", "horaFin": "20:00", "motivo": "Cumpleaños", "estado": "PENDIENTE" }
```

Reglas: fecha `AAAA-MM-DD`, horas `HH:mm`, la hora de término debe ser posterior a la de inicio, y nunca dos
arriendos **confirmados** pueden cruzarse el mismo día (terminar a las 20:00 y empezar a las 20:00 no es cruce).
Una reserva rechazada sí puede cruzarse. El solicitante se identifica por su `nombreUsuario`.

### Finanzas

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/movimientos` | Lista, del más reciente al más antiguo |
| GET | `/api/movimientos/{id}` | Un movimiento |
| POST | `/api/movimientos` | Crea uno (201) |
| PUT | `/api/movimientos/{id}` | Reemplaza los datos de uno |
| DELETE | `/api/movimientos/{id}` | Elimina (204) |
| GET | `/api/resumen` | `{ingresos, gastos, saldo}` |

```json
{ "tipo": "GASTO", "concepto": "Cuenta de luz", "monto": 18500, "fecha": "2026-11-03" }
```

Reglas: `tipo` es `INGRESO` o `GASTO`; `concepto` no vacío; `monto` mayor a 0; `fecha` `AAAA-MM-DD`.

Probar desde PowerShell:

```powershell
curl.exe http://localhost:8080/api/reservas
curl.exe -X POST http://localhost:8080/api/login -H "Content-Type: application/json" -d "{\"nombreUsuario\":\"tesorero\",\"clave\":\"1234\"}"
```

## Estructura

```
controller/   Recibe las peticiones HTTP y traduce los errores a respuestas JSON
service/      Reglas de negocio (solapes, última directiva, login, resumen)
repository/   Acceso a la base con Spring Data JPA
model/        Entidades (Usuario, Reserva, Movimiento), enums y cuerpos de petición
config/       Carga de datos de ejemplo
```

## Conexión con la app

En la app, los perfiles Directiva y Tesorería tienen en el Inicio la tarjeta **Servidor** con el botón **Sincronizar**.
Sincroniza en este orden usuarios, reservas y movimientos: envía lo que solo tiene el teléfono y trae lo que solo tiene el servicio.
La dirección se cambia con el botón **Dirección**:

- Emulador de Android: `10.0.2.2:8080`
- Celular físico: la IP del PC en la misma red wifi (por ejemplo `192.168.1.5:8080`); el firewall debe permitir el puerto 8080.

## Limitaciones

- Sin autenticación por token: es una demo académica y no debe exponerse a internet. Las claves se guardan en texto plano
  (en producción irían con hash) y `GET /api/usuarios` las devuelve porque la app las necesita para sincronizar.
- La app solo sincroniza elementos **nuevos**; las ediciones y eliminaciones hechas en la app no se reflejan en el servidor.
- El inicio de sesión de la app sigue siendo local (Room); `/api/login` existe en el servicio pero la app no lo usa todavía.
- Las fotos de comprobantes no se envían al servicio.
