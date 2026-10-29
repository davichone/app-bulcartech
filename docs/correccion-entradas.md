# Correccion de entradas y coherencia de datos

Cambios realizados en `rama-bryan`, conservando los cambios anteriores y sin
modificar las otras ramas ni los datos de negocio existentes.

## Entradas del navegador y reglas del servidor

- Documento deshabilitado hasta seleccionar el tipo. DNI acepta solo 8 digitos
  y RUC solo 11; se mantienen ceros iniciales. CE conserva formato alfanumerico.
  Cambiar de tipo limpia el numero anterior. Escritura y pegado filtran los
  caracteres y aplican el limite antes de insertar el valor final.
- Los nombres personales admiten letras Unicode, tildes, apostrofes, espacios,
  puntos y guiones. Razon social, direccion y observaciones mantienen sus
  caracteres de texto, porque pueden contener numeros y simbolos legitimos.
- Telefonos con 7 a 15 digitos y hasta 20 caracteres de formato; un solo signo
  mas al principio, parentesis equilibrados y separadores sin repetir. Se
  conserva el formato internacional y el de prefijos entre parentesis.
- Codigo de cliente sin espacios ni simbolos arbitrarios, series alfanumericas
  y numero de comprobante numerico, con sus limites de longitud. Un numero
  vacio conserva el comportamiento existente de los documentos opcionales.
- Cantidades y montos rechazan signos, notacion cientifica, pegados invalidos,
  exceso de decimales y valores superiores al limite. Los importes no se
  redondean ni se truncan silenciosamente: una entrada numerica incompatible
  conserva el ultimo valor valido y muestra la indicacion correspondiente.
- La precision de consumos nuevos pasa de cuatro a tres decimales para coincidir
  con el stock. Los consumos historicos no se reescriben. StockMovementService
  valida precision y capacidad tambien para las llamadas internas y el webhook.
- Productos en UND y denominaciones de unidad equivalentes requieren cantidades
  enteras; M3 mantiene decimales. Se aplica a la entrada, las ventas y compras,
  y al registro central de movimientos. Las filas agregadas dinamicamente
  conservan estas reglas. Los saldos existentes no se alteran automaticamente.
- Vencimientos se comparan con la fecha del documento solo cuando corresponde
  a credito. El aviso de stock deja de afirmar que se permiten saldos negativos.
- Los filtros de entrada se ejecutan antes de recalcular los totales de las
  filas, para que el resumen refleje el valor realmente conservado.

## Ubicaciones

Departamento, provincia y distrito se seleccionan mediante listas relacionadas.
La ubicacion completa sigue siendo opcional; si se elige un departamento, se
debe completar la provincia y el distrito. El servidor valida la misma terna.
Al cambiar departamento o provincia se limpia la seleccion dependiente.

El recurso local `catalogos/ubigeos.csv` contiene 1892 registros del listado
INEI publicado por MINSA en la Plataforma Nacional de Datos Abiertos. Fuente:
[Ubigeos INEI](https://www.datosabiertos.gob.pe/dataset/datos-de-registros-de-nacidos-vivos/resource/573f433b-0d44-46e2-932e-14abb9757860),
[archivo CSV](https://www.datosabiertos.gob.pe/sites/default/files/Lista_Ubigeos_INEI.csv).
El portal fecha esta instantanea el 17 de septiembre de 2025. El archivo se
descargo el 29 de octubre de 2026 y se conserva localmente: el funcionamiento
normal no requiere conexion al portal. Para incorporar distritos nuevos se debe
actualizar este recurso desde la fuente oficial y ejecutar las pruebas.

Los valores historicos que no correspondan al catalogo se muestran para su
revision; no se borran automaticamente. Al editar deben corregirse o limpiarse
explicitamente. No se realizan consultas de identidad externas al escribir ni
se afirma que verificar formato equivalga a comprobar la existencia de un DNI/RUC.

## Verificacion

90 pruebas aprobadas, incluyendo numeros de comprobante, telefonos, ubicaciones,
vencimiento inaplicable, precision y unidades enteras. Se agrego una regresion
de renderizado de ventas con productos para comprobar los atributos por unidad.
La vista previa en Chrome usa H2 y productos temporales, sin operaciones sobre
los registros reales de la empresa.
