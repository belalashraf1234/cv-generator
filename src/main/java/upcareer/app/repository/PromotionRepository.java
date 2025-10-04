package upcareer.app.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import upcareer.app.model.Promotion;

@Repository
public interface PromotionRepository extends JpaRepository<Promotion, UUID> {
    public Promotion findByCode(String code);
}
