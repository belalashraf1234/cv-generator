package upcareer.app.response;

import java.time.LocalDateTime;
import java.util.UUID;

import upcareer.app.auth.model.AuthUser;

public class AuthUserResponse {

    private UUID authUserId;
    private String email;
    private String name;
    private String picture;
    private String role;
    private boolean isViewed;
    private LocalDateTime creationDate;

    public UUID getAuthUserId() {
        return authUserId;
    }
    public boolean isViewed() {
        return isViewed;
    }
    public void setViewed(boolean isViewed) {
        this.isViewed = isViewed;
    }
    public void setAuthUserId(UUID authUserId) {
        this.authUserId = authUserId;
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

    public String getPicture() {
        return picture;
    }

    public void setPicture(String picture) {
        this.picture = picture;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }


    public static AuthUserResponse mapToAuthUserResponse(AuthUser authUser) {
        AuthUserResponse response = new AuthUserResponse();
        response.setAuthUserId(authUser.getAuthUserId());
        response.setEmail(authUser.getEmail());
        response.setName(authUser.getName());
        response.setPicture(authUser.getPicture());
        response.setRole(authUser.getRole());
        response.setCreationDate(authUser.getCreationDate());
        response.setViewed(authUser.isViewed());
        return response;
    }
}
