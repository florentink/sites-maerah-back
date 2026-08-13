package bf.gov.mtdpce.dto.importexport;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ColonneModeleDTO {
    private String champ;
    private String libelle;
    private String type;
    private boolean obligatoire;
    private String reference;
}
