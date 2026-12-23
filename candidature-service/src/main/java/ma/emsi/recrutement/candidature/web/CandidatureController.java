package ma.emsi.recrutement.candidature.web;

import jakarta.servlet.http.HttpServletRequest;
import ma.emsi.recrutement.candidature.clients.AssociationDto;
import ma.emsi.recrutement.candidature.clients.OffreClient;
import ma.emsi.recrutement.candidature.clients.OffreDto;
import ma.emsi.recrutement.candidature.clients.UserClient;
import ma.emsi.recrutement.candidature.entities.Candidature;
import ma.emsi.recrutement.candidature.entities.StatutCandidature;
import ma.emsi.recrutement.candidature.repositories.CandidatureRepository;
import ma.emsi.recrutement.candidature.services.AnalyseService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/candidatures")
public class CandidatureController {

    public record FormulaireRequest(Long offreId, Long associationId, String message,
                                    String competences, Integer experienceAns) {}

    private final CandidatureRepository repo;
    private final OffreClient offres;
    private final UserClient users;
    private final AnalyseService analyse;
    private final Path dossierCV;

    public CandidatureController(CandidatureRepository repo, OffreClient offres, UserClient users,
                                 AnalyseService analyse, @Value("${app.cv-dir:./cvs}") String dossier) throws IOException {
        this.repo = repo;
        this.offres = offres;
        this.users = users;
        this.analyse = analyse;
        this.dossierCV = Files.createDirectories(Path.of(dossier));
    }

    /** Candidature par formulaire (à une offre, ou demande spontanée si offreId est vide). */
    @PostMapping("/formulaire")
    @ResponseStatus(HttpStatus.CREATED)
    public Candidature parFormulaire(HttpServletRequest req, @RequestBody FormulaireRequest f) {
        Candidature c = nouvelle(req, f.offreId(), f.associationId(), f.message());
        if (f.competences() == null || f.competences().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indiquez au moins une compétence");
        c.setViaCV(false);
        c.setCompetences(f.competences());
        c.setExperienceAns(f.experienceAns());
        c = repo.save(c);
        analyse.analyser(c.getId());
        return c;
    }

    /** Candidature par dépôt de CV (PDF). */
    @PostMapping(value = "/cv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Candidature parCV(HttpServletRequest req,
                             @RequestParam("file") MultipartFile file,
                             @RequestParam(required = false) Long offreId,
                             @RequestParam(required = false) Long associationId,
                             @RequestParam(required = false) String message) throws IOException {
        if (file.isEmpty() || file.getOriginalFilename() == null
                || !file.getOriginalFilename().toLowerCase().endsWith(".pdf"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le CV doit être un fichier PDF");
        Candidature c = nouvelle(req, offreId, associationId, message);
        Path cible = dossierCV.resolve(UUID.randomUUID() + ".pdf");
        file.transferTo(cible.toAbsolutePath());
        c.setViaCV(true);
        c.setCvFichier(cible.toAbsolutePath().toString());
        c.setCvNomOriginal(file.getOriginalFilename());
        c = repo.save(c);
        analyse.analyser(c.getId());
        return c;
    }

    @GetMapping("/mes-candidatures")
    public List<Candidature> mesCandidatures(HttpServletRequest req) {
        CurrentUser u = CurrentUser.from(req);
        u.exiger("COLLABORATEUR");
        return repo.findByCollaborateurIdOrderByDateCandidatureDesc(u.id());
    }

    /** Candidatures reçues par l'association, les plus compatibles d'abord. */
    @GetMapping("/recues")
    public List<Candidature> recues(HttpServletRequest req) {
        CurrentUser u = CurrentUser.from(req);
        u.exiger("ASSOCIATION");
        return repo.findByAssociationIdOrderByScoreMatchingDesc(u.id());
    }

    @PutMapping("/{id}/statut")
    public Candidature changerStatut(HttpServletRequest req, @PathVariable Long id,
                                     @RequestParam StatutCandidature statut) {
        CurrentUser u = CurrentUser.from(req);
        Candidature c = trouver(id);
        if (!c.getAssociationId().equals(u.id()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cette candidature ne vous est pas adressée");
        c.setStatut(statut);
        return repo.save(c);
    }

    /** Téléchargement du CV : par le candidat ou par l'association destinataire. */
    @GetMapping("/{id}/cv")
    public ResponseEntity<Resource> telechargerCV(HttpServletRequest req, @PathVariable Long id) {
        CurrentUser u = CurrentUser.from(req);
        Candidature c = trouver(id);
        if (!u.id().equals(c.getCollaborateurId()) && !u.id().equals(c.getAssociationId()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        if (c.getCvFichier() == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pas de CV");
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + c.getCvNomOriginal() + "\"")
                .body(new FileSystemResource(c.getCvFichier()));
    }

    private Candidature nouvelle(HttpServletRequest req, Long offreId, Long associationId, String message) {
        CurrentUser u = CurrentUser.from(req);
        u.exiger("COLLABORATEUR");
        Candidature c = new Candidature();
        if (offreId != null) {
            OffreDto o = offres.getOffre(offreId);
            if (!o.estOuverte()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cette offre est clôturée");
            if (repo.existsByCollaborateurIdAndOffreId(u.id(), offreId))
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Vous avez déjà postulé à cette offre");
            c.setOffreId(o.id());
            c.setOffreTitre(o.titre());
            c.setAssociationId(o.associationId());
            c.setAssociationNom(o.associationNom());
        } else {
            // Demande spontanée : adressée directement à une association
            if (associationId == null)
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choisissez une offre ou une association");
            AssociationDto a = users.getAssociation(associationId);
            c.setAssociationId(a.id());
            c.setAssociationNom(a.nomAssociation());
            c.setOffreTitre("Demande spontanée");
        }
        c.setCollaborateurId(u.id());
        c.setCollaborateurNom(u.nom());
        c.setCollaborateurEmail(u.email());
        c.setMessage(message);
        c.setDateCandidature(LocalDateTime.now());
        c.setStatut(StatutCandidature.EN_ATTENTE);
        return c;
    }

    private Candidature trouver(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidature introuvable"));
    }
}
