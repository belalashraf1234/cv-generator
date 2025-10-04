package upcareer.app.response.CvResponses;

import java.util.ArrayList;
import java.util.List;

public class VideosResponse {
    private List<String> videosUrls = new ArrayList<String>();
    private List<String> trasncribe = new ArrayList<String>();

    public List<String> getTrasncribe() {
        return trasncribe;
    }

    public void setTrasncribe(String trasncribe) {
       this.trasncribe.add(trasncribe);
    }

    public List<String> getVideosUrls() {
        return videosUrls;
    }
    public void setVideoUrl(String videosUrl) {
        this.videosUrls.add(videosUrl);
    }
}
