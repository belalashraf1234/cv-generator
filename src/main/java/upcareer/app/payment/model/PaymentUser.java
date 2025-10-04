package upcareer.app.payment.model;

import java.util.List;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "payment_user")
public class PaymentUser {
    @Id
    @GeneratedValue
    private UUID paymentUserId;

    @OneToMany(cascade = CascadeType.ALL)
    private List<Payment> payments;

    public  PaymentUser(){}
    
    public UUID getPaymentUserId() {
        return paymentUserId;
    }

    public void setPaymentUserId(UUID id) {
        this.paymentUserId = id;
    }

    public List<Payment> getPayments() {
        return payments;
    }

    public void setPayments(List<Payment> payments) {
        this.payments = payments;
    }
}
