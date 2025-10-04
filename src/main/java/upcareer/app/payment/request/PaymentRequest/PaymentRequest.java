package upcareer.app.payment.request.PaymentRequest;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class PaymentRequest {
    private int amount;
    private String currency;

    @JsonProperty("payment_methods")
    private int[] payment_methods;

    private List<Item> items;

    @JsonProperty("billing_data")
    private BillingData billing_data;

    private Extras extras;
    private Customer customer;

    private String promotionCode;

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public int[] getPaymentMethods() {
        return payment_methods;
    }

    public void setPaymentMethods(int[] payment_methods) {
        this.payment_methods = payment_methods;
    }

    public List<Item> getItems() {
        return items;
    }

    public void setItems(List<Item> items) {
        this.items = items;
    }

    public BillingData getBillingData() {
        return billing_data;
    }

    public void setBillingData(BillingData billing_data) {
        this.billing_data = billing_data;
    }

    public Extras getExtras() {
        return extras;
    }

    public void setExtras(Extras extras) {
        this.extras = extras;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public String getPromotionCode() {
        return promotionCode;
    }

    public void setPromotionCode(String promotionCode) {
        this.promotionCode = promotionCode;
    }
}