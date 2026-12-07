package orm;

import domainModel.Utente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UtenteDAO {

    public Utente findByEmail(String email) throws SQLException {
        String query = "SELECT id, nome, email, password, ruolo FROM utente WHERE email = ?";
        try (Connection connection = ConnectionManager.getInstance().getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, email);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    int id = resultSet.getInt("id");
                    String nome = resultSet.getString("nome");
                    String userEmail = resultSet.getString("email");
                    String password = resultSet.getString("password");
                    String ruolo = resultSet.getString("ruolo");
                    return new Utente(id, nome, userEmail, password, ruolo);
                }
            }
        }
        return null;
    }
}
