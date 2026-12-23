package ma.emsi.recrutement.user.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** Identité transmise par la gateway dans les en-têtes X-User-*. */
public record CurrentUser(Long id, String role) {

    public static CurrentUser from(HttpServletRequest req) {
        String id = req.getHeader("X-User-Id");
        if (id == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Connexion requise");
        return new CurrentUser(Long.valueOf(id), req.getHeader("X-User-Role"));
    }

    public void exiger(String r) {
        if (!r.equals(role)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès réservé au rôle " + r);
    }
}
