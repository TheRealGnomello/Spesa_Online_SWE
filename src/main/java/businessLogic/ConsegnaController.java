package businessLogic;

import domainModel.Ordine;
import domainModel.StatoOrdine;
import orm.OrdineDAO;

import java.sql.SQLException;
import java.util.List;

public class ConsegnaController {

    private final OrdineDAO ordineDAO;

    public ConsegnaController() {
        this.ordineDAO = new OrdineDAO();
    }

    public List<Ordine> getOrdiniDaConsegnare(StatoOrdine stato) {
        try {
            return ordineDAO.findByStato(stato);
        } catch (SQLException e) {
            throw new RuntimeException("Errore nel recupero degli ordini da consegnare.", e);
        }
    }

    public void prendiInCaricoConsegna(int idOrdine) {
        try {
            Ordine ordine = ordineDAO.findById(idOrdine);
            if (ordine == null || ordine.getStato() != StatoOrdine.PREPARATO) {
                throw new IllegalArgumentException("L'ordine non esiste o non è in stato PREPARATO.");
            }
            ordineDAO.updateStato(idOrdine, StatoOrdine.IN_CONSEGNA);
        } catch (SQLException e) {
            throw new RuntimeException("Errore nella presa in carico della consegna.", e);
        }
    }

    public void completaConsegna(int idOrdine) {
        try {
            Ordine ordine = ordineDAO.findById(idOrdine);
            if (ordine == null || ordine.getStato() != StatoOrdine.IN_CONSEGNA) {
                throw new IllegalArgumentException("L'ordine non esiste o non è in stato IN_CONSEGNA.");
            }
            ordineDAO.updateStato(idOrdine, StatoOrdine.CONSEGNATO);
        } catch (SQLException e) {
            throw new RuntimeException("Errore nel completamento della consegna.", e);
        }
    }
}