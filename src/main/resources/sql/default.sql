INSERT INTO utente (nome, email, password, ruolo)
VALUES ('Mario Rossi', 'mario@email.it', '1234', 'CLIENTE'),
       ('Admin Negozio', 'admin@spesa.it', 'admin', 'GESTORE');

INSERT INTO prodotto (nome, categoria, prezzo, disponibilita)
VALUES ('Latte Intero 1L', 'Freschi', 1.20, 25),
       ('Pasta Penne 500g', 'Dispensa', 0.90, 40),
       ('Acqua Naturale 6x1.5L', 'Bevande', 2.10, 15);

INSERT INTO fascia_oraria (data, ora_inizio, ora_fine, capienza_max, ordini_prenotati)
VALUES ('2026-12-05', '10:00', '12:00', 5, 1),
       ('2026-12-05', '16:00', '18:00', 3, 1);

INSERT INTO ordine (id_cliente, id_fascia_oraria, indirizzo, data_creazione, totale, stato)
VALUES (1, 1, 'Via Roma 10, Firenze', '2026-12-01 09:30:00', 3.30, 'CONFERMATO'),
       (1, 2, 'Via Roma 10, Firenze', '2026-12-01 09:45:00', 1.80, 'PREPARATO');

INSERT INTO dettaglio_ordine (id_ordine, id_prodotto, quantita, prezzo_unitario)
VALUES (1, 1, 1, 1.20),
       (1, 3, 1, 2.10),
       (2, 2, 2, 0.90);