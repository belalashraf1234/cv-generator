package upcareer.app.payment.response.PaymentResponse;

import com.fasterxml.jackson.annotation.JsonProperty;

public class PaymentKey {
    private int integration;
    private String key;

    @JsonProperty("gateway_type")
    private String gateway_type;

    @JsonProperty("iframe_id")
    private String iframe_id;

    @JsonProperty("order_id")
    private int order_id;

    @JsonProperty("redirection_url")
    private String redirection_url;

    public int getIntegration() {
        return integration;
    }

    public void setIntegration(int integration) {
        this.integration = integration;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getGatewayType() {
        return gateway_type;
    }

    public void setGatewayType(String gateway_type) {
        this.gateway_type = gateway_type;
    }

    public String getIframeId() {
        return iframe_id;
    }

    public void setIframeId(String iframe_id) {
        this.iframe_id = iframe_id;
    }

    public int getOrderId() {
        return order_id;
    }

    public void setOrderId(int order_id) {
        this.order_id = order_id;
    }

    public String getRedirectionUrl() {
        return redirection_url;
    }

    public void setRedirectionUrl(String redirection_url) {
        this.redirection_url = redirection_url;
    }
}