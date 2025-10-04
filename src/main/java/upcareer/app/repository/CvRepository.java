package upcareer.app.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import upcareer.app.model.CV;

public interface CvRepository extends JpaRepository<CV,UUID> {   
}