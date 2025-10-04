package upcareer.app.response.CvResponses;

public class JobDuty {
    private int strongActionVerbs = 0;
    private int lowRepetitionVocabRate = 0;
    private int verbTenses = 0;
    private int spellingMistakes = 0;
    private int grammarMistakes = 0;
    private int punctuationMistakes = 0;

    public JobDuty() { }

    public JobDuty(int strongActionVerbs, int lowRepetitionVocabRate, int verbTenses, int spellingMistakes, int grammarMistakes, int punctuationMistakes) {
        this.strongActionVerbs = strongActionVerbs;
        this.lowRepetitionVocabRate = lowRepetitionVocabRate;
        this.verbTenses = verbTenses;
        this.spellingMistakes = spellingMistakes;
        this.grammarMistakes = grammarMistakes;
        this.punctuationMistakes = punctuationMistakes;
    }

    public int getStrongActionVerbs() {
        return strongActionVerbs;
    }

    public void setStrongActionVerbs(int strongActionVerbs) {
        this.strongActionVerbs = strongActionVerbs;
    }
    
    public int getLowRepetitionVocabRate() {
        return lowRepetitionVocabRate;
    }

    public void setLowRepetitionVocabRate(int lowRepetitionVocabRate) {
        this.lowRepetitionVocabRate = lowRepetitionVocabRate;
    }
    
    public int getVerbTenses() {
        return verbTenses;
    }

    public void setVerbTenses(int verbTenses) {
        this.verbTenses = verbTenses;
    }

    public int getSpellingMistakes() {
        return spellingMistakes;
    }

    public void setSpellingMistakes(int spellingMistakes) {
        this.spellingMistakes = spellingMistakes;
    }

    public int getGrammarMistakes() {
        return grammarMistakes;
    }

    public void setGrammarMistakes(int grammarMistakes) {
        this.grammarMistakes = grammarMistakes;
    }

    public int getPunctuationMistakes() {
        return punctuationMistakes;
    }

    public void setPunctuationMistakes(int punctuationMistakes) {
        this.punctuationMistakes = punctuationMistakes;
    }

    @Override
    public String toString() {
        return "JobDutyResponse{" +
                "strongActionVerbs=" + strongActionVerbs +
                ", lowRepetitionVocabRate=" + lowRepetitionVocabRate +
                ", verbTenses=" + verbTenses +
                ", spellingMistakes=" + spellingMistakes +
                ", grammarMistakes=" + grammarMistakes +
                ", punctuationMistakes=" + punctuationMistakes +
                '}';
    }
}
