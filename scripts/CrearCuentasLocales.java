import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.sql.*;
import java.util.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/** Crea cuentas por area solo en PostgreSQL local, sin modificar cuentas existentes. */
class CrearCuentasLocales {
    public static void main(String[] args) throws Exception {
        var directory = Path.of(".credenciales-locales");
        var password = Files.readString(directory.resolve("postgres-password.txt")).trim();
        var credentials = directory.resolve("cuentas-por-area.tsv");
        var rows = new ArrayList<String>();
        var random = new SecureRandom();
        var encoder = new BCryptPasswordEncoder();
        String[][] accounts = {
            {"developer", "DEVELOPER"}, {"admin", "ADMIN"}, {"gerente", "GERENTE"},
            {"administracion", "ADMINISTRACION"}, {"secretaria", "SECRETARIA"},
            {"jefe_ventas", "JEFE_VENTAS"}, {"jefe_almacen", "JEFE_ALMACEN"},
            {"almacenero", "ALMACENERO"}, {"encargado_planta", "ENCARGADO_PLANTA"},
            {"personal_planta", "PERSONAL_PLANTA"}, {"asistente_cantera", "ASISTENTE_CANTERA"},
            {"usuario", "USER"}
        };
        try (var connection = DriverManager.getConnection("jdbc:postgresql://localhost:5432/bulcartech", "postgres", password)) {
            connection.setAutoCommit(false);
            try {
                for (var account : accounts) {
                    try (var existing = connection.prepareStatement("select 1 from seguridad.usuarios where lower(username)=lower(?)")) {
                        existing.setString(1, account[0]);
                        try (var result = existing.executeQuery()) { if (result.next()) continue; }
                    }
                    byte[] bytes = new byte[18]; random.nextBytes(bytes);
                    String secret = "Aa9!" + HexFormat.of().formatHex(bytes);
                    try (var insert = connection.prepareStatement("insert into seguridad.usuarios(role_id,username,password_hash,activo,created_at,updated_at) select id,?,?,true,current_timestamp,current_timestamp from seguridad.roles where nombre=?")) {
                        insert.setString(1, account[0]); insert.setString(2, encoder.encode(secret)); insert.setString(3, account[1]);
                        if (insert.executeUpdate() != 1) throw new IllegalStateException("Rol inexistente: " + account[1]);
                    }
                    rows.add(account[0] + "\t" + secret + "\t" + account[1]);
                }
                // Guardar las claves antes del commit permite recuperarlas si se interrumpe la ejecucion.
                if (!Files.exists(credentials)) Files.writeString(credentials, "usuario\tcontrasena\trol\n", StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
                if (!rows.isEmpty()) Files.writeString(credentials, String.join("\n", rows) + "\n", StandardCharsets.UTF_8, StandardOpenOption.APPEND);
                connection.commit();
                System.out.println("Cuentas creadas: " + rows.size() + ". Credenciales: " + credentials);
            } catch (Exception exception) { connection.rollback(); throw exception; }
        }
    }
}
