package ma.emsi.recrutement.candidature.clients;

public record OffreDto(Long id, String titre, String description, String competencesRequises,
                       String type, String ville, String domaine, boolean estOuverte,
                       Long associationId, String associationNom) {}
