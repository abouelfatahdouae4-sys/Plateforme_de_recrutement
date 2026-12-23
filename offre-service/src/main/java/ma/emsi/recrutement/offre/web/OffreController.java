package ma.emsi.recrutement.offre.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import ma.emsi.recrutement.offre.entities.Offre;
import ma.emsi.recrutement.offre.entities.TypeOffre;
import ma.emsi.recrutement.offre.repositories.OffreRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/offres")
public class OffreController {
    private final OffreRepository repo;

    public OffreController(OffreRepository repo) {
        this.repo = repo;
    }

    /** Recherche publique des offres ouvertes, avec filtres facultatifs. */
    @GetMapping
    public List<Offre> rechercher(@RequestParam(required = false) TypeOffre type,
                                 @RequestParam(required = false) String ville,
                                 @RequestParam(required = false) String domaine,
                                 @RequestParam(required = false) String q) {
        return repo.rechercher(type, vide(ville), vide(domaine), vide(q));
    }

    @GetMapping("/{id}")
    public Offre get(@PathVariable Long id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Offre introuvable"));
    }

    @GetMapping("/mes-offres")
    public List<Offre> mesOffres(HttpServletRequest req) {
        CurrentUser u = CurrentUser.from(req);
        u.exiger("ASSOCIATION");
        return repo.findByAssociationIdOrderByIdDesc(u.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Offre publier(HttpServletRequest req, @Valid @RequestBody Offre offre) {
        CurrentUser u = CurrentUser.from(req);
        u.exiger("ASSOCIATION");
        if (!u.valide())
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Votre association doit être validée par l'administrateur avant de publier (reconnectez-vous après validation)");
        offre.setId(null);
        offre.setAssociationId(u.id());
        offre.setAssociationNom(u.nom());
        offre.setEstOuverte(true);
        offre.setDatePublication(LocalDate.now());
        return repo.save(offre);
    }

    @PutMapping("/{id}")
    public Offre modifier(HttpServletRequest req, @PathVariable Long id, @Valid @RequestBody Offre maj) {
        Offre o = proprietaire(req, id);
        o.setTitre(maj.getTitre());
        o.setDescription(maj.getDescription());
        o.setCompetencesRequises(maj.getCompetencesRequises());
        o.setType(maj.getType());
        o.setVille(maj.getVille());
        o.setDomaine(maj.getDomaine());
        o.setDateDebut(maj.getDateDebut());
        o.setDureeMois(maj.getDureeMois());
        return repo.save(o);
    }

    @PutMapping("/{id}/cloturer")
    public Offre cloturer(HttpServletRequest req, @PathVariable Long id) {
        Offre o = proprietaire(req, id);
        o.setEstOuverte(false);
        return repo.save(o);
    }

    private Offre proprietaire(HttpServletRequest req, Long id) {
        CurrentUser u = CurrentUser.from(req);
        Offre o = get(id);
        if (!o.getAssociationId().equals(u.id()) && !"ADMIN".equals(u.role()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cette offre ne vous appartient pas");
        return o;
    }

    private static String vide(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
