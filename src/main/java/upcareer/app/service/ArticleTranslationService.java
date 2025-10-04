package upcareer.app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import upcareer.app.exception.DatabaseOperationException;
import upcareer.app.exception.ResourceNotFoundException;
import upcareer.app.model.Article;
import upcareer.app.model.ArticleTranslation;
import upcareer.app.model.Meta;
import upcareer.app.repository.ArticleRepository;
import upcareer.app.repository.ArticleTranslationRepository;
import upcareer.app.repository.MetaRepository;
import upcareer.app.request.ArticleTranslationRequest;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
public class ArticleTranslationService {

    @Autowired
    private ArticleTranslationRepository articleTranslationRepository;
    @Autowired
    private MetaRepository metaRepository;
    @Autowired
    private ArticleRepository articleRepository;

    private final String BASE_DIR = "assets/articleImages&Videos/";


    public ArticleTranslation addArticle(ArticleTranslationRequest request,
    MultipartFile image,
    MultipartFile video) {
        try {
            Meta meta = new Meta();
            meta.setTitle(request.getMetaTitle());
            meta.setDescription(request.getMetaDescription());
            meta.setKeywords(request.getMetaKeywords());
            metaRepository.save(meta);

            ArticleTranslation article = new ArticleTranslation();
            article.setTitle(request.getTitle());
            article.setLanguage(request.getLanguage());
            article.setDescription(request.getDescription());
            article.setHtmlContent(request.getHtmlContent());
            article.setImageUrl(saveFile(image, "images"));
            article.setVideoUrl(saveFile(video, "videos"));
            article.setMeta(meta);

            return articleTranslationRepository.save(article);
        } catch (Exception e) {
            throw new DatabaseOperationException("Failed to create article: " + e.getMessage());
        }
    }

    public ArticleTranslation updateArticle(UUID articleId, ArticleTranslationRequest request
    ,MultipartFile image,MultipartFile video) {
        ArticleTranslation article = articleTranslationRepository.findById(articleId)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found"));

        try {
            article.setTitle(request.getTitle());
            article.setLanguage(request.getLanguage());
            article.setDescription(request.getDescription());
            article.setHtmlContent(request.getHtmlContent());

            if (image != null && !image.isEmpty()) {
                deleteFile(article.getImageUrl());
                article.setImageUrl(saveFile(image, "images"));
            }

            if (video != null && !video.isEmpty()) {
                deleteFile(article.getVideoUrl());
                article.setVideoUrl(saveFile(video, "videos"));
            }

            Meta meta = article.getMeta();
            if (meta != null) {
                meta.setTitle(request.getMetaTitle());
                meta.setDescription(request.getMetaDescription());
                meta.setKeywords(request.getMetaKeywords());
                metaRepository.save(meta);
            }

            return articleTranslationRepository.save(article);
        } catch (Exception e) {
            throw new DatabaseOperationException("Failed to update article: " + e.getMessage());
        }
    }

    public ArticleTranslation getArticle(UUID articleId) {
        return articleTranslationRepository.findById(articleId)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found"));
    }

    public ArticleTranslation getArticleWithView(UUID articleId){
        ArticleTranslation article = getArticle(articleId);
        article.incrementViews();
        return articleTranslationRepository.save(article);
    }

    public List<ArticleTranslation> getAllArticles(){
        return articleTranslationRepository.findAll();
    }

    public ArticleTranslation uploadImage(UUID articleId, MultipartFile image){
        ArticleTranslation article = articleTranslationRepository.findById(articleId)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found"));
        if (!image.isEmpty()) {
                deleteFile(article.getImageUrl());
                    article.setImageUrl(saveFile(image, "images"));
                }
                return articleTranslationRepository.save(article);
    } 

    public ArticleTranslation uploadVideo(UUID articleId, MultipartFile video){
        ArticleTranslation article = articleTranslationRepository.findById(articleId)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found"));
        if (!video.isEmpty()) {
                deleteFile(article.getImageUrl());
                    article.setVideoUrl(saveFile(video, "videos"));
                }
                return articleTranslationRepository.save(article);
    } 
    
    public void deleteArticle(UUID articleId) {
        ArticleTranslation article = getArticle(articleId);
        Article articleContainer = article.getArticle();
        try {
            deleteFile(article.getVideoUrl());
            deleteFile(article.getImageUrl());
            articleTranslationRepository.delete(article);
            if(articleContainer.getArticleTranslations().isEmpty()){
                articleRepository.delete(articleContainer);
            }
        } catch (Exception e) {
            throw new DatabaseOperationException("Failed to delete article: " + e.getMessage());
        }
    }

    private String saveFile(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) return null;
    
        try {
            Path dir = Paths.get(BASE_DIR, folder).toAbsolutePath().normalize();
            Files.createDirectories(dir);
    
            String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
            Path filePath = dir.resolve(filename);
            file.transferTo(filePath.toFile());
    
            return BASE_DIR + folder + "/" + filename;
        } catch (IOException e) {
            throw new DatabaseOperationException("Failed to store file: " + e.getMessage());
        }
    }
    private void deleteFile(String filePath) {
        if (filePath == null || filePath.isBlank()) return;
    
        try {
            Path path = Paths.get(filePath);
            File file = path.toFile();
    
            if (file.exists() && file.isFile()) {
                Files.delete(path);
                System.out.println("Deleted file: " + filePath);
            }
        } catch (Exception e) {
            System.err.println("Failed to delete file: " + filePath + " — " + e.getMessage());
        }
    }
}
