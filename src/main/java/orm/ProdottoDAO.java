package orm;

import domainModel.Prodotto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProdottoDAO {

    public Prodotto findById(int id) throws SQLException {
        String query = "SELECT id, nome, categoria, prezzo, disponibilita FROM prodotto WHERE id = ?";
        try (Connection connection = ConnectionManager.getInstance().getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, id);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    int productId = resultSet.getInt("id");
                    String nome = resultSet.getString("nome");
                    String categoria = resultSet.getString("categoria");
                    double prezzo = resultSet.getDouble("prezzo");
                    int disponibilita = resultSet.getInt("disponibilita");
                    return new Prodotto(productId, nome, categoria, prezzo, disponibilita);
                }
            }
        }
        return null;
    }

    public List<Prodotto> findAll() throws SQLException {
        List<Prodotto> prodotti = new ArrayList<>();
        String query = "SELECT id, nome, categoria, prezzo, disponibilita FROM prodotto ORDER BY id";
        try (Connection connection = ConnectionManager.getInstance().getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query);
             ResultSet resultSet = preparedStatement.executeQuery()) {
            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                String nome = resultSet.getString("nome");
                String categoria = resultSet.getString("categoria");
                double prezzo = resultSet.getDouble("prezzo");
                int disponibilita = resultSet.getInt("disponibilita");
                prodotti.add(new Prodotto(id, nome, categoria, prezzo, disponibilita));
            }
        }
        return prodotti;
    }

    public void add(Prodotto p) throws SQLException {
        String query = "INSERT INTO prodotto (nome, categoria, prezzo, disponibilita) VALUES (?, ?, ?, ?)";
        try (Connection connection = ConnectionManager.getInstance().getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            preparedStatement.setString(1, p.getNome());
            preparedStatement.setString(2, p.getCategoria());
            preparedStatement.setDouble(3, p.getPrezzo());
            preparedStatement.setInt(4, p.getDisponibilita());
            preparedStatement.executeUpdate();
            try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                if (!generatedKeys.next()) {
                    throw new SQLException("Inserimento prodotto riuscito, ma il database non ha restituito l'id generato");
                }
                p.setId(generatedKeys.getInt(1));
            }
        }
    }

    public void update(Prodotto p) throws SQLException {
        String query = "UPDATE prodotto SET nome = ?, categoria = ?, prezzo = ?, disponibilita = ? WHERE id = ?";
        try (Connection connection = ConnectionManager.getInstance().getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, p.getNome());
            preparedStatement.setString(2, p.getCategoria());
            preparedStatement.setDouble(3, p.getPrezzo());
            preparedStatement.setInt(4, p.getDisponibilita());
            preparedStatement.setInt(5, p.getId());
            preparedStatement.executeUpdate();
        }
    }


    public void updateDisponibilita(int id, int nuovaDisponibilita) throws SQLException {
        String query = "UPDATE prodotto SET disponibilita = ? WHERE id = ?";
        try (Connection connection = ConnectionManager.getInstance().getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, nuovaDisponibilita);
            preparedStatement.setInt(2, id);
            preparedStatement.executeUpdate();
        }
    }


}
