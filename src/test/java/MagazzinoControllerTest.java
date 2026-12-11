import businessLogic.CatalogoController;
import businessLogic.MagazzinoController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MagazzinoControllerTest {
    private MagazzinoController magazzinoController;
    private CatalogoController catalogoController;

    @BeforeEach
    void setUp() {
        DataBaseResetter.reset();
        magazzinoController = new MagazzinoController();
        catalogoController = new CatalogoController();
    }

    @Test
    void verificaDisponibilita() {
        assertTrue(magazzinoController.verificaDisponibilita(1, 25));
        assertFalse(magazzinoController.verificaDisponibilita(1, 26));
    }

    @Test
    void verificaDisponibilitaParametriNonValidi() {
        assertThrows(IllegalArgumentException.class,
                () -> magazzinoController.verificaDisponibilita(1, 0));
        assertThrows(IllegalArgumentException.class,
                () -> magazzinoController.verificaDisponibilita(1, -1));
        assertThrows(IllegalArgumentException.class,
                () -> magazzinoController.verificaDisponibilita(999, 1));
    }

    @Test
    void aggiornaDisponibilitaSuccesso() {
        magazzinoController.aggiornaDisponibilita(1, 50);

        assertEquals(50, catalogoController.getCatalogo().get(0).getDisponibilita());
    }

    @Test
    void aggiornaDisponibilitaErrori() {
        assertThrows(IllegalArgumentException.class,
                () -> magazzinoController.aggiornaDisponibilita(1, -5));
        assertThrows(IllegalArgumentException.class,
                () -> magazzinoController.aggiornaDisponibilita(999, 10));
    }

    @Test
    void aggiornaDisponibilitaAZero() {
        magazzinoController.aggiornaDisponibilita(1, 0);

        assertFalse(magazzinoController.verificaDisponibilita(1, 1));
    }
}