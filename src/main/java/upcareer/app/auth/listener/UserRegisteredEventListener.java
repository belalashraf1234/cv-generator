package upcareer.app.auth.listener;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import upcareer.app.event.UserRegisteredEvent;
import upcareer.app.repository.UserRepository;

import upcareer.app.model.User;

@Component
public class UserRegisteredEventListener {
    @Autowired
    private UserRepository userRepository;

    @EventListener
    public void handleUserRegisteredEvent(UserRegisteredEvent event) {
        userRepository.findByAuthUser_AuthUserId(event.getAuthUser().getAuthUserId()).ifPresentOrElse(
            user -> {
                user.setAuthUser(event.getAuthUser());
                userRepository.save(user);
            },
            () -> {                
                User user = new User();
                user.setAuthUser(event.getAuthUser());
                userRepository.save(user);
            }
        );
    }
}
