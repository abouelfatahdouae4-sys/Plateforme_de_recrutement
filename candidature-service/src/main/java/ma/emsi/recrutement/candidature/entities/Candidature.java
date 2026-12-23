package ma.emsi.recrutement.candidature.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Une candidature à une offre, ou une demande spontanée (offreId = null)
 * adressée directement à une association.
 */
@Entity
@Getter @Setter
public class Candidature {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long collaborateurId;
    private String collaborateurNom;
    private String collaborateurEmail;
    /** Null pour une demande spontanée. */
    private Long offreId;
    private String offreTitre;
    private Long associationId;
    private String associationNom;
    private LocalDateTime dateCandidature;
    private boolean viaCV;
    @Column(length = 4000)
    private String message;
    @Column(length = 2000)
    private String competences;
    private Integer experienceAns;
    /** Chemin du fichier PDF stocké sur le disque du service. */
    @JsonIgnore
    private String cvFichier;
    private String cvNomOriginal;
    @JsonIgnore
    @Lob
    @Column(columnDefinition = "TEXT")
    private String texteCV;
    /** Catégorie métier prédite par l'IA. */
    private String categorie;
    /** Score de compatibilité offre / profil, entre 0 et 100. */
    private Double scoreMatching;
    /** true quand le service IA a terminé l'analyse. */
    private boolean analyseTerminee;
    @Enumerated(EnumType.STRING)
    private StatutCandidature statut;

    public boolean isSpontanee() {
        return offreId == null;
    }
}
