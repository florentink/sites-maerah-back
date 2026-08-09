package bf.gov.mtdpce.service;

import bf.gov.mtdpce.dto.importexport.AnalyseImportDTO;
import bf.gov.mtdpce.dto.importexport.ColonneDetecteeDTO;
import bf.gov.mtdpce.dto.importexport.ColonneModeleDTO;
import bf.gov.mtdpce.dto.importexport.ErreurLigneDTO;
import bf.gov.mtdpce.dto.importexport.FeuilleAnalyseDTO;
import bf.gov.mtdpce.dto.importexport.MappingFeuilleDTO;
import bf.gov.mtdpce.dto.importexport.ModeleImportExportDTO;
import bf.gov.mtdpce.dto.importexport.ResultatImportDTO;
import bf.gov.mtdpce.exception.BadRequestException;
import bf.gov.mtdpce.importexport.ColonneDef;
import bf.gov.mtdpce.importexport.ColonneType;
import bf.gov.mtdpce.importexport.ModeleImportExport;
import bf.gov.mtdpce.importexport.RegistreImportExport;
import bf.gov.mtdpce.interf.ImportExportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.ss.util.WorkbookUtil;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class ImportExportServiceImpl implements ImportExportService {

    private static final int MAX_ERREURS_PAR_FEUILLE = 100;
    private static final String NOM_FEUILLE_LISEZMOI = "Lisez-moi";
    private static final String SEPARATEUR_MULTIPLE = "\\|\\|\\|";

    private final RegistreImportExport registre;

    // ---------------------------------------------------------------------
    // Modeles
    // ---------------------------------------------------------------------

    @Override
    public List<ModeleImportExportDTO> listerModeles() {
        return registre.getModeles().stream().map(this::toDTO).toList();
    }

    private ModeleImportExportDTO toDTO(ModeleImportExport<?> modele) {
        List<ColonneModeleDTO> colonnes = modele.getColonnes().stream()
                .map(this::toDTO)
                .toList();
        return ModeleImportExportDTO.builder()
                .code(modele.getCode())
                .libelle(modele.getLibelle())
                .module(modele.getModule())
                .importable(modele.isImportable())
                .colonnes(colonnes)
                .build();
    }

    private ColonneModeleDTO toDTO(ColonneDef<?> colonne) {
        return ColonneModeleDTO.builder()
                .champ(colonne.getCode())
                .libelle(colonne.getLibelle())
                .type(colonne.getType().name())
                .obligatoire(colonne.isObligatoire())
                .reference(colonne.getModeleReference())
                .build();
    }

    // ---------------------------------------------------------------------
    // Modele-fichier (classeur vierge)
    // ---------------------------------------------------------------------

    @Override
    public byte[] genererModeleFichier(List<String> codesModeles) {
        Set<String> filtre = codesModeles == null ? Set.of() : Set.copyOf(codesModeles);
        List<ModeleImportExport<?>> cibles = registre.getModeles().stream()
                .filter(ModeleImportExport::isImportable)
                .filter(m -> filtre.isEmpty() || filtre.contains(m.getCode()))
                .toList();

        try (Workbook classeur = new XSSFWorkbook()) {
            ajouterFeuilleLisezMoi(classeur, cibles);
            CellStyle styleEntete = creerStyleEntete(classeur);
            for (ModeleImportExport<?> modele : cibles) {
                Sheet feuille = classeur.createSheet(nomFeuilleSur(modele));
                ecrireEntete(feuille, modele, styleEntete);
            }
            return versOctets(classeur);
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible de generer le classeur modele", e);
        }
    }

    private void ajouterFeuilleLisezMoi(Workbook classeur, List<ModeleImportExport<?>> modeles) {
        Sheet feuille = classeur.createSheet(WorkbookUtil.createSafeSheetName(NOM_FEUILLE_LISEZMOI));
        int ligne = 0;
        ecrireLigneTexte(feuille, ligne++, "Guide d'utilisation du classeur d'import");
        ligne++;
        ecrireLigneTexte(feuille, ligne++, "- Une feuille par modele de donnees. Les colonnes marquees d'un * sont obligatoires.");
        ecrireLigneTexte(feuille, ligne++, "- Ne modifiez pas les libelles d'en-tete de colonnes.");
        ecrireLigneTexte(feuille, ligne++, "- Une fois complete, importez ce fichier depuis l'ecran Import du back-office.");
        ligne++;
        ecrireLigneTexte(feuille, ligne++, "Modeles inclus :");
        for (ModeleImportExport<?> modele : modeles) {
            ecrireLigneTexte(feuille, ligne++, "- " + modele.getLibelle() + " (" + modele.getCode() + ")");
        }
        feuille.setColumnWidth(0, 18000);
    }

    private void ecrireLigneTexte(Sheet feuille, int rowIdx, String texte) {
        feuille.createRow(rowIdx).createCell(0).setCellValue(texte);
    }

    // ---------------------------------------------------------------------
    // Analyse
    // ---------------------------------------------------------------------

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public AnalyseImportDTO analyser(MultipartFile fichier) {
        validerFichier(fichier);
        try (InputStream entree = fichier.getInputStream(); Workbook classeur = WorkbookFactory.create(entree)) {
            List<FeuilleAnalyseDTO> feuilles = new ArrayList<>();
            for (int s = 0; s < classeur.getNumberOfSheets(); s++) {
                Sheet feuille = classeur.getSheetAt(s);
                if (NOM_FEUILLE_LISEZMOI.equalsIgnoreCase(feuille.getSheetName())) {
                    continue;
                }
                FeuilleAnalyseDTO dto = analyserFeuille(feuille);
                if (dto != null) {
                    feuilles.add(dto);
                }
            }
            return AnalyseImportDTO.builder()
                    .nomFichier(fichier.getOriginalFilename())
                    .feuilles(feuilles)
                    .build();
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible de lire le fichier envoye", e);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private FeuilleAnalyseDTO analyserFeuille(Sheet feuille) {
        Row entete = feuille.getRow(0);
        if (entete == null || entete.getLastCellNum() <= 0) {
            return null;
        }
        List<String> enTetes = new ArrayList<>();
        for (int c = 0; c < entete.getLastCellNum(); c++) {
            enTetes.add(valeurCellule(entete.getCell(c)));
        }

        Detection detection = detecterModele(enTetes);

        List<ColonneDetecteeDTO> colonnesDetectees = new ArrayList<>();
        for (int i = 0; i < enTetes.size(); i++) {
            colonnesDetectees.add(ColonneDetecteeDTO.builder()
                    .index(i)
                    .enTete(enTetes.get(i))
                    .champ(detection.mapping.get(i))
                    .build());
        }

        int nbLignes = compterLignesDonnees(feuille);
        List<List<String>> apercu = genererApercu(feuille, Math.min(5, nbLignes));

        String modeleCode = null;
        String modeleLibelle = null;
        List<String> obligatoiresManquants = List.of();
        if (detection.modele != null) {
            modeleCode = detection.modele.getCode();
            modeleLibelle = detection.modele.getLibelle();
            Set<String> champsDetectes = new HashSet<>(detection.mapping.values());
            obligatoiresManquants = ((List<ColonneDef>) (List) detection.modele.getColonnes()).stream()
                    .filter(ColonneDef::isObligatoire)
                    .filter(c -> !champsDetectes.contains(c.getCode()))
                    .map(ColonneDef::getLibelle)
                    .toList();
        }

        return FeuilleAnalyseDTO.builder()
                .nom(feuille.getSheetName())
                .modele(modeleCode)
                .modeleLibelle(modeleLibelle)
                .nbLignes(nbLignes)
                .colonnes(colonnesDetectees)
                .apercu(apercu)
                .champsObligatoiresManquants(obligatoiresManquants)
                .build();
    }

    private record Detection(ModeleImportExport<?> modele, Map<Integer, String> mapping) {
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private Detection detecterModele(List<String> enTetes) {
        List<String> normalises = enTetes.stream().map(this::normaliser).toList();
        ModeleImportExport<?> meilleurModele = null;
        Map<Integer, String> meilleurMapping = Map.of();
        int meilleurScore = 0;

        for (ModeleImportExport<?> modele : registre.getModeles()) {
            if (!modele.isImportable()) {
                continue;
            }
            Map<Integer, String> mapping = new LinkedHashMap<>();
            Set<String> colonnesUtilisees = new HashSet<>();
            for (int i = 0; i < normalises.size(); i++) {
                String enTete = normalises.get(i);
                if (enTete.isBlank()) {
                    continue;
                }
                for (Object colonneObj : (List) modele.getColonnes()) {
                    ColonneDef colonne = (ColonneDef) colonneObj;
                    if (colonnesUtilisees.contains(colonne.getCode())) {
                        continue;
                    }
                    boolean correspond = normaliser(colonne.getLibelle()).equals(enTete)
                            || ((List<String>) colonne.getAlias()).stream().anyMatch(a -> normaliser(a).equals(enTete));
                    if (correspond) {
                        mapping.put(i, colonne.getCode());
                        colonnesUtilisees.add(colonne.getCode());
                        break;
                    }
                }
            }
            if (mapping.size() > meilleurScore) {
                meilleurScore = mapping.size();
                meilleurModele = modele;
                meilleurMapping = mapping;
            }
        }
        return new Detection(meilleurModele, meilleurMapping);
    }

    private String normaliser(String texte) {
        if (texte == null) {
            return "";
        }
        String sansAccents = Normalizer.normalize(texte, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sansAccents.toLowerCase().trim().replaceAll("\\s+", " ").replace("*", "").trim();
    }

    private int compterLignesDonnees(Sheet feuille) {
        int compte = 0;
        for (int r = 1; r <= feuille.getLastRowNum(); r++) {
            Row ligne = feuille.getRow(r);
            if (ligne != null && !ligneCompletementVide(ligne)) {
                compte++;
            }
        }
        return compte;
    }

    private List<List<String>> genererApercu(Sheet feuille, int max) {
        List<List<String>> apercu = new ArrayList<>();
        int compte = 0;
        for (int r = 1; r <= feuille.getLastRowNum() && compte < max; r++) {
            Row ligne = feuille.getRow(r);
            if (ligne == null || ligneCompletementVide(ligne)) {
                continue;
            }
            List<String> valeurs = new ArrayList<>();
            for (int c = 0; c < ligne.getLastCellNum(); c++) {
                valeurs.add(valeurCellule(ligne.getCell(c)));
            }
            apercu.add(valeurs);
            compte++;
        }
        return apercu;
    }

    private boolean ligneCompletementVide(Row ligne) {
        for (int c = 0; c < ligne.getLastCellNum(); c++) {
            if (!valeurCellule(ligne.getCell(c)).isBlank()) {
                return false;
            }
        }
        return true;
    }

    private void validerFichier(MultipartFile fichier) {
        if (fichier == null || fichier.isEmpty()) {
            throw new BadRequestException("Aucun fichier envoye");
        }
    }

    // ---------------------------------------------------------------------
    // Import
    // ---------------------------------------------------------------------

    @Override
    public List<ResultatImportDTO> importer(MultipartFile fichier, List<MappingFeuilleDTO> mappings) {
        validerFichier(fichier);
        if (mappings == null || mappings.isEmpty()) {
            throw new BadRequestException("Aucun mapping de feuille fourni");
        }
        try (InputStream entree = fichier.getInputStream(); Workbook classeur = WorkbookFactory.create(entree)) {
            List<ResultatImportDTO> resultats = new ArrayList<>();
            for (MappingFeuilleDTO mapping : mappings) {
                resultats.add(importerMapping(classeur, mapping));
            }
            return resultats;
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible de lire le fichier envoye", e);
        }
    }

    private ResultatImportDTO importerMapping(Workbook classeur, MappingFeuilleDTO mapping) {
        Sheet feuille = classeur.getSheet(mapping.getFeuille());
        if (feuille == null) {
            return erreurGlobaleFeuille(mapping, "Feuille introuvable dans le fichier envoye");
        }
        Optional<ModeleImportExport<?>> modeleOpt = registre.getModele(mapping.getModele());
        if (modeleOpt.isEmpty() || !modeleOpt.get().isImportable()) {
            return erreurGlobaleFeuille(mapping, "Modele inconnu ou non importable : " + mapping.getModele());
        }
        return importerFeuilleDetail(feuille, modeleOpt.get(), mapping.getColonnes());
    }

    private ResultatImportDTO erreurGlobaleFeuille(MappingFeuilleDTO mapping, String message) {
        return ResultatImportDTO.builder()
                .feuille(mapping.getFeuille())
                .modele(mapping.getModele())
                .modeleLibelle(mapping.getModele())
                .total(0).crees(0).misAJour(0).enErreur(1)
                .erreurs(List.of(ErreurLigneDTO.builder().ligne(0).message(message).build()))
                .build();
    }

    /**
     * Import d'une feuille : creation/mise a jour ligne par ligne + collecte des erreurs.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private ResultatImportDTO importerFeuilleDetail(Sheet feuille, ModeleImportExport modele, Map<Integer, String> mappingColonnes) {
        int total = 0;
        int crees = 0;
        int misAJour = 0;
        List<ErreurLigneDTO> erreurs = new ArrayList<>();

        for (int r = 1; r <= feuille.getLastRowNum(); r++) {
            Row ligne = feuille.getRow(r);
            if (ligne == null || ligneCompletementVide(ligne)) {
                continue;
            }
            total++;
            try {
                boolean cree = importerLigneEtRetourneCreation(ligne, modele, mappingColonnes);
                if (cree) {
                    crees++;
                } else {
                    misAJour++;
                }
            } catch (Exception e) {
                if (erreurs.size() < MAX_ERREURS_PAR_FEUILLE) {
                    erreurs.add(ErreurLigneDTO.builder().ligne(r + 1).message(messageErreurLisible(e)).build());
                }
            }
        }

        int enErreur = total - crees - misAJour;
        return ResultatImportDTO.builder()
                .feuille(feuille.getSheetName())
                .modele(modele.getCode())
                .modeleLibelle(modele.getLibelle())
                .total(total)
                .crees(crees)
                .misAJour(misAJour)
                .enErreur(enErreur)
                .erreurs(erreurs)
                .build();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private boolean importerLigneEtRetourneCreation(Row ligne, ModeleImportExport modele, Map<Integer, String> mappingColonnes) {
        Map<String, Object> valeursConverties = new LinkedHashMap<>();
        Map<String, String> valeursBrutes = new LinkedHashMap<>();

        for (Map.Entry<Integer, String> entree : mappingColonnes.entrySet()) {
            String champ = entree.getValue();
            if (champ == null || champ.isBlank()) {
                continue;
            }
            Optional<ColonneDef> colonneOpt = modele.getColonne(champ);
            if (colonneOpt.isEmpty()) {
                continue;
            }
            ColonneDef colonne = colonneOpt.get();
            String brut = valeurCellule(ligne.getCell(entree.getKey()));
            valeursBrutes.put(champ, brut);
            valeursConverties.put(champ, convertirValeur(brut, colonne));
        }

        Object sonde = modele.getInstancier().get();
        appliquerValeurs(sonde, modele, valeursConverties);

        String cle = (String) modele.getCleEntite().apply(sonde);
        if (cle == null || cle.isBlank()) {
            throw new IllegalArgumentException("Cle naturelle vide : impossible de determiner s'il s'agit d'une creation ou d'une mise a jour");
        }
        String cleSecondaire = modele.getCleEntiteSecondaire() != null
                ? (String) modele.getCleEntiteSecondaire().apply(sonde) : null;

        Optional<Object> existant = modele.getRechercheParCle() != null
                ? (Optional<Object>) modele.getRechercheParCle().apply(cle, cleSecondaire) : Optional.empty();

        Object cible;
        boolean estNouveau;
        if (existant.isPresent()) {
            cible = existant.get();
            appliquerValeurs(cible, modele, valeursConverties);
            estNouveau = false;
        } else {
            cible = sonde;
            estNouveau = true;
        }

        if (modele.getAvantSauvegarde() != null) {
            modele.getAvantSauvegarde().accept(cible, valeursBrutes);
        }
        modele.getSauvegarder().apply(cible);
        return estNouveau;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void appliquerValeurs(Object cible, ModeleImportExport modele, Map<String, Object> valeurs) {
        for (Map.Entry<String, Object> entree : valeurs.entrySet()) {
            modele.getColonne(entree.getKey()).ifPresent(colonneObj -> {
                ColonneDef colonne = (ColonneDef) colonneObj;
                if (colonne.getSetter() != null) {
                    colonne.getSetter().accept(cible, entree.getValue());
                }
            });
        }
    }

    private String messageErreurLisible(Exception e) {
        if (e instanceof DataIntegrityViolationException) {
            return "Contrainte de donnees violee (doublon ou champ obligatoire manquant en base)";
        }
        if (e.getMessage() != null && !e.getMessage().isBlank()) {
            return e.getMessage();
        }
        return e.getClass().getSimpleName();
    }

    // ---------------------------------------------------------------------
    // Conversion de valeurs (String brute -> type de la colonne)
    // ---------------------------------------------------------------------

    @SuppressWarnings({"unchecked", "rawtypes"})
    private Object convertirValeur(String brut, ColonneDef colonne) {
        String valeur = brut == null ? "" : brut.trim();
        if (colonne.getType() == ColonneType.REFERENCE) {
            return convertirReference(valeur, colonne);
        }
        if (valeur.isEmpty()) {
            if (colonne.isObligatoire()) {
                throw new IllegalArgumentException("Champ obligatoire manquant : " + colonne.getLibelle());
            }
            return null;
        }
        return switch ((ColonneType) colonne.getType()) {
            case ENTIER -> Integer.valueOf(valeur.replace(" ", ""));
            case DECIMAL -> new BigDecimal(valeur.replace(" ", "").replace(",", "."));
            case BOOLEEN -> convertirBooleen(valeur, colonne);
            case DATE -> convertirDate(valeur, colonne);
            case DATE_HEURE -> convertirDateHeure(valeur, colonne);
            case ENUMERE -> convertirEnum(valeur, colonne);
            default -> valeur;
        };
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private Object convertirReference(String valeur, ColonneDef colonne) {
        if (colonne.isMultiple()) {
            if (valeur.isEmpty()) {
                if (colonne.isObligatoire()) {
                    throw new IllegalArgumentException("Champ obligatoire manquant : " + colonne.getLibelle());
                }
                return new LinkedHashSet<>();
            }
            Set<Object> resolues = new LinkedHashSet<>();
            for (String partie : valeur.split(SEPARATEUR_MULTIPLE)) {
                String v = partie.trim();
                if (!v.isEmpty()) {
                    resolues.add(resoudreReference(colonne.getModeleReference(), v));
                }
            }
            return resolues;
        }
        if (valeur.isEmpty()) {
            if (colonne.isObligatoire()) {
                throw new IllegalArgumentException("Champ obligatoire manquant : " + colonne.getLibelle());
            }
            return null;
        }
        return resoudreReference(colonne.getModeleReference(), valeur);
    }

    /**
     * Resout une reference vers une autre entite par sa cle naturelle, avec
     * auto-creation optionnelle (cf. RegistreImportExport pour la convention
     * de la premiere colonne = cle naturelle des modeles auto-creables).
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private Object resoudreReference(String codeModeleCible, String valeurBrute) {
        ModeleImportExport modeleCible = registre.getModele(codeModeleCible)
                .orElseThrow(() -> new IllegalStateException("Modele de reference inconnu : " + codeModeleCible));

        Optional existant = modeleCible.getRechercheParCle() != null
                ? (Optional) modeleCible.getRechercheParCle().apply(valeurBrute, null) : Optional.empty();
        if (existant.isPresent()) {
            return existant.get();
        }
        if (modeleCible.isCreerReference()) {
            Object nouvelle = modeleCible.getInstancier().get();
            ColonneDef premiereColonne = (ColonneDef) modeleCible.getColonnes().get(0);
            premiereColonne.getSetter().accept(nouvelle, valeurBrute);
            return modeleCible.getSauvegarder().apply(nouvelle);
        }
        throw new IllegalArgumentException(modeleCible.getLibelle() + " introuvable : " + valeurBrute);
    }

    private Boolean convertirBooleen(String valeur, ColonneDef colonne) {
        String v = valeur.toLowerCase();
        if (Set.of("true", "1", "oui", "vrai", "yes", "x").contains(v)) {
            return Boolean.TRUE;
        }
        if (Set.of("false", "0", "non", "faux", "no").contains(v)) {
            return Boolean.FALSE;
        }
        throw new IllegalArgumentException("Valeur booleenne invalide pour " + colonne.getLibelle() + " : " + valeur);
    }

    private LocalDate convertirDate(String valeur, ColonneDef colonne) {
        try {
            String v = valeur.length() >= 10 ? valeur.substring(0, 10) : valeur;
            return LocalDate.parse(v);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Date invalide pour " + colonne.getLibelle() + " (format attendu AAAA-MM-JJ) : " + valeur);
        }
    }

    private LocalDateTime convertirDateHeure(String valeur, ColonneDef colonne) {
        try {
            return LocalDateTime.parse(valeur);
        } catch (DateTimeParseException e) {
            try {
                return convertirDate(valeur, colonne).atStartOfDay();
            } catch (IllegalArgumentException e2) {
                throw new IllegalArgumentException("Date/heure invalide pour " + colonne.getLibelle() + " : " + valeur);
            }
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private Object convertirEnum(String valeur, ColonneDef colonne) {
        String normalise = valeur.trim().toUpperCase().replace(" ", "_").replace("-", "_");
        try {
            return Enum.valueOf(colonne.getClasseEnum(), normalise);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Valeur invalide pour " + colonne.getLibelle() + " : " + valeur);
        }
    }

    // ---------------------------------------------------------------------
    // Transformation (reformatage vers le gabarit de l'appli, sans persistance)
    // ---------------------------------------------------------------------

    @Override
    public byte[] transformer(MultipartFile fichier, List<MappingFeuilleDTO> mappings) {
        validerFichier(fichier);
        if (mappings == null || mappings.isEmpty()) {
            throw new BadRequestException("Aucun mapping de feuille fourni");
        }
        try (InputStream entree = fichier.getInputStream();
             Workbook source = WorkbookFactory.create(entree);
             Workbook resultat = new XSSFWorkbook()) {
            CellStyle styleEntete = creerStyleEntete(resultat);
            for (MappingFeuilleDTO mapping : mappings) {
                Sheet feuilleSource = source.getSheet(mapping.getFeuille());
                Optional<ModeleImportExport<?>> modeleOpt = registre.getModele(mapping.getModele());
                if (feuilleSource == null || modeleOpt.isEmpty() || !modeleOpt.get().isImportable()) {
                    continue;
                }
                transformerFeuille(feuilleSource, modeleOpt.get(), mapping.getColonnes(), resultat, styleEntete);
            }
            if (resultat.getNumberOfSheets() == 0) {
                throw new BadRequestException("Aucune feuille valide a transformer (verifiez le mapping envoye)");
            }
            return versOctets(resultat);
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible de transformer le fichier envoye", e);
        }
    }

    /** Recopie les valeurs brutes (texte) de la feuille source dans le gabarit du modele, sans conversion ni persistance. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private void transformerFeuille(Sheet source, ModeleImportExport modele, Map<Integer, String> mappingColonnes,
                                     Workbook resultat, CellStyle styleEntete) {
        Map<String, Integer> indexParChamp = new LinkedHashMap<>();
        for (Map.Entry<Integer, String> entree : mappingColonnes.entrySet()) {
            if (entree.getValue() != null && !entree.getValue().isBlank()) {
                indexParChamp.put(entree.getValue(), entree.getKey());
            }
        }

        Sheet cible = resultat.createSheet(nomFeuilleSur(modele));
        ecrireEntete(cible, modele, styleEntete);

        int ligneCible = 1;
        for (int r = 1; r <= source.getLastRowNum(); r++) {
            Row ligneSource = source.getRow(r);
            if (ligneSource == null || ligneCompletementVide(ligneSource)) {
                continue;
            }
            Row ligneSortie = cible.createRow(ligneCible++);
            int col = 0;
            for (Object colonneObj : (List) modele.getColonnes()) {
                ColonneDef colonne = (ColonneDef) colonneObj;
                Integer idx = indexParChamp.get(colonne.getCode());
                String brut = idx != null ? valeurCellule(ligneSource.getCell(idx)) : "";
                ligneSortie.createCell(col++).setCellValue(brut);
            }
        }
    }

    // ---------------------------------------------------------------------
    // Export
    // ---------------------------------------------------------------------

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public byte[] exporter(List<String> codesModeles) {
        Set<String> filtre = codesModeles == null ? Set.of() : Set.copyOf(codesModeles);
        List<ModeleImportExport<?>> cibles = registre.getModeles().stream()
                .filter(m -> filtre.isEmpty() || filtre.contains(m.getCode()))
                .toList();
        if (cibles.isEmpty()) {
            throw new BadRequestException("Aucun modele valide selectionne pour l'export");
        }

        try (Workbook classeur = new XSSFWorkbook()) {
            CellStyle styleEntete = creerStyleEntete(classeur);
            for (ModeleImportExport modele : cibles) {
                Sheet feuille = classeur.createSheet(nomFeuilleSur(modele));
                ecrireEntete(feuille, modele, styleEntete);
                ecrireDonnees(feuille, modele);
            }
            return versOctets(classeur);
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible de generer le classeur d'export", e);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void ecrireDonnees(Sheet feuille, ModeleImportExport modele) {
        List<Object> entites = (List<Object>) modele.getLister().get();
        int rowIdx = 1;
        for (Object entite : entites) {
            Row ligne = feuille.createRow(rowIdx++);
            int col = 0;
            for (Object colonneObj : (List) modele.getColonnes()) {
                ColonneDef colonne = (ColonneDef) colonneObj;
                Object valeur = colonne.getGetter().apply(entite);
                ecrireCellule(ligne.createCell(col++), valeur, colonne.getType());
            }
        }
    }

    // ---------------------------------------------------------------------
    // Utilitaires POI communs
    // ---------------------------------------------------------------------

    private CellStyle creerStyleEntete(Workbook classeur) {
        Font police = classeur.createFont();
        police.setBold(true);
        CellStyle style = classeur.createCellStyle();
        style.setFont(police);
        return style;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void ecrireEntete(Sheet feuille, ModeleImportExport modele, CellStyle styleEntete) {
        Row entete = feuille.createRow(0);
        int col = 0;
        for (Object colonneObj : (List) modele.getColonnes()) {
            ColonneDef colonne = (ColonneDef) colonneObj;
            Cell cell = entete.createCell(col++);
            cell.setCellValue(colonne.getLibelle() + (colonne.isObligatoire() ? " *" : ""));
            cell.setCellStyle(styleEntete);
        }
    }

    private void ecrireCellule(Cell cell, Object valeur, ColonneType type) {
        if (valeur == null) {
            return;
        }
        switch (type) {
            case ENTIER, DECIMAL -> cell.setCellValue(((Number) valeur).doubleValue());
            case BOOLEEN -> cell.setCellValue((Boolean) valeur);
            case ENUMERE -> cell.setCellValue(((Enum<?>) valeur).name());
            default -> cell.setCellValue(String.valueOf(valeur));
        }
    }

    private String nomFeuilleSur(ModeleImportExport<?> modele) {
        return WorkbookUtil.createSafeSheetName(modele.getLibelle());
    }

    private byte[] versOctets(Workbook classeur) {
        try (ByteArrayOutputStream sortie = new ByteArrayOutputStream()) {
            classeur.write(sortie);
            return sortie.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Lecture generique d'une cellule vers sa representation texte (utilisee a l'import comme a l'analyse). */
    private String valeurCellule(Cell cell) {
        if (cell == null) {
            return "";
        }
        CellType type = cell.getCellType() == CellType.FORMULA ? cell.getCachedFormulaResultType() : cell.getCellType();
        return switch (type) {
            case STRING -> cell.getStringCellValue().trim();
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    LocalDateTime dt = cell.getLocalDateTimeCellValue();
                    yield dt.toLocalTime().toSecondOfDay() == 0 ? dt.toLocalDate().toString() : dt.toString();
                }
                double d = cell.getNumericCellValue();
                yield (d == Math.floor(d) && !Double.isInfinite(d)) ? String.valueOf((long) d) : String.valueOf(d);
            }
            default -> "";
        };
    }
}
