package bf.gov.mtdpce.controller;

import bf.gov.mtdpce.dto.ApiResponse;
import bf.gov.mtdpce.dto.importexport.AnalyseImportDTO;
import bf.gov.mtdpce.dto.importexport.MappingFeuilleDTO;
import bf.gov.mtdpce.dto.importexport.ModeleImportExportDTO;
import bf.gov.mtdpce.dto.importexport.ResultatImportDTO;
import bf.gov.mtdpce.exception.BadRequestException;
import bf.gov.mtdpce.interf.ImportExportService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * API d'import/export de donnees au format Excel (.xlsx).
 * Toutes les operations sont reservees aux administrateurs.
 */
@RestController
@RequestMapping("/api/v1/import-export")
@RequiredArgsConstructor
@Tag(name = "Import/Export", description = "Import, export et transformation de donnees au format Excel")
@PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
public class ImportExportController {

    private static final MediaType XLSX = MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final ImportExportService importExportService;
    private final ObjectMapper objectMapper;

    @GetMapping("/modeles")
    @Operation(summary = "Liste des modeles importables/exportables avec leurs colonnes")
    public ResponseEntity<ApiResponse<List<ModeleImportExportDTO>>> modeles() {
        return ResponseEntity.ok(ApiResponse.success(importExportService.listerModeles()));
    }

    @GetMapping("/modele-fichier")
    @Operation(summary = "Telecharge un classeur Excel vierge (tous les modeles si aucun code fourni)")
    public ResponseEntity<byte[]> modeleFichier(@RequestParam(name = "modeles", required = false) List<String> modeles) {
        byte[] contenu = importExportService.genererModeleFichier(modeles);
        return fichierXlsx(contenu, "modele-import.xlsx");
    }

    @GetMapping("/exporter")
    @Operation(summary = "Exporte les donnees des modeles demandes (tous si aucun code fourni)")
    public ResponseEntity<byte[]> exporter(@RequestParam(name = "modeles", required = false) List<String> modeles) {
        byte[] contenu = importExportService.exporter(modeles);
        return fichierXlsx(contenu, "export-donnees.xlsx");
    }

    @PostMapping(value = "/analyser", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Analyse un fichier Excel uploade : detecte le modele et le mapping de colonnes par feuille")
    public ResponseEntity<ApiResponse<AnalyseImportDTO>> analyser(@RequestParam("file") MultipartFile fichier) {
        return ResponseEntity.ok(ApiResponse.success(importExportService.analyser(fichier)));
    }

    @PostMapping(value = "/importer", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Execute l'import d'un fichier Excel selon le mapping confirme")
    public ResponseEntity<ApiResponse<List<ResultatImportDTO>>> importer(
            @RequestParam("file") MultipartFile fichier,
            @RequestParam("mapping") String mappingJson) {
        List<MappingFeuilleDTO> mappings = parserMapping(mappingJson);
        return ResponseEntity.ok(ApiResponse.success(importExportService.importer(fichier, mappings)));
    }

    @PostMapping(value = "/transformer", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Regenere un fichier Excel au format des modeles de l'application, sans rien enregistrer")
    public ResponseEntity<byte[]> transformer(
            @RequestParam("file") MultipartFile fichier,
            @RequestParam("mapping") String mappingJson) {
        List<MappingFeuilleDTO> mappings = parserMapping(mappingJson);
        byte[] contenu = importExportService.transformer(fichier, mappings);
        return fichierXlsx(contenu, "fichier-transforme.xlsx");
    }

    private List<MappingFeuilleDTO> parserMapping(String mappingJson) {
        try {
            return objectMapper.readValue(mappingJson, new TypeReference<List<MappingFeuilleDTO>>() {
            });
        } catch (JsonProcessingException e) {
            throw new BadRequestException("Mapping JSON invalide");
        }
    }

    private ResponseEntity<byte[]> fichierXlsx(byte[] contenu, String nomFichier) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(ContentDisposition.attachment().filename(nomFichier).build());
        return ResponseEntity.ok()
                .headers(headers)
                .contentType(XLSX)
                .body(contenu);
    }
}
