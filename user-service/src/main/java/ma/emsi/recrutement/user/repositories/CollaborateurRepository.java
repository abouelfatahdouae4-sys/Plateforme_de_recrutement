package ma.emsi.recrutement.user.repositories;

import ma.emsi.recrutement.user.entities.Collaborateur;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CollaborateurRepository extends JpaRepository<Collaborateur, Long> {
}
