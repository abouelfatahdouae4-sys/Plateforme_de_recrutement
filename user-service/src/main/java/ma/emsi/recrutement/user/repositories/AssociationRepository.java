package ma.emsi.recrutement.user.repositories;

import ma.emsi.recrutement.user.entities.Association;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssociationRepository extends JpaRepository<Association, Long> {
    List<Association> findByEstValidee(boolean estValidee);
}
