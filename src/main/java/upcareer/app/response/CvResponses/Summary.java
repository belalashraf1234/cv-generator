package upcareer.app.response.CvResponses;

public class Summary {
    private int hardSkills = 0;
    private int softSkills = 0;
    private int hardToSoftSkillRatio = 0;
    private int highVocabLevelRate = 0;
    private int highReadingLevelRate = 0;
    private int noObjectiveSection = 0;
    private int noFillerWords = 0;
    private int noPersonalPronouns = 0;
    private int conciseSummary = 0;
    private int shortSummary = 0;
    private int noBuzzwords = 0;

    public Summary() { }

    public Summary(int conciseSummary, int shortSummary, int noBuzzwords, int hardSkills, int softSkills, int hardToSoftSkillRatio, int highVocabLevelRate, int highReadingLevelRate, int noObjectiveSection, int noFillerWords, int noPersonalPronouns) {
        this.conciseSummary = conciseSummary;
        this.shortSummary = shortSummary;
        this.noBuzzwords = noBuzzwords;
        this.hardSkills = hardSkills;
        this.softSkills = softSkills;
        this.hardToSoftSkillRatio = hardToSoftSkillRatio;
        this.highVocabLevelRate = highVocabLevelRate;
        this.highReadingLevelRate = highReadingLevelRate;
        this.noObjectiveSection = noObjectiveSection;
        this.noFillerWords = noFillerWords;
        this.noPersonalPronouns = noPersonalPronouns;
    }

    public int getConciseSummary() {
        return conciseSummary;
    }

    public void setConciseSummary(int conciseSummary) {
        this.conciseSummary = conciseSummary;
    }

    public int getShortSummary() {
        return shortSummary;
    }

    public void setShortSummary(int shortSummary) {
        this.shortSummary = shortSummary;
    }

    public int getNoBuzzwords() {
        return noBuzzwords;
    }

    public void setNoBuzzwords(int noBuzzwords) {
        this.noBuzzwords = noBuzzwords;
    }

    public int getHardSkills() {
        return hardSkills;
    }

    public void setHardSkills(int hardSkills) {
        this.hardSkills = hardSkills;
    }

    public int getSoftSkills() {
        return softSkills;
    }

    public void setSoftSkills(int softSkills) {
        this.softSkills = softSkills;
    }

    public int getHardToSoftSkillRatio() {
        return hardToSoftSkillRatio;
    }

    public void setHardToSoftSkillRatio(int hardToSoftSkillRatio) {
        this.hardToSoftSkillRatio = hardToSoftSkillRatio;
    }

    public int getHighVocabLevelRate() {
        return highVocabLevelRate;
    }

    public void setHighVocabLevelRate(int highVocabLevelRate) {
        this.highVocabLevelRate = highVocabLevelRate;
    }

    public int getHighReadingLevelRate() {
        return highReadingLevelRate;
    }

    public void setHighReadingLevelRate(int highReadingLevelRate) {
        this.highReadingLevelRate = highReadingLevelRate;
    }

    public int getNoObjectiveSection() {
        return noObjectiveSection;
    }

    public void setNoObjectiveSection(int noObjectiveSection) {
        this.noObjectiveSection = noObjectiveSection;
    }

    public int getNoFillerWords() {
        return noFillerWords;
    }

    public void setNoFillerWords(int noFillerWords) {
        this.noFillerWords = noFillerWords;
    }

    public int getNoPersonalPronouns() {
        return noPersonalPronouns;
    }

    public void setNoPersonalPronouns(int noPersonalPronouns) {
        this.noPersonalPronouns = noPersonalPronouns;
    }

    @Override
    public String toString() {
        return "Summary{" +
                "conciseSummary=" + conciseSummary +
                ", shortSummary=" + shortSummary +
                ", noBuzzwords=" + noBuzzwords + 
                ", hardSkills=" + hardSkills +
                ", softSkills=" + softSkills +
                ", hardToSoftSkillRatio=" + hardToSoftSkillRatio +
                ", highVocabLevelRate=" + highVocabLevelRate +
                ", highReadingLevelRate=" + highReadingLevelRate +
                ", noObjectiveSection=" + noObjectiveSection +
                ", noFillerWords=" + noFillerWords +
                ", noPersonalPronouns=" + noPersonalPronouns +
                '}';
    }
}
