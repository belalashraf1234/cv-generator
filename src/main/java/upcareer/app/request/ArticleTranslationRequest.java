package upcareer.app.request;


public class ArticleTranslationRequest {
    private String title;
    private String description;
    private String htmlContent;
    private String language;
    private String metaTitle;
    private String metaDescription;
    private String metaKeywords;


    public void setLanguage(String language) {
        this.language = language;
    }
    public String getLanguage() {
        return language;
    }
    public void setDescription(String description) {
        this.description = description;
    }

    public void setHtmlContent(String htmlContent) {
        this.htmlContent = htmlContent;
    }


    public void setMetaDescription(String metaDescription) {
        this.metaDescription = metaDescription;
    }

    public void setMetaKeywords(String metaKeywords) {
        this.metaKeywords = metaKeywords;
    }

    public void setMetaTitle(String metaTitle) {
        this.metaTitle = metaTitle;
    }

    public void setTitle(String title) {
        this.title = title;
    }


    public String getDescription() {
        return description;
    }

    public String getHtmlContent() {
        return htmlContent;
    }

    public String getMetaDescription() {
        return metaDescription;
    }

    public String getMetaKeywords() {
        return metaKeywords;
    }

    public String getMetaTitle() {
        return metaTitle;
    }

    public String getTitle() {
        return title;
    }
}
