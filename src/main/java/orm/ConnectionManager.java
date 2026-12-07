package orm;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConnectionManager {

    private static final ConnectionManager INSTANCE = new ConnectionManager();
    private final Properties properties = new Properties();

    private ConnectionManager() {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Errore nella lettura del file config.properties", e);
        }
    }

    public static ConnectionManager getInstance() {
        return INSTANCE;
    }

    public Connection getConnection() throws SQLException {
        String url = getConfigValue("DATABASE_URL", "db.url");
        String user = getConfigValue("DATABASE_USER", "db.user");
        String password = getConfigValue("DATABASE_PASSWORD", "db.password");

        return DriverManager.getConnection(url, user, password);
    }

    private String getConfigValue(String envName, String propKey) {
        String value = System.getenv(envName);
        if (value == null || value.isBlank()) {
            value = properties.getProperty(propKey);
        }
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Configurazione database mancante (" + propKey + "). " +
                            "Copia src/main/resources/config.properties.example in config.properties e inserisci le credenziali."
            );
        }
        return value.trim();
    }
}