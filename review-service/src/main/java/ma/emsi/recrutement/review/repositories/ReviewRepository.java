package ma.emsi.recrutement.review.repositories;

import ma.emsi.recrutement.review.entities.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByAssociationIdAndMasqueFalseOrderByDateAvisDesc(Long associationId);

    List<Review> findByMasqueFalse();

    List<Review> findBySignaleTrueAndMasqueFalse();

    List<Review> findByCollaborateurIdOrderByDateAvisDesc(Long collaborateurId);

    boolean existsByCollaborateurIdAndAssociationId(Long collaborateurId, Long associationId);
}
