package upcareer.app.response;

import upcareer.app.model.CV;
import upcareer.app.model.UserData;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class UserDataResponse {

    private UUID id;
    private List<UserDataCvResponse> cvs = new ArrayList<>();
    private String comment;
    private LocalDateTime creationDate;

    public UserDataResponse(UserData data) {
        this.id = data.getId();
        this.creationDate = data.getCreationDate();
        this.comment=data.getComment();
        for(CV cv : data.getCvs()){
            if(cv.getCvEvaluation()!=null){
                UserDataCvResponse cvResponse = new UserDataCvResponse(cv.getId(),cv.getCvUrl(),
                cv.getCvType(),cv.getCvEvaluation(),cv.getCreationDate());
                cvs.add(cvResponse);
            }else{
                UserDataCvResponse cvResponse = new UserDataCvResponse(cv.getId(),cv.getCvUrl(),
                cv.getCvType(),cv.getCreationDate());
                cvs.add(cvResponse);
            }
        }

    }
    public UUID getId() {
        return id;
    }
    public List<UserDataCvResponse> getCvs() {
        return cvs;
    }
    public void setCvs(List<UserDataCvResponse> cvs) {
        this.cvs = cvs;
    }
    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }
    public void setId(UUID id) {
        this.id = id;
    }
    public void setComment(String comment) {
        this.comment = comment;
    }
    public String getComment() {
        return comment;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }
    
}
