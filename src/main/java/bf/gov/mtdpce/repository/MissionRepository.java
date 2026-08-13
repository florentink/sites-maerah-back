package bf.gov.mtdpce.repository;

import bf.gov.mtdpce.entity.Mission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MissionRepository extends JpaRepository<Mission, Long> {
    boolean existsByCategorie(String categorie);
    Page<Mission> findByMinistereId(Long ministereId, Pageable pageable);
    Optional<Mission> findByCategorieAndMinistereAcronyme(String categorie, String acronyme);
}
