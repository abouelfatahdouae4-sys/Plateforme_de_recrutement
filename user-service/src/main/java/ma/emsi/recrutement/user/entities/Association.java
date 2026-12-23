package ma.emsi.recrutement.user.entities;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Entity
@DiscriminatorValue("ASSOCIATION")
@Getter @Setter
public class Association extends Utilisateur {
    private String nomAssociation;
    private String domaine;
    private String ville;
    @Column(length = 2000)
    private String description;
    private boolean estValidee;
    /** Score de classement, calculé par review-service. */
    private Double score;
    private Integer nbAvis;
}
