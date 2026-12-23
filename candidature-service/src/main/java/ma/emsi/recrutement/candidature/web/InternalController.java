package ma.emsi.recrutement.candidature.web;

import ma.emsi.recrutement.candidature.entities.StatutCandidature;
import ma.emsi.recrutement.candidature.repositories.CandidatureRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Appelé par review-service : seul un collaborateur accepté peut laisser un avis. */
@RestController
@RequestMapping("/internal/candidatures")
public class InternalController {
    private final CandidatureRepository repo;

    public InternalController(CandidatureRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/verifier")
    public boolean aCollabore(@RequestParam Long collaborateurId, @RequestParam Long associationId) {
        return repo.existsByCollaborateurIdAndAssociationIdAndStatut(collaborateurId, associationId, StatutCandidature.ACCEPTEE);
    }
}
