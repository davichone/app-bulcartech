# Revisión de coherencia de formularios

Revisión en `rama-bryan`, sin modificar `main`, la rama académica ni las credenciales.

## Alcance revisado

Ventas, devoluciones y pagos de pasarela; compras y devoluciones; clientes y proveedores; stock, Kardex, productos, ajustes y transferencias; producción y extracción; caja y bancos, gastos, cuentas por cobrar y cuentas por pagar; administración de usuarios.

Se contrastaron acciones de formulario, validaciones y transiciones del servicio. Las 19 vistas se recorrieron en Chrome con desarrollador, secretaría y administración (57 consultas), incluyendo respuestas de acceso denegado esperadas por los permisos de cada rol. Esa revisión de navegación no ejecuta todas las combinaciones posibles de cada proceso.

## Correcciones

- Venta inmediata: título «Nueva venta», botón «Emitir venta». Al elegir guardar pendiente, título y botón cambian juntos. El alta puede emitir inmediatamente; el título anterior que siempre decía pendiente era incorrecto.
- Gasto: título y botón también reflejan si se confirma o se guarda pendiente. El proveedor es obligatorio al confirmar un gasto a crédito, igual que en el servidor.
- Venta y gasto: cuenta y vencimiento se deshabilitan al quedar ocultos y no se envían en el formulario. Los borradores no se rechazan por un vencimiento residual; los documentos a crédito que se confirman conservan la validación de fecha.
- Compra: se identifica como pendiente y añade cancelación y total con IGV. La recepción posterior continúa siendo la acción que ingresa stock y registra el pago o la deuda.
- Totales comerciales: el navegador redondea cada línea con aritmética decimal antes de sumar, como BigDecimal HALF_UP en el servidor. Evita diferencias al sumar cantidades fraccionarias.
- Referencias de ventas y compras: se permite no registrar una referencia; si se introduce serie o número, se exige completar ambos y el tipo. El servidor lo comprueba aunque se evada JavaScript.
- Factura de venta: se comprueba un cliente con RUC numérico de once dígitos al registrar y antes de emitir, también al confirmar por pasarela. Se rechaza antes de movimientos de inventario o dinero.
- Se corrige el aviso de stock: el servidor rechaza saldos negativos; el texto anterior prometía que la venta podía continuar con stock negativo.
- Scripts de formularios: protecciones frente a elementos ausentes y campos deshabilitados.

La regla de identificación para factura se contrastó con SUNAT: https://cpe.sunat.gob.pe/sistema_emision/see_contribuyente. El sistema actual maneja ventas locales; no incorpora aquí las excepciones de exportación.

## Comportamientos conservados

- El vendedor es un empleado comercial opcional, distinto del usuario autenticado que registra y audita la operación. No se asigna un empleado ficticio a una cuenta de prueba.
- Serie y número son referencias registradas manualmente. No existe en este cambio una integración que autorice comprobantes en SUNAT ni una numeración fiscal automática; generar un PDF no equivale a obtener esa autorización.
- Ajustes, producción y extracción se registran mediante acciones directas; las transferencias de almacén primero quedan pendientes y después se completan. No se agregan estados intermedios ficticios.
- Se conservan las validaciones de DNI, montos, cantidades, ubicaciones, fechas, saldos y permisos existentes. No se ejecutan cobros, compras ni movimientos reales para probar la interfaz.
