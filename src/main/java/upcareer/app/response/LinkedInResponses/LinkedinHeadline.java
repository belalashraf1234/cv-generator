package upcareer.app.response.LinkedInResponses;

public class LinkedinHeadline {
    private int length = 0;
    private int jobTitleAtStart = 0;
    private int minimumWords = 0;
    private int minimumCharacters = 0;
    private int hardSkillsIncluded = 0;
    private int noRedundancy = 0;
    private int noBuzzwords = 0;
    private int noBoastfulLanguage = 0;
    private int noOverusedSpecialCharacters = 0;
    private int spellingErrors = 0;

    public LinkedinHeadline() {}

    public LinkedinHeadline(int length, int jobTitleAtStart, int hardSkillsIncluded, int noRedundancy,
                            int noBuzzwords, int noBoastfulLanguage, int noOverusedSpecialCharacters,
                            int spellingErrors, int minimumWords, int minimumCharacters) {
        this.length = length;
        this.jobTitleAtStart = jobTitleAtStart;
        this.hardSkillsIncluded = hardSkillsIncluded;
        this.noRedundancy = noRedundancy;
        this.noBuzzwords = noBuzzwords;
        this.noBoastfulLanguage = noBoastfulLanguage;
        this.noOverusedSpecialCharacters = noOverusedSpecialCharacters;
        this.spellingErrors = spellingErrors;
        this.minimumWords = minimumWords;
        this.minimumCharacters = minimumCharacters;
    }

    public int getLength() {
        return length;
    }

    public void setLength(int length) {
        this.length = length;
    }

    public int getJobTitleAtStart() {
        return jobTitleAtStart;
    }

    public void setJobTitleAtStart(int jobTitleAtStart) {
        this.jobTitleAtStart = jobTitleAtStart;
    }

    public int getHardSkillsIncluded() {
        return hardSkillsIncluded;
    }

    public void setHardSkillsIncluded(int hardSkillsIncluded) {
        this.hardSkillsIncluded = hardSkillsIncluded;
    }

    public int getNoRedundancy() {
        return noRedundancy;
    }

    public void setNoRedundancy(int noRedundancy) {
        this.noRedundancy = noRedundancy;
    }

    public int getNoBuzzwords() {
        return noBuzzwords;
    }

    public void setNoBuzzwords(int noBuzzwords) {
        this.noBuzzwords = noBuzzwords;
    }

    public int getNoBoastfulLanguage() {
        return noBoastfulLanguage;
    }

    public void setNoBoastfulLanguage(int noBoastfulLanguage) {
        this.noBoastfulLanguage = noBoastfulLanguage;
    }

    public int getNoOverusedSpecialCharacters() {
        return noOverusedSpecialCharacters;
    }

    public void setNoOverusedSpecialCharacters(int noOverusedSpecialCharacters) {
        this.noOverusedSpecialCharacters = noOverusedSpecialCharacters;
    }

    public int getSpellingErrors() {
        return spellingErrors;
    }

    public void setSpellingErrors(int spellingErrors) {
        this.spellingErrors = spellingErrors;
    }

    public int getMinimumWords() {
        return minimumWords;
    }

    public void setMinimumWords(int minimumWords) {
        this.minimumWords = minimumWords;
    }

    public int getMinimumCharacters() {
        return minimumCharacters;
    }

    public void setMinimumCharacters(int minimumCharacters) {
        this.minimumCharacters = minimumCharacters;
    }

    @Override
    public String toString() {
        return "LinkedinHeadline{" +
                "length=" + length +
                ", jobTitleAtStart=" + jobTitleAtStart +
                ", hardSkillsIncluded=" + hardSkillsIncluded +
                ", noRedundancy=" + noRedundancy +
                ", noBuzzwords=" + noBuzzwords +
                ", noBoastfulLanguage=" + noBoastfulLanguage +
                ", noOverusedSpecialCharacters=" + noOverusedSpecialCharacters +
                ", spellingErrors=" + spellingErrors +
                ", minimumWords=" + minimumWords +
                ", minimumCharacters=" + minimumCharacters +
                '}';
    }
}
