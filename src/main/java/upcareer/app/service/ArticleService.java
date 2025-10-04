package upcareer.app.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import upcareer.app.exception.ResourceNotFoundException;
import upcareer.app.model.Article;
import upcareer.app.model.ArticleTranslation;
import upcareer.app.repository.ArticleRepository;
import upcareer.app.repository.ArticleTranslationRepository;

@Service
public class ArticleService {
    
    @Autowired
    private ArticleRepository articleRepository;
    @Autowired
    private ArticleTranslationService articleTranslationService;
    @Autowired
    private ArticleTranslationRepository articleTranslationRepository;

    public ResponseEntity<Article> addArticle(List<UUID> articleIds){
        List<ArticleTranslation> articles = new ArrayList<>();
        Article container = new Article();
        for(UUID articleId : articleIds){
            ArticleTranslation article = articleTranslationRepository.findById(articleId)
            .orElseThrow(()-> new ResourceNotFoundException("Article not found"));
            article.setArticle(container);
            articles.add(article);
        }
        container.setArticleTranslations(articles);
        return ResponseEntity.ok(articleRepository.save(container));
    }
    
    public ResponseEntity<Void> deleteArticle(UUID containerId){
        Article container = articleRepository.findById(containerId)
        .orElseThrow(()-> new ResourceNotFoundException("Article container not found"));

        List<ArticleTranslation> articles = container.getArticleTranslations();
        for(ArticleTranslation article : articles){
            articleTranslationService.deleteArticle(article.getArticleId());
        }
        articleRepository.delete(container);
        return ResponseEntity.noContent().build();
    }
    public ResponseEntity<Article> getArticleById(UUID id){
        return ResponseEntity.ok(articleRepository.findById(id)
        .orElseThrow(()-> new ResourceNotFoundException("Article container not found")));
    }
    public ResponseEntity<Article> getContainerById(UUID id){
        Article article = articleRepository.findById(id).
        orElseThrow(()-> new ResourceNotFoundException("Article container not found"));
        List<ArticleTranslation> articleTranslations = articleTranslationRepository.findByArticle(article);
        for(ArticleTranslation translation : articleTranslations){
            translation.incrementViews();
            articleTranslationRepository.save(translation);
        }
        return getArticleById(id);
    }
    public ResponseEntity<List<Article>> getAllArticles(){
        return ResponseEntity.ok(articleRepository.findAll());
    }
}
