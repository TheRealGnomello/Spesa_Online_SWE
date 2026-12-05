package domainModel;

public class DettaglioOrdine {
    private Prodotto prodotto;
    private int quantita;
    private double prezzoUnitario;

    public DettaglioOrdine(Prodotto prodotto, int quantita, double prezzoUnitario) {
        this.prodotto = prodotto;
        this.quantita = quantita;
        this.prezzoUnitario = prezzoUnitario;
    }

    public Prodotto getProdotto() {
        return prodotto;
    }

    public void setProdotto(Prodotto prodotto) {
        this.prodotto = prodotto;
    }

    public int getQuantita() {
        return quantita;
    }

    public void setQuantita(int quantita) {
        this.quantita = quantita;
    }

    public double getPrezzoUnitario() {
        return prezzoUnitario;
    }

    public void setPrezzoUnitario(double prezzoUnitario) {
        this.prezzoUnitario = prezzoUnitario;
    }

    public double getSubTotale() {
        return quantita * prezzoUnitario;
    }
}
