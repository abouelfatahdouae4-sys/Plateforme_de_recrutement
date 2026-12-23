package ma.emsi.recrutement.user.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import ma.emsi.recrutement.user.entities.Association;
import ma.emsi.recrutement.user.entities.Utilisateur;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/** Génère les jetons JWT vérifiés ensuite par la gateway. */
@Service
public class JwtService {
    private final SecretKey key;
    private final long expirationMs;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-ms:86400000}") long expirationMs) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    public String generer(Utilisateur u) {
        boolean valide = true;
        String nom = u.getNom();
        if (u instanceof Association asso) {
            valide = asso.isEstValidee();
            if (asso.getNomAssociation() != null) nom = asso.getNomAssociation();
        }
        return Jwts.builder()
                .subject(String.valueOf(u.getId()))
                .claim("role", u.getRole().name())
                .claim("nom", nom)
                .claim("email", u.getEmail())
                .claim("valide", valide)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(key)
                .compact();
    }
}
