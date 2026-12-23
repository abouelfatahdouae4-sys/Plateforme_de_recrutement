package ma.emsi.recrutement.offre.repositories;

import ma.emsi.recrutement.offre.entities.Offre;
import ma.emsi.recrutement.offre.entities.TypeOffre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OffreRepository extends JpaRepository<Offre, Long> {

    @Query("""
            select o from Offre o
            where o.estOuverte = true
              and (:type is null or o.type = :type)
              and (:ville is null or lower(o.ville) like lower(concat('%', :ville, '%')))
              and (:domaine is null or lower(o.domaine) like lower(concat('%', :domaine, '%')))
              and (:q is null or lower(o.titre) like lower(concat('%', :q, '%'))
                   or lower(o.description) like lower(concat('%', :q, '%')))
            order by o.datePublication desc, o.id desc
            """)
    List<Offre> rechercher(@Param("type") TypeOffre type, @Param("ville") String ville,
                           @Param("domaine") String domaine, @Param("q") String q);

    List<Offre> findByAssociationIdOrderByIdDesc(Long associationId);
}
