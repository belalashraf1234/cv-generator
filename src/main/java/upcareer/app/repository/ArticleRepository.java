package upcareer.app.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import upcareer.app.model.Article;

public interface ArticleRepository extends JpaRepository<Article,UUID>{
    
}
