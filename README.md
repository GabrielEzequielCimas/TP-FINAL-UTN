# TP-FINAL-UTN

SIGAB - Sistema de Gestión de Aranceles y Becas. TP final.

Hecho hasta ahora: login con roles y permisos (R1) y ABM de carreras, materias y planes de estudio con sus materias por año y estudiantes (R2), con auditoría de cada cambio.

## Qué hace falta

- JDK 17 en adelante
- Maven
- MySQL 8 en adelante
- Tomcat 10.1

## Base de datos

```
mysql -u root -p < sql/ESQUEMA.sql
mysql -u root -p sigab < sql/datos_prueba.sql
```

Cuidado que ESQUEMA.sql borra la base sigab si ya existe. El segundo comando carga los usuarios de prueba (ver más abajo) y una carrera de ejemplo (TUP) con sus materias, su plan (TUP-2024) y 3 estudiantes; se corre una sola vez, después de crear la base.

## Configuración

Copiar `.env.example` como `.env` y poner el usuario y la clave de MySQL. El `.env` no se sube al repo. Se copia adentro del build al compilar, así que si lo cambian hay que volver a compilar.

## Compilar

```
mvn clean package
```

## Probar la conexión

```
mvn -q compile exec:java -Dexec.mainClass=ar.edu.utn.sigab.config.PruebaConexion
```

Si está todo bien muestra la versión de MySQL y cuántas tablas tiene la base.

## Levantarlo en Tomcat

Copiar `target/sigab.war` a la carpeta `webapps` de Tomcat (por ejemplo `cp target/sigab.war ~/tomcat/webapps/`). Si Tomcat está corriendo lo despliega solo. Después entrar a http://localhost:8080/sigab

## Usuarios de prueba

Los crea `datos_prueba.sql`, uno por rol, todos con la clave `Admin1234!`:

- admin (Administrador)
- tesoreria
- academico
- comitebecas
- auditor

Para generar el hash de otra clave:

```
mvn -q compile exec:java -Dexec.mainClass=ar.edu.utn.sigab.util.PasswordUtil -Dexec.args="laClave"
```

## Tests

`mvn clean package` también corre los tests. Los de transacciones (rollback y registros duplicados) usan la base del `.env` y no dejan nada guardado; si no hay conexión, se saltean.

## Cómo agregar un módulo

Tomando carreras de ejemplo, un ABM tiene estas piezas:

1. `modelo/Carrera`: una clase con los campos de la tabla.
2. `dao/CarreraDao`: el SQL. Cada método recibe la `Connection`, así varias operaciones entran en una misma transacción.
3. `servicio/CarreraService`: limpia y valida los datos (si algo está mal tira `ValidacionException` con la lista de errores), abre la transacción con `Transaccion.ejecutar` y registra el cambio en la auditoría dentro de ella.
4. `web/CarreraServlet`: GET muestra el listado o el formulario; POST guarda, da de baja o reactiva y redirige al listado con `mensajeFlash`.
5. `WEB-INF/jsp/carreras/lista.jsp` y `form.jsp`: los datos siempre con `c:out` y todo formulario POST con el campo `_csrf`.
6. En `web/Permisos` se agrega la ruta con el permiso que pide, y en `fragmentos/encabezado.jspf` el link del menú dentro de un `c:if` con ese permiso.
7. Tests de la validación del servicio en `src/test` (no necesitan la base).
