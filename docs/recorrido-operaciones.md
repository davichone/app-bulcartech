# Datos para recorrer los procesos

La carga incorpora información ficticia coherente de fabricación de bloques y comercialización de agregados. Los formularios muestran nombres y descripciones normales; no se cambia la identidad de la empresa ya registrada ni las cuentas de acceso.

## Información incorporada

- Tres almacenes: Planta de bloques de Chilca, Patio de agregados de Chilca y Almacén de despacho sur.
- Nueve productos: bloques de 12, 14 y 19 cm; arena gruesa, arena fina y piedra chancada; cemento, plastificante y diésel.
- Doce clientes, seis proveedores y ocho empleados con cargos, además de una cantera y dos equipos.
- Tres cuentas financieras en soles, con aportes de capital registrados como movimientos de ingreso.
- Compras recibidas, pendientes y anuladas; ventas confirmadas, pendientes y anuladas.
- Extracciones de agregados, producción con consumos y rechazo de unidades, ajustes de inventario, transferencias completadas y pendientes.
- Gastos confirmados y pendientes, créditos con distintos vencimientos y abonos parciales, devoluciones de compra y venta.

Los documentos de identidad y contactos son ficticios. No se generan pagos aprobados de Mercado Pago ni se envían comprobantes o comunicaciones a servicios externos.

## Procesos disponibles

1. Con secretaría, abrir una venta pendiente, modificar sus productos y emitirla indicando una cuenta de cobro o vencimiento. Una orden de arena permite trabajar con cantidades fraccionarias.
2. Con almacén, revisar las existencias por ubicación, consultar el Kardex y completar la reposición pendiente hacia despacho sur.
3. Con planta, consultar las jornadas, buenos y rechazos; registrar otra producción consumiendo cemento, agregados y aditivo disponibles.
4. Con cantera, consultar extracciones y registrar otra con destino al patio de agregados.
5. Con administración, recibir una compra pendiente, confirmar un gasto y registrar abonos de las cuentas por cobrar y pagar.
6. Con un perfil autorizado para devoluciones, consultar las devoluciones ya registradas o devolver parte de una operación confirmada.

## Ejecución y comprobaciones

`scripts/CargarOperaciones.java` es una herramienta explícita de carga; no se ejecuta al iniciar el sistema. Sin argumentos verifica la carga y revierte la transacción; con `--aplicar` confirma los registros. Rechaza repetir la carga si sus almacenes ya existen.

Los catálogos se insertan sin sobrescribir los existentes. Las operaciones se realizan con los servicios de negocio y validación de formularios. Antes de confirmar se comprueba que el stock coincida con los movimientos del Kardex y que los saldos de las cuentas coincidan con sus movimientos financieros.

La carga completa los tipos de movimiento requeridos por los procesos existentes. Amplía el código del catálogo a cuarenta caracteres cuando es necesario: algunos códigos de devoluciones utilizados por los servicios superan el límite anterior de veinte. El cambio conserva los códigos existentes.

El índice local de operaciones está en `.datos-locales/operaciones-cargadas.tsv`, excluido de Git. Permite localizar las operaciones pendientes por identificador y código.
