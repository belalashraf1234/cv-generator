package upcareer.app.payment.response.PaymentResponse;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Extras {
    @JsonProperty("creation_extras")
    private Map<String, Object> creation_extras;

    @JsonProperty("confirmation_extras")
    private String confirmation_extras;

    public Map<String, Object> getCreationExtras() {
        return creation_extras;
    }

    public void setCreationExtras(Map<String, Object> creation_extras) {
        this.creation_extras = creation_extras;
    }

    public String getConfirmationExtras() {
        return confirmation_extras;
    }

    public void setConfirmationExtras(String confirmation_extras) {
        this.confirmation_extras = confirmation_extras;
    }
}
