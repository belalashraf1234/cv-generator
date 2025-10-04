package upcareer.app.payment.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import upcareer.app.payment.model.PaymentUser;

@Repository
public interface PaymentUserRepository extends JpaRepository<PaymentUser, UUID> {
    
}
