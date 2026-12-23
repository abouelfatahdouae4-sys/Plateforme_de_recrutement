package ma.emsi.recrutement.user.web;

import jakarta.servlet.http.HttpServletRequest;
import ma.emsi.recrutement.user.entities.Association;
import ma.emsi.recrutement.user.entities.Collaborateur;
import ma.emsi.recrutement.user.entities.Utilisateur;
import ma.emsi.recrutement.user.repositories.AssociationRepository;
import ma.emsi.recrutement.user.repositories.CollaborateurRepository;
import ma.emsi.recrutement.user.repositories.UtilisateurRepository;
import ma.emsi.recrutement.user.security.CurrentUser;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UtilisateurRepository users;
    private final AssociationRepository associations;
    private final CollaborateurRepository collaborateurs;

    public UserController(UtilisateurRepository users, AssociationRepository associations,
                          CollaborateurRepository collaborateurs) {
        this.users = users;
        this.associations = associations;
        this.collaborateurs = collaborateurs;
    }

    @GetMapping("/me")
    public Utilisateur me(HttpServletRequest req) {
        return users.findById(CurrentUser.from(req).id())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    /** Mise à jour partielle du profil : seuls les champs envoyés sont modifiés. */
    @PutMapping("/me")
    public Utilisateur updateMe(HttpServletRequest req, @RequestBody Map<String, Object> body) {
        Utilisateur u = me(req);
        if (body.get("nom") != null) u.setNom((String) body.get("nom"));
        if (u instanceof Collaborateur c) {
            if (body.containsKey("telephone")) c.setTelephone((String) body.get("telephone"));
            if (body.containsKey("ville")) c.setVille((String) body.get("ville"));
            if (body.containsKey("competences")) c.setCompetences((String) body.get("competences"));
            if (body.get("experienceAns") != null) c.setExperienceAns(((Number) body.get("experienceAns")).intValue());
            if (body.containsKey("niveauEtude")) c.setNiveauEtude((String) body.get("niveauEtude"));
            if (body.containsKey("typeSouhaite")) c.setTypeSouhaite((String) body.get("typeSouhaite"));
        } else if (u instanceof Association a) {
            if (body.containsKey("nomAssociation")) a.setNomAssociation((String) body.get("nomAssociation"));
            if (body.containsKey("domaine")) a.setDomaine((String) body.get("domaine"));
            if (body.containsKey("ville")) a.setVille((String) body.get("ville"));
            if (body.containsKey("description")) a.setDescription((String) body.get("description"));
        }
        return users.save(u);
    }

    /** Liste publique des associations validées (ou toutes, pour l'admin). */
    @GetMapping("/associations")
    public List<Association> associations(HttpServletRequest req, @RequestParam(defaultValue = "true") boolean validees) {
        if (validees) return associations.findByEstValidee(true);
        CurrentUser.from(req).exiger("ADMIN");
        return associations.findAll();
    }

    @GetMapping("/associations/{id}")
    public Association association(@PathVariable Long id) {
        return associations.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PutMapping("/associations/{id}/valider")
    public Association valider(HttpServletRequest req, @PathVariable Long id, @RequestParam(defaultValue = "true") boolean valide) {
        CurrentUser.from(req).exiger("ADMIN");
        Association a = association(id);
        a.setEstValidee(valide);
        return associations.save(a);
    }

    /** Profil d'un collaborateur, consultable par une association ou l'admin. */
    @GetMapping("/collaborateurs/{id}")
    public Collaborateur collaborateur(HttpServletRequest req, @PathVariable Long id) {
        CurrentUser cu = CurrentUser.from(req);
        if (!cu.role().equals("ASSOCIATION") && !cu.role().equals("ADMIN") && !cu.id().equals(id))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return collaborateurs.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/collaborateurs")
    public List<Collaborateur> tousLesCollaborateurs(HttpServletRequest req) {
        CurrentUser.from(req).exiger("ADMIN");
        return collaborateurs.findAll();
    }

    /** L'admin enregistre les segments calculés par le service IA. */
    @PutMapping("/collaborateurs/segments")
    public void enregistrerSegments(HttpServletRequest req, @RequestBody Map<Long, Integer> segments) {
        CurrentUser.from(req).exiger("ADMIN");
        segments.forEach((id, seg) -> collaborateurs.findById(id).ifPresent(c -> {
            c.setSegment(seg);
            collaborateurs.save(c);
        }));
    }
}
