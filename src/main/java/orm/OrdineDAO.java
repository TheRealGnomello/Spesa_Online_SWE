package orm;

import domainModel.DettaglioOrdine;
import domainModel.FasciaOraria;
import domainModel.Ordine;
import domainModel.Prodotto;
import domainModel.StatoOrdine;
import domainModel.Utente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrdineDAO {

    private static final String BASE_SELECT =
            "SELECT o.id, o.indirizzo, o.stato, o.data_creazione, o.totale, " +
                    "u.id AS u_id, u.nome AS u_nome, u.email AS u_email, u.ruolo AS u_ruolo, " +
                    "f.id AS f_id, f.data AS f_data, f.ora_inizio AS f_ora_inizio, f.ora_fine AS f_ora_fine, " +
                    "f.capienza_max AS f_capienza_max, f.ordini_prenotati AS f_ordini_prenotati " +
                    "FROM ordine o " +
                    "JOIN utente u ON o.id_cliente = u.id " +
                    "JOIN fascia_oraria f ON o.id_fascia_oraria = f.id ";

    public void add(Ordine o, List<DettaglioOrdine> dettagli) throws SQLException {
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
                    statement.setString(1, o.getIndirizzo());
                    statement.setString(2, o.getStato().name());
                    statement.setTimestamp(3, java.sql.Timestamp.valueOf(o.getDataCreazione()));
                    statement.setDouble(4, o.getTotale());
                    statement.setInt(5, o.getCliente().getId());
                    statement.setInt(6, o.getFasciaOraria().getId());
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
                o.setId(ordineId);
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

    public List<Ordine> findByCliente(int idCliente) throws SQLException {
        String query = BASE_SELECT + "WHERE o.id_cliente = ? ORDER BY o.data_creazione DESC, o.id DESC";
        List<Ordine> ordini = new ArrayList<>();
        try (Connection connection = ConnectionManager.getInstance().getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, idCliente);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    ordini.add(mapRowToOrdine(connection, resultSet));
                }
            }
        }
        return ordini;
    }

    public List<Ordine> findByStato(StatoOrdine stato) throws SQLException {
        String query = BASE_SELECT + "WHERE o.stato = ? ORDER BY f.data, f.ora_inizio, o.id";
        List<Ordine> ordini = new ArrayList<>();
        try (Connection connection = ConnectionManager.getInstance().getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, stato.name());
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    ordini.add(mapRowToOrdine(connection, resultSet));
                }
            }
        }
        return ordini;
    }

    public void updateStato(int idOrdine, StatoOrdine nuovoStato) throws SQLException {
        String query = "UPDATE ordine SET stato = ? WHERE id = ?";
        try (Connection connection = ConnectionManager.getInstance().getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, nuovoStato.name());
            preparedStatement.setInt(2, idOrdine);
            preparedStatement.executeUpdate();
        }
    }

    public Ordine findById(int idOrdine) throws SQLException {
        String query = BASE_SELECT + "WHERE o.id = ?";
        try (Connection connection = ConnectionManager.getInstance().getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, idOrdine);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRowToOrdine(connection, resultSet);
                }
            }
        }
        return null;
    }

    private Ordine mapRowToOrdine(Connection connection, ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String indirizzo = rs.getString("indirizzo");
        StatoOrdine stato = StatoOrdine.valueOf(rs.getString("stato"));
        LocalDateTime dataCreazione = rs.getTimestamp("data_creazione").toLocalDateTime();
        double totale = rs.getDouble("totale");

        Utente cliente = new Utente(
                rs.getInt("u_id"),
                rs.getString("u_nome"),
                rs.getString("u_email"),
                null,
                rs.getString("u_ruolo")
        );

        FasciaOraria fasciaOraria = new FasciaOraria(
                rs.getInt("f_id"),
                rs.getDate("f_data").toLocalDate(),
                rs.getTime("f_ora_inizio").toLocalTime(),
                rs.getTime("f_ora_fine").toLocalTime(),
                rs.getInt("f_capienza_max"),
                rs.getInt("f_ordini_prenotati")
        );

        List<DettaglioOrdine> dettagli = findDettagliByOrdine(connection, id);

        return new Ordine(id, indirizzo, stato, dataCreazione, totale, cliente, fasciaOraria, dettagli);
    }

    private List<DettaglioOrdine> findDettagliByOrdine(Connection connection, int idOrdine) throws SQLException {
        String query = "SELECT d.quantita, d.prezzo_unitario, " +
                "p.id AS p_id, p.nome AS p_nome, p.categoria AS p_categoria, " +
                "p.prezzo AS p_prezzo, p.disponibilita AS p_disponibilita " +
                "FROM dettaglio_ordine d " +
                "JOIN prodotto p ON d.id_prodotto = p.id " +
                "WHERE d.id_ordine = ?";
        List<DettaglioOrdine> dettagli = new ArrayList<>();

        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, idOrdine);
            try (ResultSet rs = preparedStatement.executeQuery()) {
                while (rs.next()) {
                    Prodotto prodotto = new Prodotto(
                            rs.getInt("p_id"),
                            rs.getString("p_nome"),
                            rs.getString("p_categoria"),
                            rs.getDouble("p_prezzo"),
                            rs.getInt("p_disponibilita")
                    );
                    dettagli.add(new DettaglioOrdine(
                            prodotto,
                            rs.getInt("quantita"),
                            rs.getDouble("prezzo_unitario")
                    ));
                }
            }
        }
        return dettagli;
    }
}