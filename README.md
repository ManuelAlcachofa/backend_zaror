# Zaror — Microservicio de finanzas

Servicio REST en **Spring Boot** que guarda los ingresos y gastos de la **Junta de Vecinos Población Zaror**.
Lo consume la app Android del proyecto (repositorio `Zaror`) mediante Retrofit.

Proyecto de la asignatura **DSY1105 – Desarrollo de Aplicaciones Móviles** (DUOC UC). Datos **ficticios**.

## Tecnologías

Java 17 · Spring Boot 3.5 · Spring Web · Spring Data JPA · Bean Validation · H2 (base en archivo) · JUnit y MockMvc.

## Cómo ejecutarlo

Requisitos: JDK 17 o superior.

- **VS Code / IDE:** abrir esta carpeta y ejecutar la clase `FinanzasApplication`.
- **Maven:** `mvn spring-boot:run`

El servicio queda en `http://localhost:8080`. La primera vez carga 3 movimientos de ejemplo.
Los datos se guardan en la carpeta `data/` (ignorada por git), por lo que se conservan al reiniciar.
Para empezar de cero, detener el servicio y borrar esa carpeta.

Consola de la base (opcional): `http://localhost:8080/h2-console` con la URL `jdbc:h2:file:./data/zaror`, usuario `sa` y sin clave.

## Pruebas

`mvn test` ejecuta 11 pruebas de la API con una base en memoria: creación, listado ordenado, validaciones (400), no encontrado (404), actualización, eliminación y resumen.

## API

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/movimientos` | Lista, del más reciente al más antiguo |
| GET | `/api/movimientos/{id}` | Un movimiento (404 si no existe) |
| POST | `/api/movimientos` | Crea uno (201) |
| PUT | `/api/movimientos/{id}` | Reemplaza los datos de uno |
| DELETE | `/api/movimientos/{id}` | Elimina (204) |
| GET | `/api/resumen` | `{ingresos, gastos, saldo}` |

Ejemplo de cuerpo para POST y PUT:

```json
{ "tipo": "GASTO", "concepto": "Cuenta de luz", "monto": 18500, "fecha": "2026-11-03" }
```

Reglas: `tipo` es `INGRESO` o `GASTO`; `concepto` no puede ir vacío; `monto` debe ser mayor a 0; `fecha` con formato `AAAA-MM-DD`.
Los errores responden con `{"error": "mensaje"}`.

Probar desde PowerShell:

```powershell
curl.exe http://localhost:8080/api/movimientos
curl.exe -X POST http://localhost:8080/api/movimientos -H "Content-Type: application/json" -d "{\"tipo\":\"GASTO\",\"concepto\":\"Prueba\",\"monto\":5000,\"fecha\":\"2026-12-04\"}"
```

## Estructura

```
controller/   Recibe las peticiones HTTP y maneja los errores
service/      Reglas de negocio (validación, resumen)
repository/   Acceso a la base con Spring Data JPA
model/        Entidad Movimiento, enum TipoMovimiento y Resumen
config/       Carga de datos de ejemplo
```

## Conexión con la app

En la app (perfil Tesorería, pantalla Finanzas) el botón **Sincronizar con servidor** envía los movimientos que solo tiene el
teléfono y trae los que solo tiene el servicio. La dirección se configura con el botón **Servidor**:

- Emulador de Android: `10.0.2.2:8080`
- Celular físico: la IP del PC en la misma red wifi (por ejemplo `192.168.1.5:8080`); el firewall debe permitir el puerto 8080.

## Limitaciones

- Sin autenticación: es una demo académica y no debe exponerse a internet.
- La app solo sincroniza movimientos nuevos; las ediciones y eliminaciones hechas en la app no se reflejan aquí.
- Las fotos de comprobantes no se envían al servicio.
