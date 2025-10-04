package upcareer.app.payment.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

@Entity
public class Payment {
    @Id
    @GeneratedValue
    private UUID paymentId;

    private String userId;

    private String transactionId;

    private String paymentStatus;

    private String paymentKey;

    private String paymentMethod;

    private String promotionUsed;

    private int paymentAmount;

    private String paymentCurrency;

    private LocalDateTime paymentCreatedAt;

    private LocalDateTime paymentUpdatedAt;

    private String paymentError;

    @OneToMany(cascade = CascadeType.ALL)
    private List<Product> paymentItems;

    @PrePersist
    protected void onCreate() {
        paymentCreatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        paymentUpdatedAt = LocalDateTime.now();
    }

    public UUID getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(UUID id) {
        this.paymentId = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getPaymentKey() {
        return paymentKey;
    }

    public void setPaymentKey(String paymentKey) {
        this.paymentKey = paymentKey;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public int getPaymentAmount() {
        return paymentAmount;
    }

    public void setPaymentAmount(int paymentAmount) {
        this.paymentAmount = paymentAmount;
    }

    public String getPaymentCurrency() {
        return paymentCurrency;
    }

    public void setPaymentCurrency(String paymentCurrency) {
        this.paymentCurrency = paymentCurrency;
    }

    public LocalDateTime getPaymentCreatedAt() {
        return paymentCreatedAt;
    }

    public void setPaymentCreatedAt(LocalDateTime paymentCreatedAt) {
        this.paymentCreatedAt = paymentCreatedAt;
    }

    public LocalDateTime getPaymentUpdatedAt() {
        return paymentUpdatedAt;
    }

    public void setPaymentUpdatedAt(LocalDateTime paymentUpdatedAt) {
        this.paymentUpdatedAt = paymentUpdatedAt;
    }

    public String getPaymentError() {
        return paymentError;
    }

    public void setPaymentError(String paymentError) {
        this.paymentError = paymentError;
    }

    public List<Product> getPaymentItems() {
        return paymentItems;
    }

    public void setPaymentItems(List<Product> paymentItems) {
        this.paymentItems = paymentItems;
    }

    public void setPromotionUsed(String promotionUsed) {
        this.promotionUsed = promotionUsed;
    }

    public String getPromotionUsed() {
        return promotionUsed;
    }
}
