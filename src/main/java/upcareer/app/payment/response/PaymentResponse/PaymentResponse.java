package upcareer.app.payment.response.PaymentResponse;

import com.fasterxml.jackson.annotation.JsonProperty;

public class PaymentResponse {
    @JsonProperty("payment_keys")
    private PaymentKey[] payment_keys;

    @JsonProperty("intention_order_id")
    private int intention_order_id;

    private String id;

    @JsonProperty("intention_detail")
    private IntentionDetail intention_detail;

    @JsonProperty("client_secret")
    private String client_secret;

    @JsonProperty("payment_methods")
    private PaymentMethod[] payment_methods;

    @JsonProperty("special_reference")
    private String special_reference;

    private Extras extras;
    private boolean confirmed;
    private String status;
    private String object;
    private String created;

    @JsonProperty("card_detail")
    private String card_detail;

    @JsonProperty("card_tokens")
    private String[] card_tokens;

    public PaymentKey[] getPaymentKeys() {
        return payment_keys;
    }

    public void setPaymentKeys(PaymentKey[] payment_keys) {
        this.payment_keys = payment_keys;
    }

    public int getIntentionOrderId() {
        return intention_order_id;
    }

    public void setIntentionOrderId(int intention_order_id) {
        this.intention_order_id = intention_order_id;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public IntentionDetail getIntentionDetail() {
        return intention_detail;
    }

    public void setIntentionDetail(IntentionDetail intention_detail) {
        this.intention_detail = intention_detail;
    }

    public String getClientSecret() {
        return client_secret;
    }

    public void setClientSecret(String client_secret) {
        this.client_secret = client_secret;
    }

    public PaymentMethod[] getPaymentMethods() {
        return payment_methods;
    }

    public void setPaymentMethods(PaymentMethod[] payment_methods) {
        this.payment_methods = payment_methods;
    }

    public String getSpecialReference() {
        return special_reference;
    }

    public void setSpecialReference(String special_reference) {
        this.special_reference = special_reference;
    }

    public Extras getExtras() {
        return extras;
    }

    public void setExtras(Extras extras) {
        this.extras = extras;
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public void setConfirmed(boolean confirmed) {
        this.confirmed = confirmed;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getObject() {
        return object;
    }

    public void setObject(String object) {
        this.object = object;
    }

    public String getCreated() {
        return created;
    }

    public void setCreated(String created) {
        this.created = created;
    }

    public String getCardDetail() {
        return card_detail;
    }

    public void setCardDetail(String card_detail) {
        this.card_detail = card_detail;
    }

    public String[] getCardTokens() {
        return card_tokens;
    }

    public void setCardTokens(String[] card_tokens) {
        this.card_tokens = card_tokens;
    }
}
