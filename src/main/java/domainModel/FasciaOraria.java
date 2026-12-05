package domainModel;

import java.time.LocalDate;
import java.time.LocalTime;

public class FasciaOraria {
    private int id;
    private LocalDate data;
    private LocalTime oraInizio;
    private LocalTime oraFine;
    private int capienzaMax;
    private int ordiniPrenotati;

    public FasciaOraria(int id, LocalDate data, LocalTime oraInizio, LocalTime oraFine, int capienzaMax, int ordiniPrenotati) {
        this.id = id;
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.capienzaMax = capienzaMax;
        this.ordiniPrenotati = ordiniPrenotati;
    }

    public FasciaOraria(LocalDate data, LocalTime oraInizio, LocalTime oraFine, int capienzaMax, int ordiniPrenotati) {
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.capienzaMax = capienzaMax;
        this.ordiniPrenotati = ordiniPrenotati;
    }

    public boolean isDisponibile() {
        return ordiniPrenotati < capienzaMax;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public LocalTime getOraInizio() {
        return oraInizio;
    }

    public void setOraInizio(LocalTime oraInizio) {
        this.oraInizio = oraInizio;
    }

    public LocalTime getOraFine() {
        return oraFine;
    }

    public void setOraFine(LocalTime oraFine) {
        this.oraFine = oraFine;
    }

    public int getCapienzaMax() {
        return capienzaMax;
    }

    public void setCapienzaMax(int capienzaMax) {
        this.capienzaMax = capienzaMax;
    }

    public int getOrdiniPrenotati() {
        return ordiniPrenotati;
    }

    public void setOrdiniPrenotati(int ordiniPrenotati) {
        this.ordiniPrenotati = ordiniPrenotati;
    }
}
