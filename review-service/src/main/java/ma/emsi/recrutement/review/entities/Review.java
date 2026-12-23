package ma.emsi.recrutement.review.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter @Setter
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long collaborateurId;
    private String collaborateurNom;
    private Long associationId;
    /** Note de 1 à 5. */
    private int note;
    @Column(length = 2000)
    private String commentaire;
    /** positif, neutre ou negatif (null tant que l'IA n'a pas répondu). */
    private String sentiment;
    /** Probabilité que l'avis soit positif, entre 0 et 1. */
    private Double scoreSentiment;
    private LocalDateTime dateAvis;
    private boolean signale;
    /** Avis masqué par l'administrateur après modération. */
    private boolean masque;
}
