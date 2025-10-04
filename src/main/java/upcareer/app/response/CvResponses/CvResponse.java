package upcareer.app.response.CvResponses;

import java.util.List;

public class CvResponse {
    private Headline Headline;
    private List<Experience> Experience;
    private List<Education> Education;
    private Summary Summary;
    private Format Format;

    public CvResponse() { }

    public CvResponse(Headline Headline, Format format, List<Experience> Experience, List<Education> Education, Summary Summary) {
        this.Headline = Headline;
        this.Format = format;
        this.Experience = Experience;
        this.Education = Education;
        this.Summary = Summary;
    }

    public Headline getHeadline() {
        return Headline;
    }

    public void setHeadline(Headline Headline) {
        this.Headline = Headline;
    }

    public Format getFormat() {
        return Format;
    }

    public void setFormat(Format format) {
        this.Format = format;
    }

    public List<Experience> getExperience() {
        return Experience;
    }

    public void setExperience(List<Experience> Experience) {
        this.Experience = Experience;
    }

    public List<Education> getEducation() {
        return Education;
    }

    public void setEducation(List<Education> Education) {
        this.Education = Education;
    }

    public Summary getSummary() {
        return Summary;
    }

    public void setSummary(Summary Summary) {
        this.Summary = Summary;
    }
}
