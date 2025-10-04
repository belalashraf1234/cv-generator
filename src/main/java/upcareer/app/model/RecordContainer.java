package upcareer.app.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
public class RecordContainer {
    @Id
    @GeneratedValue
    private UUID Id;
    @Lob
    @Column(columnDefinition = "TEXT")
    private String response;
    @Lob
    @Column(columnDefinition = "TEXT")
    private String report;

   private double score;
    @OneToOne (cascade = CascadeType.ALL)
    @JoinColumn(name = "user_data_id",referencedColumnName = "id")
    @JsonIgnore
    private  UserData userData;
    @OneToMany (cascade = CascadeType.ALL,mappedBy = "recordContainer")
    private List<RecordedVideos> records;

    public List<RecordedVideos> getRecords() {
        return records;
    }

    public void setRecords(List<RecordedVideos> records) {
        this.records = records;
    }

    public RecordContainer(String response, UserData userData, List<RecordedVideos> records) {
        this.response = response;
        this.userData = userData;
        this.records = records;
    }

    private LocalDateTime creationDate;
    public UserData getUserData() {
        return userData;
    }

    public RecordContainer() {

    }

    public RecordContainer(String response, UserData userData) {
        this.response = response;
        this.userData = userData;
    }

    public void setUserData(UserData userData) {
        this.userData = userData;
    }




    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public String getReport() {
        return report;
    }

    public void setReport(String report) {
        this.report = report;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    @PrePersist
    protected void onCreate() {
        creationDate = LocalDateTime.now();
    }

}
