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
public class ResultatImportDTO {
    private String feuille;
    private String modele;
    private String modeleLibelle;
    private int total;
    private int crees;
    private int misAJour;
    private int enErreur;
    private List<ErreurLigneDTO> erreurs;
}
