package ma.emsi.recrutement.offre.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Getter @Setter
public class Offre {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank
    private String titre;
    @NotBlank
    @Column(length = 4000)
    private String description;
    /** Compétences recherchées, séparées par des virgules. */
    @Column(length = 1000)
    private String competencesRequises;
    @NotNull
    @Enumerated(EnumType.STRING)
    private TypeOffre type;
    private String ville;
    private String domaine;
    private LocalDate dateDebut;
    /** Durée en mois (facultative). */
    private Integer dureeMois;
    private boolean estOuverte = true;
    private LocalDate datePublication;
    private Long associationId;
    private String associationNom;
}
