package bf.gov.mtdpce.dto.importexport;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/** Mapping confirme envoye par le front pour une feuille : indice de colonne -> champ du modele. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MappingFeuilleDTO {
    private String feuille;
    private String modele;
    private Map<Integer, String> colonnes;
}
