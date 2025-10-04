package upcareer.app.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import upcareer.app.model.RecordedVideos;

import java.util.UUID;


public interface RecordedVideosRepository extends JpaRepository<RecordedVideos, UUID> {
}
