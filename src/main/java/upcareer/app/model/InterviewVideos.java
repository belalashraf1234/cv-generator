package upcareer.app.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
public class InterviewVideos {
    @Id
    @GeneratedValue
    private UUID videoId;

    private String title;

    private int duration;

    private String url;


    private LocalDateTime submitDateTime;

    @ManyToOne
    @JsonIgnore
    @JoinColumn(name = "container_id")
    private InterviewContainer interviewContainer;
    @ManyToOne
    @JsonIgnore
    private UserData userData;

    public InterviewVideos(String title, String description, String url, int duration, UserData userData, InterviewContainer interviewContainer) {
        this.title = title;
        this.duration = duration;
        this.url = url;
        this.userData = userData;
        this.interviewContainer = interviewContainer;
    }

    public InterviewVideos(String title, String description, String url, int duration, UserData userData) {
        this.title = title;
        this.duration = duration;
        this.url = url;
        this.userData = userData;
    }

    public UserData getUserData() {
        return userData;
    }

    public void setUserData(UserData userData) {
        this.userData = userData;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public InterviewContainer getInterviewContainer() {
        return interviewContainer;
    }

    public void setInterviewContainer(InterviewContainer interviewContainer) {
        this.interviewContainer = interviewContainer;
    }



    public InterviewVideos() {

    }

    public UUID getVideoId() {
        return videoId;
    }

    public void setVideoId(UUID videoId) {
        this.videoId = videoId;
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
