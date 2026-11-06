# API Android de inventario

Todas las rutas requieren `Authorization: Bearer <accessToken>` y el permiso de administrador.

## Productos

- `GET /api/android/v1/inventario/productos?search=<texto>`: lista productos por código, nombre o categoría. Si no se especifica `search`, devuelve todos.
- `GET /api/android/v1/inventario/productos/formulario`: devuelve categorías y unidades de medida para el formulario.
- `POST /api/android/v1/inventario/productos`: crea un producto y responde `201 Created`.
- `PUT /api/android/v1/inventario/productos/{id}`: actualiza un producto existente.

El cuerpo de creación y actualización es:

```json
{
  "codigo": "PRD-001",
  "nombre": "Producto de ejemplo",
  "categoriaId": 1,
  "unidadMedidaId": 1,
  "activo": true
}
```

## Stock

- `GET /api/android/v1/inventario/stock?search=<texto>`: devuelve almacenes activos y stock consolidado por producto. Cada producto incluye el total y la cantidad en cada almacén activo; las cantidades faltantes se devuelven como cero.

Los errores de reglas de negocio responden `400 Bad Request` con `code: BUSINESS_RULE_VIOLATION`. Las solicitudes inválidas responden con los errores de validación estándar de Spring.
