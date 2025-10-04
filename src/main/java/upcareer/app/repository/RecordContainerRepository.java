package upcareer.app.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import upcareer.app.model.RecordContainer;

import java.util.UUID;

@Repository
public interface RecordContainerRepository extends CrudRepository<RecordContainer, UUID> {
}
