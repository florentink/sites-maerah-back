package bf.gov.mtdpce.dto.importexport;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeuilleAnalyseDTO {
    private String nom;
    private String modele;
    private String modeleLibelle;
    private int nbLignes;
    private List<ColonneDetecteeDTO> colonnes;
    private List<List<String>> apercu;
    private List<String> champsObligatoiresManquants;
}
