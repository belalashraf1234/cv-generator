package upcareer.app.model;

import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import upcareer.app.auth.model.AuthUser;
import upcareer.app.payment.model.PaymentUser;

@Entity
public class User {
    @Id
    @GeneratedValue
    private UUID userId;       
    
	@OneToOne(cascade = CascadeType.ALL)
	private AuthUser authUser;

    @OneToOne(cascade = CascadeType.ALL)
    private PaymentUser paymentUser;

    @OneToOne(cascade = CascadeType.ALL)
    private UserData userData;

    public User(){}

    public User(AuthUser authUser,PaymentUser paymentUser){
            this.authUser = authUser;
            this.paymentUser = paymentUser;
    }
    
    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID id) {
        this.userId = id;
    }

	public AuthUser getAuthUser() {
		return authUser;
	}

	public void setAuthUser(AuthUser AuthUser) {
		authUser = AuthUser;
	}

    public PaymentUser getPaymentUser() {
        return paymentUser;
    }

    public void setPaymentUser(PaymentUser paymentUser) {
        this.paymentUser = paymentUser;
    }

    public void setName(String name) {
        this.authUser.setName(name);
    }

    public void setEmail(String email) {
        this.authUser.setEmail(email);
    }

    public void setPicture(String picture) {
        this.authUser.setPicture(picture);
    }

    public void setRole(String role) {
        this.authUser.setRole(role);
    }

    public UserData getUserData() {
        return userData;
    }
    
    public void setUserData(UserData userData) {
        this.userData = userData;
    }
    
}	
