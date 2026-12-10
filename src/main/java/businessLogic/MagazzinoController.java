package businessLogic;

import domainModel.Prodotto;
import orm.ProdottoDAO;

import java.sql.SQLException;

public class MagazzinoController {

    private final ProdottoDAO prodottoDAO;

    public MagazzinoController() {
        this.prodottoDAO = new ProdottoDAO();
    }

    public void aggiornaDisponibilita(int idProdotto, int nuovaQuantita) {
        if (nuovaQuantita < 0) {
            throw new IllegalArgumentException("La quantità disponibile non può essere negativa.");
        }
        try {
            Prodotto prodotto = prodottoDAO.findById(idProdotto);
            if (prodotto == null) {
                throw new IllegalArgumentException("Prodotto non trovato.");
            }
            prodottoDAO.updateDisponibilita(idProdotto, nuovaQuantita);
        } catch (SQLException e) {
            throw new RuntimeException("Errore nell'aggiornamento della disponibilità del prodotto.", e);
        }
    }

    public boolean verificaDisponibilita(int idProdotto, int quantitaRichiesta) {
        if (quantitaRichiesta <= 0) {
            throw new IllegalArgumentException("La quantità richiesta deve essere maggiore di zero.");
        }
        try {
            Prodotto prodotto = prodottoDAO.findById(idProdotto);
            if (prodotto == null) {
                throw new IllegalArgumentException("Prodotto non trovato.");
            }
            return prodotto.getDisponibilita() >= quantitaRichiesta;
        } catch (SQLException e) {
            throw new RuntimeException("Errore nella verifica della disponibilità del prodotto.", e);
        }
    }
}