# Login, colores y validaciones

Los cambios se realizan en `rama-bryan`. Se recupera el bloque de estilos del
sidebar de `main`, manteniendo las opciones incorporadas por `rama-academico`.
La paleta comun se define en `static/css/style.css`: azul del menu `#0b2949`,
acciones principales `#0f172a`, acentos `#3b82f6` y fondo `#eaeaea`.
Los colores semanticos de exito, advertencia y error se conservan.

El login vuelve a estar centrado, tiene etiquetas visibles, tamano adaptable,
alternancia de visibilidad de contrasena, aviso de Bloq Mayus y autocompletado.
Se conserva el login de Spring Security con CSRF y bloqueo por intentos. No se
cambian las contrasenas ni se les exige complejidad nueva. Se rechazan usuarios
vacios o mayores a 50 caracteres y contrasenas vacias o de mas de 72 bytes UTF-8,
de acuerdo con el encoder BCrypt existente. La contrasena nunca se recorta.

## Reglas

- Identificadores positivos y obligatoriedad segun el formulario.
- DNI con 8 digitos y RUC con 11; compatibilidad entre persona y documento,
  nombre o razon social obligatorios segun corresponda. Se mantienen las reglas
  existentes para CE, sin imponer una longitud nueva a documentos historicos.
- Nombres personales con letras Unicode, tildes, espacios, puntos, apostrofes y
  guiones. Las razones sociales admiten numeros y signos comerciales.
- Telefono opcional con 7 a 15 digitos, respetando el limite de 20 caracteres del
  campo para simbolos de formato; correo con formato valido y longitudes
  coherentes con la persistencia.
- Cantidades y precios positivos, con decimales y limites segun cada columna:
  cantidades de inventario con 3 decimales, consumo con 4, precios de compra con
  4, precios de venta y montos con 2. Las devoluciones pueden dejar filas en cero.
- Fechas de operaciones no futuras, conservando el ingreso de datos historicos.
  Los vencimientos no pueden preceder la fecha del documento; los servicios
  existentes verifican tambien esta relacion al confirmar cuentas a credito.
- Horas de produccion entre 0.01 y 24, con 2 decimales; unidades enteras no
  negativas, al menos una producida o rechazada y motivo si hay rechazos.
- Origen y destino diferentes en transferencias; limites en texto, observaciones,
  codigos, motivos y documentos. Se rechazan detalles vacios y totales que
  desbordarian las columnas monetarias.

`FormValidationAdvice` publica las restricciones de Bean Validation para el
navegador. `form-validation.js` las aplica a los formularios POST y a filas
dinamicas, incluyendo los formularios financieros. Las reglas condicionales se
comprueban tambien en `FormRulesValidator`. La validacion del servidor sigue
activa aunque se desactive JavaScript. Las referencias existentes, saldos,
devoluciones y transiciones de estado conservan sus controles en los servicios.

Las comprobaciones visuales se ejecutan en Chrome con H2 y usuario temporal,
sin acceder a los datos reales ni realizar pagos o consultas de identidad. Las
capturas quedan en `target/ui-check/`. Playwright y el lanzador temporal se
instalan unicamente bajo `target`, fuera de los archivos fuente.

Verificacion final: 42 pruebas aprobadas, empaquetado `BUILD SUCCESS` y
comprobaciones en Chrome para escritorio y movil, CSRF, visibilidad de
contrasena, color del menu, DNI/RUC, telefono, campos condicionales y precision
de cantidades en filas nuevas, sin errores de JavaScript.
