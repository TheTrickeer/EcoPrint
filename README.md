# EcoPrint

Aplicación de escritorio para gestionar órdenes de impresión de documentos y afiches. Proyecto de Rafael Hernandez y Jesus Cantillo, sección 006D, caso 01, variantes R1 e I1.

## Ejecutar en Windows

1. Instala o selecciona un JDK 21. Abre el proyecto desde `pom.xml` en IntelliJ IDEA y configura ese JDK para el proyecto y para Maven. Puedes usar el Maven incluido en IntelliJ. Los comandos de PowerShell de esta guía suponen que `mvn` y `java` están en el PATH.
2. Inicia MySQL. En una instalación de prueba nueva, abre y ejecuta [el script de creación y ejemplos](sql/01_crear_bd_y_datos.sql) en un cliente SQL. Crea la base `ecoprint`. Con tablas preexistentes, `CREATE TABLE IF NOT EXISTS` conserva sus definiciones. Las restricciones actualizadas se aplican al crear las tablas.
3. La conexión predeterminada utiliza `localhost:3306/ecoprint`, usuario `root` y clave vacía. Si el servidor usa otra configuración, define las variables en la misma sesión de PowerShell que usará Maven. Para ejecutar desde IntelliJ puedes definirlas en la configuración de ejecución.

```powershell
$env:ECOPRINT_DB_URL = 'jdbc:mysql://localhost:3306/ecoprint?connectTimeout=5000&socketTimeout=10000'
$env:ECOPRINT_DB_USER = Read-Host 'Usuario de MySQL'
$credencial = Get-Credential -UserName $env:ECOPRINT_DB_USER -Message 'Contraseña de MySQL'
$env:ECOPRINT_DB_PASSWORD = $credencial.GetNetworkCredential().Password
```

Desde la carpeta del proyecto, compila, comprueba la conexión y abre la aplicación.

```powershell
mvn package dependency:build-classpath "-Dmdep.outputFile=target/classpath.txt"
$classpath = "target/classes;" + (Get-Content target/classpath.txt -Raw).Trim()
java -cp $classpath cl.duoc.ecoprint.database.TestConexion
mvn javafx:run
```

La comprobación JDBC debe mostrar `Conexión EcoPrint: ecoprint`. En una base recién inicializada, la ventana principal muestra un Documento por $3.000 y un Afiche por $12.000. Si aparece un error de conexión, verifica el servicio, el puerto, el nombre de la base y las credenciales.

## Pruebas

Después de compilar, ejecuta la prueba de modelo y Repository desde la raíz del proyecto. Usa un DAO en memoria y debe terminar con 36 pruebas correctas.

```powershell
java -cp target/classes pruebas/PruebaModeloRepository.java
```

Para comprobar la persistencia, registra una orden ficticia desde JavaFX, cierra la aplicación, vuelve a abrirla y ejecuta [las consultas de verificación](sql/02_consultas_verificacion.sql) en la base de prueba.

## Modelo de datos

El [modelo entidad-relación](docs/MER.md) muestra las claves, las relaciones y los campos que corresponden a cada tipo de orden. La aplicación calcula el precio al consultar la orden.
