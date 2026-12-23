package ma.emsi.recrutement.candidature.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/** Identité transmise par la gateway dans les en-têtes X-User-*. */
public record CurrentUser(Long id, String role, String nom, String email, boolean valide) {

    public static CurrentUser from(HttpServletRequest req) {
        String id = req.getHeader("X-User-Id");
        if (id == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Connexion requise");
        String nom = req.getHeader("X-User-Name");
        return new CurrentUser(Long.valueOf(id), req.getHeader("X-User-Role"),
                nom == null ? "" : URLDecoder.decode(nom, StandardCharsets.UTF_8),
                req.getHeader("X-User-Email"),
                !"false".equals(req.getHeader("X-User-Valide")));
    }

    public void exiger(String r) {
        if (!r.equals(role)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès réservé au rôle " + r);
    }
}
