import businessLogic.ConsegnaController;
import businessLogic.OrdineController;
import domainModel.Ordine;
import domainModel.StatoOrdine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ConsegnaControllerTest {
    private ConsegnaController consegnaController;
    private OrdineController ordineController;

    @BeforeEach
    void setUp() {
        DataBaseResetter.reset();
        consegnaController = new ConsegnaController();
        ordineController = new OrdineController();
    }

    @Test
    void flussoCompletoConsegna() {
        List<Ordine> preparati = consegnaController.getOrdiniDaConsegnare(StatoOrdine.PREPARATO);
        assertEquals(1, preparati.size());
        assertEquals(2, preparati.get(0).getId());

        consegnaController.prendiInCaricoConsegna(2);
        assertEquals(StatoOrdine.IN_CONSEGNA, ordineController.getDettagliOrdine(2, 1).getStato());

        consegnaController.completaConsegna(2);
        assertEquals(StatoOrdine.CONSEGNATO, ordineController.getDettagliOrdine(2, 1).getStato());
    }

    @Test
    void transizioniConsegnaNonValide() {
        assertThrows(IllegalArgumentException.class, () ->
                consegnaController.prendiInCaricoConsegna(1)
        );
        assertThrows(IllegalArgumentException.class, () ->
                consegnaController.completaConsegna(2)
        );
    }
}