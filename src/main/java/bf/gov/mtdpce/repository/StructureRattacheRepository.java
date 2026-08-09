package bf.gov.mtdpce.repository;

import bf.gov.mtdpce.entity.StructureRattache;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StructureRattacheRepository extends JpaRepository<StructureRattache, Long> {
    boolean existsByAcronym(String acronym);
    Optional<StructureRattache> findByAcronym(String acronym);
    Optional<StructureRattache> findByName(String name);
}
