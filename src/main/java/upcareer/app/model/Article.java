package upcareer.app.model;

import java.util.List;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;

@Entity
public class Article {
    @Id
    @GeneratedValue
    @Column(name = "article_container_id")
    private UUID articleContainerId;

    @OneToMany(mappedBy = "article",cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ArticleTranslation> articleTranslations;

    public UUID getArticleContainerId() {
        return articleContainerId;
    }

    public void setArticleContainerId(UUID articleId) {
        this.articleContainerId = articleId;
    }

    public List<ArticleTranslation> getArticleTranslations() {
        return articleTranslations;
    }

    public void setArticleTranslations(List<ArticleTranslation> articleTranslations) {
        this.articleTranslations = articleTranslations;
    }
}
