package ma.emsi.recrutement.review.services;

import ma.emsi.recrutement.review.clients.UserClient;
import ma.emsi.recrutement.review.entities.AssociationScore;
import ma.emsi.recrutement.review.entities.Review;
import ma.emsi.recrutement.review.repositories.AssociationScoreRepository;
import ma.emsi.recrutement.review.repositories.ReviewRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Classement des associations (section 5.3 du cahier des charges) :
 * Note bayésienne      = (C × m + somme des notes) / (C + n)
 * Sentiment bayésien   = (C × s + somme des sentiments) / (C + n)
 * Score (sur 100)      = 100 × (poidsNote × Note bayésienne / 5 + poidsSentiment × Sentiment bayésien)
 * m et s sont la note et le sentiment moyens de toute la plateforme : une association
 * avec peu d'avis est ramenée vers la moyenne, pour les deux critères.
 */
@Service
public class ClassementService {
    private static final Logger log = LoggerFactory.getLogger(ClassementService.class);

    private final ReviewRepository reviews;
    private final AssociationScoreRepository scores;
    private final UserClient users;
    private final double seuil;
    private final double poidsNote;
    private final double poidsSentiment;

    public ClassementService(ReviewRepository reviews, AssociationScoreRepository scores, UserClient users,
                             @Value("${app.classement.seuil-confiance:10}") double seuil,
                             @Value("${app.classement.poids-note:0.7}") double poidsNote,
                             @Value("${app.classement.poids-sentiment:0.3}") double poidsSentiment) {
        this.reviews = reviews;
        this.scores = scores;
        this.users = users;
        this.seuil = seuil;
        this.poidsNote = poidsNote;
        this.poidsSentiment = poidsSentiment;
    }

    /** Valeur de sentiment d'un avis entre 0 et 1 ; à défaut d'analyse IA, déduite de la note. */
    static double valeurSentiment(Review r) {
        if (r.getScoreSentiment() != null) return r.getScoreSentiment();
        if (r.getNote() >= 4) return 1.0;
        if (r.getNote() == 3) return 0.5;
        return 0.0;
    }

    /** Recalcule toutes les associations : la moyenne globale m change à chaque avis. */
    @Transactional
    public synchronized void recalculer() {
        List<Review> visibles = reviews.findByMasqueFalse();
        double m = visibles.stream().mapToInt(Review::getNote).average().orElse(3.0);
        double sGlobal = visibles.stream().mapToDouble(ClassementService::valeurSentiment).average().orElse(0.5);
        Map<Long, List<Review>> parAssociation = visibles.stream()
                .collect(Collectors.groupingBy(Review::getAssociationId));

        // Les associations dont tous les avis ont été masqués sortent du classement
        scores.findAll().stream()
                .filter(s -> !parAssociation.containsKey(s.getAssociationId()))
                .forEach(s -> {
                    scores.delete(s);
                    try {
                        users.majScore(s.getAssociationId(), 0, 0);
                    } catch (Exception e) {
                        log.warn("Score non transmis à user-service : {}", e.getMessage());
                    }
                });

        parAssociation.forEach((associationId, liste) -> {
            int n = liste.size();
            double somme = liste.stream().mapToInt(Review::getNote).sum();
            double bayes = (seuil * m + somme) / (seuil + n);
            double sommeSentiments = liste.stream().mapToDouble(ClassementService::valeurSentiment).sum();
            double sentimentBayes = (seuil * sGlobal + sommeSentiments) / (seuil + n);

            AssociationScore s = scores.findById(associationId).orElseGet(AssociationScore::new);
            s.setAssociationId(associationId);
            s.setNbAvis(n);
            s.setMoyenne(arrondi(somme / n));
            s.setNoteBayesienne(arrondi(bayes));
            s.setSentimentMoyen(arrondi(sommeSentiments / n));
            s.setScore(arrondi(100 * (poidsNote * bayes / 5 + poidsSentiment * sentimentBayes)));
            scores.save(s);
            try {
                users.majScore(associationId, s.getScore(), n);
            } catch (Exception e) {
                log.warn("Score non transmis à user-service : {}", e.getMessage());
            }
        });
    }

    private static double arrondi(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
