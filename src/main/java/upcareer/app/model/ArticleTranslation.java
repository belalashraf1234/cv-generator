package upcareer.app.model;

import java.time.LocalDateTime;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;

@Entity
public class ArticleTranslation {
    @Id
    @GeneratedValue
    private UUID articleId;

    private String title;
    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String description;
    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String htmlContent;
    private String language;
    private String imageUrl;
    private String videoUrl;
    private int views = 0;

    @OneToOne(cascade = CascadeType.ALL)
    private Meta meta;
    
    @ManyToOne
    @JsonIgnore
    private Article article;

    private LocalDateTime creationDate;

    public void setArticleId(UUID articleId) {
        this.articleId = articleId;
    }
    public int getViews() {
        return views;
    }
    public void setViews(int views) {
        this.views = views;
    }
    public int incrementViews(){
        return this.views++;
    }
    public void setArticle(Article article) {
        this.article = article;
    }
    public Article getArticle() {
        return article;
    }
    public String getLanguage() {
        return language;
    }
    public void setLanguage(String language) {
        this.language = language;
    }
    public void setDescription(String description) {
        this.description = description;
    }

    public void setHtmlContent(String htmlContent) {
        this.htmlContent = htmlContent;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public void setMeta(Meta meta) {
        this.meta = meta;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public UUID getArticleId() {
        return articleId;
    }

    public String getTitle() {
        return title;
    }
    public String getDescription() {
        return description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getHtmlContent() {
        return htmlContent;
    }

    public Meta getMeta() {
        return meta;
    }

    public String getVideoUrl() {
        return videoUrl;
    }
    public LocalDateTime getCreationDate() {
        return creationDate;
    }
    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }
    @PrePersist
	protected void onCreate() {
		creationDate = LocalDateTime.now();
	}
}
