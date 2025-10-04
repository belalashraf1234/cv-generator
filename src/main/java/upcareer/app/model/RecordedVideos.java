package upcareer.app.model;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
public class RecordedVideos {
    @Id
    @GeneratedValue
    private UUID RecordedVideosId;
    private String title;



    private String url;

    private LocalDateTime submitDateTime;
    private int duration;
    @ManyToOne
    @JsonIgnore
    private UserData userData;
    @ManyToOne
    @JsonIgnore
    @JoinColumn(name = "container_id")
    private RecordContainer recordContainer;

    public RecordedVideos(String title, String url, UserData userData, RecordContainer recordContainer, int duration) {
        this.title = title;
        this.url = url;
        this.userData = userData;
        this.recordContainer = recordContainer;
        this.duration = duration;
    }

    public RecordedVideos(String title, String url, int duration, UserData userData) {
        this.title = title;
        this.url = url;
        this.duration = duration;
        this.userData = userData;
    }
    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }
    public RecordedVideos() {}
    public UserData getUserData() {
        return userData;
    }

    public void setUserData(UserData userData) {
        this.userData = userData;
    }
    public UUID getRecordedVideosId() {
        return RecordedVideosId;
    }

    public void setRecordedVideosId(UUID recordedVideosId) {
        RecordedVideosId = recordedVideosId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
    @PrePersist
    protected void onCreate() {
        submitDateTime = LocalDateTime.now();
    }
}
