package businessLogic;

import domainModel.DettaglioOrdine;
import domainModel.FasciaOraria;
import domainModel.Ordine;
import domainModel.Prodotto;
import domainModel.StatoOrdine;
import domainModel.Utente;
import orm.FasciaOrariaDAO;
import orm.OrdineDAO;
import orm.ProdottoDAO;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrdineController {
    private final OrdineDAO ordineDAO;
    private final ProdottoDAO prodottoDAO;
    private final FasciaOrariaDAO fasciaOrariaDAO;

    public OrdineController() {
        this.ordineDAO = new OrdineDAO();
        this.prodottoDAO = new ProdottoDAO();
        this.fasciaOrariaDAO = new FasciaOrariaDAO();
    }

    public Ordine creaOrdine(int idCliente, List<DettaglioOrdine> dettagli, int idFasciaOraria, String indirizzo) {
        if (dettagli == null || dettagli.isEmpty()) {
            throw new IllegalArgumentException("Il carrello è vuoto.");
        }
        if (indirizzo == null || indirizzo.isBlank()) {
            throw new IllegalArgumentException("Inserire un indirizzo di consegna valido.");
        }

        try {
            FasciaOraria fascia = fasciaOrariaDAO.findById(idFasciaOraria);
            if (fascia == null) {
                throw new IllegalArgumentException("Fascia oraria non trovata.");
            }
            if (!fascia.isDisponibile()) {
                throw new IllegalArgumentException("La fascia oraria selezionata è piena.");
            }

            List<DettaglioOrdine> dettagliValidati = new ArrayList<>();
            List<Prodotto> prodottiDaAggiornare = new ArrayList<>();

            for (DettaglioOrdine d : dettagli) {
                if (d == null || d.getProdotto() == null || d.getQuantita() <= 0) {
                    throw new IllegalArgumentException("Articolo non valido nel carrello.");
                }
                Prodotto prodottoDb = prodottoDAO.findById(d.getProdotto().getId());
                if (prodottoDb == null) {
                    throw new IllegalArgumentException("Prodotto non presente nel catalogo.");
                }
                if (prodottoDb.getDisponibilita() < d.getQuantita()) {
                    throw new IllegalArgumentException("Disponibilità insufficiente per: " + prodottoDb.getNome());
                }

                dettagliValidati.add(new DettaglioOrdine(prodottoDb, d.getQuantita(), prodottoDb.getPrezzo()));
                prodottoDb.setDisponibilita(prodottoDb.getDisponibilita() - d.getQuantita());
                prodottiDaAggiornare.add(prodottoDb);
            }

            Utente cliente = new Utente(idCliente, null, null, null, "CLIENTE");
            Ordine ordine = new Ordine(
                    indirizzo.trim(),
                    StatoOrdine.CONFERMATO,
                    LocalDateTime.now(),
                    0.0,
                    cliente,
                    fascia,
                    dettagliValidati
            );
            ordine.calcolaTotale();

            ordineDAO.add(ordine, dettagliValidati);

            for (Prodotto p : prodottiDaAggiornare) {
                prodottoDAO.updateDisponibilita(p.getId(), p.getDisponibilita());
            }
            fasciaOrariaDAO.updateOrdiniPrenotati(fascia.getId(), fascia.getOrdiniPrenotati() + 1);

            return ordine;
        } catch (SQLException e) {
            throw new RuntimeException("Errore durante la creazione dell'ordine.", e);
        }
    }

    public List<Ordine> getOrdiniCliente(int idCliente) {
        try {
            return ordineDAO.findByCliente(idCliente);
        } catch (SQLException e) {
            throw new RuntimeException("Errore nel recupero degli ordini del cliente.", e);
        }
    }

    public Ordine getDettagliOrdine(int idOrdine, int idCliente) {
        try {
            Ordine ordine = ordineDAO.findById(idOrdine);
            if (ordine == null || ordine.getCliente() == null || ordine.getCliente().getId() != idCliente) {
                throw new IllegalArgumentException("Ordine non trovato tra gli ordini del cliente.");
            }
            return ordine;
        } catch (SQLException e) {
            throw new RuntimeException("Errore nel recupero dei dettagli dell'ordine.", e);
        }
    }

    public void annullaOrdine(int idOrdine, int idCliente) {
        try {
            Ordine ordine = ordineDAO.findById(idOrdine);
            if (ordine == null || ordine.getCliente() == null || ordine.getCliente().getId() != idCliente) {
                throw new IllegalArgumentException("Ordine non trovato tra gli ordini del cliente.");
            }
            if (ordine.getStato() != StatoOrdine.CONFERMATO) {
                throw new IllegalArgumentException("Impossibile annullare l'ordine: stato attuale " + ordine.getStato());
            }

            ordineDAO.updateStato(idOrdine, StatoOrdine.ANNULLATO);

            if (ordine.getDettagliOrdine() != null) {
                for (DettaglioOrdine d : ordine.getDettagliOrdine()) {
                    Prodotto prodottoDb = prodottoDAO.findById(d.getProdotto().getId());
                    if (prodottoDb != null) {
                        prodottoDAO.updateDisponibilita(
                                prodottoDb.getId(),
                                prodottoDb.getDisponibilita() + d.getQuantita()
                        );
                    }
                }
            }

            FasciaOraria fascia = fasciaOrariaDAO.findById(ordine.getFasciaOraria().getId());
            if (fascia != null && fascia.getOrdiniPrenotati() > 0) {
                fasciaOrariaDAO.updateOrdiniPrenotati(fascia.getId(), fascia.getOrdiniPrenotati() - 1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Errore durante l'annullamento dell'ordine.", e);
        }
    }

    public List<Ordine> getOrdiniPerStato(StatoOrdine stato) {
        try {
            return ordineDAO.findByStato(stato);
        } catch (SQLException e) {
            throw new RuntimeException("Errore nel recupero degli ordini per stato.", e);
        }
    }

    public void prendiInCaricoPreparazione(int idOrdine) {
        try {
            Ordine ordine = ordineDAO.findById(idOrdine);
            if (ordine == null || ordine.getStato() != StatoOrdine.CONFERMATO) {
                throw new IllegalArgumentException("L'ordine non esiste o non è in stato CONFERMATO.");
            }
            ordineDAO.updateStato(idOrdine, StatoOrdine.IN_PREPARAZIONE);
        } catch (SQLException e) {
            throw new RuntimeException("Errore nella presa in carico dell'ordine.", e);
        }
    }

    public void completaPreparazione(int idOrdine) {
        try {
            Ordine ordine = ordineDAO.findById(idOrdine);
            if (ordine == null || ordine.getStato() != StatoOrdine.IN_PREPARAZIONE) {
                throw new IllegalArgumentException("L'ordine non esiste o non è in stato IN_PREPARAZIONE.");
            }
            ordineDAO.updateStato(idOrdine, StatoOrdine.PREPARATO);
        } catch (SQLException e) {
            throw new RuntimeException("Errore nel completamento della preparazione.", e);
        }
    }
}