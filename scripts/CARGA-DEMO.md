# Datos de demostracion locales

`CargarOperaciones.java` carga datos ficticios relacionados entre si en
`localhost:5432/bulcartech`. Reutiliza productos por codigo y conserva las
cuentas existentes. Si detecta los almacenes de una carga anterior, cancela
la transaccion para evitar duplicados.

Sin argumentos valida toda la carga y revierte la transaccion. Con
`--aplicar` confirma los datos y genera
`.datos-locales/operaciones-cargadas.tsv`.

Necesita Java 26 y las dependencias de `pom.xml`, junto con `target/classes`,
en el classpath. Las operaciones se crean mediante los servicios de la
aplicacion y se comprueba la consistencia de stock, kardex y saldos antes
de confirmar. Guardar un respaldo con `pg_dump` antes de aplicar.

Incluye clientes, proveedores, empleados, almacenes, maquinaria, compras,
ventas, produccion, extraccion, gastos, cuentas por cobrar/pagar, abonos,
transferencias, devoluciones y ajustes. No realiza cobros ni consultas a
servicios externos.
