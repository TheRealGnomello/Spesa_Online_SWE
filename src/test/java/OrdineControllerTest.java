import businessLogic.CatalogoController;
import businessLogic.FasciaOrariaController;
import businessLogic.OrdineController;
import domainModel.DettaglioOrdine;
import domainModel.FasciaOraria;
import domainModel.Ordine;
import domainModel.Prodotto;
import domainModel.StatoOrdine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class OrdineControllerTest {
    private OrdineController ordineController;
    private CatalogoController catalogoController;
    private FasciaOrariaController fasciaOrariaController;

    @BeforeEach
    void setUp() {
        DataBaseResetter.reset();
        ordineController = new OrdineController();
        catalogoController = new CatalogoController();
        fasciaOrariaController = new FasciaOrariaController();
    }

    @Test
    void creaOrdineAggiornaScorteEFascia() {
        Prodotto latte = catalogoController.getCatalogo().get(0);
        Prodotto pasta = catalogoController.getCatalogo().get(1);

        List<DettaglioOrdine> carrello = List.of(
                new DettaglioOrdine(latte, 2, latte.getPrezzo()),
                new DettaglioOrdine(pasta, 3, pasta.getPrezzo())
        );

        Ordine creato = ordineController.creaOrdine(1, carrello, 1, "Via Nazionale 20, Firenze");

        assertTrue(creato.getId() > 0);
        assertEquals(StatoOrdine.CONFERMATO, creato.getStato());
        assertEquals(5.10, creato.getTotale(), 0.001);
        assertEquals(23, catalogoController.getCatalogo().get(0).getDisponibilita());
        assertEquals(37, catalogoController.getCatalogo().get(1).getDisponibilita());
        FasciaOraria fascia1 = fasciaOrariaController.getFasceOrarieDisponibili().get(0);
        assertEquals(2, fascia1.getOrdiniPrenotati());
    }

    @Test
    void creaOrdineCarrelloVuotoOIndirizzoMancante() {
        Prodotto latte = catalogoController.getCatalogo().get(0);
        List<DettaglioOrdine> carrello = List.of(new DettaglioOrdine(latte, 1, latte.getPrezzo()));

        assertThrows(IllegalArgumentException.class, () ->
                ordineController.creaOrdine(1, List.of(), 1, "Via Roma 1")
        );
        assertThrows(IllegalArgumentException.class, () ->
                ordineController.creaOrdine(1, carrello, 1, "   ")
        );
    }

    @Test
    void creaOrdineDisponibilitaInsufficienteOFasciaPiena() {
        Prodotto latte = catalogoController.getCatalogo().get(0);
        List<DettaglioOrdine> troppoGrande = List.of(new DettaglioOrdine(latte, 30, latte.getPrezzo()));

        assertThrows(IllegalArgumentException.class, () ->
                ordineController.creaOrdine(1, troppoGrande, 1, "Via Roma 1")
        );
        List<DettaglioOrdine> carrelloValido = List.of(new DettaglioOrdine(latte, 1, latte.getPrezzo()));
        ordineController.creaOrdine(1, carrelloValido, 2, "Via Roma 1");
        ordineController.creaOrdine(1, carrelloValido, 2, "Via Roma 2");

        assertEquals(1, fasciaOrariaController.getFasceOrarieDisponibili().size());
        assertThrows(IllegalArgumentException.class, () ->
                ordineController.creaOrdine(1, carrelloValido, 2, "Via Roma 3")
        );
    }

    @Test
    void getOrdiniEDettagliCliente() {
        List<Ordine> ordini = ordineController.getOrdiniCliente(1);
        assertEquals(2, ordini.size());

        Ordine ordine1 = ordineController.getDettagliOrdine(1, 1);
        assertEquals(3.30, ordine1.getTotale(), 0.001);
        assertEquals(2, ordine1.getDettagliOrdine().size());
        assertThrows(IllegalArgumentException.class, () ->
                ordineController.getDettagliOrdine(1, 2)
        );
    }

    @Test
    void annullaOrdineRipristinaScorteEFascia() {
        ordineController.annullaOrdine(1, 1);

        Ordine annullato = ordineController.getDettagliOrdine(1, 1);
        assertEquals(StatoOrdine.ANNULLATO, annullato.getStato());
        assertEquals(26, catalogoController.getCatalogo().get(0).getDisponibilita());
        assertEquals(16, catalogoController.getCatalogo().get(2).getDisponibilita());
        assertEquals(0, fasciaOrariaController.getFasceOrarieDisponibili().get(0).getOrdiniPrenotati());
    }

    @Test
    void annullaOrdineNonConfermatoFallisce() {
        assertThrows(IllegalArgumentException.class, () ->
                ordineController.annullaOrdine(2, 1)
        );
    }

    @Test
    void flussoPreparazioneOrdine() {
        ordineController.prendiInCaricoPreparazione(1);
        assertEquals(StatoOrdine.IN_PREPARAZIONE, ordineController.getDettagliOrdine(1, 1).getStato());
        assertThrows(IllegalArgumentException.class, () ->
                ordineController.prendiInCaricoPreparazione(1)
        );

        ordineController.completaPreparazione(1);
        assertEquals(StatoOrdine.PREPARATO, ordineController.getDettagliOrdine(1, 1).getStato());
    }

    @Test
    void calcolaTotaleConDettagliNull() {
        Ordine ordineVuoto = new Ordine("Via Test", StatoOrdine.CONFERMATO, null, 0.0, null, null, null);
        assertThrows(IllegalStateException.class, ordineVuoto::calcolaTotale);
    }
}