package upcareer.app.response.LinkedInResponses;

public class LinkedinExperience {
    private int jobTitleIncludesHardSkills = 0;
    private int specificJobTitle = 0;
    private int descriptionLengthMoreThan50Words = 0;
    private int activeVoiceUsed = 0;
    private int quantifiedImpact = 0;
    private int strongActionVerbs = 0;
    private int noBuzzwords = 0;
    private int spellingErrors = 0;

    public LinkedinExperience() {}

    public LinkedinExperience(int jobTitleIncludesHardSkills, int specificJobTitle, int descriptionLengthMoreThan50Words,
                              int activeVoiceUsed, int quantifiedImpact, int strongActionVerbs,
                              int noBuzzwords, int spellingErrors) {
        this.jobTitleIncludesHardSkills = jobTitleIncludesHardSkills;
        this.specificJobTitle = specificJobTitle;
        this.descriptionLengthMoreThan50Words = descriptionLengthMoreThan50Words;
        this.activeVoiceUsed = activeVoiceUsed;
        this.quantifiedImpact = quantifiedImpact;
        this.strongActionVerbs = strongActionVerbs;
        this.noBuzzwords = noBuzzwords;
        this.spellingErrors = spellingErrors;
    }

    public int getJobTitleIncludesHardSkills() {
        return jobTitleIncludesHardSkills;
    }

    public void setJobTitleIncludesHardSkills(int jobTitleIncludesHardSkills) {
        this.jobTitleIncludesHardSkills = jobTitleIncludesHardSkills;
    }

    public int getSpecificJobTitle() {
        return specificJobTitle;
    }

    public void setSpecificJobTitle(int specificJobTitle) {
        this.specificJobTitle = specificJobTitle;
    }

    public int getDescriptionLengthMoreThan50Words() {
        return descriptionLengthMoreThan50Words;
    }

    public void setDescriptionLengthMoreThan50Words(int descriptionLengthMoreThan50Words) {
        this.descriptionLengthMoreThan50Words = descriptionLengthMoreThan50Words;
    }

    public int getActiveVoiceUsed() {
        return activeVoiceUsed;
    }

    public void setActiveVoiceUsed(int activeVoiceUsed) {
        this.activeVoiceUsed = activeVoiceUsed;
    }

    public int getQuantifiedImpact() {
        return quantifiedImpact;
    }

    public void setQuantifiedImpact(int quantifiedImpact) {
        this.quantifiedImpact = quantifiedImpact;
    }

    public int getStrongActionVerbs() {
        return strongActionVerbs;
    }

    public void setStrongActionVerbs(int strongActionVerbs) {
        this.strongActionVerbs = strongActionVerbs;
    }

    public int getNoBuzzwords() {
        return noBuzzwords;
    }

    public void setNoBuzzwords(int noBuzzwords) {
        this.noBuzzwords = noBuzzwords;
    }

    public int getSpellingErrors() {
        return spellingErrors;
    }

    public void setSpellingErrors(int spellingErrors) {
        this.spellingErrors = spellingErrors;
    }

    @Override
    public String toString() {
        return "LinkedinExperience{" +
                "jobTitleIncludesHardSkills=" + jobTitleIncludesHardSkills +
                ", specificJobTitle=" + specificJobTitle +
                ", descriptionLengthMoreThan50Words=" + descriptionLengthMoreThan50Words +
                ", activeVoiceUsed=" + activeVoiceUsed +
                ", quantifiedImpact=" + quantifiedImpact +
                ", strongActionVerbs=" + strongActionVerbs +
                ", noBuzzwords=" + noBuzzwords +
                ", spellingErrors=" + spellingErrors +
                '}';
    }
}
