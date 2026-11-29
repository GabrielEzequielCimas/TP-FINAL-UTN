# TP-FINAL-UTN

SIGAB - Sistema de Gestión de Aranceles y Becas. TP final.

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

Cuidado que ESQUEMA.sql borra la base sigab si ya existe. El segundo comando carga los usuarios de prueba (ver más abajo); se corre una sola vez, después de crear la base.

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
