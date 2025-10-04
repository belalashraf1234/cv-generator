package upcareer.app.repository;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import upcareer.app.model.MarketingIds;

public interface MarketingIdsRepository extends JpaRepository<MarketingIds,UUID> {
    Optional<MarketingIds> findByType(String type);
    boolean existsByType(String type);
    
}
