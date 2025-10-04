package upcareer.app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.annotation.security.PermitAll;
import upcareer.app.model.ArticleTranslation;
import upcareer.app.request.ArticleTranslationRequest;
import upcareer.app.service.ArticleTranslationService;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class ArticleTranslationController {
    @Autowired
    private ArticleTranslationService articleService;

    @Autowired
    private ObjectMapper objectMapper;
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WRITER', 'DEVELOPER')")
    @PostMapping("/article-translation")
    public ResponseEntity<ArticleTranslation> createArticle(
            @RequestPart("article") String articleJson,
            @RequestPart(required = false) MultipartFile image,
            @RequestPart(required = false) MultipartFile video

    ) throws IOException {
        ArticleTranslationRequest request = objectMapper.readValue(articleJson, ArticleTranslationRequest.class);
        return ResponseEntity.ok(articleService.addArticle(request,image,video));
    }

    @PutMapping("/article-translation/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WRITER', 'DEVELOPER')")
    public ResponseEntity<ArticleTranslation> updateArticle(
            @PathVariable UUID id,
            @RequestPart("article") String articleJson,
            @RequestPart(required = false) MultipartFile image,
            @RequestPart(required = false) MultipartFile video

    ) throws IOException {
        ArticleTranslationRequest request = objectMapper.readValue(articleJson, ArticleTranslationRequest.class);

        return ResponseEntity.ok(articleService.updateArticle(id, request,image,video));
    }

    @GetMapping("/article-translation/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WRITER', 'DEVELOPER', 'MARKETER')")
    public ResponseEntity<ArticleTranslation> getArticle(@PathVariable String id) { //Dashboard
        UUID uid = UUID.fromString(id);
        return ResponseEntity.ok(articleService.getArticle(uid));
    }
    @PermitAll
    @GetMapping("/get-article-translation/{id}")
    public ResponseEntity<ArticleTranslation> getArticleWithView(@PathVariable UUID id) { //main website
        return ResponseEntity.ok(articleService.getArticleWithView(id));
    }
    @PermitAll
    @GetMapping("/article-translations")
    public ResponseEntity<List<ArticleTranslation>> getAllArticles(){
        return ResponseEntity.ok(articleService.getAllArticles());
    }

    
    @DeleteMapping("/article-translation/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WRITER', 'DEVELOPER')")
    public ResponseEntity<Void> deleteArticle(@PathVariable UUID id) {
        articleService.deleteArticle(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/article-translation/{id}/uploadImage")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WRITER', 'DEVELOPER')")
    public ResponseEntity<?> uploadImage(@PathVariable UUID id,@RequestParam MultipartFile image){
        return ResponseEntity.ok(articleService.uploadImage(id,image));

    }
    @PostMapping("/article-translation/{id}/uploadVideo")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WRITER', 'DEVELOPER')")
    public ResponseEntity<?> uploadVideo(@PathVariable UUID id,@RequestParam MultipartFile video){
        return ResponseEntity.ok(articleService.uploadVideo(id,video));

    }
}
