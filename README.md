# Kata 6 - Persistencia con SQLite

## Objetivo

Leer personas desde SQLite mediante un puerto de persistencia y convertir las filas en objetos de dominio. La aplicación carga las personas de `people.db`, las guarda en MySQL y consulta el destino para mostrar el resultado por consola. Los dos motores comparten la lógica JDBC y cada dialecto proporciona sus sentencias SQL.

## Requisitos

- JDK 25.
- Maven para compilar desde terminal, o IntelliJ IDEA con soporte Maven.
- Docker Desktop o un motor Docker con Compose para ejecutar MySQL 8.4.
- `org.xerial:sqlite-jdbc:3.54.1.0` y `com.mysql:mysql-connector-j:26.10.0`, gestionados por Maven en el [pom.xml](pom.xml).
- DB Browser for SQLite es opcional y permite consultar la base de origen directamente.

## Estructura del proyecto

- `Person` representa una persona con `id`, `name` y `birthday` como `Instant`.
- `PersonStore` es el puerto de salida para consultar personas por ID o en conjunto y guardar una persona o una lista.
- `SqlPersonStore` implementa el puerto mediante JDBC. Ejecuta las consultas, transforma cada fila del `ResultSet` en un `Person` y confirma las escrituras mediante transacciones.
- `SqliteDialect` y `MySqlDialect` implementan `SqlPersonStore.SqlDialect` y aportan el SQL de cada motor. `SqlPersonStore` con `SqliteDialect` lee el origen. Con `MySqlDialect` escribe y consulta el destino.
- `Main` abre ambas conexiones, copia los datos con `targetStore.store(sourceStore.loadAll())` e imprime las personas de MySQL. Usa `try-with-resources` para cerrar los almacenes y las conexiones.
- La [base SQLite](db/sqlite/people.db) incluye la tabla `people` y tres personas de prueba.
- El archivo [docker-compose.yaml](docker-compose.yaml) define MySQL, su volumen de datos y el servicio opcional Adminer.

## Compilación y ejecución

Las instrucciones corresponden a `develop3`. Desde la raíz del proyecto, con Docker en marcha, iniciar MySQL y comprobar el estado del servicio.

```powershell
docker compose up -d mysql-db
docker compose ps mysql-db
```

En el primer arranque, esperar a que MySQL termine de inicializarse y acepte conexiones en `localhost:3306`. El estado puede consultarse con `docker compose logs mysql-db`.

### Desde IntelliJ IDEA

1. Abrir `pom.xml` como proyecto Maven y configurar el JDK 25.
2. Seleccionar la raíz de `kata6` como directorio de trabajo para que la ruta `db/sqlite/people.db` se resuelva correctamente.
3. Ejecutar `software.ulpgc.katas.infrastructure.Main`.
4. Para omitir el aviso de carga nativa del driver SQLite, añadir `--enable-native-access=ALL-UNNAMED` en **VM options** de la configuración de ejecución.

### Desde terminal

Con Java 25 y Maven disponibles, ejecutar desde la raíz en PowerShell.

```powershell
mvn clean compile dependency:copy-dependencies
java --enable-native-access=ALL-UNNAMED -cp "target/classes;target/dependency/*" software.ulpgc.katas.infrastructure.Main
```

## Entrada y salida esperada

La tabla de origen tiene las columnas `id` (`INTEGER`, clave primaria), `name` (`TEXT`) y `birthday` (`INTEGER`). La fecha se almacena en segundos Unix y se convierte a `Instant` al leerla. Para verla en un formato legible en DB Browser, ejecutar esta consulta en SQLite.

```sql
SELECT id, name, date(birthday, 'unixepoch') AS fecha_nacimiento
FROM people
ORDER BY id;
```

En un destino vacío aparecen las tres personas por consola. Si un `id` ya existe en MySQL, la copia actualiza el nombre y la fecha de esa fila. El volumen de Docker conserva los datos entre ejecuciones.

## Verificación

1. **Compilación.** Maven compiló los seis archivos fuente desde cero con JDK 25.
2. **Lectura y copia.** Se comprobó que la base SQLite contiene tres filas y que `Main` termina con código `0` e imprime esas tres personas al consultar MySQL. Para verificar ambos almacenamientos, ejecutar `SELECT id, name, birthday FROM people ORDER BY id;` en cada uno y comparar por `id`. Para consultar MySQL desde el navegador, arrancar `adminer` con `docker compose up -d adminer`, abrir [Adminer](http://localhost:8080) y elegir `mysql-db` como servidor y `people` como base de datos.
3. **Archivo de origen ausente.** En una copia temporal del proyecto, se renombró `db/sqlite/people.db` y se ejecutó `Main` con MySQL en marcha. SQLite creó un archivo vacío y la aplicación terminó con código `1` y el mensaje `no such table: people`. La versión actual muestra la excepción JDBC en la consola. Para repetir la comprobación, usar una copia del proyecto y restaurar el archivo original después.


## Vídeo explicativo
https://youtu.be/dF9Rp1hAeP8
