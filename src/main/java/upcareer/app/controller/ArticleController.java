package upcareer.app.controller;

import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.security.PermitAll;
import upcareer.app.model.Article;
import upcareer.app.service.ArticleService;

@RestController
@RequestMapping("/api")
public class ArticleController {
    @Autowired
    private ArticleService articleService;
    
    @PostMapping("/article")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WRITER', 'DEVELOPER')")
    public ResponseEntity<Article> addContainer(@RequestBody List<UUID> articleIds){
        return articleService.addArticle(articleIds);
    }
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WRITER', 'DEVELOPER')")
    @DeleteMapping("/article/{id}")
    public ResponseEntity<Void> deleteContainer(@PathVariable UUID id){
        return articleService.deleteArticle(id);
    }

    @GetMapping("/article/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WRITER', 'DEVELOPER')")
    public ResponseEntity<Article> getArticleById(@PathVariable UUID id){ //used in dashboard
        return articleService.getArticleById(id);
    }
    @GetMapping("/get-article/{id}")
    public ResponseEntity<Article> getContainerById(@PathVariable UUID id){ //used in main app
        return articleService.getContainerById(id);
    }
    @PermitAll
    @GetMapping("/articles")
    private ResponseEntity<List<Article>> getAllContainers(){
        return articleService.getAllArticles();
    }
}
