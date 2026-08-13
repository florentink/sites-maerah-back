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
public class StatutInitialisationDTO {
    private boolean enCours;
    private String type;
    private Integer pourcentage;
    private List<String> journal;
    private boolean termine;
    private String erreur;
}
