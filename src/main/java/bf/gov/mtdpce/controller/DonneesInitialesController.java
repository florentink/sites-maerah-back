package bf.gov.mtdpce.controller;

import bf.gov.mtdpce.dto.ApiResponse;
import bf.gov.mtdpce.dto.importexport.StatutInitialisationDTO;
import bf.gov.mtdpce.interf.DonneesInitialesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Rechargement/purge du jeu de donnees de demonstration. Reserve au role le plus
 * eleve car {@code nettoyer()} est une operation destructive sur la base.
 */
@RestController
@RequestMapping("/api/v1/donnees-initiales")
@RequiredArgsConstructor
@Tag(name = "Donnees initiales", description = "Initialisation et nettoyage du jeu de donnees de demonstration")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class DonneesInitialesController {

    private final DonneesInitialesService donneesInitialesService;

    @GetMapping("/statut")
    @Operation(summary = "Statut courant de l'initialisation/nettoyage (a interroger en polling)")
    public ResponseEntity<ApiResponse<StatutInitialisationDTO>> statut() {
        return ResponseEntity.ok(ApiResponse.success(donneesInitialesService.getStatut()));
    }

    @PostMapping("/initialiser")
    @Operation(summary = "Recharge le jeu de donnees de demo (idempotent, asynchrone)")
    public ResponseEntity<ApiResponse<Void>> initialiser() {
        donneesInitialesService.initialiser();
        return ResponseEntity.ok(ApiResponse.success("Initialisation demarree", null));
    }

    @PostMapping("/nettoyer")
    @Operation(summary = "Purge les donnees transactionnelles/metier (comptes et referentiel de base preserves)")
    public ResponseEntity<ApiResponse<Void>> nettoyer() {
        donneesInitialesService.nettoyer();
        return ResponseEntity.ok(ApiResponse.success("Nettoyage termine", null));
    }
}
