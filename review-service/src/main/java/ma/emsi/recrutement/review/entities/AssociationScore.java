package ma.emsi.recrutement.review.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

/** Résultat du calcul de classement pour une association. */
@Entity
@Getter @Setter
public class AssociationScore {
    @Id
    private Long associationId;
    private int nbAvis;
    private double moyenne;
    private double noteBayesienne;
    private double sentimentMoyen;
    private double score;
}
