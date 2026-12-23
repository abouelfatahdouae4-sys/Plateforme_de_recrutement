package ma.emsi.recrutement.user.entities;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Entity
@DiscriminatorValue("COLLABORATEUR")
@Getter @Setter
public class Collaborateur extends Utilisateur {
    private String telephone;
    private String ville;
    /** Compétences séparées par des virgules. */
    @Column(length = 2000)
    private String competences;
    private Integer experienceAns;
    private String niveauEtude;
    /** BENEVOLE ou CONTRAT */
    private String typeSouhaite;
    /** Catégorie métier prédite par le service IA. */
    private String categorieIA;
    /** Segment (cluster) calculé par le service IA. */
    private Integer segment;
}
