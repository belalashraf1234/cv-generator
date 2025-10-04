package upcareer.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import upcareer.app.model.Meta;

import java.util.UUID;

public interface MetaRepository extends JpaRepository<Meta, UUID> {}