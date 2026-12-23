package ma.emsi.recrutement.user.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ma.emsi.recrutement.user.entities.*;
import ma.emsi.recrutement.user.repositories.UtilisateurRepository;
import ma.emsi.recrutement.user.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    public record RegisterRequest(
            @NotBlank String nom,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 6) String motDePasse,
            @NotNull Role role,
            String ville,
            String telephone, String competences, Integer experienceAns, String niveauEtude, String typeSouhaite,
            String nomAssociation, String domaine, String description) {}

    public record LoginRequest(@NotBlank String email, @NotBlank String motDePasse) {}

    public record AuthResponse(String token, Utilisateur utilisateur) {}

    private final UtilisateurRepository repo;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthController(UtilisateurRepository repo, PasswordEncoder encoder, JwtService jwt) {
        this.repo = repo;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest r) {
        if (repo.findByEmail(r.email().toLowerCase()).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cet e-mail est déjà utilisé");
        Utilisateur u = switch (r.role()) {
            case COLLABORATEUR -> {
                Collaborateur c = new Collaborateur();
                c.setVille(r.ville());
                c.setTelephone(r.telephone());
                c.setCompetences(r.competences());
                c.setExperienceAns(r.experienceAns() == null ? 0 : r.experienceAns());
                c.setNiveauEtude(r.niveauEtude());
                c.setTypeSouhaite(r.typeSouhaite());
                yield c;
            }
            case ASSOCIATION -> {
                Association a = new Association();
                a.setNomAssociation(r.nomAssociation() != null ? r.nomAssociation() : r.nom());
                a.setDomaine(r.domaine());
                a.setVille(r.ville());
                a.setDescription(r.description());
                a.setEstValidee(false); // doit être validée par l'administrateur
                a.setNbAvis(0);
                yield a;
            }
            case ADMIN -> throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Création d'administrateur interdite");
        };
        u.setNom(r.nom());
        u.setEmail(r.email().toLowerCase());
        u.setMotDePasse(encoder.encode(r.motDePasse()));
        u.setRole(r.role());
        u.setDateInscription(LocalDate.now());
        u = repo.save(u);
        return new AuthResponse(jwt.generer(u), u);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest r) {
        Utilisateur u = repo.findByEmail(r.email().toLowerCase())
                .filter(x -> encoder.matches(r.motDePasse(), x.getMotDePasse()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou mot de passe incorrect"));
        return new AuthResponse(jwt.generer(u), u);
    }
}
