package upcareer.app.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.multipart.MultipartFile;

import upcareer.app.response.FileType;
import upcareer.app.service.UtilityService;

@RestController
@RequestMapping("/{userId}/api/utility")
public class UtilityController {
    @Autowired
    private UtilityService utilityService;

    @Value("${videos.folder.path}")
    private String videosFolder;

    @Value("${images.folder.path}")
    private String imagesFolder;

    @Value("${documents.folder.path}")
    private String documentsFolder;

    @PostMapping("/store/image")
    public ResponseEntity<?> storeImageData(@RequestParam("file") MultipartFile file, @PathVariable String userId) {
        try {
            return ResponseEntity.ok(utilityService.saveFile(file, imagesFolder + userId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("file not stored");
        }
    }

    @PostMapping("/store/video")
    public ResponseEntity<?> storeVideoData(@RequestParam("file") MultipartFile file, @PathVariable String userId) {
        try {
            return ResponseEntity.ok(utilityService.saveFile(file, videosFolder + userId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("file not stored");
        }
    }

    @PostMapping("/store/document")
    public ResponseEntity<?> storeDocumentData(@RequestParam("file") MultipartFile file, @PathVariable String userId) {
        try {
            return ResponseEntity.ok(utilityService.saveFile(file, documentsFolder + userId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("file not stored");
        }
    }
    
    @GetMapping("/get/image/{imageName}")
    public ResponseEntity<?> getTeacherImage(@PathVariable("imageName") String imageName, @PathVariable String userId) {
        try {
            return ResponseEntity.ok(utilityService.convertFilePathToDataUrl(imagesFolder + userId + "/" + imageName));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("file not found");
        }
    }

    @GetMapping("/get/video/{videoName}")
    public ResponseEntity<?> getTeacherVideo(@PathVariable("videoName") String videoName, @PathVariable String userId) {
        try {
            return ResponseEntity.ok(utilityService.convertFilePathToDataUrl(videosFolder + userId + "/" + videoName));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("file not found");
        }
    }

    @GetMapping("/get/document/{documentName}")
    public ResponseEntity<?> getTeacherDocument(@PathVariable("documentName") String documentName, @PathVariable String userId) {
        try {
            return ResponseEntity.ok(utilityService.convertFilePathToDataUrl(documentsFolder + userId + "/" + documentName));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("file not found");
        }
    }

    @GetMapping("/get/thumbnail/{thumbnailName}")
    public ResponseEntity<?> getTeacherThumbnail(@PathVariable("thumbnailName") String thumbnailName, @PathVariable String userId) {
        try {
            return ResponseEntity.ok(utilityService.convertFilePathToDataUrl(imagesFolder + userId + "/thumbnails/" + thumbnailName));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("file not found");
        }
    }

    @GetMapping("/get/images")
    public ResponseEntity<?> getTeacherImages(@PathVariable String userId) {
        try {
            return ResponseEntity.ok(utilityService.convertFilesPathToDataUrl(imagesFolder + userId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("files not found");
        }
    }

    @GetMapping("/get/videos")
    public ResponseEntity<?> getTeacherVideos(@PathVariable String userId) {
        try {
            return ResponseEntity.ok(utilityService.convertFilePathToDataUrl(videosFolder + userId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("files not found");
        }
    }

    @GetMapping("/get/documents")
    public ResponseEntity<?> getTeacherDocuments(@PathVariable String userId) {
        try {
            return ResponseEntity.ok(utilityService.convertFilesPathToDataUrl(documentsFolder + userId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("files not found");
        }
    }

    @GetMapping("/get/thumbnails")
    public ResponseEntity<?> getTeacherThumbnails(@PathVariable String userId) {
        try {
            List<FileType> thumbnails = utilityService.convertFilesPathToDataUrl(imagesFolder + userId + "/thumbnails");
            return ResponseEntity.ok(thumbnails);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("files not found");
        }
    }
}
