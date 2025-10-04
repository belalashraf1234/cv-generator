package upcareer.app.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import upcareer.app.model.UserData;

public interface UserDataRepository extends JpaRepository<UserData, UUID>{
    
}
