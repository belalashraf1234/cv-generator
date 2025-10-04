package upcareer.app.response;

public class CoverLetterDataResponse {
    private byte[] coverLetterData;

    public CoverLetterDataResponse(byte[] coverLetterData) {
        this.coverLetterData = coverLetterData;
    }

    public byte[] getCoverLetterData() {
        return coverLetterData;
    }

    public void setCoverLetterData(byte[] coverLetterData) {
        this.coverLetterData = coverLetterData;
    }
}
