package bf.gov.mtdpce.interf;

import bf.gov.mtdpce.dto.importexport.AnalyseImportDTO;
import bf.gov.mtdpce.dto.importexport.MappingFeuilleDTO;
import bf.gov.mtdpce.dto.importexport.ModeleImportExportDTO;
import bf.gov.mtdpce.dto.importexport.ResultatImportDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ImportExportService {

    List<ModeleImportExportDTO> listerModeles();

    /** Classeur Excel vierge (une feuille par modele importable demande, tous si vide). */
    byte[] genererModeleFichier(List<String> codesModeles);

    /** Analyse un fichier uploade : modele detecte + mapping propose par feuille. */
    AnalyseImportDTO analyser(MultipartFile fichier);

    /** Execute l'import selon le mapping confirme par l'utilisateur. */
    List<ResultatImportDTO> importer(MultipartFile fichier, List<MappingFeuilleDTO> mappings);

    /** Regenere un fichier Excel quelconque au format d'un modele de l'application, sans persister. */
    byte[] transformer(MultipartFile fichier, List<MappingFeuilleDTO> mappings);

    /** Export Excel des donnees des modeles demandes (tous si vide). */
    byte[] exporter(List<String> codesModeles);
}
