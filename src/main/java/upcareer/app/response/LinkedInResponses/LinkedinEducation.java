package upcareer.app.response.LinkedInResponses;

public class LinkedinEducation {
    private int institutionNameIncluded = 0;
    private int qualificationIncluded = 0;
    private int majorIncluded = 0;
    private int datesIncluded = 0;
    private int skillsOrActivitiesIncluded = 0;

    public LinkedinEducation() {
    }
    public LinkedinEducation(int institutionNameIncluded, int qualificationIncluded, int majorIncluded,
                             int datesIncluded, int skillsOrActivitiesIncluded) {
        this.institutionNameIncluded = institutionNameIncluded;
        this.qualificationIncluded = qualificationIncluded;
        this.majorIncluded = majorIncluded;
        this.datesIncluded = datesIncluded;
        this.skillsOrActivitiesIncluded = skillsOrActivitiesIncluded;
    }

    public int getInstitutionNameIncluded() {
        return institutionNameIncluded;
    }

    public void setInstitutionNameIncluded(int institutionNameIncluded) {
        this.institutionNameIncluded = institutionNameIncluded;
    }

    public int getQualificationIncluded() {
        return qualificationIncluded;
    }

    public void setQualificationIncluded(int qualificationIncluded) {
        this.qualificationIncluded = qualificationIncluded;
    }

    public int getMajorIncluded() {
        return majorIncluded;
    }

    public void setMajorIncluded(int majorIncluded) {
        this.majorIncluded = majorIncluded;
    }

    public int getDatesIncluded() {
        return datesIncluded;
    }

    public void setDatesIncluded(int datesIncluded) {
        this.datesIncluded = datesIncluded;
    }

    public int getSkillsOrActivitiesIncluded() {
        return skillsOrActivitiesIncluded;
    }

    public void setSkillsOrActivitiesIncluded(int skillsOrActivitiesIncluded) {
        this.skillsOrActivitiesIncluded = skillsOrActivitiesIncluded;
    }

    @Override
    public String toString() {
        return "LinkedinEducation{" +
                "institutionNameIncluded=" + institutionNameIncluded +
                ", qualificationIncluded=" + qualificationIncluded +
                ", majorIncluded=" + majorIncluded +
                ", datesIncluded=" + datesIncluded +
                ", skillsOrActivitiesIncluded=" + skillsOrActivitiesIncluded +
                '}';
    }
}