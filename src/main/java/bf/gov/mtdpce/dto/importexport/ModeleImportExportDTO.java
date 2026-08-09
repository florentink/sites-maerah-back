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
public class ModeleImportExportDTO {
    private String code;
    private String libelle;
    private String module;
    private boolean importable;
    private List<ColonneModeleDTO> colonnes;
}
