package bf.gov.mtdpce.dto.importexport;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ColonneDetecteeDTO {
    private int index;
    private String enTete;
    /** Champ du modele apparie, null si non reconnu. */
    private String champ;
}
