package upcareer.app.model;

import java.time.LocalDateTime;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;

@Entity
public class CV {
    @Id
    @GeneratedValue
    private UUID id;

    private String cvUrl;
    private String cvType;
    
    @Lob
    @Column(columnDefinition = "TEXT")
    private String cvEvaluation;
    @ManyToOne
    @JsonIgnore
    private UserData userData;
    private LocalDateTime creationDate;

    public CV(){}
    public CV(String cvUrl, String cvType,UserData userData){
        this.cvUrl = cvUrl;
        this.cvType = cvType;
        this.userData = userData;
    }
    public LocalDateTime getCreationDate() {
        return creationDate;
    }
    public String getCvEvaluation() {
        return cvEvaluation;
    }
    public String getCvType() {
        return cvType;
    }
    public UserData getUserData() {
        return userData;
    }
    public String getCvUrl() {
        return cvUrl;
    }
    public UUID getId() {
        return id;
    }
    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }
    public void setCvEvaluation(String cvEvaluation) {
        this.cvEvaluation = cvEvaluation;
    }
    public void setCvType(String cvType) {
        this.cvType = cvType;
    }
    public void setCvUrl(String cvUrl) {
        this.cvUrl = cvUrl;
    }
    public void setId(UUID id) {
        this.id = id;
    }
    public void setUserData(UserData userData) {
        this.userData = userData;
    }
    @PrePersist
	protected void onCreate() {
		creationDate = LocalDateTime.now();
	}
}
