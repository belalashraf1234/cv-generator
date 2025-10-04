package upcareer.app.request;

import java.util.List;

import upcareer.app.model.Certificates;
import upcareer.app.model.Education;
import upcareer.app.model.Experience;
import upcareer.app.model.Languages;
import upcareer.app.model.Target;

public class GenerateCvRequest {
    private String name;
    private String title;
    private String city;
    private String phone;
    private List<String> skill;
    // private List<String> language;
    private List<Languages> languages;
    private List<String> course;
    // private List<String> certification;
    private List<Certificates> certification;
    private List<String> project;
    // private String education;
    private List<Education> education;
    private String linkedIn;
    private String country;
    private String email;
    private String summary;
    private List<Target> target;
    // private String experience;
    private String cvTempleteFile;
    private String description;
    private List<Experience> experiences;

    public GenerateCvRequest() {
    }

    public GenerateCvRequest(String name, String title, String city, String phone, List<String> skill,
            List<Languages> languages, List<String> course, List<Certificates> certification, List<String> project,
            List<Education> education, String linkedIn, String country, String email, String summary,
            String description, List<Experience> experiences, List<Target> target, String cvTempleteFile) {
        this.name = name;
        this.title = title;
        this.city = city;
        this.phone = phone;
        this.skill = skill;
        this.languages = languages;
        this.cvTempleteFile = cvTempleteFile;
        this.course = course;
        this.certification = certification;
        this.project = project;
        this.education = education;
        this.linkedIn = linkedIn;
        this.country = country;
        this.email = email;
        this.summary = summary;
        this.description = description;
        this.experiences = experiences;
        this.target = target;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public List<String> getSkill() {
        return skill;
    }

    public void setSkill(List<String> skill) {
        this.skill = skill;
    }

    // public List<String> getLanguage() {
    // return language;
    // }

    // public void setLanguage(List<String> language) {
    // this.language = language;
    // }

    public List<String> getCourse() {
        return course;
    }

    public void setCourse(List<String> course) {
        this.course = course;
    }

    // public List<String> getCertification() {
    // return certification;
    // }

    // public void setCertification(List<String> certification) {
    // this.certification = certification;
    // }

    public List<String> getProject() {
        return project;
    }

    public void setProject(List<String> project) {
        this.project = project;
    }

    // public String getEducation() {
    // return education;
    // }

    // public void setEducation(String education) {
    // this.education = education;
    // }

    public String getLinkedIn() {
        return linkedIn;
    }

    public void setLinkedIn(String linkedIn) {
        this.linkedIn = linkedIn;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    // public String getExperience() {
    // return experience;
    // }

    // public void setExperience(String experience) {
    // this.experience = experience;
    // }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Experience> getExperiences() {
        return experiences;
    }

    public void setExperiences(List<Experience> experiences) {
        this.experiences = experiences;
    }

    public List<Languages> getLanguages() {
        return languages;
    }

    public void setLanguages(List<Languages> languages) {
        this.languages = languages;
    }

    public List<Education> getEducation() {
        return education;
    }

    public void setEducation(List<Education> education) {
        this.education = education;
    }

    public List<Certificates> getCertification() {
        return certification;
    }

    public void setCertification(List<Certificates> certification) {
        this.certification = certification;
    }

    public List<Target> getTarget() {
        return target;
    }

    public void setTarget(List<Target> target) {
        this.target = target;
    }

    @Override
    public String toString() {
        return "GenerateCvRequest [city=" + city + ", course=" + course
                + ", country=" + country + ", description=" + description + ", education=" + education + ", email="
                + email + ", experiences=" + experiences + ", linkedIn=" + linkedIn + ", name=" + name + ", phone="
                + phone + ", project=" + project + ", skill=" + skill + ", summary=" + summary + ", title=" + title
                + ", languages=" + languages + ", certification=" + certification + ", target=" + target + ", cvTempleteFile=" + cvTempleteFile + "]";
    }

    public String getCvTempleteFile() {
        return cvTempleteFile;
    }

    public void setCvTempleteFile(String cvTempleteFile) {
        this.cvTempleteFile = cvTempleteFile;
    }
}
