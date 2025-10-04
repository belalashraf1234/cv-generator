package upcareer.app.model;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import upcareer.app.exception.PromotionExpiredException;
import upcareer.app.exception.PromotionLimitReachedException;

@Entity
public class Promotion {
    @Id
    @GeneratedValue
    private UUID promotionId;
    private String code;
    private LocalDate expiryDate;
    private int usageLimit;
    private int currentUsage;
    private String status; // "new", "used", "expired"
    private float discountPercentage;
    private String promotionType; // "percentage", "fixed_amount"

    public Promotion() {
        // Default constructor
    }

    public Promotion(String code, LocalDate expiryDate, int usageLimit, float discountPercentage, String promotionType) {
        this.code = code;
        this.expiryDate = expiryDate;
        this.usageLimit = usageLimit;
        this.discountPercentage = discountPercentage;
        this.currentUsage = 0;
        this.status = "new";
        this.promotionType = promotionType == null ? "percentage" : promotionType;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public float getDiscountPercentage() {
        return discountPercentage;
    }

    public void setDiscountPercentage(float discountPercentage) {
        this.discountPercentage = discountPercentage;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public int getUsageLimit() {
        return usageLimit;
    }

    public int getCurrentUsage() {
        return currentUsage;
    }

    public String getStatus() {
        return status;
    }

    public boolean isExpired() {
        if (LocalDate.now().isAfter(expiryDate)) {
            status = "expired";
            return true;
        }
        return false;
    }

    public void useCode() {
        if (isExpired()) {
            throw new PromotionExpiredException("Promotion is expired.");
        }
        if (currentUsage >= usageLimit) {
            throw new PromotionLimitReachedException("Promotion has reached its usage limit.");
        }
        currentUsage++;
        if (currentUsage >= usageLimit) {
            status = "used";
        }
    }

    public void checkStatus() {
        if (isExpired()) {
            status = "expired";
        } else if (currentUsage >= usageLimit) {
            status = "used";
        } else {
            status = "new";
        }
    }

    @Override
    public String toString() {
        return "Promotion{" +
                "code='" + code + '\'' +
                ", expiryDate=" + expiryDate +
                ", usageLimit=" + usageLimit +
                ", currentUsage=" + currentUsage +
                ", status='" + status + '\'' +
                '}';
    }

    public UUID getPromotionId() {
        return promotionId;
    }
    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }
    public void setCurrentUsage(int currentUsage) {
        this.currentUsage = currentUsage;
    }
    public void setPromotionId(UUID promotionId) {
        this.promotionId = promotionId;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public void setUsageLimit(int usageLimit) {
        this.usageLimit = usageLimit;
    }
    public String getPromotionType() {
        return promotionType;
    }
    public void setPromotionType(String promotionType) {
        this.promotionType = promotionType;
    }
}
