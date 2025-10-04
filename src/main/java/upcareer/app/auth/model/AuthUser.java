package upcareer.app.auth.model;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;

@Entity
public class AuthUser {
	@Id
	@GeneratedValue
	private UUID authUserId;

	private String email;

	private String name;

	private String picture;

	private boolean isViewed = false;

	private String sub;

	private String refreshToken;

	private LocalDateTime creationDate;

	private String role;

	private String password;

	private boolean otpVerified = false;

	public UUID getAuthUserId() {
		return authUserId;
	}

	public void setAuthUserId(UUID id) {
		this.authUserId = id;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
	
	public boolean isViewed() {
		return isViewed;
	}
	public void setViewed(boolean isViewed) {
		this.isViewed = isViewed;
	}

	public String getPicture() {
		return picture;
	}

	public void setPicture(String picture) {
		this.picture = picture;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getSub() {
		return sub;
	}

	public void setSub(String sub) {
		this.sub = sub;
	}

	public String getRefreshToken() {
		return refreshToken;
	}

	public void setRefreshToken(String refreshToken) {
		this.refreshToken = refreshToken;
	}

	public LocalDateTime getCreationDate() {
		return creationDate;
	}

	public void setCreationDate(LocalDateTime creationDate) {
		this.creationDate = creationDate;
	}

	public boolean isOtpVerified() {
		return otpVerified;
	}
	public void setOtpVerified(boolean otpVerified) {
		this.otpVerified = otpVerified;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	@PrePersist
	protected void onCreate() {
		creationDate = LocalDateTime.now();
	}
}
