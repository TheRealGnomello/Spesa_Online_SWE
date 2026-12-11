package view;

import businessLogic.CatalogoController;
import businessLogic.ConsegnaController;
import businessLogic.FasciaOrariaController;
import businessLogic.LoginController;
import businessLogic.MagazzinoController;
import businessLogic.OrdineController;
import domainModel.DettaglioOrdine;
import domainModel.FasciaOraria;
import domainModel.Ordine;
import domainModel.Prodotto;
import domainModel.StatoOrdine;
import domainModel.Utente;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class InterfacciaCLI {

    private final Scanner scanner;
    private final LoginController loginController;
    private final CatalogoController catalogoController;
    private final MagazzinoController magazzinoController;
    private final FasciaOrariaController fasciaOrariaController;
    private final OrdineController ordineController;
    private final ConsegnaController consegnaController;

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    public InterfacciaCLI() {
        scanner = new Scanner(System.in);
        loginController = new LoginController();
        catalogoController = new CatalogoController();
        magazzinoController = new MagazzinoController();
        fasciaOrariaController = new FasciaOrariaController();
        ordineController = new OrdineController();
        consegnaController = new ConsegnaController();
    }

    public void avvia() {
        boolean esci = false;
        while (!esci) {
            System.out.println("\n==========================================");
            System.out.println("BENVENUTO IN SPESA ONLINE");
            System.out.println("==========================================");
            System.out.println("1. Accedi (Cliente / Gestore)");
            System.out.println("2. Terminale Addetto Preparazione");
            System.out.println("3. Terminale Addetto Consegna");
            System.out.println("0. Esci");

            int scelta = leggiIntero("Scelta: ");
            switch (scelta) {
                case 1 -> gestisciLogin();
                case 2 -> menuPreparazione();
                case 3 -> menuConsegna();
                case 0 -> {
                    System.out.println("Uscita dal sistema. Arrivederci!");
                    esci = true;
                }
                default -> System.out.println("Scelta non valida.");
            }
        }
    }

    private void gestisciLogin() {
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        try {
            Utente utente = loginController.login(email, password);
            if ("CLIENTE".equalsIgnoreCase(utente.getRuolo())) {
                menuCliente(utente);
            } else if ("GESTORE".equalsIgnoreCase(utente.getRuolo())) {
                menuGestore(utente);
            } else {
                System.out.println("Ruolo utente non riconosciuto: " + utente.getRuolo());
            }
        } catch (RuntimeException e) {
            System.out.println("Errore: " + e.getMessage());
        }
    }

    private void menuCliente(Utente cliente) {
        boolean logout = false;
        while (!logout) {
            System.out.println("\n==========================================");
            System.out.println("AREA CLIENTE - " + cliente.getNome());
            System.out.println("==========================================");
            System.out.println("1. Effettua una nuova spesa");
            System.out.println("2. Controlla dettagli ordine");
            System.out.println("3. Annulla un ordine");
            System.out.println("0. Logout");

            int scelta = leggiIntero("Scelta: ");
            switch (scelta) {
                case 1 -> nuovaSpesa(cliente);
                case 2 -> controllaDettagliOrdine(cliente);
                case 3 -> annullaOrdineCliente(cliente);
                case 0 -> logout = true;
                default -> System.out.println("Scelta non valida.");
            }
        }
    }

    private void nuovaSpesa(Utente cliente) {
        try {
            List<Prodotto> catalogo = catalogoController.getCatalogo();
            if (catalogo.isEmpty()) {
                System.out.println("Nessun prodotto disponibile a catalogo.");
                return;
            }

            System.out.println("\n==========================================");
            System.out.println("CATALOGO PRODOTTI DISPONIBILI");
            System.out.println("==========================================");
            for (Prodotto p : catalogo) {
                System.out.println("[ID: " + p.getId() + "] " + p.getNome() + " (" + p.getCategoria() + ") - "
                        + formattaEuro(p.getPrezzo()) + " EUR [Disp: " + p.getDisponibilita() + "]");
            }

            List<DettaglioOrdine> carrello = new ArrayList<>();
            int idProdotto = leggiIntero("Inserisci ID prodotto (0 per concludere): ");
            while (idProdotto != 0) {
                Prodotto selezionato = trovaProdottoPerId(catalogo, idProdotto);
                if (selezionato == null) {
                    System.out.println("ID prodotto non presente a catalogo.");
                } else {
                    int quantita = leggiIntero("Inserisci quantita': ");
                    if (quantita <= 0) {
                        System.out.println("La quantita' deve essere maggiore di zero.");
                    } else {
                        DettaglioOrdine giaPresente = trovaDettaglioPerProdotto(carrello, idProdotto);
                        int quantitaTotale = quantita;
                        if (giaPresente != null) {
                            quantitaTotale += giaPresente.getQuantita();
                        }

                        if (!magazzinoController.verificaDisponibilita(idProdotto, quantitaTotale)) {
                            System.out.println("Disponibilita' insufficiente in magazzino per la quantita' richiesta.");
                        } else {
                            if (giaPresente != null) {
                                giaPresente.setQuantita(quantitaTotale);
                            } else {
                                carrello.add(new DettaglioOrdine(selezionato, quantita, selezionato.getPrezzo()));
                            }
                            System.out.println("Aggiunto al carrello: " + selezionato.getNome() + " x" + quantita);
                        }
                    }
                }
                idProdotto = leggiIntero("Inserisci ID prodotto (0 per concludere): ");
            }

            if (carrello.isEmpty()) {
                System.out.println("Carrello vuoto: nessun ordine registrato.");
                return;
            }

            List<FasciaOraria> fasceDisponibili = fasciaOrariaController.getFasceOrarieDisponibili();
            if (fasceDisponibili.isEmpty()) {
                System.out.println("Nessuna fascia oraria disponibile per la consegna.");
                return;
            }

            System.out.println("\nFasce orarie disponibili:");
            for (FasciaOraria f : fasceDisponibili) {
                int postiLiberi = f.getCapienzaMax() - f.getOrdiniPrenotati();
                System.out.println("[ID: " + f.getId() + "] " + f.getData().format(dateFormatter)
                        + " | " + f.getOraInizio().format(timeFormatter) + "-" + f.getOraFine().format(timeFormatter)
                        + " (Posti liberi: " + postiLiberi + "/" + f.getCapienzaMax() + ")");
            }

            int idFascia = leggiIntero("Seleziona ID fascia oraria: ");
            System.out.print("Inserisci indirizzo di consegna: ");
            String indirizzo = scanner.nextLine();

            double totaleProvvisorio = 0.0;
            System.out.println("\n--- RIEPILOGO ORDINE ---");
            for (DettaglioOrdine d : carrello) {
                System.out.println("- " + d.getProdotto().getNome() + " x" + d.getQuantita()
                        + " = " + formattaEuro(d.getSubTotale()) + " EUR");
                totaleProvvisorio += d.getSubTotale();
            }
            System.out.println("Totale: " + formattaEuro(totaleProvvisorio) + " EUR | Indirizzo: " + indirizzo);
            System.out.print("Confermi l'ordine? (s/n): ");
            String conferma = scanner.nextLine();

            if (!"s".equalsIgnoreCase(conferma.trim())) {
                System.out.println("Operazione annullata dall'utente.");
                return;
            }

            Ordine ordineCreato = ordineController.creaOrdine(cliente.getId(), carrello, idFascia, indirizzo);
            System.out.println("Ordine #" + ordineCreato.getId() + " confermato con successo!");
        } catch (RuntimeException e) {
            System.out.println("Errore: " + e.getMessage());
        }
    }

    private void controllaDettagliOrdine(Utente cliente) {
        try {
            List<Ordine> ordini = ordineController.getOrdiniCliente(cliente.getId());
            if (ordini.isEmpty()) {
                System.out.println("Non hai ancora effettuato nessun ordine.");
                return;
            }

            stampaElencoOrdiniCliente(ordini);
            int idOrdine = leggiIntero("Seleziona ID ordine (0 per tornare indietro): ");
            if (idOrdine == 0) {
                return;
            }

            Ordine ordine = ordineController.getDettagliOrdine(idOrdine, cliente.getId());
            System.out.println("\n--- DETTAGLI ORDINE #" + ordine.getId() + " ---");
            System.out.println("Stato: " + ordine.getStato());
            System.out.println("Indirizzo: " + ordine.getIndirizzo());
            System.out.println("Fascia oraria: " + ordine.getFasciaOraria().getData().format(dateFormatter)
                    + " " + ordine.getFasciaOraria().getOraInizio().format(timeFormatter)
                    + "-" + ordine.getFasciaOraria().getOraFine().format(timeFormatter));
            System.out.println("Prodotti:");
            for (DettaglioOrdine d : ordine.getDettagliOrdine()) {
                System.out.println("  * " + d.getProdotto().getNome()
                        + " | Qta: " + d.getQuantita()
                        + " | Prezzo unit.: " + formattaEuro(d.getPrezzoUnitario()) + " EUR"
                        + " | Subtotale: " + formattaEuro(d.getSubTotale()) + " EUR");
            }
            System.out.println("Importo totale: " + formattaEuro(ordine.getTotale()) + " EUR");
        } catch (RuntimeException e) {
            System.out.println("Errore: " + e.getMessage());
        }
    }

    private void annullaOrdineCliente(Utente cliente) {
        try {
            List<Ordine> ordini = ordineController.getOrdiniCliente(cliente.getId());
            if (ordini.isEmpty()) {
                System.out.println("Nessun ordine registrato da annullare.");
                return;
            }

            stampaElencoOrdiniCliente(ordini);
            int idOrdine = leggiIntero("Seleziona ID ordine da annullare (0 per tornare indietro): ");
            if (idOrdine == 0) {
                return;
            }

            ordineController.getDettagliOrdine(idOrdine, cliente.getId());

            System.out.print("Confermi l'annullamento dell'ordine #" + idOrdine + "? (s/n): ");
            String conferma = scanner.nextLine();
            if (!"s".equalsIgnoreCase(conferma.trim())) {
                System.out.println("Annullamento non confermato: l'ordine mantiene il suo stato.");
                return;
            }

            ordineController.annullaOrdine(idOrdine, cliente.getId());
            System.out.println("Ordine #" + idOrdine + " annullato. Prodotti rimessi in magazzino e fascia liberata.");
        } catch (RuntimeException e) {
            System.out.println("Errore: " + e.getMessage());
        }
    }

    private void stampaElencoOrdiniCliente(List<Ordine> ordini) {
        System.out.println("\n==========================================");
        System.out.println("I MIEI ORDINI");
        System.out.println("==========================================");
        for (Ordine o : ordini) {
            System.out.println("#" + o.getId()
                    + " | " + o.getFasciaOraria().getData().format(dateFormatter)
                    + " | " + o.getFasciaOraria().getOraInizio().format(timeFormatter)
                    + "-" + o.getFasciaOraria().getOraFine().format(timeFormatter)
                    + " | " + formattaEuro(o.getTotale()) + " EUR"
                    + " | " + o.getStato());
        }
    }

    private void menuGestore(Utente gestore) {
        boolean logout = false;
        while (!logout) {
            System.out.println("\n==========================================");
            System.out.println("AREA GESTORE/AMMINISTRATORE - " + gestore.getNome());
            System.out.println("==========================================");
            System.out.println("1. Gestisci catalogo (Nuovo / Modifica prodotto)");
            System.out.println("2. Gestisci magazzino (Aggiorna disponibilità)");
            System.out.println("3. Gestisci fasce orarie (Crea / Modifica)");
            System.out.println("0. Logout");

            int scelta = leggiIntero("Scelta: ");
            switch (scelta) {
                case 1 -> gestisciCatalogo();
                case 2 -> gestisciMagazzino();
                case 3 -> gestisciFasceOrarie();
                case 0 -> logout = true;
                default -> System.out.println("Scelta non valida.");
            }
        }
    }

    private void gestisciCatalogo() {
        System.out.println("\n1. Aggiungi nuovo prodotto");
        System.out.println("2. Modifica prodotto esistente");
        System.out.println("0. Indietro");
        int scelta = leggiIntero("Scelta: ");

        try {
            if (scelta == 1) {
                System.out.print("Nome prodotto: ");
                String nome = scanner.nextLine();
                System.out.print("Categoria: ");
                String categoria = scanner.nextLine();
                double prezzo = leggiDouble("Prezzo (EUR): ");
                int disponibilita = leggiIntero("Disponibilita' iniziale: ");

                catalogoController.aggiungiProdotto(nome, categoria, prezzo, disponibilita);
                System.out.println("Prodotto aggiunto al catalogo con successo.");
            } else if (scelta == 2) {
                List<Prodotto> catalogo = catalogoController.getCatalogo();
                for (Prodotto p : catalogo) {
                    System.out.println("[ID: " + p.getId() + "] " + p.getNome() + " (" + p.getCategoria() + ") - "
                            + formattaEuro(p.getPrezzo()) + " EUR [Disp: " + p.getDisponibilita() + "]");
                }
                int id = leggiIntero("ID prodotto da modificare: ");
                Prodotto esistente = trovaProdottoPerId(catalogo, id);
                if (esistente == null) {
                    System.out.println("Prodotto non trovato nel catalogo.");
                    return;
                }

                System.out.print("Nuovo nome (" + esistente.getNome() + "): ");
                String nome = scanner.nextLine();
                System.out.print("Nuova categoria (" + esistente.getCategoria() + "): ");
                String categoria = scanner.nextLine();
                double prezzo = leggiDouble("Nuovo prezzo (" + esistente.getPrezzo() + "): ");

                Prodotto aggiornato = new Prodotto(id, nome, categoria, prezzo, esistente.getDisponibilita());
                catalogoController.modificaProdotto(aggiornato);
                System.out.println("Prodotto aggiornato con successo.");
            }
        } catch (RuntimeException e) {
            System.out.println("Errore: " + e.getMessage());
        }
    }

    private void gestisciMagazzino() {
        try {
            List<Prodotto> catalogo = catalogoController.getCatalogo();
            for (Prodotto p : catalogo) {
                System.out.println("[ID: " + p.getId() + "] " + p.getNome() + " - Disp attuale: " + p.getDisponibilita());
            }
            int idProdotto = leggiIntero("ID prodotto da aggiornare: ");
            int nuovaDisponibilita = leggiIntero("Nuova quantita' disponibile: ");

            magazzinoController.aggiornaDisponibilita(idProdotto, nuovaDisponibilita);
            System.out.println("Disponibilita' aggiornata con successo.");
        } catch (RuntimeException e) {
            System.out.println("Errore: " + e.getMessage());
        }
    }

    private void gestisciFasceOrarie() {
        System.out.println("\n1. Crea nuova fascia oraria");
        System.out.println("2. Modifica fascia oraria esistente");
        System.out.println("0. Indietro");
        int scelta = leggiIntero("Scelta: ");

        try {
            if (scelta == 1) {
                LocalDate data = leggiData("Data (gg/mm/aaaa): ");
                LocalTime oraInizio = leggiOra("Ora inizio (HH:mm): ");
                LocalTime oraFine = leggiOra("Ora fine (HH:mm): ");
                int capienzaMax = leggiIntero("Capienza massima ordini: ");

                fasciaOrariaController.creaFasciaOraria(data, oraInizio, oraFine, capienzaMax);
                System.out.println("Fascia oraria creata con successo.");
            } else if (scelta == 2) {
                List<FasciaOraria> fasce = fasciaOrariaController.getFasceOrarieDisponibili();
                if (fasce.isEmpty()) {
                    System.out.println("Nessuna fascia oraria disponibile da modificare.");
                    return;
                }
                for (FasciaOraria f : fasce) {
                    System.out.println("[ID: " + f.getId() + "] " + f.getData().format(dateFormatter)
                            + " | " + f.getOraInizio().format(timeFormatter) + "-" + f.getOraFine().format(timeFormatter)
                            + " | Capienza: " + f.getCapienzaMax() + " | Prenotati: " + f.getOrdiniPrenotati());
                }
                int id = leggiIntero("ID fascia oraria da modificare: ");
                FasciaOraria esistente = trovaFasciaPerId(fasce, id);
                if (esistente == null) {
                    System.out.println("Fascia oraria non trovata.");
                    return;
                }

                LocalDate data = leggiData("Nuova data (gg/mm/aaaa): ");
                LocalTime oraInizio = leggiOra("Nuova ora inizio (HH:mm): ");
                LocalTime oraFine = leggiOra("Nuova ora fine (HH:mm): ");
                int capienzaMax = leggiIntero("Nuova capienza massima: ");

                FasciaOraria aggiornata = new FasciaOraria(
                        id, data, oraInizio, oraFine, capienzaMax, esistente.getOrdiniPrenotati());
                fasciaOrariaController.modificaFasciaOraria(aggiornata);
                System.out.println("Fascia oraria aggiornata con successo.");
            }
        } catch (RuntimeException e) {
            System.out.println("Errore: " + e.getMessage());
        }
    }

    private void menuPreparazione() {
        boolean indietro = false;
        while (!indietro) {
            try {
                List<Ordine> confermati = ordineController.getOrdiniPerStato(StatoOrdine.CONFERMATO);
                List<Ordine> inPreparazione = ordineController.getOrdiniPerStato(StatoOrdine.IN_PREPARAZIONE);

                System.out.println("\n==========================================");
                System.out.println("TERMINALE OPERATIVO - PREPARAZIONE");
                System.out.println("==========================================");
                System.out.println("Ordini CONFERMATI (da prendere in carico):");
                if (confermati.isEmpty()) {
                    System.out.println("  Nessun ordine in stato CONFERMATO.");
                } else {
                    for (Ordine o : confermati) {
                        System.out.println("#" + o.getId()
                                + " | Fascia: " + o.getFasciaOraria().getOraInizio().format(timeFormatter)
                                + "-" + o.getFasciaOraria().getOraFine().format(timeFormatter)
                                + " | Articoli: " + contaArticoli(o));
                    }
                }

                System.out.println("Ordini IN_PREPARAZIONE (da completare):");
                if (inPreparazione.isEmpty()) {
                    System.out.println("  Nessun ordine in stato IN_PREPARAZIONE.");
                } else {
                    for (Ordine o : inPreparazione) {
                        System.out.println("#" + o.getId()
                                + " | Fascia: " + o.getFasciaOraria().getOraInizio().format(timeFormatter)
                                + "-" + o.getFasciaOraria().getOraFine().format(timeFormatter)
                                + " | Articoli: " + contaArticoli(o));
                    }
                }

                System.out.println("1. Prendi in carico ordine");
                System.out.println("2. Completa preparazione ordine");
                System.out.println("0. Torna al menu iniziale");

                int scelta = leggiIntero("Scelta: ");
                switch (scelta) {
                    case 1 -> {
                        if (confermati.isEmpty()) {
                            System.out.println("Nessun ordine CONFERMATO da prendere in carico.");
                        } else {
                            int id = leggiIntero("ID ordine da prendere in carico: ");
                            ordineController.prendiInCaricoPreparazione(id);
                            System.out.println("Ordine #" + id + " preso in carico (IN_PREPARAZIONE).");
                        }
                    }
                    case 2 -> {
                        if (inPreparazione.isEmpty()) {
                            System.out.println("Nessun ordine IN_PREPARAZIONE da completare.");
                        } else {
                            int id = leggiIntero("ID ordine completato: ");
                            ordineController.completaPreparazione(id);
                            System.out.println("Preparazione ordine #" + id + " completata (PREPARATO).");
                        }
                    }
                    case 0 -> indietro = true;
                    default -> System.out.println("Scelta non valida.");
                }
            } catch (RuntimeException e) {
                System.out.println("Errore: " + e.getMessage());
            }
        }
    }

    private void menuConsegna() {
        boolean indietro = false;
        while (!indietro) {
            try {
                List<Ordine> preparati = consegnaController.getOrdiniDaConsegnare(StatoOrdine.PREPARATO);
                List<Ordine> inConsegna = consegnaController.getOrdiniDaConsegnare(StatoOrdine.IN_CONSEGNA);

                System.out.println("\n==========================================");
                System.out.println("TERMINALE OPERATIVO - CONSEGNA");
                System.out.println("==========================================");
                System.out.println("Ordini PREPARATI (da prendere in carico):");
                if (preparati.isEmpty()) {
                    System.out.println("  Nessun ordine in stato PREPARATO.");
                } else {
                    for (Ordine o : preparati) {
                        System.out.println("#" + o.getId()
                                + " | Fascia: " + o.getFasciaOraria().getOraInizio().format(timeFormatter)
                                + "-" + o.getFasciaOraria().getOraFine().format(timeFormatter)
                                + " | Indirizzo: " + o.getIndirizzo());
                    }
                }

                System.out.println("Ordini IN_CONSEGNA (da completare):");
                if (inConsegna.isEmpty()) {
                    System.out.println("  Nessun ordine in stato IN_CONSEGNA.");
                } else {
                    for (Ordine o : inConsegna) {
                        System.out.println("#" + o.getId()
                                + " | Fascia: " + o.getFasciaOraria().getOraInizio().format(timeFormatter)
                                + "-" + o.getFasciaOraria().getOraFine().format(timeFormatter)
                                + " | Indirizzo: " + o.getIndirizzo());
                    }
                }

                System.out.println("1. Prendi in carico consegna");
                System.out.println("2. Completa consegna");
                System.out.println("0. Torna al menu iniziale");

                int scelta = leggiIntero("Scelta: ");
                switch (scelta) {
                    case 1 -> {
                        if (preparati.isEmpty()) {
                            System.out.println("Nessun ordine PREPARATO da prendere in carico.");
                        } else {
                            int id = leggiIntero("ID ordine da prendere in carico: ");
                            consegnaController.prendiInCaricoConsegna(id);
                            System.out.println("Consegna ordine #" + id + " presa in carico (IN_CONSEGNA).");
                        }
                    }
                    case 2 -> {
                        if (inConsegna.isEmpty()) {
                            System.out.println("Nessun ordine IN_CONSEGNA da completare.");
                        } else {
                            int id = leggiIntero("ID ordine consegnato: ");
                            consegnaController.completaConsegna(id);
                            System.out.println("Consegna ordine #" + id + " completata (CONSEGNATO).");
                        }
                    }
                    case 0 -> indietro = true;
                    default -> System.out.println("Scelta non valida.");
                }
            } catch (RuntimeException e) {
                System.out.println("Errore: " + e.getMessage());
            }
        }
    }

    private Prodotto trovaProdottoPerId(List<Prodotto> prodotti, int id) {
        Prodotto trovato = null;
        int i = 0;
        while (i < prodotti.size() && trovato == null) {
            if (prodotti.get(i).getId() == id) {
                trovato = prodotti.get(i);
            }
            i++;
        }
        return trovato;
    }

    private DettaglioOrdine trovaDettaglioPerProdotto(List<DettaglioOrdine> dettagli, int idProdotto) {
        DettaglioOrdine trovato = null;
        int i = 0;
        while (i < dettagli.size() && trovato == null) {
            if (dettagli.get(i).getProdotto().getId() == idProdotto) {
                trovato = dettagli.get(i);
            }
            i++;
        }
        return trovato;
    }

    private FasciaOraria trovaFasciaPerId(List<FasciaOraria> fasce, int id) {
        FasciaOraria trovata = null;
        int i = 0;
        while (i < fasce.size() && trovata == null) {
            if (fasce.get(i).getId() == id) {
                trovata = fasce.get(i);
            }
            i++;
        }
        return trovata;
    }

    private int contaArticoli(Ordine ordine) {
        if (ordine.getDettagliOrdine() == null) {
            return 0;
        }
        int totalePezzi = 0;
        for (DettaglioOrdine d : ordine.getDettagliOrdine()) {
            totalePezzi += d.getQuantita();
        }
        return totalePezzi;
    }

    private String formattaEuro(double valore) {
        return String.format(Locale.US, "%.2f", valore);
    }

    private int leggiIntero(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Inserisci un numero intero valido.");
            }
        }
    }

    private double leggiDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                String input = scanner.nextLine().trim().replace(',', '.');
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Inserisci un valore numerico valido.");
            }
        }
    }

    private LocalDate leggiData(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return LocalDate.parse(scanner.nextLine().trim(), dateFormatter);
            } catch (DateTimeParseException e) {
                System.out.println("Formato data non valido. Usa gg/mm/aaaa (es. 15/12/2026).");
            }
        }
    }

    private LocalTime leggiOra(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return LocalTime.parse(scanner.nextLine().trim(), timeFormatter);
            } catch (DateTimeParseException e) {
                System.out.println("Formato orario non valido. Usa HH:mm (es. 10:00).");
            }
        }
    }
}