package businessLogic;

import domainModel.FasciaOraria;
import orm.FasciaOrariaDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

public class FasciaOrariaController {

    private final FasciaOrariaDAO fasciaOrariaDAO;

    public FasciaOrariaController() {
        this.fasciaOrariaDAO = new FasciaOrariaDAO();
    }

    public List<FasciaOraria> getFasceOrarieDisponibili() {
        try {
            LocalDate oggi = LocalDate.now();
            return fasciaOrariaDAO.findAll().stream()
                    .filter(FasciaOraria::isDisponibile)
                    .filter(fascia -> fascia.getData() != null && !fascia.getData().isBefore(oggi))
                    .collect(Collectors.toList());
        } catch (SQLException e) {
            throw new RuntimeException("Errore durante il recupero delle fasce orarie disponibili.", e);
        }
    }

    public void creaFasciaOraria(LocalDate data, LocalTime oraInizio, LocalTime oraFine, int capienzaMax) {
        if (data == null || oraInizio == null || oraFine == null) {
            throw new IllegalArgumentException("Data e orari non possono essere nulli.");
        }
        if (data.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La data della fascia oraria non può essere nel passato.");
        }
        if (!oraInizio.isBefore(oraFine)) {
            throw new IllegalArgumentException("L'orario di inizio deve essere precedente all'orario di fine.");
        }
        if (capienzaMax <= 0) {
            throw new IllegalArgumentException("La capienza massima deve essere un numero positivo.");
        }
        try {
            FasciaOraria nuovaFascia = new FasciaOraria(data, oraInizio, oraFine, capienzaMax, 0);
            for (FasciaOraria esistente : fasciaOrariaDAO.findAll()) {
                if (data.equals(esistente.getData())
                        && oraInizio.equals(esistente.getOraInizio())
                        && oraFine.equals(esistente.getOraFine())) {
                    throw new IllegalArgumentException("Esiste già una fascia oraria con questi data e orari.");
                }
            }
            fasciaOrariaDAO.add(nuovaFascia);
        } catch (SQLException e) {
            throw new RuntimeException("Errore durante la creazione della fascia oraria.", e);
        }
    }

}
