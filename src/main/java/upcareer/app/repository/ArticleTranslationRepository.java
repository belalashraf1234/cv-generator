package upcareer.app.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import upcareer.app.model.Article;
import upcareer.app.model.ArticleTranslation;

public interface ArticleTranslationRepository extends JpaRepository<ArticleTranslation,UUID>{
    List<ArticleTranslation> findByArticle(Article article);
}

