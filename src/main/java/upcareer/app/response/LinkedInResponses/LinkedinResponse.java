package upcareer.app.response.LinkedInResponses;

import java.util.List;

public class LinkedinResponse {
    private LinkedinHeadline headline;
    private List<LinkedinExperience> experience;
    private List<LinkedinEducation> education;
    private LinkedinSummary summary;
    private LinkedinTechnical technical;

    public LinkedinResponse() {
    }

    public LinkedinResponse(LinkedinHeadline headline, List<LinkedinExperience> experience, List<LinkedinEducation> education, LinkedinSummary summary, LinkedinTechnical technical) {
        this.headline = headline;
        this.experience = experience;
        this.education = education;
        this.summary = summary;
        this.technical = technical;
    }

    public LinkedinHeadline getHeadline() {
        return headline;
    }

    public void setHeadline(LinkedinHeadline headline) {
        this.headline = headline;
    }

    public List<LinkedinExperience> getExperience() {
        return experience;
    }

    public void setExperience(List<LinkedinExperience> experience) {
        this.experience = experience;
    }

    public List<LinkedinEducation> getEducation() {
        return education;
    }

    public void setEducation(List<LinkedinEducation> education) {
        this.education = education;
    }

    public LinkedinSummary getSummary() {
        return summary;
    }

    public void setSummary(LinkedinSummary summary) {
        this.summary = summary;
    }

    public LinkedinTechnical getTechnical() {
        return technical;
    }

    public void setTechnical(LinkedinTechnical technical) {
        this.technical = technical;
    }

    @Override
    public String toString() {
        return "LinkedinResponse{" +
                "headline=" + headline +
                ", experience=" + experience +
                ", education=" + education +
                ", summary=" + summary +
                ", technical=" + technical +
                '}';
    }
}