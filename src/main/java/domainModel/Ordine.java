package domainModel;

import java.time.LocalDateTime;
import java.util.List;

public class Ordine {
    private int id;
    private String indirizzo;
    private StatoOrdine stato;
    private LocalDateTime dataCreazione;
    private double totale;
    private Utente cliente;
    private FasciaOraria fasciaOraria;
    private List<DettaglioOrdine> dettagliOrdine;

    public Ordine(int id, String indirizzo, StatoOrdine stato, LocalDateTime dataCreazione, double totale, Utente cliente, FasciaOraria fasciaOraria, List<DettaglioOrdine> dettagliOrdine) {
        this.id = id;
        this.indirizzo = indirizzo;
        this.stato = stato;
        this.dataCreazione = dataCreazione;
        this.totale = totale;
        this.cliente = cliente;
        this.fasciaOraria = fasciaOraria;
        this.dettagliOrdine = dettagliOrdine;
    }

    public Ordine(String indirizzo, StatoOrdine stato, LocalDateTime dataCreazione, double totale, Utente cliente, FasciaOraria fasciaOraria, List<DettaglioOrdine> dettagliOrdine) {
        this.indirizzo = indirizzo;
        this.stato = stato;
        this.dataCreazione = dataCreazione;
        this.totale = totale;
        this.cliente = cliente;
        this.fasciaOraria = fasciaOraria;
        this.dettagliOrdine = dettagliOrdine;
    }

    public double calcolaTotale() {
        if (dettagliOrdine == null) {
            throw new IllegalStateException("I dettagli dell'ordine non sono impostati");
        }

        double nuovoTotale = 0.0;
        for (DettaglioOrdine dettaglio : dettagliOrdine) {
            nuovoTotale += dettaglio.getSubTotale();
        }

        totale = nuovoTotale;
        return totale;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setIndirizzo(String indirizzo) {
        this.indirizzo = indirizzo;
    }

    public void setStato(StatoOrdine stato) {
        this.stato = stato;
    }

    public void setDataCreazione(LocalDateTime dataCreazione) {
        this.dataCreazione = dataCreazione;
    }

    public void setTotale(double totale) {
        this.totale = totale;
    }

    public void setCliente(Utente cliente) {
        this.cliente = cliente;
    }

    public void setFasciaOraria(FasciaOraria fasciaOraria) {
        this.fasciaOraria = fasciaOraria;
    }

    public void setDettagliOrdine(List<DettaglioOrdine> dettagliOrdine) {
        this.dettagliOrdine = dettagliOrdine;
    }

    public String getIndirizzo() {
        return indirizzo;
    }

    public StatoOrdine getStato() {
        return stato;
    }

    public LocalDateTime getDataCreazione() {
        return dataCreazione;
    }

    public double getTotale() {
        return totale;
    }

    public Utente getCliente() {
        return cliente;
    }

    public FasciaOraria getFasciaOraria() {
        return fasciaOraria;
    }

    public List<DettaglioOrdine> getDettagliOrdine() {
        return dettagliOrdine;
    }
}
