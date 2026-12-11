import businessLogic.LoginController;
import domainModel.Utente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class LoginControllerTest {
    private final LoginController loginController = new LoginController();

    @BeforeEach
    void resetDatabase() {
        DataBaseResetter.reset();
    }

    @Test
    void loginConCredenzialiClienteValide() {
        Utente utente = loginController.login("mario@email.it", "1234");

        assertEquals("Mario Rossi", utente.getNome());
        assertEquals("mario@email.it", utente.getEmail());
        assertEquals("CLIENTE", utente.getRuolo());
    }

    @Test
    void loginConCredenzialiGestoreValide() {
        Utente utente = loginController.login("admin@spesa.it", "admin");

        assertEquals("Admin Negozio", utente.getNome());
        assertEquals("GESTORE", utente.getRuolo());
    }

    @Test
    void loginRimuoveSpaziDallEmail() {
        Utente utente = loginController.login("  mario@email.it  ", "1234");

        assertEquals("mario@email.it", utente.getEmail());
    }

    @Test
    void loginConPasswordErrataLanciaEccezione() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> loginController.login("mario@email.it", "password-sbagliata")
        );

        assertEquals("Credenziali errate o utente non registrato.", exception.getMessage());
    }

    @Test
    void loginConUtenteSconosciutoLanciaEccezione() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> loginController.login("sconosciuto@email.it", "1234")
        );

        assertEquals("Credenziali errate o utente non registrato.", exception.getMessage());
    }

    @Test
    void loginConEmailVuotaLanciaEccezione() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> loginController.login(" ", "1234")
        );

        assertEquals("Inserire email e password.", exception.getMessage());
    }

    @Test
    void loginConPasswordNullaLanciaEccezione() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> loginController.login("mario@email.it", null)
        );

        assertEquals("Inserire email e password.", exception.getMessage());
    }
}
