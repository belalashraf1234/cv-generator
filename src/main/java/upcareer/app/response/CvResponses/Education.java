package upcareer.app.response.CvResponses;

public class Education {
    private int institutionName = 0;
    private int certification = 0;
    private int graduationYear = 0;

    public Education() { }

    public Education(int institutionName, int certification, int graduationYear) {
        this.institutionName = institutionName;
        this.certification = certification;
        this.graduationYear = graduationYear;
    }

    public int getInstitutionName() {
        return institutionName;
    }

    public void setInstitutionName(int institutionName) {
        this.institutionName = institutionName;
    }

    public int getCertification() {
        return certification;
    }

    public void setCertification(int certification) {
        this.certification = certification;
    }

    public int getGraduationYear() {
        return graduationYear;
    }

    public void setGraduationYear(int graduationYear) {
        this.graduationYear = graduationYear;
    }

    @Override
    public String toString() {
        return "Education{" +
                "institutionName=" + institutionName +
                ", certification=" + certification +
                ", graduationYear=" + graduationYear +
                '}';
    }
}
