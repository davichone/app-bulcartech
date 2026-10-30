# Política de contraseñas

Se aplica a todos los roles, incluido DEVELOPER, en el servidor al iniciar sesión y al cambiar la contraseña.

- De 12 a 64 caracteres, contando puntos de código Unicode.
- Una mayúscula, una minúscula, un número y un símbolo como mínimo. Los espacios se permiten, pero no cuentan como símbolo.
- Máximo 72 bytes UTF-8 por compatibilidad con BCrypt; se rechaza el exceso para evitar truncamientos.
- Sin caracteres de control, nombre de usuario ni patrones frecuentes como `password`, `contraseña`, `qwerty` y `123456`. Esta lista local no constituye una comprobación exhaustiva de filtraciones.
- Hash BCrypt con sal individual. Las contraseñas no se registran en logs ni se guardan en claro en la base de datos.
- El cambio en «Cambiar contraseña» exige la clave actual, confirmación y una clave diferente. Al confirmar se invalidan las sesiones y se solicita iniciar sesión nuevamente. Se conserva el rol y el estado de la cuenta.
- Continúan el bloqueo por intentos fallidos, la protección CSRF y los permisos por rol.

La mezcla de caracteres es una regla solicitada para este sistema. NIST SP 800-63B-4 recomienda un mínimo de quince caracteres para contraseñas como único factor, pero desaconseja exigir mezclas de caracteres: https://pages.nist.gov/800-63-4/sp800-63b.html. No se declara cumplimiento integral de esa norma.

## Actualización de cuentas existentes

Las contraseñas anteriores son hashes y no permiten comprobar retrospectivamente su longitud o composición. Se sustituyen una sola vez por claves aleatorias individuales conformes a la política, sin modificar roles, permisos ni estados activos/inactivos. No se ejecuta ningún restablecimiento automático al iniciar el programa.

La entrega local se encuentra en `.credenciales-locales/cuentas.tsv`, excluida de Git y del JAR. Contiene claves en claro para la entrega inicial: guardar en un gestor de contraseñas y eliminar el archivo al terminar la distribución. No compartir el archivo completo con cada usuario; entregar únicamente su propia clave. Cada usuario puede cambiarla desde su sesión.

Por preferencia de uso, el m?nimo local es de doce caracteres. Est? por debajo de los quince recomendados por NIST para autenticaci?n con contrase?a como ?nico factor. Las claves de entrega se generan con doce caracteres aleatorios.
