package upcareer.app.model;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
public class InterviewContainer {
    @Id
    @GeneratedValue
    private UUID id;

    private String title;
    @Lob
    @Column(columnDefinition = "TEXT")
    private String description;

     private LocalDateTime creationDate ;


    @OneToMany(mappedBy = "interviewContainer")
    private List<InterviewVideos> videos;

    public List<InterviewVideos> getVideos() {
        return videos;
    }

    public void setVideos(List<InterviewVideos> videos) {
        this.videos = videos;
    }

    public UserData getUserData() {
        return userData;
    }

    public void setUserData(UserData userData) {
        this.userData = userData;
    }

    public InterviewContainer(String title, String description, List<InterviewVideos> videos, UserData userData) {
        this.title = title;
        this.description = description;
        this.videos = videos;
        this.userData = userData;
    }

    public InterviewContainer(String title, String description, UserData userData) {
        this.title = title;
        this.description = description;
        this.userData = userData;
    }

    public InterviewContainer() {

    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @OneToOne (cascade = CascadeType.ALL)
    @JoinColumn(name = "user_data_id",referencedColumnName = "id")
    @JsonIgnore
    private  UserData userData;

    @PrePersist
    protected void onCreate() {
        creationDate = LocalDateTime.now();
    }
}


