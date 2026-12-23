package ma.emsi.recrutement.candidature.services;

import ma.emsi.recrutement.candidature.clients.AiClient;
import ma.emsi.recrutement.candidature.clients.OffreClient;
import ma.emsi.recrutement.candidature.clients.OffreDto;
import ma.emsi.recrutement.candidature.clients.UserClient;
import ma.emsi.recrutement.candidature.entities.Candidature;
import ma.emsi.recrutement.candidature.repositories.CandidatureRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Analyse IA d'une candidature, exécutée en arrière-plan (@Async) pour ne pas
 * faire attendre le collaborateur. Un circuit breaker protège la plateforme :
 * si le service IA est en panne, la candidature reste enregistrée sans score.
 */
@Service
public class AnalyseService {
    private static final Logger log = LoggerFactory.getLogger(AnalyseService.class);

    private final CandidatureRepository repo;
    private final AiClient ai;
    private final OffreClient offres;
    private final UserClient users;
    private final CircuitBreaker breaker;

    public AnalyseService(CandidatureRepository repo, AiClient ai, OffreClient offres, UserClient users,
                          CircuitBreakerFactory<?, ?> factory) {
        this.repo = repo;
        this.ai = ai;
        this.offres = offres;
        this.users = users;
        this.breaker = factory.create("ai-service");
    }

    @Async
    public void analyser(Long candidatureId) {
        Candidature c = repo.findById(candidatureId).orElse(null);
        if (c == null) return;
        breaker.run(() -> {
            try {
                executer(c);
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
            return true;
        }, erreur -> {
            log.warn("Analyse IA impossible pour la candidature {} : {}", candidatureId, erreur.getMessage());
            return false;
        });
    }

    private void executer(Candidature c) throws Exception {
        // 1. Extraction et classification du profil
        AiClient.AnalyseCV analyse;
        if (c.isViaCV() && c.getCvFichier() != null) {
            byte[] pdf = Files.readAllBytes(Path.of(c.getCvFichier()));
            analyse = ai.analyserCV(pdf, c.getCvNomOriginal());
        } else {
            analyse = ai.analyserTexte(texteProfil(c));
        }
        if (analyse != null) {
            c.setTexteCV(analyse.texte());
            c.setCategorie(analyse.categorie());
            if ((c.getCompetences() == null || c.getCompetences().isBlank()) && analyse.competences() != null)
                c.setCompetences(String.join(", ", analyse.competences()));
            if (c.getExperienceAns() == null && analyse.experienceAns() != null)
                c.setExperienceAns(analyse.experienceAns());
        }

        // 2. Score de matching avec l'offre (pas d'offre pour une demande spontanée)
        if (c.getOffreId() != null) {
            OffreDto o = offres.getOffre(c.getOffreId());
            String texteOffre = o.titre() + ". " + o.description() + ". " + nn(o.competencesRequises());
            AiClient.Matching m = ai.matching(texteOffre, texteProfil(c));
            if (m != null) c.setScoreMatching(m.score());
        }
        c.setAnalyseTerminee(true);
        repo.save(c);

        // 3. Le profil du collaborateur est enrichi dans user-service
        Map<String, Object> profil = new HashMap<>();
        profil.put("categorie", c.getCategorie());
        profil.put("competences", c.getCompetences());
        try {
            users.majProfilIA(c.getCollaborateurId(), profil);
        } catch (Exception e) {
            log.warn("Mise à jour du profil IA impossible : {}", e.getMessage());
        }
    }

    private static String texteProfil(Candidature c) {
        return nn(c.getCompetences()) + ". " + nn(c.getMessage()) + ". " + nn(c.getTexteCV());
    }

    private static String nn(String s) {
        return s == null ? "" : s;
    }
}
