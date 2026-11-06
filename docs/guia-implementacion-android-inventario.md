# Guía para implementar Inventario en la app Android

Esta guía está dirigida a la IA o al desarrollador que conectará la app Android con la API de este proyecto. Implementa por ahora únicamente **Productos** y **Stock**. Ajustes y transferencias quedan fuera de este alcance.

## Instrucciones para integrarse con la app existente

Antes de programar, revisa cómo la app ya implementa Producción y Extracción. Reutiliza sus convenciones de navegación, cliente HTTP, almacenamiento del token, estados de carga, errores y componentes visuales. Añade Inventario como una integración del mismo backend y evita duplicar la lógica de autenticación.

Usa la URL base que ya tiene configurada el proyecto Android. La base de rutas del módulo es:

`/api/android/v1/inventario`

Todas las llamadas usan JSON y requieren el token obtenido por el login existente:

```http
Authorization: Bearer <accessToken>
Content-Type: application/json
```

El módulo está restringido a usuarios administradores. Si la sesión autenticada no tiene rol administrativo, la API responde `403 Forbidden`. La app debe conservar el comportamiento de sesión y errores que ya use para las demás APIs.

## Endpoints disponibles

| Uso | Método y ruta | Respuesta |
|---|---|---|
| Listar/buscar productos | `GET /api/android/v1/inventario/productos?search=<texto>` | Arreglo de productos |
| Cargar opciones del formulario | `GET /api/android/v1/inventario/productos/formulario` | Categorías y unidades de medida |
| Crear producto | `POST /api/android/v1/inventario/productos` | Producto creado, HTTP `201` |
| Actualizar producto | `PUT /api/android/v1/inventario/productos/{id}` | Producto actualizado, HTTP `200` |
| Consultar stock | `GET /api/android/v1/inventario/stock?search=<texto>` | Almacenes activos y stock por producto |

`search` es opcional. Omitirlo o enviarlo vacío solicita todos los resultados. No hay paginación en estos endpoints.

## Productos

### Opciones del formulario

`GET /api/android/v1/inventario/productos/formulario` devuelve:

```json
{
  "categorias": [
    { "id": 1, "nombre": "Materia prima", "tipo": "INSUMO" }
  ],
  "unidadesMedida": [
    { "id": 1, "codigo": "KG", "nombre": "Kilogramo" }
  ]
}
```

Usa los `id` de las opciones al enviar el formulario. `tipo` de categoría puede ser `null`.

### Respuesta de producto

La lista y las operaciones de guardado usan este modelo:

```json
{
  "id": 15,
  "codigo": "PRD-001",
  "nombre": "Producto de ejemplo",
  "categoriaId": 1,
  "categoria": "Materia prima",
  "unidadMedidaId": 1,
  "unidadMedida": "Kilogramo",
  "activo": true
}
```

La lista es un arreglo JSON de estos objetos. Incluye productos activos e inactivos; representa `activo` en la interfaz y permite que el administrador distinga su estado. La búsqueda la hace el backend por código, nombre y nombre/tipo de categoría.

### Crear

Envía `POST /api/android/v1/inventario/productos`:

```json
{
  "codigo": "PRD-001",
  "nombre": "Producto de ejemplo",
  "categoriaId": 1,
  "unidadMedidaId": 1,
  "activo": true
}
```

`codigo` es obligatorio y admite hasta 30 caracteres; `nombre` es obligatorio y admite hasta 150. También son obligatorios `categoriaId`, `unidadMedidaId` y `activo`. El backend normaliza el código a mayúsculas y valida que no esté duplicado.

### Actualizar

Envía el mismo JSON a `PUT /api/android/v1/inventario/productos/{id}`, reemplazando `{id}` con el identificador del producto. No envíes el `id` dentro del cuerpo. Para abrir edición, usa los datos del producto seleccionado en la lista; no existe un endpoint separado para consultar un producto por ID.

## Stock

`GET /api/android/v1/inventario/stock?search=<texto>` devuelve esta estructura:

```json
{
  "almacenes": [
    { "id": 2, "codigo": "ALM-01", "nombre": "Almacén principal" }
  ],
  "productos": [
    {
      "id": 15,
      "codigo": "PRD-001",
      "nombre": "Producto de ejemplo",
      "unidadMedida": "Kilogramo",
      "total": 12.5,
      "cantidades": [
        { "almacenId": 2, "cantidad": 12.5 }
      ]
    }
  ]
}
```

Muestra los almacenes usando el arreglo `almacenes` y relaciona las cantidades por `almacenId`. La respuesta incluye una cantidad por cada almacén activo para cada producto; una existencia ausente se representa como `0`. `total` es la suma consolidada. Las cantidades son decimales: no las conviertas a enteros.

La lista de productos de stock sigue la búsqueda general de productos, así que puede contener productos inactivos. El endpoint es solo de consulta; no registra movimientos ni modifica existencias.

## Errores y comportamiento esperado

- `401 Unauthorized`: token ausente, inválido o vencido. Delega al flujo de sesión/login ya existente.
- `403 Forbidden`: el usuario autenticado no tiene permiso de administrador.
- `400 Bad Request`: datos inválidos o regla de negocio incumplida. Las reglas de negocio usan `code: "BUSINESS_RULE_VIOLATION"` y un `message` legible. Por ejemplo, código duplicado o categoría/unidad inexistente.
- Otros errores: conserva el tratamiento común de errores de red/servidor de la app.

No dependas de un formato fijo para errores de validación de campos; muestra los mensajes disponibles o un mensaje general si la respuesta no se puede interpretar.
