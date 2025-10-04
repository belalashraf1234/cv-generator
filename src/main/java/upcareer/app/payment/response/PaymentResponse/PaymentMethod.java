package upcareer.app.payment.response.PaymentResponse;

import com.fasterxml.jackson.annotation.JsonProperty;

public class PaymentMethod {
    @JsonProperty("integration_id")
    private int integration_id;

    private String name;

    @JsonProperty("method_type")
    private String method_type;

    private String currency;

    private boolean live;

    private String alias;

    @JsonProperty("use_cvc_with_moto")
    private boolean use_cvc_with_moto;

    public int getIntegrationId() {
        return integration_id;
    }

    public void setIntegrationId(int integration_id) {
        this.integration_id = integration_id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMethodType() {
        return method_type;
    }

    public void setMethodType(String method_type) {
        this.method_type = method_type;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public boolean getLive() {
        return live;
    }

    public void setLive(boolean live) {
        this.live = live;
    }

    public boolean getUseCvcWithMoto() {
        return use_cvc_with_moto;
    }

    public void setUseCvcWithMoto(boolean use_cvc_with_moto) {
        this.use_cvc_with_moto = use_cvc_with_moto;
    }

    public String getAlias() {
        return alias;
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }
}