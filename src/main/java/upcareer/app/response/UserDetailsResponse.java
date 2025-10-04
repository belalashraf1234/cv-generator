package upcareer.app.response;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import upcareer.app.auth.model.AuthUser;
import upcareer.app.model.User;
import upcareer.app.payment.model.Payment;
import upcareer.app.payment.model.PaymentUser;

public class UserDetailsResponse {

    private UUID userId;
    private PaymentUserResponse paymentUser;
    private AuthUserResponse authUser;
    private UserDataResponse userData;

    // Constructor
    public UserDetailsResponse(User user) {
        this.userId = user.getUserId();
        this.paymentUser = new PaymentUserResponse(user.getPaymentUser());
        this.authUser = new AuthUserResponse(user.getAuthUser());
        this.userData = new UserDataResponse(user.getUserData());
    }

    public UUID getUserId() {
        return userId;
    }

    public PaymentUserResponse getPaymentUser() {
        return paymentUser;
    }

    public AuthUserResponse getAuthUser() {
        return authUser;
    }

    public UserDataResponse getUserData() {
        return userData;
    }
    public static class AuthUserResponse {
        private UUID authUserId;
        private String email;
        private String name;
        private String picture;
        private boolean isViewed;
        private LocalDateTime creationDate;
        private String role;

        public AuthUserResponse(AuthUser authUser) {
            this.authUserId = authUser.getAuthUserId();
            this.email = authUser.getEmail();
            this.name = authUser.getName();
            this.picture = authUser.getPicture();
            this.creationDate = authUser.getCreationDate();
            this.role = authUser.getRole();
            this.isViewed = authUser.isViewed();
        }

        public UUID getAuthUserId() {
            return authUserId;
        }
        
        public String getEmail() {
            return email;
        }
        public boolean isViewed() {
            return isViewed;
        }
        public void setViewed(boolean isViewed) {
            this.isViewed = isViewed;
        }
        public String getName() {
            return name;
        }

        public String getPicture() {
            return picture;
        }

        public LocalDateTime getCreationDate() {
            return creationDate;
        }

        public String getRole() {
            return role;
        }
    }


    public static class PaymentUserResponse {
    private UUID paymentUserId;
    private List<Payment> payments;

    public UUID getPaymentUserId() { return paymentUserId; }
    public List<Payment> getPayments() { return payments; }

    public PaymentUserResponse(PaymentUser paymentUser) {
        this.paymentUserId = paymentUser.getPaymentUserId();
        this.payments = paymentUser.getPayments();
    }
}

}
