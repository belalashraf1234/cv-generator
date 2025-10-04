package upcareer.app.payment.response.PaymentResponse;

import com.fasterxml.jackson.annotation.JsonProperty;

import upcareer.app.payment.request.PaymentRequest.BillingData;
import upcareer.app.payment.request.PaymentRequest.Item;

public class IntentionDetail {
    private int amount;
    private Item[] items;
    private String currency;

    @JsonProperty("billing_data")
    private BillingData billing_data;

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public Item[] getItems() {
        return items;
    }

    public void setItems(Item[] items) {
        this.items = items;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public BillingData getBillingData() {
        return billing_data;
    }

    public void setBillingData(BillingData billing_data) {
        this.billing_data = billing_data;
    }
}
