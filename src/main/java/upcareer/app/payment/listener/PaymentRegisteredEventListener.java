package upcareer.app.payment.listener;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import upcareer.app.event.PaymentRegisteredEvent;
import upcareer.app.repository.UserRepository;

import upcareer.app.model.User;

@Component
public class PaymentRegisteredEventListener {
    @Autowired
    private UserRepository userRepository;

    @EventListener
    public void handlePaymentRegisteredEvent(PaymentRegisteredEvent event) {
        userRepository.findByPaymentUser_PaymentUserId(event.getPaymentUser().getPaymentUserId()).ifPresentOrElse(
            user -> {
                user.setPaymentUser(event.getPaymentUser());
                userRepository.save(user);
            },
            () -> {                
                User user = new User();
                user.setPaymentUser(event.getPaymentUser());
                userRepository.save(user);
            }
        );
    }
}
