# Arquitectura, bibliotecas y pruebas

El sistema conserva Spring MVC con vistas Thymeleaf, servicios transaccionales y
repositorios Spring Data JPA. No se cambia el esquema ni se migran datos.

## Responsabilidades y SOLID

- Los controladores reciben solicitudes y preparan vistas o descargas.
- `KardexService` encapsula filtros y paginacion; depende del contrato de lectura
  `KardexReadDao`, implementado por `KardexInventarioRepository`. Spring Data
  sigue gestionando las consultas y la persistencia, sin duplicar una capa DAO.
- `StockQuery` expone solo las lecturas necesarias para la pantalla y el reporte.
  `StockService` implementa este contrato conservando los calculos con BigDecimal.
- `StockReportExporter` separa el formato de salida del calculo del inventario.
  `ExcelStockReportExporter` implementa Excel; se pueden crear otros consumidores
  o formatos sin modificar los calculos de existencias.
- Las dependencias se inyectan por constructor. Los contratos son pequenos y
  sustituibles por dobles en las pruebas.

Estos cambios refuerzan responsabilidad unica, extension, sustitucion,
segregacion de interfaces e inversion de dependencias en el flujo intervenido.
No constituyen una certificacion de cumplimiento SOLID de todas las clases.

## Bibliotecas con uso real

| Biblioteca | Uso |
| --- | --- |
| Google Guava | `HashBasedTable` indexa existencias por producto y almacen. |
| Apache Commons Lang | `StringUtils.trimToEmpty` normaliza las busquedas sin cambiar el comportamiento habitual de trim. |
| Apache POI | Generacion de `.xlsx` con producto, unidad, existencias por almacen activo y total consolidado. |
| SLF4J / Logback | Se conserva SLF4J; el starter de logging y `logback-spring.xml` hacen explicito el backend y la salida a consola. |

El boton **Exportar Excel** de Stock conserva el filtro de busqueda y exporta
todos los almacenes activos y el total general. La seleccion visual de un solo
almacen en el navegador no restringe el archivo. Los totales mantienen el mismo
criterio de la pantalla, incluidos saldos de almacenes inactivos si existen.
Las cantidades se escriben como texto decimal para no perder precision con el
limite numerico de Excel. Los nombres y codigos se escriben como texto, nunca
como formulas. La descarga requiere autenticacion mediante la seguridad existente.

El exportador utiliza un libro en memoria y comparte el alcance del listado de
stock actual; inventarios de gran volumen requeririan paginacion y exportacion
por streaming. No se modifica el login ni se incorpora cache de stock.

## TDD y regresion

Se escribieron primero las pruebas del nuevo servicio de kardex, el exportador y
el controlador de descarga; se comprobo su fallo por ausencia de implementacion
y luego se incorporo el codigo. Las pruebas de movimientos, consolidacion,
login y compras/ventas caracterizan el comportamiento previo: no implican que
el sistema original se haya construido mediante TDD.

La suite comprueba cantidades exactas, entradas/salidas, rechazo de saldo
insuficiente, bloqueo de login, filtros/paginacion, emision y recepcion comercial,
contenido real de Excel, cabeceras de descarga, autenticacion y renderizado de
las pantallas de stock y kardex. Tambien arranca el contexto y verifica Logback.

`WebApplicationTests` activa el perfil `test`, con H2 en memoria y esquemas
aislados. No usa la conexion de PostgreSQL de la aplicacion. H2 no reemplaza una
validacion integral de los modulos y SQL especificos de PostgreSQL.

Ejecutar con Java 26:

```powershell
.\mvnw.cmd verify
```

Si Java resuelve incorrectamente el directorio del usuario en el entorno:

```powershell
.\mvnw.cmd '-Dmaven.repo.local=C:\Users\braya\.m2\repository' verify
```

Se corrigio el wrapper de Windows para manejar una carpeta `.m2` sin destino de
enlace simbolico. Las versiones existentes de Java y Spring Boot se conservan.

## Validacion realizada

El 29 de octubre de 2026 pasaron 22 pruebas, sin fallos ni errores, y se genero
el JAR ejecutable con `BUILD SUCCESS`. Se verifico que el archivo contiene Guava
33.7.2-jre, POI 6.0.0, Commons Lang 3.20.0 y Logback 1.5.34. Las dos ultimas
versiones son administradas por el parent de Spring Boot.

Referencias oficiales consultadas para las dependencias:
[Guava](https://github.com/google/guava/releases),
[Apache POI](https://poi.apache.org/download.cgi) y
[Apache Commons Lang](https://commons.apache.org/lang/download_lang.cgi).

## Integracion de rama-academico en rama-bryan

Se incorpora `origin/rama-academico` en el commit de origen `8747253`, sin
modificar esa referencia ni `main`. Se conservan los cambios anteriores de
arquitectura, Excel, logging, seguridad y pruebas. La vista de stock pasa a
`inventario/stock`, siguiendo la reorganizacion de la rama academica.

Se incluyen sus modulos de Mercado Pago, comprobantes PDF y consulta DNI/RUC.
Las rutas publicas de retorno, webhook y salud se combinan con las restricciones
de acceso existentes. Solo el webhook se excluye de la validacion CSRF y conserva
la comprobacion de firma. El login mantiene la alerta de bloqueo.

La integracion conserva el rechazo de salidas que dejan stock negativo, aunque
la rama de origen lo habia eliminado. Se admite usuario ausente en movimientos
para permitir la confirmacion automatica de pagos por webhook.

La suite integrada pasa 26 pruebas. Las nuevas comprobaciones cubren salud
publica, retorno de pagos, rechazo de webhook sin firma y renderizado del
historial de pagos con el repositorio real sobre H2. No se efectuaron pagos ni
consultas reales a servicios de identidad. Su operacion requiere las variables
de entorno y el esquema PostgreSQL correspondientes, incluida `comercial.pagos`.
