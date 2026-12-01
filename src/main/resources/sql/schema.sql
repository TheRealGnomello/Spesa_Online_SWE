CREATE TABLE utente
(
    id       SERIAL PRIMARY KEY,
    nome     VARCHAR(100) NOT NULL,
    email    VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    ruolo    VARCHAR(20)  NOT NULL CHECK (ruolo IN ('CLIENTE', 'GESTORE'))
);

CREATE TABLE prodotto
(
    id        SERIAL PRIMARY KEY,
    nome      VARCHAR(100)   NOT NULL UNIQUE,
    categoria VARCHAR(50)    NOT NULL,
    prezzo    DECIMAL(10, 2) NOT NULL CHECK (prezzo > 0),
    disponibilita  INTEGER        NOT NULL CHECK (disponibilita >= 0)
);

CREATE TABLE fascia_oraria
(
    id               SERIAL PRIMARY KEY,
    data             DATE    NOT NULL,
    ora_inizio       TIME    NOT NULL,
    ora_fine         TIME    NOT NULL,
    capienza_max     INTEGER NOT NULL CHECK (capienza_max > 0),
    ordini_prenotati INTEGER NOT NULL DEFAULT 0 CHECK (ordini_prenotati >= 0),
    UNIQUE (data, ora_inizio, ora_fine),
    CHECK (ora_fine > ora_inizio),
    CHECK (ordini_prenotati <= capienza_max)
);

CREATE TABLE ordine
(
    id               SERIAL PRIMARY KEY,
    id_cliente       INTEGER        NOT NULL,
    id_fascia_oraria INTEGER        NOT NULL,
    indirizzo        VARCHAR(200)   NOT NULL,
    data_creazione   TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    totale           DECIMAL(10, 2) NOT NULL CHECK (totale >= 0),
    stato            VARCHAR(20)    NOT NULL CHECK (stato IN (
                                                              'CONFERMATO', 'IN_PREPARAZIONE', 'PREPARATO',
                                                              'IN_CONSEGNA', 'CONSEGNATO', 'ANNULLATO'
        )),
    FOREIGN KEY (id_cliente) REFERENCES utente (id),
    FOREIGN KEY (id_fascia_oraria) REFERENCES fascia_oraria (id)
);

CREATE TABLE dettaglio_ordine
(
    id_ordine       INTEGER        NOT NULL,
    id_prodotto     INTEGER        NOT NULL,
    quantita        INTEGER        NOT NULL CHECK (quantita > 0),
    prezzo_unitario DECIMAL(10, 2) NOT NULL CHECK (prezzo_unitario > 0),
    PRIMARY KEY (id_ordine, id_prodotto),
    FOREIGN KEY (id_ordine) REFERENCES ordine (id) ON DELETE CASCADE,
    FOREIGN KEY (id_prodotto) REFERENCES prodotto (id)
);