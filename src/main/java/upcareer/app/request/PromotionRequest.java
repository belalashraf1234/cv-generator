package upcareer.app.request;

import java.time.LocalDate;

public class PromotionRequest {
    private String code;
    private LocalDate expiryDate;
    private int usageLimit;
    private float discountPercentage;
    private String promotionType; // "percentage", "fixed_amount"

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public int getUsageLimit() {
        return usageLimit;
    }

    public void setUsageLimit(int usageLimit) {
        this.usageLimit = usageLimit;
    }

    public float getDiscountPercentage() {
        return discountPercentage;
    }

    public void setDiscountPercentage(float discountPercentage) {
        this.discountPercentage = discountPercentage;
        if (this.discountPercentage > 100 && this.promotionType.equals("percentage")) {
           this.discountPercentage = 100;
        }
    }

    public String getPromotionType() {
        return promotionType;
    }

    public void setPromotionType(String promotionType) {
        this.promotionType = promotionType;
    }
}
