package upcareer.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import upcareer.app.model.GPTLog;
import java.util.UUID;

public interface GPTLogRepository extends JpaRepository<GPTLog, UUID> {
}
