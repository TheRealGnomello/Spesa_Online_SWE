package orm;

import domainModel.DettaglioOrdine;
import domainModel.Ordine;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class OrdineDAO {

    public void add(Ordine ordine, List<DettaglioOrdine> dettagli) throws SQLException {
        String ordineQuery = "INSERT INTO ordine "
                + "(indirizzo, stato, data_creazione, totale, id_cliente, id_fascia_oraria) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        String dettaglioQuery = "INSERT INTO dettaglio_ordine "
                + "(id_ordine, id_prodotto, quantita, prezzo_unitario) VALUES (?, ?, ?, ?)";

        try (Connection connection = ConnectionManager.getInstance().getConnection()) {
            connection.setAutoCommit(false);
            try {
                int ordineId;
                try (PreparedStatement statement = connection.prepareStatement(
                        ordineQuery, Statement.RETURN_GENERATED_KEYS)) {
                    statement.setString(1, ordine.getIndirizzo());
                    statement.setString(2, ordine.getStato().name());
                    statement.setTimestamp(3, java.sql.Timestamp.valueOf(ordine.getDataCreazione()));
                    statement.setDouble(4, ordine.getTotale());
                    statement.setInt(5, ordine.getCliente().getId());
                    statement.setInt(6, ordine.getFasciaOraria().getId());
                    statement.executeUpdate();

                    try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                        if (!generatedKeys.next()) {
                            throw new SQLException("Creazione ordine fallita: il database non ha restituito l'id.");
                        }
                        ordineId = generatedKeys.getInt(1);
                    }
                }

                try (PreparedStatement statement = connection.prepareStatement(dettaglioQuery)) {
                    for (DettaglioOrdine dettaglio : dettagli) {
                        statement.setInt(1, ordineId);
                        statement.setInt(2, dettaglio.getProdotto().getId());
                        statement.setInt(3, dettaglio.getQuantita());
                        statement.setDouble(4, dettaglio.getPrezzoUnitario());
                        statement.executeUpdate();
                    }
                }

                connection.commit();
                ordine.setId(ordineId);
            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }
                throw e;
            }
        }
    }
}
