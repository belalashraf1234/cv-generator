package upcareer.app.response.LinkedInResponses;

public class LinkedinTechnical {
    private int customLinkedInUrl = 0;
    private int locationIncluded = 0;
    private int honorsAwardsSectionIncluded = 0;
    private int certificationsSectionIncluded = 0;
    private int profilePhotoPresent = 0;
    private int skillsSectionPresent = 0;
    private int skillsCountAtLeast30 = 0;

    public LinkedinTechnical() { }

    public LinkedinTechnical(int customLinkedInUrl, int locationIncluded, int honorsAwardsSectionIncluded,
                     int certificationsSectionIncluded, int profilePhotoPresent,
                     int skillsSectionPresent, int skillsCountAtLeast30) {
        this.customLinkedInUrl = customLinkedInUrl;
        this.locationIncluded = locationIncluded;
        this.honorsAwardsSectionIncluded = honorsAwardsSectionIncluded;
        this.certificationsSectionIncluded = certificationsSectionIncluded;
        this.profilePhotoPresent = profilePhotoPresent;
        this.skillsSectionPresent = skillsSectionPresent;
        this.skillsCountAtLeast30 = skillsCountAtLeast30;
    }

    public int getCustomLinkedInUrl() {
        return customLinkedInUrl;
    }

    public void setCustomLinkedInUrl(int customLinkedInUrl) {
        this.customLinkedInUrl = customLinkedInUrl;
    }

    public int getLocationIncluded() {
        return locationIncluded;
    }

    public void setLocationIncluded(int locationIncluded) {
        this.locationIncluded = locationIncluded;
    }

    public int getHonorsAwardsSectionIncluded() {
        return honorsAwardsSectionIncluded;
    }

    public void setHonorsAwardsSectionIncluded(int honorsAwardsSectionIncluded) {
        this.honorsAwardsSectionIncluded = honorsAwardsSectionIncluded;
    }

    public int getCertificationsSectionIncluded() {
        return certificationsSectionIncluded;
    }

    public void setCertificationsSectionIncluded(int certificationsSectionIncluded) {
        this.certificationsSectionIncluded = certificationsSectionIncluded;
    }

    public int getProfilePhotoPresent() {
        return profilePhotoPresent;
    }

    public void setProfilePhotoPresent(int profilePhotoPresent) {
        this.profilePhotoPresent = profilePhotoPresent;
    }

    public int getSkillsSectionPresent() {
        return skillsSectionPresent;
    }

    public void setSkillsSectionPresent(int skillsSectionPresent) {
        this.skillsSectionPresent = skillsSectionPresent;
    }

    public int getSkillsCountAtLeast30() {
        return skillsCountAtLeast30;
    }

    public void setSkillsCountAtLeast30(int skillsCountAtLeast30) {
        this.skillsCountAtLeast30 = skillsCountAtLeast30;
    }

    @Override
    public String toString() {
        return "LinkedinTechnical{" +
                "customLinkedInUrl=" + customLinkedInUrl +
                ", locationIncluded=" + locationIncluded +
                ", honorsAwardsSectionIncluded=" + honorsAwardsSectionIncluded +
                ", certificationsSectionIncluded=" + certificationsSectionIncluded +
                ", profilePhotoPresent=" + profilePhotoPresent +
                ", skillsSectionPresent=" + skillsSectionPresent +
                ", skillsCountAtLeast30=" + skillsCountAtLeast30 +
                '}';
    }
}
