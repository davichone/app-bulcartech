# Correcciones de seguridad y datos

Cambios aplicados exclusivamente en `rama-bryan`.

- Las claves de base de datos, Mercado Pago y Factiliza se obtienen de variables de entorno o del archivo local `.env.local`, excluido de Git. Copiar `.env.example` y completar los valores al instalar. Ejecutar desde la raíz del proyecto para cargar ese archivo; en otros directorios, proporcionar las variables de entorno. El archivo no se incluye en el JAR.
- Se ignora `X-Forwarded-For` salvo que la conexión proceda de un proxy configurado explícitamente en `LOGIN_TRUSTED_PROXIES` (direcciones o redes CIDR separadas por comas). Se recorre la cadena desde el proxy más cercano, hasta la primera dirección no confiable. La configuración predeterminada no confía en proxies.
- Los intentos fallidos de acceso se guardan en `seguridad.login_attempts`, con claves de dirección resumidas mediante SHA-256. Persisten entre reinicios, bloquean durante quince minutos desde el quinto fallo y caducan con limpieza periódica. Al iniciar se crea la tabla y su índice si faltan; el usuario de base de datos necesita permiso para crearlos. No se cambian las tablas de negocio.
- Una compra rechaza documentos repetidos del mismo proveedor, tipo, serie y número. El tipo y la serie se comparan sin distinguir mayúsculas y sin espacios exteriores; el número conserva sus ceros iniciales. El bloqueo transaccional del proveedor protege también solicitudes simultáneas realizadas mediante el servicio. No se eliminan documentos históricos.
- Crear un cliente o proveedor con un documento existente exige marcar la opción de vincular sus datos registrados. Vincular conserva los datos de la persona existente. Editar comprueba la identidad de la persona contra el registro almacenado y rechaza cambios del identificador oculto.
- Un desarrollador no puede retirarse su propio rol, incluso para convertirse en administrador.
- Un fallo al descargar el catálogo de ubicaciones permite guardar sin ubicación o conservar la registrada. Se muestra el aviso y el servidor sigue validando los datos enviados.

## Credenciales previamente expuestas

Retirar secretos del código no los revoca ni los elimina del historial de Git. Deben rotarse en Neon, Mercado Pago y Factiliza y actualizarse en `.env.local` o en las variables del despliegue. Esta corrección no modifica el historial ni las ramas `main` y académica.

## Alcance

Estas correcciones no incorporan el flujo pendiente de órdenes de producción, adelantos y cierre descrito en Bizagi. Ese flujo requiere una implementación propia.
