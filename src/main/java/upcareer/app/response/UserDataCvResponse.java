package upcareer.app.response;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

public class UserDataCvResponse {
    private UUID id;

    private String cvUrl;
    private String cvType;
    
    private Map<String,Object> cvEvaluation;
    private LocalDateTime creationDate;
    
    public UserDataCvResponse(){}
    public UserDataCvResponse(UUID id,String cvUrl, String cvType, String cvEvaluation, LocalDateTime creationDate){
        ObjectMapper objectMapper = new ObjectMapper();
        this.id = id;
        this.cvUrl = cvUrl;
        this.cvType = cvType;
        this.creationDate = creationDate;
        try{
            this.cvEvaluation = objectMapper.readValue(cvEvaluation, new TypeReference<>(){});
        }catch(IOException e){
            e.printStackTrace();
        }
    }
        public UserDataCvResponse(UUID id,String cvUrl, String cvType,LocalDateTime creationDate){
        this.id = id;
        this.cvUrl = cvUrl;
        this.cvType = cvType;
        this.creationDate = creationDate;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }
    public void setCvEvaluation(Map<String,Object> cvEvaluation) {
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
    public Map<String,Object> getCvEvaluation() {
        return cvEvaluation;
    }
    public String getCvType() {
        return cvType;
    }
    public String getCvUrl() {
        return cvUrl;
    }
    public UUID getId() {
        return id;
    }
}
