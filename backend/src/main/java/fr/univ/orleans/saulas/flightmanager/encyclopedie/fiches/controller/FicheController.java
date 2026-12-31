package fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.controller;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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
import fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.service.IFicheService;
import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.service.UtilisateurService;
import fr.univ.orleans.saulas.flightmanager.utilisateur.model.Utilisateur;

/**
 * Contrôleur REST exposant les endpoints de consultation, création, modification et suppression
 * des fiches de l'encyclopédie aéronautique.
 */
@RestController
@RequestMapping("/api/encyclopedie")
public class FicheController {

    private static final Logger LOG = LoggerFactory.getLogger(FicheController.class);

    private final IFicheService ficheService;
    private final UtilisateurService utilisateurService;

    /**
     * Construit le contrôleur des fiches avec ses services métiers associés.
     *
     * @param ficheService       le service de gestion des fiches
     * @param utilisateurService le service de gestion des utilisateurs
     */
    public FicheController(IFicheService ficheService, UtilisateurService utilisateurService) {
        this.ficheService = ficheService;
        this.utilisateurService = utilisateurService;
    }

    /**
     * Récupère la liste de toutes les fiches publiques de l'encyclopédie.
     *
     * @return une réponse HTTP 200 contenant la liste des fiches publiques
     */
    @GetMapping("/fiches")
    public ResponseEntity<List<Fiche>> getFichesPubliques() {
        return ResponseEntity.ok(ficheService.getFichesPubliques());
    }

    /**
     * Récupère une fiche par son identifiant en vérifiant les droits d'accès si elle est privée.
     *
     * @param id             l'identifiant unique de la fiche recherchée
     * @param authentication le contexte d'authentification de l'utilisateur courant (peut être {@code null})
     * @return la fiche demandée (200), une erreur 403 si la fiche est privée et non détenue, ou 404 si introuvable
     */
    @GetMapping("/fiches/{id}")
    public ResponseEntity<?> getFicheById(@PathVariable Long id, Authentication authentication) {
        LOG.info(">>> ENTREE : identifiant de la fiche recherchee : {}", id);
        Optional<Fiche> ficheOpt = ficheService.getFicheById(id);
        if (ficheOpt.isEmpty()) {
            LOG.warn("Fiche introuvable pour l'identifiant {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Fiche introuvable."));
        }

        Fiche fiche = ficheOpt.get();
        if (!fiche.estPublique() && !estAuteur(fiche, authentication)) {
            LOG.warn("Tentative d'accès à une donnée privée !");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "Cette fiche est privée."));
        }
        LOG.info("<<< SORTIE : {}", fiche);
        return ResponseEntity.ok(fiche);
    }

    /**
     * Diffuse directement le flux binaire du document PDF associé à une fiche encyclopédique
     * via une URL ASCII sans accent ({@code /api/encyclopedie/fiches/{id}/pdf}), tout en vérifiant
     * les droits d'accès si la fiche est privée.
     *
     * @param id             l'identifiant unique de la fiche dont on souhaite lire le PDF
     * @param authentication le contexte d'authentification courant (pour l'accès aux fiches privées)
     * @return le fichier PDF en affichage {@code inline} (200), 403 si la fiche est privée, ou 404 si introuvable
     */
    @GetMapping("/fiches/{id}/pdf")
    public ResponseEntity<?> getPdfFiche(@PathVariable final Long id, final Authentication authentication) {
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

        Resource ressourcePdf = resoudreRessourcePdf(fiche.getCheminPDF());
        if (ressourcePdf == null || !ressourcePdf.exists()) {
            LOG.warn("Fichier PDF introuvable sur le serveur pour le chemin : {}", fiche.getCheminPDF());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Fichier PDF introuvable sur le serveur."));
        }

        String nomFichier = ressourcePdf.getFilename() != null ? ressourcePdf.getFilename() : "fiche-" + id + ".pdf";
        ContentDisposition disposition = ContentDisposition.inline()
                .filename(nomFichier, StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(ressourcePdf);
    }

    /**
     * Recherche la ressource physique ou classpath correspondant au {@code cheminPDF} d'une fiche.
     *
     * @param cheminPdf le chemin stocké en base (ex. {@code /uploads/fiches/Altimétrie.pdf})
     * @return la {@link Resource} existante, ou {@code null} si aucun emplacement ne contient le fichier
     */
    private Resource resoudreRessourcePdf(final String cheminPdf) {
        if (!StringUtils.hasText(cheminPdf)) {
            return null;
        }

        String cheminRelatif = cheminPdf.trim().replace('\\', '/');
        while (cheminRelatif.startsWith("/")) {
            cheminRelatif = cheminRelatif.substring(1);
        }

        ClassPathResource depuisClasspathStatic = new ClassPathResource("static/" + cheminRelatif);
        if (depuisClasspathStatic.exists()) {
            return depuisClasspathStatic;
        }

        List<Path> candidatsDisque = List.of(
                Paths.get("src", "main", "resources", "static").resolve(cheminRelatif),
                Paths.get("backend", "src", "main", "resources", "static").resolve(cheminRelatif),
                Paths.get(cheminRelatif),
                Paths.get("backend").resolve(cheminRelatif));

        for (Path candidat : candidatsDisque) {
            FileSystemResource ressourceDisque = new FileSystemResource(candidat);
            if (ressourceDisque.exists()) {
                return ressourceDisque;
            }
        }
        return null;
    }

    /**
     * Récupère les fiches appartenant à un utilisateur donné (toutes ses fiches s'il s'agit du propriétaire connecté,
     * uniquement ses fiches publiques sinon).
     *
     * @param id             l'identifiant de l'utilisateur propriétaire
     * @param authentication le contexte d'authentification de l'utilisateur courant
     * @return la liste filtrée des fiches de l'utilisateur (200) ou 404 si l'utilisateur n'existe pas
     */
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

    /**
     * Récupère l'ensemble des fiches (publiques et privées) de l'utilisateur actuellement authentifié.
     *
     * @param authentication le contexte d'authentification de l'utilisateur connecté
     * @return la liste des fiches de l'utilisateur connecté (200) ou 401 si non authentifié
     */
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

    /**
     * Crée une nouvelle fiche dans l'encyclopédie au nom de l'utilisateur authentifié.
     *
     * @param request        les données de création de la fiche
     * @param authentication le contexte d'authentification de l'auteur
     * @return la fiche créée (201), une erreur 400 si des champs obligatoires manquent, ou 401 si non authentifié
     */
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

    /**
     * Met à jour une fiche existante après vérification que l'utilisateur connecté en est bien l'auteur.
     *
     * @param id             l'identifiant de la fiche à modifier
     * @param request        les champs de mise à jour de la fiche
     * @param authentication le contexte d'authentification de l'utilisateur courant
     * @return la fiche mise à jour (200), 400 si le corps est absent, 403 si non auteur, ou 404 si introuvable
     */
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

    /**
     * Supprime une fiche existante après vérification que l'utilisateur connecté en est bien l'auteur.
     *
     * @param id             l'identifiant de la fiche à supprimer
     * @param authentication le contexte d'authentification de l'utilisateur courant
     * @return une réponse vide (204) après suppression, 403 si non auteur, ou 404 si la fiche est introuvable
     */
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

    /**
     * Résout l'entité {@link Utilisateur} correspondant au contexte d'authentification fourni.
     *
     * @param authentication le contexte d'authentification Spring Security
     * @return un {@link Optional} contenant l'utilisateur authentifié s'il existe
     */
    private Optional<Utilisateur> resoudreUtilisateur(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }
        return utilisateurService.findByNomUtilisateur(authentication.getName());
    }

    /**
     * Vérifie si l'utilisateur actuellement authentifié est l'auteur de la fiche donnée.
     *
     * @param fiche          la fiche à contrôler
     * @param authentication le contexte d'authentification courant
     * @return {@code true} si l'utilisateur authentifié est l'auteur de la fiche, {@code false} sinon
     */
    private boolean estAuteur(Fiche fiche, Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && fiche.getAuteur() != null
                && authentication.getName().equals(fiche.getAuteur().getNomUtilisateur());
    }

    /**
     * Données de requête pour la création d'une fiche encyclopédique.
     *
     * @param titre       le titre de la fiche
     * @param description la description du contenu de la fiche
     * @param logoUrl     l'URL optionnelle du logo ou de l'illustration
     * @param cheminPDF   le chemin ou l'URL vers le document PDF associé
     * @param publique    indique si la fiche est visible publiquement
     */
    public record FicheRequest(String titre,
                               String description,
                               String logoUrl,
                               String cheminPDF,
                               Boolean publique) {}

    /**
     * Données de requête pour la mise à jour partielle ou complète d'une fiche encyclopédique.
     *
     * @param titre       le nouveau titre éventuel de la fiche
     * @param description la nouvelle description éventuelle de la fiche
     * @param logoUrl     la nouvelle URL éventuelle du logo
     * @param cheminPDF   le nouveau chemin éventuel du document PDF
     * @param publique    la nouvelle visibilité publique ou privée éventuelle
     */
    public record FicheUpdateRequest(String titre,
                                     String description,
                                     String logoUrl,
                                     String cheminPDF,
                                     Boolean publique) {}
}
