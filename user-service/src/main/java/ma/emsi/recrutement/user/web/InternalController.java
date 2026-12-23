package ma.emsi.recrutement.user.web;

import ma.emsi.recrutement.user.repositories.AssociationRepository;
import ma.emsi.recrutement.user.repositories.CollaborateurRepository;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Points d'accès appelés uniquement par les autres microservices
 * (non routés par la gateway, donc inaccessibles depuis l'extérieur).
 */
@RestController
@RequestMapping("/internal")
public class InternalController {
    private final AssociationRepository associations;
    private final CollaborateurRepository collaborateurs;

    public InternalController(AssociationRepository associations, CollaborateurRepository collaborateurs) {
        this.associations = associations;
        this.collaborateurs = collaborateurs;
    }

    @PutMapping("/associations/{id}/score")
    public void majScore(@PathVariable Long id, @RequestParam double score, @RequestParam int nbAvis) {
        associations.findById(id).ifPresent(a -> {
            a.setScore(score);
            a.setNbAvis(nbAvis);
            associations.save(a);
        });
    }

    @PutMapping("/collaborateurs/{id}/profil-ia")
    public void majProfilIA(@PathVariable Long id, @RequestBody Map<String, Object> profil) {
        collaborateurs.findById(id).ifPresent(c -> {
            if (profil.get("categorie") != null) c.setCategorieIA((String) profil.get("categorie"));
            if (profil.get("competences") != null && (c.getCompetences() == null || c.getCompetences().isBlank()))
                c.setCompetences((String) profil.get("competences"));
            collaborateurs.save(c);
        });
    }
}
