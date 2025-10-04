package upcareer.app.model;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Stats {
    @Id
    private UUID id = new UUID(0L, 0L);
    private int totalCvEvaluation = 0;
    private int totalLinkedinEvaluation = 0;
    private int totalCvCreated = 0;
    private int totalLinkedinCreated = 0;
    public UUID getId() {
        return id;
    }
    public int getTotalCvCreated() {
        return totalCvCreated;
    }
    public int getTotalCvEvaluation() {
        return totalCvEvaluation;
    }
    public int getTotalLinkedinCreated() {
        return totalLinkedinCreated;
    }
    public int getTotalLinkedinEvaluation() {
        return totalLinkedinEvaluation;
    }
    public void setId(UUID id) {
        this.id = id;
    }
    public void setTotalCvCreated(int totalCvCreated) {
        this.totalCvCreated = totalCvCreated;
    }
    public void setTotalCvEvaluation(int totalCvEvaluation) {
        this.totalCvEvaluation = totalCvEvaluation;
    }
    public void setTotalLinkedinCreated(int totalLinkedinCreated) {
        this.totalLinkedinCreated = totalLinkedinCreated;
    }
    public void setTotalLinkedinEvaluation(int totalLinkedinEvaluation) {
        this.totalLinkedinEvaluation = totalLinkedinEvaluation;
    }
    public int incrementTotalCvEvaluation(){
        return this.totalCvEvaluation++;
    }
    public int incrementTotalLinkedinEvaluation(){
        return this.totalLinkedinEvaluation++;
    }
    public int incrementTotalCvCreated(){
        return this.totalCvCreated++;
    }
    public int incrementTotalLinkedinCreated(){
        return this.totalLinkedinCreated++;
    }
}
