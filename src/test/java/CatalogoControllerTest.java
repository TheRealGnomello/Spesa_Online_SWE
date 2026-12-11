import businessLogic.CatalogoController;
import domainModel.Prodotto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CatalogoControllerTest {
    private CatalogoController catalogoController;

    @BeforeEach
    void setUp() {
        DataBaseResetter.reset();
        catalogoController = new CatalogoController();
    }

    @Test
    void getCatalogoIniziale() {
        List<Prodotto> catalogo = catalogoController.getCatalogo();

        assertEquals(3, catalogo.size());
        assertEquals("Latte Intero 1L", catalogo.get(0).getNome());
    }

    @Test
    void aggiungiProdottoSuccesso() {
        catalogoController.aggiungiProdotto("Biscotti Frollini", "Dolci", 2.50, 30);

        List<Prodotto> catalogo = catalogoController.getCatalogo();
        assertEquals(4, catalogo.size());

        Prodotto inserito = catalogo.get(3);
        assertEquals("Biscotti Frollini", inserito.getNome());
        assertEquals("Dolci", inserito.getCategoria());
        assertEquals(2.50, inserito.getPrezzo(), 0.001);
        assertEquals(30, inserito.getDisponibilita());
    }

    @Test
    void aggiungiProdottoDuplicato() {
        assertThrows(IllegalArgumentException.class, () ->
                catalogoController.aggiungiProdotto("latte intero 1l", "Freschi", 1.50, 10)
        );
    }

    @Test
    void aggiungiProdottoParametriNonValidi() {
        assertThrows(IllegalArgumentException.class,
                () -> catalogoController.aggiungiProdotto("", "Freschi", 1.50, 10));
        assertThrows(IllegalArgumentException.class,
                () -> catalogoController.aggiungiProdotto("Succo Arancia", " ", 1.50, 10));
        assertThrows(IllegalArgumentException.class,
                () -> catalogoController.aggiungiProdotto("Succo Arancia", "Bevande", 0.0, 10));
        assertThrows(IllegalArgumentException.class,
                () -> catalogoController.aggiungiProdotto("Succo Arancia", "Bevande", -1.50, 10));
        assertThrows(IllegalArgumentException.class,
                () -> catalogoController.aggiungiProdotto("Succo Arancia", "Bevande", 1.80, -1));
    }

    @Test
    void modificaProdottoSuccesso() {
        Prodotto aggiornato = new Prodotto(1, "Latte Parzialmente Scremato 1L", "Freschi", 1.35, 25);
        catalogoController.modificaProdotto(aggiornato);

        Prodotto dalDb = catalogoController.getCatalogo().get(0);
        assertAll(
                () -> assertEquals("Latte Parzialmente Scremato 1L", dalDb.getNome()),
                () -> assertEquals("Freschi", dalDb.getCategoria()),
                () -> assertEquals(1.35, dalDb.getPrezzo(), 0.001),
                () -> assertEquals(25, dalDb.getDisponibilita())
        );
    }

    @Test
    void modificaProdottoInesistente() {
        Prodotto inesistente = new Prodotto(999, "Prodotto Fantasma", "Altro", 5.00, 10);

        assertThrows(IllegalArgumentException.class, () ->
                catalogoController.modificaProdotto(inesistente)
        );
    }

    @Test
    void modificaProdottoDuplicato() {
        Prodotto nomeDuplicato = new Prodotto(1, "Pasta Penne 500g", "Freschi", 1.20, 25);

        assertThrows(IllegalArgumentException.class, () ->
                catalogoController.modificaProdotto(nomeDuplicato)
        );
    }
}