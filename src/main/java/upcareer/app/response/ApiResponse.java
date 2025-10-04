package upcareer.app.response;

public class ApiResponse {
    private String title;
    private String message;

    public ApiResponse() { }

    public ApiResponse(String title, String message) {
        this.title = title;
        this.message = message;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "ApiResponse [message=" + message + ", title=" + title + "]";
    }
}
