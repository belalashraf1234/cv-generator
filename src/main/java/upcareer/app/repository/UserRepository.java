package upcareer.app.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import upcareer.app.model.User;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByAuthUser_AuthUserId(UUID authUserId);
    Optional<User> findByPaymentUser_PaymentUserId(UUID paymentUserId);
    @Query("SELECT u FROM User u WHERE u.userData IS NOT NULL AND u.userData.interviewContainer IS NOT NULL AND SIZE(u.userData.interviewContainer.videos) > 0")
   List<User> findAllUserWithInterviewVideos();
    @Query("SELECT u FROM User u WHERE u.userData IS NOT NULL AND u.userData.recordContainer IS NOT NULL AND SIZE(u.userData.recordContainer.records) > 0")
    List<User> findAllUserWithRecordVideos();
    @Query("SELECT u FROM User u " +
            " WHERE (u.userId = :id OR u.authUser.authUserId = :id) " +
            "AND u.userData IS NOT NULL " +
            "AND u.userData.interviewContainer IS NOT NULL " +
            "AND SIZE(u.userData.interviewContainer.videos) > 0")
    Optional<User> findUserWithInterviewVideosById( UUID id);
    @Query("SELECT u FROM User u " +
            " WHERE (u.userId = :id OR u.authUser.authUserId = :id) " +
            "AND u.userData IS NOT NULL " +
            "AND u.userData.recordContainer IS NOT NULL " +
            "AND SIZE(u.userData.recordContainer.records) > 0")
    Optional<User> findUserWithRecordVideosById( UUID id);

    User findByAuthUserEmail(String authUserEmail);






}
