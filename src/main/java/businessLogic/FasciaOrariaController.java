package businessLogic;

import domainModel.FasciaOraria;
import orm.FasciaOrariaDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class FasciaOrariaController {

    private final FasciaOrariaDAO fasciaOrariaDAO;

    public FasciaOrariaController() {
        this.fasciaOrariaDAO = new FasciaOrariaDAO();
    }

    public List<FasciaOraria> getFasceOrarieDisponibili() {
        try {
            List<FasciaOraria> disponibili = new ArrayList<>();
            for (FasciaOraria fascia : fasciaOrariaDAO.findAll()) {
                if (fascia.isDisponibile()) {
                    disponibili.add(fascia);
                }
            }
            return disponibili;
        } catch (SQLException e) {
            throw new RuntimeException("Errore nel recupero delle fasce orarie disponibili.", e);
        }
    }

    public void creaFasciaOraria(LocalDate data, LocalTime oraInizio, LocalTime oraFine, int capienzaMax) {
        if (data == null || oraInizio == null || oraFine == null) {
            throw new IllegalArgumentException("Data e orari sono obbligatori.");
        }
        if (capienzaMax <= 0 || !oraFine.isAfter(oraInizio)) {
            throw new IllegalArgumentException("Parametri non validi: controllare orari e capienza massima.");
        }
        try {
            for (FasciaOraria esistente : fasciaOrariaDAO.findAll()) {
                if (esistente.getData().equals(data)
                        && esistente.getOraInizio().equals(oraInizio)
                        && esistente.getOraFine().equals(oraFine)) {
                    throw new IllegalArgumentException("Esiste già una fascia oraria identica per la stessa data e intervallo.");
                }
            }
            FasciaOraria nuovaFascia = new FasciaOraria(data, oraInizio, oraFine, capienzaMax, 0);
            fasciaOrariaDAO.add(nuovaFascia);
        } catch (SQLException e) {
            throw new RuntimeException("Errore nella creazione della fascia oraria.", e);
        }
    }

    public void modificaFasciaOraria(FasciaOraria f) {
        if (f == null || f.getData() == null || f.getOraInizio() == null || f.getOraFine() == null) {
            throw new IllegalArgumentException("Fascia oraria non valida.");
        }
        if (f.getCapienzaMax() <= 0 || !f.getOraFine().isAfter(f.getOraInizio())) {
            throw new IllegalArgumentException("Parametri non validi: controllare orari e capienza massima.");
        }
        try {
            FasciaOraria esistente = fasciaOrariaDAO.findById(f.getId());
            if (esistente == null) {
                throw new IllegalArgumentException("Fascia oraria non trovata.");
            }
            if (f.getCapienzaMax() < esistente.getOrdiniPrenotati()) {
                throw new IllegalArgumentException("La capienza massima non può essere inferiore agli ordini già prenotati.");
            }
            for (FasciaOraria altra : fasciaOrariaDAO.findAll()) {
                if (altra.getId() != f.getId()
                        && altra.getData().equals(f.getData())
                        && altra.getOraInizio().equals(f.getOraInizio())
                        && altra.getOraFine().equals(f.getOraFine())) {
                    throw new IllegalArgumentException("Esiste già una fascia oraria identica per la stessa data e intervallo.");
                }
            }
            fasciaOrariaDAO.update(f);
        } catch (SQLException e) {
            throw new RuntimeException("Errore nella modifica della fascia oraria.", e);
        }
    }
}