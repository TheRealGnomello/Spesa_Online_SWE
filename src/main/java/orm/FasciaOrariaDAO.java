package orm;

import domainModel.FasciaOraria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class FasciaOrariaDAO {

    public List<FasciaOraria> findAll() throws SQLException {
        List<FasciaOraria> fasceOrarie = new ArrayList<>();
        String query = "SELECT id, data, ora_inizio, ora_fine, capienza_max, ordini_prenotati FROM fascia_oraria ORDER BY data, ora_inizio";
        try (Connection connection = ConnectionManager.getInstance().getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query);
             ResultSet resultSet = preparedStatement.executeQuery()) {
            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                java.sql.Date sqlDate = resultSet.getDate("data");
                java.sql.Time sqlOraInizio = resultSet.getTime("ora_inizio");
                java.sql.Time sqlOraFine = resultSet.getTime("ora_fine");
                int capienzaMax = resultSet.getInt("capienza_max");
                int ordiniPrenotati = resultSet.getInt("ordini_prenotati");

                FasciaOraria fasciaOraria = new FasciaOraria(id, sqlDate.toLocalDate(), sqlOraInizio.toLocalTime(), sqlOraFine.toLocalTime(), capienzaMax, ordiniPrenotati);
                fasceOrarie.add(fasciaOraria);
            }
        }
        return fasceOrarie;
    }

    public FasciaOraria findById(int id) throws SQLException {
        String query = "SELECT id, data, ora_inizio, ora_fine, capienza_max, ordini_prenotati FROM fascia_oraria WHERE id = ?";
        try (Connection connection = ConnectionManager.getInstance().getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, id);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    java.sql.Date sqlDate = resultSet.getDate("data");
                    java.sql.Time sqlOraInizio = resultSet.getTime("ora_inizio");
                    java.sql.Time sqlOraFine = resultSet.getTime("ora_fine");
                    int capienzaMax = resultSet.getInt("capienza_max");
                    int ordiniPrenotati = resultSet.getInt("ordini_prenotati");

                    return new FasciaOraria(id, sqlDate.toLocalDate(), sqlOraInizio.toLocalTime(), sqlOraFine.toLocalTime(), capienzaMax, ordiniPrenotati);
                }
            }
        }
        return null;
    }


    public void add(FasciaOraria f) throws SQLException {
        String query = "INSERT INTO fascia_oraria (data, ora_inizio, ora_fine, capienza_max, ordini_prenotati) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = ConnectionManager.getInstance().getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            preparedStatement.setDate(1, java.sql.Date.valueOf(f.getData()));
            preparedStatement.setTime(2, java.sql.Time.valueOf(f.getOraInizio()));
            preparedStatement.setTime(3, java.sql.Time.valueOf(f.getOraFine()));
            preparedStatement.setInt(4, f.getCapienzaMax());
            preparedStatement.setInt(5, f.getOrdiniPrenotati());
            preparedStatement.executeUpdate();
            try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                if (!generatedKeys.next()) {
                    throw new SQLException("Inserimento fascia oraria riuscito, ma il database non ha restituito l'id generato");
                }
                f.setId(generatedKeys.getInt(1));
            }
        }
    }



    public void updateOrdiniPrenotati(int id, int ordiniPrenotati) throws SQLException {
        String query = "UPDATE fascia_oraria SET ordini_prenotati = ? WHERE id = ?";
        try (Connection connection = ConnectionManager.getInstance().getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, ordiniPrenotati);
            preparedStatement.setInt(2, id);
            preparedStatement.executeUpdate();
        }
    }

    public void update(FasciaOraria f) throws SQLException {
        String query = "UPDATE fascia_oraria SET data = ?, ora_inizio = ?, ora_fine = ?, capienza_max = ?, ordini_prenotati = ? WHERE id = ?";
        try (Connection connection = ConnectionManager.getInstance().getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setDate(1, java.sql.Date.valueOf(f.getData()));
            preparedStatement.setTime(2, java.sql.Time.valueOf(f.getOraInizio()));
            preparedStatement.setTime(3, java.sql.Time.valueOf(f.getOraFine()));
            preparedStatement.setInt(4, f.getCapienzaMax());
            preparedStatement.setInt(5, f.getOrdiniPrenotati());
            preparedStatement.setInt(6, f.getId());
            preparedStatement.executeUpdate();
        }
    }





}
