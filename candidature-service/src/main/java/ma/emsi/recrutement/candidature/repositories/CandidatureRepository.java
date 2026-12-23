package ma.emsi.recrutement.candidature.repositories;

import ma.emsi.recrutement.candidature.entities.Candidature;
import ma.emsi.recrutement.candidature.entities.StatutCandidature;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CandidatureRepository extends JpaRepository<Candidature, Long> {
    List<Candidature> findByCollaborateurIdOrderByDateCandidatureDesc(Long collaborateurId);

    List<Candidature> findByAssociationIdOrderByScoreMatchingDesc(Long associationId);

    boolean existsByCollaborateurIdAndAssociationIdAndStatut(Long collaborateurId, Long associationId, StatutCandidature statut);

    boolean existsByCollaborateurIdAndOffreId(Long collaborateurId, Long offreId);
}
