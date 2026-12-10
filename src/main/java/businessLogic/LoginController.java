package businessLogic;

import domainModel.Utente;
import orm.UtenteDAO;

import java.sql.SQLException;

public class LoginController {
    private final UtenteDAO utenteDAO;

    public LoginController() {
        this.utenteDAO = new UtenteDAO();
    }

    public Utente login(String email, String password) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Inserire email e password.");
        }
        try {
            Utente utente = utenteDAO.findByEmail(email.trim());
            if (utente == null || !utente.verificaCredenziali(email.trim(), password)) {
                throw new IllegalArgumentException("Credenziali errate o utente non registrato.");
            }
            return utente;
        } catch (SQLException e) {
            throw new RuntimeException("Errore durante l'autenticazione.", e);
        }
    }
}