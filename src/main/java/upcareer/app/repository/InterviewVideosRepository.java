package upcareer.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import upcareer.app.model.InterviewVideos;

import java.util.List;
import java.util.UUID;

public interface InterviewVideosRepository extends JpaRepository<InterviewVideos, UUID> {

}
