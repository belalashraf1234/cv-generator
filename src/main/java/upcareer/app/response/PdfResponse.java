package upcareer.app.response;

public class PdfResponse {
    byte[][] data;
    String Image;

    public PdfResponse(byte[][] data, String image) {
        this.data = data;
        Image = image;
    }

    public byte[][] getData() {
        return data;
    }

    public void setData(byte[][] data) {
        this.data = data;
    }

    public String getImage() {
        return Image;
    }

    public void setImage(String image) {
        Image = image;
    }
}
