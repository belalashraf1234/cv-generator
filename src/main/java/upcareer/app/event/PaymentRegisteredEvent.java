package upcareer.app.event;

import upcareer.app.payment.model.PaymentUser;

public class PaymentRegisteredEvent {
    private final PaymentUser user;

    public PaymentRegisteredEvent(PaymentUser user) {
        this.user = user;
    }

    public PaymentUser getPaymentUser() {
        return user;
    }
}
