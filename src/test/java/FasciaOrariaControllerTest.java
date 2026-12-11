import businessLogic.FasciaOrariaController;
import domainModel.FasciaOraria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class FasciaOrariaControllerTest {
    private FasciaOrariaController fasciaOrariaController;

    @BeforeEach
    void setUp() {
        DataBaseResetter.reset();
        fasciaOrariaController = new FasciaOrariaController();
    }

    @Test
    void getFasceOrarieDisponibili() {
        List<FasciaOraria> fasce = fasciaOrariaController.getFasceOrarieDisponibili();
        assertEquals(2, fasce.size());
    }

    @Test
    void creaFasciaOrariaSuccesso() {
        fasciaOrariaController.creaFasciaOraria(
                LocalDate.of(2026, 12, 6),
                LocalTime.of(9, 0),
                LocalTime.of(11, 0),
                4
        );

        assertEquals(3, fasciaOrariaController.getFasceOrarieDisponibili().size());
    }

    @Test
    void creaFasciaOrariaDuplicataOInvalida() {
        assertThrows(IllegalArgumentException.class, () ->
                fasciaOrariaController.creaFasciaOraria(
                        LocalDate.of(2026, 12, 5),
                        LocalTime.of(10, 0),
                        LocalTime.of(12, 0),
                        5
                )
        );
        assertThrows(IllegalArgumentException.class, () ->
                fasciaOrariaController.creaFasciaOraria(
                        LocalDate.of(2026, 12, 6),
                        LocalTime.of(14, 0),
                        LocalTime.of(12, 0),
                        5
                )
        );
        assertThrows(IllegalArgumentException.class, () ->
                fasciaOrariaController.creaFasciaOraria(
                        LocalDate.of(2026, 12, 6),
                        LocalTime.of(10, 0),
                        LocalTime.of(12, 0),
                        0
                )
        );
    }

    @Test
    void modificaFasciaOrariaSuccesso() {
        FasciaOraria modificata = new FasciaOraria(
                1,
                LocalDate.of(2026, 12, 5),
                LocalTime.of(10, 30),
                LocalTime.of(12, 30),
                8,
                1
        );
        fasciaOrariaController.modificaFasciaOraria(modificata);

        FasciaOraria dalDb = fasciaOrariaController.getFasceOrarieDisponibili().get(0);
        assertEquals(8, dalDb.getCapienzaMax());
        assertEquals(LocalTime.of(10, 30), dalDb.getOraInizio());
    }

    @Test
    void modificaFasciaCapienzaInferioreAPrenotati() {
        FasciaOraria nonValida = new FasciaOraria(
                1,
                LocalDate.of(2026, 12, 5),
                LocalTime.of(10, 0),
                LocalTime.of(12, 0),
                0,
                1
        );
        assertThrows(IllegalArgumentException.class, () ->
                fasciaOrariaController.modificaFasciaOraria(nonValida)
        );
    }
}