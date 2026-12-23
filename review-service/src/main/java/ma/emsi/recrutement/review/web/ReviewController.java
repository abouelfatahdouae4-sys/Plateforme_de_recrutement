package ma.emsi.recrutement.review.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ma.emsi.recrutement.review.clients.AssociationDto;
import ma.emsi.recrutement.review.clients.CandidatureClient;
import ma.emsi.recrutement.review.clients.UserClient;
import ma.emsi.recrutement.review.entities.AssociationScore;
import ma.emsi.recrutement.review.entities.Review;
import ma.emsi.recrutement.review.repositories.AssociationScoreRepository;
import ma.emsi.recrutement.review.repositories.ReviewRepository;
import ma.emsi.recrutement.review.services.ClassementService;
import ma.emsi.recrutement.review.services.SentimentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    public record AvisRequest(@NotNull Long associationId,
                              @Min(1) @Max(5) int note,
                              @Size(max = 2000) String commentaire) {}

    public record LigneClassement(int rang, Long associationId, String nomAssociation, String domaine, String ville,
                                  int nbAvis, double moyenne, double noteBayesienne, double sentimentMoyen, double score) {}

    private final ReviewRepository reviews;
    private final AssociationScoreRepository scores;
    private final CandidatureClient candidatures;
    private final UserClient users;
    private final SentimentService sentiment;
    private final ClassementService classement;

    public ReviewController(ReviewRepository reviews, AssociationScoreRepository scores,
                            CandidatureClient candidatures, UserClient users,
                            SentimentService sentiment, ClassementService classement) {
        this.reviews = reviews;
        this.scores = scores;
        this.candidatures = candidatures;
        this.users = users;
        this.sentiment = sentiment;
        this.classement = classement;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Review publier(HttpServletRequest req, @Valid @RequestBody AvisRequest a) {
        CurrentUser u = CurrentUser.from(req);
        u.exiger("COLLABORATEUR");
        // Règle de gestion : seul un collaborateur accepté par l'association peut la noter
        if (!candidatures.aCollabore(u.id(), a.associationId()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Vous pouvez donner un avis seulement si une de vos candidatures a été acceptée par cette association");
        if (reviews.existsByCollaborateurIdAndAssociationId(u.id(), a.associationId()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Vous avez déjà donné un avis sur cette association");
        Review r = new Review();
        r.setCollaborateurId(u.id());
        r.setCollaborateurNom(u.nom());
        r.setAssociationId(a.associationId());
        r.setNote(a.note());
        r.setCommentaire(a.commentaire());
        r.setDateAvis(LocalDateTime.now());
        r = reviews.save(r);
        sentiment.analyser(r.getId());
        return r;
    }

    @GetMapping("/association/{id}")
    public List<Review> avisAssociation(@PathVariable Long id) {
        return reviews.findByAssociationIdAndMasqueFalseOrderByDateAvisDesc(id);
    }

    @GetMapping("/mes-avis")
    public List<Review> mesAvis(HttpServletRequest req) {
        return reviews.findByCollaborateurIdOrderByDateAvisDesc(CurrentUser.from(req).id());
    }

    /** Classement public : associations notées d'abord (par score), puis celles sans avis. */
    @GetMapping("/classement")
    public List<LigneClassement> classement() {
        List<AssociationDto> associations = users.associationsValidees();
        List<LigneClassement> lignes = new ArrayList<>();
        for (AssociationDto a : associations) {
            AssociationScore s = scores.findById(a.id()).orElse(null);
            lignes.add(new LigneClassement(0, a.id(), a.nomAssociation(), a.domaine(), a.ville(),
                    s == null ? 0 : s.getNbAvis(), s == null ? 0 : s.getMoyenne(),
                    s == null ? 0 : s.getNoteBayesienne(), s == null ? 0 : s.getSentimentMoyen(),
                    s == null ? 0 : s.getScore()));
        }
        lignes.sort(Comparator.comparingDouble(LigneClassement::score).reversed());
        List<LigneClassement> resultat = new ArrayList<>();
        for (int i = 0; i < lignes.size(); i++) {
            LigneClassement l = lignes.get(i);
            resultat.add(new LigneClassement(i + 1, l.associationId(), l.nomAssociation(), l.domaine(), l.ville(),
                    l.nbAvis(), l.moyenne(), l.noteBayesienne(), l.sentimentMoyen(), l.score()));
        }
        return resultat;
    }

    @PutMapping("/{id}/signaler")
    public Review signaler(HttpServletRequest req, @PathVariable Long id) {
        CurrentUser.from(req);
        Review r = trouver(id);
        r.setSignale(true);
        return reviews.save(r);
    }

    @GetMapping("/signales")
    public List<Review> signales(HttpServletRequest req) {
        CurrentUser.from(req).exiger("ADMIN");
        return reviews.findBySignaleTrueAndMasqueFalse();
    }

    /** L'admin masque l'avis (masquer=true) ou le garde et retire le signalement (masquer=false). */
    @PutMapping("/{id}/moderer")
    public Review moderer(HttpServletRequest req, @PathVariable Long id, @RequestParam boolean masquer) {
        CurrentUser.from(req).exiger("ADMIN");
        Review r = trouver(id);
        r.setMasque(masquer);
        r.setSignale(false);
        r = reviews.save(r);
        classement.recalculer();
        return r;
    }

    private Review trouver(Long id) {
        return reviews.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Avis introuvable"));
    }
}
