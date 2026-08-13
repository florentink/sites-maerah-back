package bf.gov.mtdpce.repository;

import bf.gov.mtdpce.entity.StatistiquePublic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StatistiquePublicRepository extends JpaRepository<StatistiquePublic, Long> {

    boolean existsByNom(String nom);
    Optional<StatistiquePublic> findByNom(String nom);
}
