# Inicio de sesión de Android

## Endpoint

`POST /api/android/v1/auth/login`

La solicitud debe usar `Content-Type: application/json`:

```json
{
  "username": "usuario",
  "password": "contraseña"
}
```

Una respuesta `200 OK` contiene un token Bearer válido durante el número de segundos indicado en `expiresIn`:

```json
{
  "accessToken": "<token>",
  "tokenType": "Bearer",
  "expiresIn": 1800,
  "user": {
    "id": 42,
    "username": "usuario",
    "role": "PRODUCCION"
  }
}
```

Las credenciales incorrectas devuelven `401 Unauthorized`:

```json
{
  "code": "INVALID_CREDENTIALS",
  "message": "Usuario o contraseña incorrectos."
}
```

En las solicitudes protegidas, Android enviará `Authorization: Bearer <accessToken>`. Los tokens duran 30 minutos por defecto. Esta primera etapa no incluye renovación ni revocación de tokens; al vencer, el usuario deberá iniciar sesión de nuevo.

## Clave de firma

Configura `ANDROID_JWT_SECRET` como Base64 de una clave aleatoria de al menos 32 bytes. Por ejemplo, OpenSSL puede generarla con `openssl rand -base64 32`. No guardes esta clave en el repositorio. Configura `ANDROID_JWT_ACCESS_TOKEN_TTL_SECONDS` para cambiar la duración.

Si no se configura la clave, la aplicación genera una clave temporal al arrancar y registra una advertencia. En ese modo, los tokens dejan de ser válidos al reiniciar Spring. En producción, configura siempre una clave estable y sirve la API mediante HTTPS.
