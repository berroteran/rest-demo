# rest-demo

Microservicio de ejemplo con **Spring Boot 2.7.8** y **Java 11**: usuarios (CRUD), expedientes de
empleado y envio de correo, con persistencia en H2 y un manejo de errores catalogado.

## Ejecutar

Requiere JDK 11 (o superior) y Maven.

```powershell
mvn spring-boot:run
```

Sin un servidor SMTP disponible, arranque en modo `log` (el correo se escribe en el log en vez de enviarse):

```powershell
mvn spring-boot:run "-Dspring-boot.run.arguments=--app.mail.mode=log"
```

El proyecto fija la salida a Java 11 en el `pom.xml`, asi que compila igual con un JDK mas nuevo.

| Recurso | URL |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Consola H2 | http://localhost:8080/h2-console |
| Health | http://localhost:8080/actuator/health |

El archivo [requests.http](requests.http) trae peticiones de ejemplo (casos correctos y de error).

## Base de datos

H2 en archivo: `./data/restdemo.mv.db` (se crea sola; las tablas las genera Hibernate).

- JDBC URL: `jdbc:h2:file:./data/restdemo;AUTO_SERVER=TRUE`
- Usuario: `sa` — sin contrasena
- Tablas: `users`, `employee_files`, `email_logs`

Con `AUTO_SERVER=TRUE` se puede abrir la misma base desde DBeaver mientras la aplicacion corre
(en DBeaver use la ruta absoluta del archivo, sin la extension `.mv.db`).

## Endpoints

### Usuarios — `/api/v1/users`

| Metodo | Ruta | Descripcion |
|---|---|---|
| POST | `/api/v1/users` | Crear usuario |
| GET | `/api/v1/users/{id}` | Consultar por id |
| GET | `/api/v1/users?status=&search=&page=&size=` | Listar con filtros y paginacion |
| PUT | `/api/v1/users/{id}` | Actualizar nombre, apellido, correo y telefono |
| PATCH | `/api/v1/users/{id}/status` | Activar / inactivar |
| DELETE | `/api/v1/users/{id}` | Eliminar (no permitido si tiene expediente) |

### Expedientes — `/api/v1/employee-files`

| Metodo | Ruta | Descripcion |
|---|---|---|
| POST | `/api/v1/employee-files` | Crear el expediente de un empleado |
| GET | `/api/v1/employee-files/{id}` | Consultar por id |
| GET | `/api/v1/employee-files/number/{fileNumber}` | Consultar por numero `EXP-AAAA-NNNNNN` |
| GET | `/api/v1/employee-files/user/{userId}` | Consultar el expediente de un usuario |

Reglas: el usuario debe existir y estar `ACTIVE`; un usuario solo puede tener un expediente; el numero
de expediente es unico (si no se envia, se genera).

### Correo — `/api/v1/emails`

| Metodo | Ruta | Descripcion |
|---|---|---|
| POST | `/api/v1/emails/send` | Enviar un correo |
| GET | `/api/v1/emails/{id}` | Consultar un envio |
| GET | `/api/v1/emails?status=&page=&size=` | Bitacora de envios |

Cada intento queda grabado en `email_logs` con estado `SENT` o `FAILED`, aunque el envio falle. La causa
tecnica del fallo se guarda en la columna `error_message` y no se expone por la API.

## Respuesta exitosa

```json
{
  "success": true,
  "code": "OK-201",
  "message": "Usuario creado correctamente",
  "data": { "id": 1, "username": "aperez" },
  "timestamp": "2026-12-10T00:30:00-04:00"
}
```

## Errores: generico hacia afuera, detallado en el log

Regla de seguridad del servicio (OWASP: no revelar informacion en los mensajes de error):

- **Quien consume el servicio** recibe un codigo y un mensaje generico. Nunca se le confirma que un
  registro existe, ni se le devuelven los datos que envio, ni nombres de tablas, columnas, consultas,
  clases, hosts o reglas exactas de validacion.
- **El log** recibe todo: codigo, nombre del error, su significado y el detalle del caso.
- El **codigo** une las dos cosas: no dice nada por si solo, pero quien tiene el catalogo sabe
  exactamente que paso. Cada respuesta lleva ademas el header `X-Trace-Id`, que identifica las lineas
  de log de esa peticion.

### Forma 1 — validacion de datos (HTTP 400)

Una unica clave `DE-400` y, dentro, un objeto `campo: mensaje`.

```json
{
  "DE-400": [
    {
      "email": "El campo no cumple formato",
      "salary": "El campo debe ser numerico",
      "to[0]": "El campo no puede quedar vacio"
    }
  ]
}
```

La clave es la ruta del campo tal como viaja en el payload (`email`, `to[0]`, `items[0].name`) o el nombre
del parametro (`id`, `size`). Si un campo incumple varias reglas, los mensajes van separados por `; `.
Los mensajes posibles son siempre estos
([ValidationMessages.java](src/main/java/com/demo/restdemo/validation/ValidationMessages.java)):

| Mensaje | Cuando |
|---|---|
| El campo no puede quedar vacio | Obligatorio y no vino, o vino vacio |
| El campo no cumple formato | Correo, patron, fecha |
| El campo debe ser numerico | Texto donde va un numero |
| El campo no cumple la longitud permitida | Muy corto o muy largo |
| El campo esta fuera del rango permitido | Numero fuera de los limites |
| El campo no es valido | Valor no aceptado (por ejemplo, un tipo inexistente) |
| El campo no esta permitido | Campo que el servicio no espera |

### Forma 2 — cualquier otra excepcion

`codigo` del catalogo y `mensaje` generico. El status HTTP es el que corresponde a la naturaleza del
error y, cuando no hay uno mas especifico, 422.

```json
{
  "codigo": "BE-101",
  "mensaje": "No fue posible procesar la solicitud con los datos enviados"
}
```

Los mensajes posibles son siempre estos
([PublicMessage.java](src/main/java/com/demo/restdemo/exception/PublicMessage.java)):

| HTTP | Mensaje |
|---|---|
| 400 | La solicitud contiene datos que no son validos |
| 404 | No se encontro el recurso solicitado |
| 405 / 415 | La operacion solicitada no esta soportada |
| 422 | No fue posible procesar la solicitud con los datos enviados |
| 500 | Tenemos un problema en el proceso de esta solicitud |
| 502 | No fue posible completar la solicitud en este momento, intente mas tarde |

### Lo que queda en el log

Para la respuesta `BE-101` de arriba, el log tiene:

```
WARN [4f0c...traceId] GlobalExceptionHandler : BE-101 USER_EMAIL_DUPLICATED | Ya existe un usuario con ese correo | detalle: Ya existe un usuario con el correo 'ana.perez@demo.com'
```

Los fallos internos (5xx) se registran como `ERROR` con el stack trace completo; los atribuibles a la
peticion (4xx), como `WARN`.

## Catalogo de errores (uso interno)

> Este catalogo es documentacion interna: es lo que permite traducir un codigo a su causa. No debe
> publicarse en la documentacion que se entrega a quien consume el servicio.

Fuente unica: [ErrorCode.java](src/main/java/com/demo/restdemo/exception/ErrorCode.java). Un codigo ya
publicado no se reutiliza ni se renumera; los nuevos se agregan al final de su rango.

| Codigo | HTTP | Nombre | Significado |
|---|---|---|---|
| `DE-400` | 400 | `VALIDATION_ERROR` | Uno o mas campos del payload no cumplen las validaciones |
| `DE-400` | 400 | `MALFORMED_PAYLOAD` | JSON mal formado, tipo de dato incorrecto o campo desconocido |
| `DE-400` | 400 | `INVALID_PARAMETER` | Un parametro de ruta o de consulta no cumple su validacion |
| `DE-400` | 400 | `MISSING_PARAMETER` | Falta un parametro obligatorio |
| **Usuarios** | | | |
| `BE-100` | 422 | `USER_USERNAME_DUPLICATED` | Ya existe un usuario con ese username |
| `BE-101` | 422 | `USER_EMAIL_DUPLICATED` | Ya existe un usuario con ese correo |
| `BE-102` | 422 | `USER_DOCUMENT_DUPLICATED` | Ya existe un usuario con ese numero de documento |
| `BE-103` | 404 | `USER_NOT_FOUND` | No existe el usuario solicitado |
| `BE-104` | 422 | `USER_INACTIVE` | El usuario esta inactivo y la operacion exige uno activo |
| `BE-105` | 422 | `USER_HAS_EMPLOYEE_FILE` | El usuario tiene un expediente y no puede eliminarse |
| `BE-106` | 500 | `USER_SAVE_ERROR` | Error de base de datos al grabar el usuario |
| `BE-107` | 500 | `USER_DELETE_ERROR` | Error de base de datos al eliminar el usuario |
| **Expedientes** | | | |
| `BE-200` | 422 | `EMPLOYEE_FILE_NUMBER_DUPLICATED` | Ya existe un expediente con ese numero |
| `BE-201` | 422 | `EMPLOYEE_FILE_USER_DUPLICATED` | El usuario ya tiene un expediente |
| `BE-202` | 404 | `EMPLOYEE_FILE_NOT_FOUND` | No existe el expediente solicitado |
| `BE-203` | 500 | `EMPLOYEE_FILE_SAVE_ERROR` | Error de base de datos al insertar el expediente |
| **Correo** | | | |
| `BE-300` | 502 | `EMAIL_SEND_ERROR` | El servidor de correo rechazo el envio o no respondio |
| `BE-301` | 404 | `EMAIL_NOT_FOUND` | No existe el registro de correo solicitado |
| `BE-302` | 500 | `EMAIL_LOG_SAVE_ERROR` | Error de base de datos al grabar la bitacora de correo |
| **Generales** | | | |
| `BE-900` | 422 | `BUSINESS_RULE_VIOLATION` | La operacion incumple una regla de negocio |
| `BE-901` | 422 | `DATA_INTEGRITY_VIOLATION` | La base rechazo la operacion por una restriccion (unica o foranea) |
| `BE-902` | 500 | `NON_UNIQUE_RESULT` | Una consulta que esperaba un unico registro devolvio una cantidad distinta |
| `BE-903` | 500 | `DATA_ACCESS_ERROR` | Error de acceso a la base de datos |
| `BE-904` | 502 | `COMMUNICATION_ERROR` | Fallo la comunicacion con un servicio externo |
| `BE-905` | 404 | `ENDPOINT_NOT_FOUND` | La ruta solicitada no existe |
| `BE-906` | 405 | `METHOD_NOT_ALLOWED` | Metodo HTTP no soportado para esa ruta |
| `BE-907` | 415 | `UNSUPPORTED_MEDIA_TYPE` | Content-Type no soportado |
| `BE-999` | 500 | `INTERNAL_ERROR` | Error no controlado |

### Agregar un error nuevo

1. Agregar la constante en `ErrorCode` con el siguiente numero libre de su rango, su status HTTP, uno de
   los mensajes de `PublicMessage` y su significado.
2. Lanzar la excepcion de su naturaleza (`BusinessException`, `ResourceNotFoundException`,
   `DuplicateResourceException`, `DataPersistenceException`, `CommunicationException`) con el detalle del
   caso como mensaje. Ese mensaje solo va al log; puede y debe ser especifico.

Todas extienden `ApiException` y se traducen en
[GlobalExceptionHandler.java](src/main/java/com/demo/restdemo/exception/GlobalExceptionHandler.java), que
arma la respuesta solo con datos del catalogo.

## Configuracion de correo

Por variables de entorno (o editando `application.yml`):

| Variable | Por defecto | Descripcion |
|---|---|---|
| `MAIL_MODE` | `smtp` | `smtp` = envio real, `log` = solo escribe en el log |
| `MAIL_HOST` / `MAIL_PORT` | `localhost` / `1025` | Servidor SMTP |
| `MAIL_USERNAME` / `MAIL_PASSWORD` | vacio | Credenciales |
| `MAIL_SMTP_AUTH` / `MAIL_SMTP_STARTTLS` | `false` | Autenticacion y STARTTLS |
| `MAIL_FROM` | `no-reply@rest-demo.local` | Remitente |

El valor por defecto apunta a un SMTP local de pruebas como Mailpit o MailHog (puerto 1025). Si no hay
servidor escuchando, `POST /api/v1/emails/send` responde `BE-300`.

## Pruebas

```powershell
mvn test
```

29 pruebas. Las de integracion levantan la aplicacion completa contra una H2 en memoria, sin mocks.

| Clase | Que cubre |
|---|---|
| `UserControllerTest` | CRUD completo, validaciones `DE-400`, duplicados `BE-100/101/102`, no encontrado, ruta y metodo invalidos |
| `EmployeeFileControllerTest` | Creacion y consultas, usuario inactivo, expediente o numero duplicado, tipos de dato incorrectos |
| `EmailControllerTest` | Envio en modo `log`, validacion de destinatarios, bitacora |
| `EmailSendFailureTest` | SMTP inalcanzable: responde `BE-300` y deja el intento como `FAILED` |
| `GlobalExceptionHandlerTest` | Errores de base de datos (`BE-901`, `BE-902`, `BE-903`) y error no controlado (`BE-999`) |

Ademas de codigos y status, las pruebas comprueban la regla de seguridad: que la respuesta **no**
contiene el dato enviado, la regla exacta, la lista de valores aceptados, nombres de clases o tablas,
ni la causa tecnica del fallo.

No estan cubiertos: el envio exitoso contra un SMTP real, ni un fallo de base de datos provocado de
verdad (esos casos se prueban llamando al manejador de errores directamente).

## Antes de produccion

La consola H2 (`/h2-console`) y Swagger UI estan habilitados para facilitar el desarrollo. Ambos
describen o exponen el interior del servicio y deben deshabilitarse fuera de un ambiente local.

## Estructura

```
com.demo.restdemo
├── config        filtro de traceId, OpenAPI
├── controller    UserController, EmployeeFileController, EmailController
├── dto           requests / responses por modulo
├── entity        User, EmployeeFile, EmailLog
├── exception     ErrorCode (catalogo), PublicMessage, ApiException y subclases, GlobalExceptionHandler
├── mail          EmailSender (puerto) + implementaciones SMTP y log
├── mapper        entidad -> response
├── repository    Spring Data JPA
├── response      ApiResponse, ErrorResponse, PageResponse
├── service       interfaces + impl
└── validation    ValidationMessages
```
