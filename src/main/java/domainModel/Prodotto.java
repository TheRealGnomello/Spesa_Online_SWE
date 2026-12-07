package domainModel;

public class Prodotto {
    private int id;
    private String nome;
    private String categoria;
    private double prezzo;
    private int disponibilita;

    public Prodotto(int id, String nome, String categoria, double prezzo, int disponibilita) {
        this.id = id;
        this.nome = nome;
        this.categoria = categoria;
        this.prezzo = prezzo;
        this.disponibilita = disponibilita;

    }

    public Prodotto(String nome, String categoria, double prezzo, int disponibilita) {
        this.nome = nome;
        this.categoria = categoria;
        this.prezzo = prezzo;
        this.disponibilita = disponibilita;
    }

    public double getPrezzo() {
        return prezzo;
    }

    public int getDisponibilita() {
        return disponibilita;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setDisponibilita(int disponibilita) {
        this.disponibilita = disponibilita;
    }

    public void setPrezzo(double prezzo) {
        this.prezzo = prezzo;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }
}
