package bf.gov.mtdpce.repository;

import bf.gov.mtdpce.entity.Services;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ServicesRepository extends JpaRepository<Services, Long> {
    boolean existsByName(String name);
    Optional<Services> findByName(String name);
}
