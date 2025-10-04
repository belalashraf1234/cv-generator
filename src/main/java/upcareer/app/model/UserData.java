package upcareer.app.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.*;

@Entity
public class UserData {
    @Id
    @GeneratedValue
    private UUID id;
    @OneToMany(mappedBy = "userData")
    private List<CV> cvs = new ArrayList<>();

    @OneToOne(mappedBy = "userData")
    private InterviewContainer interviewContainer;
    @OneToOne(mappedBy = "userData")
    private RecordContainer recordContainer;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String comment;

    private LocalDateTime creationDate;

    public UUID getId() {
        return id;
    }

    public InterviewContainer getInterviewContainer() {
        return interviewContainer;
    }

    public void setInterviewContainer(InterviewContainer interviewContainer) {
        this.interviewContainer = interviewContainer;
    }

    public RecordContainer getRecordContainer() {
        return recordContainer;
    }

    public void setRecordContainer(RecordContainer recordContainer) {
        this.recordContainer = recordContainer;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
    public String getComment() {
        return comment;
    }
    public List<CV> getCvs() {
        return cvs;
    }
    public void setCvs(List<CV> cvs) {
        this.cvs = cvs;
    }
    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    @PrePersist
	protected void onCreate() {
		creationDate = LocalDateTime.now();
	}
}
