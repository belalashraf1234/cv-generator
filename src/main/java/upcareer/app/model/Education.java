package upcareer.app.model;

public class Education {
    private String major;
    private String university;
    private String degree;
    private String startDate;
    private String grade;

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    public String getUniversity() {
        return university;
    }

    public void setUniversity(String university) {
        this.university = university;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getDegree() {
        return degree;
    }

    public void setDegree(String degree) {
        this.degree = degree;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    @Override
    public String toString() {
        return "Education{" +
                "major='" + major + '\'' +
                ", university='" + university + '\'' +
                ", degree='" + degree + '\'' +
                ", startDate='" + startDate + '\'' +
                ", grade='" + grade + '\'' +
                '}';
    }
}
