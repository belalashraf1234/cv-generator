package upcareer.app.response.LinkedInResponses;

public class LinkedinSummary {
    private int length = 0;
    private int wordCountBetween200And300 = 0;
    private int characterCountLessThan2600 = 0;
    private int activeVoiceUsed = 0;
    private int positiveTone = 0;
    private int firstPersonUsed = 0;
    private int noBuzzwords = 0;
    private int noFillerWords = 0;
    private int quantifiedExamplesIncluded = 0;
    private int conciseSentences = 0;
    private int professionalVocabLevel = 0;
    private int highReadingLevel = 0;
    private int shortHardSkillsSectionIncluded = 0;
    private int callToActionPresent = 0;
    private int spellingErrors = 0;

    public LinkedinSummary() {}

    public LinkedinSummary(int length, int wordCountBetween200And300, int characterCountLessThan2600,
                           int activeVoiceUsed, int positiveTone, int firstPersonUsed,
                           int noBuzzwords, int noFillerWords, int quantifiedExamplesIncluded,
                           int conciseSentences, int professionalVocabLevel, int highReadingLevel,
                           int shortHardSkillsSectionIncluded, int callToActionPresent, int spellingErrors) {
        this.length = length;
        this.wordCountBetween200And300 = wordCountBetween200And300;
        this.characterCountLessThan2600 = characterCountLessThan2600;
        this.activeVoiceUsed = activeVoiceUsed;
        this.positiveTone = positiveTone;
        this.firstPersonUsed = firstPersonUsed;
        this.noBuzzwords = noBuzzwords;
        this.noFillerWords = noFillerWords;
        this.quantifiedExamplesIncluded = quantifiedExamplesIncluded;
        this.conciseSentences = conciseSentences;
        this.professionalVocabLevel = professionalVocabLevel;
        this.highReadingLevel = highReadingLevel;
        this.shortHardSkillsSectionIncluded = shortHardSkillsSectionIncluded;
        this.callToActionPresent = callToActionPresent;
        this.spellingErrors = spellingErrors;
    }

    public int getLength() {
        return length;
    }

    public void setLength(int length) {
        this.length = length;
    }

    public int getWordCountBetween200And300() {
        return wordCountBetween200And300;
    }

    public void setWordCountBetween200And300(int wordCountBetween200And300) {
        this.wordCountBetween200And300 = wordCountBetween200And300;
    }

    public int getCharacterCountLessThan2600() {
        return characterCountLessThan2600;
    }

    public void setCharacterCountLessThan2600(int characterCountLessThan2600) {
        this.characterCountLessThan2600 = characterCountLessThan2600;
    }

    public int getActiveVoiceUsed() {
        return activeVoiceUsed;
    }

    public void setActiveVoiceUsed(int activeVoiceUsed) {
        this.activeVoiceUsed = activeVoiceUsed;
    }

    public int getPositiveTone() {
        return positiveTone;
    }

    public void setPositiveTone(int positiveTone) {
        this.positiveTone = positiveTone;
    }

    public int getFirstPersonUsed() {
        return firstPersonUsed;
    }

    public void setFirstPersonUsed(int firstPersonUsed) {
        this.firstPersonUsed = firstPersonUsed;
    }

    public int getNoBuzzwords() {
        return noBuzzwords;
    }

    public void setNoBuzzwords(int noBuzzwords) {
        this.noBuzzwords = noBuzzwords;
    }

    public int getNoFillerWords() {
        return noFillerWords;
    }

    public void setNoFillerWords(int noFillerWords) {
        this.noFillerWords = noFillerWords;
    }

    public int getQuantifiedExamplesIncluded() {
        return quantifiedExamplesIncluded;
    }

    public void setQuantifiedExamplesIncluded(int quantifiedExamplesIncluded) {
        this.quantifiedExamplesIncluded = quantifiedExamplesIncluded;
    }

    public int getConciseSentences() {
        return conciseSentences;
    }

    public void setConciseSentences(int conciseSentences) {
        this.conciseSentences = conciseSentences;
    }

    public int getProfessionalVocabLevel() {
        return professionalVocabLevel;
    }

    public void setProfessionalVocabLevel(int professionalVocabLevel) {
        this.professionalVocabLevel = professionalVocabLevel;
    }

    public int getHighReadingLevel() {
        return highReadingLevel;
    }

    public void setHighReadingLevel(int highReadingLevel) {
        this.highReadingLevel = highReadingLevel;
    }

    public int getShortHardSkillsSectionIncluded() {
        return shortHardSkillsSectionIncluded;
    }

    public void setShortHardSkillsSectionIncluded(int shortHardSkillsSectionIncluded) {
        this.shortHardSkillsSectionIncluded = shortHardSkillsSectionIncluded;
    }

    public int getCallToActionPresent() {
        return callToActionPresent;
    }

    public void setCallToActionPresent(int callToActionPresent) {
        this.callToActionPresent = callToActionPresent;
    }

    public int getSpellingErrors() {
        return spellingErrors;
    }

    public void setSpellingErrors(int spellingErrors) {
        this.spellingErrors = spellingErrors;
    }

    @Override
    public String toString() {
        return "LinkedinSummary{" +
                "length=" + length +
                ", wordCountBetween200And300=" + wordCountBetween200And300 +
                ", characterCountLessThan2600=" + characterCountLessThan2600 +
                ", activeVoiceUsed=" + activeVoiceUsed +
                ", positiveTone=" + positiveTone +
                ", firstPersonUsed=" + firstPersonUsed +
                ", noBuzzwords=" + noBuzzwords +
                ", noFillerWords=" + noFillerWords +
                ", quantifiedExamplesIncluded=" + quantifiedExamplesIncluded +
                ", conciseSentences=" + conciseSentences +
                ", professionalVocabLevel=" + professionalVocabLevel +
                ", highReadingLevel=" + highReadingLevel +
                ", shortHardSkillsSectionIncluded=" + shortHardSkillsSectionIncluded +
                ", callToActionPresent=" + callToActionPresent +
                ", spellingErrors=" + spellingErrors +
                '}';
    }
}
