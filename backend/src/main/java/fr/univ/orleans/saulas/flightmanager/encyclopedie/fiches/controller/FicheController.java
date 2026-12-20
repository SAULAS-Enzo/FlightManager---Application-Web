package fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.model.Fiche;
import fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.service.FicheServiceInterface;
import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.model.Utilisateur;
import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.service.UtilisateurService;

@RestController
@RequestMapping("/encyclopedie")
public class FicheController {

    private final FicheServiceInterface ficheService;
    private final UtilisateurService utilisateurService;

    public FicheController(FicheServiceInterface ficheService, UtilisateurService utilisateurService) {
        this.ficheService = ficheService;
        this.utilisateurService = utilisateurService;
    }

    @GetMapping("/fiches")
    public ResponseEntity<List<Fiche>> getFichesPubliques() {
        return ResponseEntity.ok(ficheService.getFichesPubliques());
    }

    @GetMapping("/fiches/{id}")
    public ResponseEntity<?> getFicheById(@PathVariable Long id, Authentication authentication) {
        Optional<Fiche> ficheOpt = ficheService.getFicheById(id);
        if (ficheOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Fiche introuvable."));
        }

        Fiche fiche = ficheOpt.get();
        if (!fiche.estPublique() && !estAuteur(fiche, authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Cette fiche est privée."));
        }

        return ResponseEntity.ok(fiche);
    }

    @GetMapping("/utilisateurs/{id}/fiches")
    public ResponseEntity<List<Fiche>> getFichesUtilisateur(@PathVariable Long id, Authentication authentication) {
        Optional<Utilisateur> proprietaireOpt = utilisateurService.findById(id);
        if (proprietaireOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        boolean estProprietaire = authentication != null
                && authentication.isAuthenticated()
                && proprietaireOpt.get().getNomUtilisateur().equals(authentication.getName());

        return ficheService.getFichesUtilisateur(id)
                .map(fiches -> estProprietaire
                        ? fiches
                        : fiches.stream().filter(Fiche::estPublique).toList())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/mes-fiches")
    public ResponseEntity<?> getMesFiches(Authentication authentication) {
        Optional<Utilisateur> utilisateurOpt = resoudreUtilisateur(authentication);
        if (utilisateurOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Authentification requise."));
        }

        return ficheService.getFichesUtilisateur(utilisateurOpt.get().getId())
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.ok(List.of()));
    }

    @PostMapping("/fiches")
    public ResponseEntity<?> creerFiche(@RequestBody(required = false) FicheRequest request,
                                        Authentication authentication) {
        Optional<Utilisateur> auteurOpt = resoudreUtilisateur(authentication);
        if (auteurOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Authentification requise."));
        }

        if (request == null
                || !StringUtils.hasText(request.titre())
                || !StringUtils.hasText(request.description())
                || !StringUtils.hasText(request.cheminPDF())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Le titre, la description et le chemin du PDF sont obligatoires."));
        }

        Fiche fiche = new Fiche(
                auteurOpt.get(),
                request.titre().trim(),
                request.description().trim(),
                StringUtils.hasText(request.logoUrl()) ? request.logoUrl().trim() : null,
                request.cheminPDF().trim(),
                LocalDate.now(),
                Boolean.TRUE.equals(request.publique()));

        Fiche creee = ficheService.createFiche(fiche, auteurOpt.get());
        return ResponseEntity.status(HttpStatus.CREATED).body(creee);
    }

    @PutMapping("/fiches/{id}")
    public ResponseEntity<?> modifierFiche(@PathVariable Long id,
                                           @RequestBody(required = false) FicheUpdateRequest request,
                                           Authentication authentication) {
        if (request == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Les données de mise à jour sont obligatoires."));
        }

        Optional<Fiche> existanteOpt = ficheService.getFicheById(id);
        if (existanteOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Fiche introuvable."));
        }

        if (!estAuteur(existanteOpt.get(), authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Vous n'êtes pas autorisé à modifier cette fiche."));
        }

        return ficheService.updateFiche(
                        id,
                        request.titre(),
                        request.description(),
                        request.logoUrl(),
                        request.cheminPDF(),
                        request.publique())
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Fiche introuvable.")));
    }

    @DeleteMapping("/fiches/{id}")
    public ResponseEntity<?> supprimerFiche(@PathVariable Long id, Authentication authentication) {
        Optional<Fiche> existanteOpt = ficheService.getFicheById(id);
        if (existanteOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Fiche introuvable."));
        }

        if (!estAuteur(existanteOpt.get(), authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Vous n'êtes pas autorisé à supprimer cette fiche."));
        }

        ficheService.deleteFiche(id);
        return ResponseEntity.noContent().build();
    }

    private Optional<Utilisateur> resoudreUtilisateur(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }
        return utilisateurService.findByNomUtilisateur(authentication.getName());
    }

    private boolean estAuteur(Fiche fiche, Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && fiche.getAuteur() != null
                && authentication.getName().equals(fiche.getAuteur().getNomUtilisateur());
    }

    public record FicheRequest(String titre,
                               String description,
                               String logoUrl,
                               String cheminPDF,
                               Boolean publique) {}

    public record FicheUpdateRequest(String titre,
                                     String description,
                                     String logoUrl,
                                     String cheminPDF,
                                     Boolean publique) {}
}
