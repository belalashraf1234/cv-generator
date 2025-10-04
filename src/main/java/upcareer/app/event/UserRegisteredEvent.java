package upcareer.app.event;

import upcareer.app.auth.model.AuthUser;

public class UserRegisteredEvent {
    private final AuthUser user;

    public UserRegisteredEvent(AuthUser user) {
        this.user = user;
    }

    public AuthUser getAuthUser() {
        return user;
    }
}
