package upcareer.app.repository;


import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import upcareer.app.model.InterviewContainer;

import java.util.UUID;

@Repository
public interface InterviewContainerRepository extends CrudRepository<InterviewContainer, UUID> {

}