package businessLogic;

import domainModel.Prodotto;
import orm.ProdottoDAO;

import java.sql.SQLException;
import java.util.List;

public class CatalogoController {
    private final ProdottoDAO prodottoDAO;

    public CatalogoController() {
        this.prodottoDAO = new ProdottoDAO();
    }

    public List<Prodotto> getCatalogo() {
        try {
            return prodottoDAO.findAll();
        } catch (SQLException e) {
            throw new RuntimeException("Errore nel recupero del catalogo.", e);
        }
    }

    public void aggiungiProdotto(String nome, String categoria, double prezzo, int disponibilita) {
        validaProdotto(nome, categoria, prezzo, disponibilita);
        String nomeNormalizzato = nome.trim();
        String categoriaNormalizzata = categoria.trim();
        try {
            for (Prodotto p : prodottoDAO.findAll()) {
                if (p.getNome() != null && p.getNome().trim().equalsIgnoreCase(nomeNormalizzato)) {
                    throw new IllegalArgumentException("Esiste già un prodotto con questo nome.");
                }
            }
            prodottoDAO.add(new Prodotto(nomeNormalizzato, categoriaNormalizzata, prezzo, disponibilita));
        } catch (SQLException e) {
            throw new RuntimeException("Errore nell'inserimento del prodotto.", e);
        }
    }

    public void modificaProdotto(Prodotto p) {
        if (p == null) {
            throw new IllegalArgumentException("Prodotto non valido.");
        }
        validaProdotto(p.getNome(), p.getCategoria(), p.getPrezzo(), p.getDisponibilita());
        p.setNome(p.getNome().trim());
        p.setCategoria(p.getCategoria().trim());
        try {
            if (p.getId() <= 0) {
                throw new IllegalArgumentException("Prodotto non valido.");
            }
            if (prodottoDAO.findById(p.getId()) == null) {
                throw new IllegalArgumentException("Prodotto non trovato nel catalogo.");
            }
            for (Prodotto altro : prodottoDAO.findAll()) {
                if (altro.getId() != p.getId()
                        && altro.getNome() != null
                        && altro.getNome().trim().equalsIgnoreCase(p.getNome())) {
                    throw new IllegalArgumentException("Esiste già un altro prodotto con questo nome.");
                }
            }
            prodottoDAO.update(p);
        } catch (SQLException e) {
            throw new RuntimeException("Errore nella modifica del prodotto.", e);
        }
    }

    private void validaProdotto(String nome, String categoria, double prezzo, int disponibilita) {
        if (nome == null || nome.isBlank() || categoria == null || categoria.isBlank()) {
            throw new IllegalArgumentException("Nome e categoria sono obbligatori.");
        }
        if (!Double.isFinite(prezzo) || prezzo <= 0) {
            throw new IllegalArgumentException("Il prezzo deve essere maggiore di zero.");
        }
        if (disponibilita < 0) {
            throw new IllegalArgumentException("La disponibilità non può essere negativa.");
        }
    }
}