package upcareer.app.auth.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import upcareer.app.auth.model.AuthUser;

@Repository
public interface AuthUserRepository extends JpaRepository<AuthUser, UUID> {
	Optional<AuthUser> findByEmail(String email);

	boolean existsByEmail(String email);

	Optional<AuthUser> findByRefreshToken(String refreshToken);

	Optional<AuthUser> findByEmailAndSub(String email, String sub);

	Optional<AuthUser> findByEmailAndRole(String email, String role);

	AuthUser findByPicture(String picture);
}
