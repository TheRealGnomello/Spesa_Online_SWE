import orm.ConnectionManager;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;

public class DataBaseResetter {

    public static void main(String[] args) {
        try {
            reset();
            System.out.println("Database azzerato con successo.");
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    public static void reset() {
        try (Connection connection = ConnectionManager.getInstance().getConnection();
             Statement statement = connection.createStatement()) {
            eseguiSql(statement, "sql/reset.sql");
            eseguiSql(statement, "sql/schema.sql");
            eseguiSql(statement, "sql/default.sql");
        } catch (Exception e) {
            throw new RuntimeException("Errore durante l'azzeramento del database: " + e.getMessage(), e);
        }
    }

    private static void eseguiSql(Statement statement, String nomeFile) throws Exception {
        try (InputStream input = DataBaseResetter.class.getClassLoader().getResourceAsStream(nomeFile)) {
            if (input == null) {
                throw new IllegalArgumentException("File SQL non trovato: " + nomeFile);
            }

            String sql = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            for (String comando : sql.split(";")) {
                String comandoPulito = comando.trim();
                if (!comandoPulito.isEmpty()) {
                    statement.execute(comandoPulito);
                }
            }
        }
    }
}