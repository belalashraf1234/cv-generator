package upcareer.app.response.CvResponses;

import java.util.List;

public class Experience {
    private int jobTitle = 0;
    private int companyName = 0;
    private int startDate = 0;
    private int endDate = 0;
    private List<JobDuty> jobDuties;

    public Experience() { }

    public Experience(int jobTitle, int companyName, int startDate, int endDate, List<JobDuty> jobDuties) {
        this.jobTitle = jobTitle;
        this.companyName = companyName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.jobDuties = jobDuties;
    }

    public int getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(int jobTitle) {
        this.jobTitle = jobTitle;
    }

    public int getCompanyName() {
        return companyName;
    }

    public void setCompanyName(int companyName) {
        this.companyName = companyName;
    }

    public int getStartDate() {
        return startDate;
    }

    public void setStartDate(int startDate) {
        this.startDate = startDate;
    }

    public int getEndDate() {
        return endDate;
    }

    public void setEndDate(int endDate) {
        this.endDate = endDate;
    }

    public List<JobDuty> getJobDuties() {
        return jobDuties;
    }

    public void setJobDuties(List<JobDuty> jobDuties) {
        this.jobDuties = jobDuties;
    }

    @Override
    public String toString() {
        return "Experience{" +
                "jobTitle=" + jobTitle +
                ", companyName=" + companyName +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", jobDuties=" + jobDuties +
                '}';
    }
}