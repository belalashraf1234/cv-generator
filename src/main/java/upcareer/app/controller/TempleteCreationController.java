package upcareer.app.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import upcareer.app.auth.exception.OldTokenException;
import upcareer.app.exception.RequestTypeNotFound;
import upcareer.app.request.GenerateCvRequest;
import upcareer.app.response.CoverLetterDataResponse;
import upcareer.app.response.CoverLetterResponse;

import java.io.IOException;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import upcareer.app.response.PdfResponse;
import upcareer.app.service.ApiService;
import upcareer.app.service.TempleteCreationService;
import upcareer.app.templates.classes.TemplateFactory;
import upcareer.app.templates.interfaces.Template;

@RestController
@RequestMapping("/api")
public class TempleteCreationController {
    @Autowired
    TempleteCreationService templeteCreationService;

    @Autowired
    ApiService apiService;

    @Autowired
    TemplateFactory  templateFactory;

    @PostMapping("/{userId}/generate-cv-cl/{type}")
    public ResponseEntity<PdfResponse> generateCv(@PathVariable("userId") String userId, @RequestBody GenerateCvRequest generateCvRequest, @PathVariable String type)
            throws IOException, RequestTypeNotFound {
        GenerateCvRequest cvRequest = apiService.generateCvRequest(generateCvRequest);
        CoverLetterResponse coverLetterResponse = apiService.generateCoverLetterPrompt(cvRequest);
           Template template=templateFactory.getInstance(cvRequest.getCvTempleteFile());
        PdfResponse files = template.generateCV(userId, cvRequest, coverLetterResponse, type);
        return ResponseEntity.ok(files);
    }

    @PostMapping("/{userId}/generate-cl")
    public ResponseEntity<CoverLetterDataResponse> generateCoverLetter(@PathVariable("userId") String userId, @RequestBody MultipartFile cv)
            throws IOException, RequestTypeNotFound {
        CoverLetterResponse coverLetterResponse = apiService.generateCoverLetterPrompt(cv);
        CoverLetterDataResponse files = templeteCreationService.generateCoverLetter(userId, coverLetterResponse);
        return ResponseEntity.ok(files);
    }

    @PostMapping("/{userId}/upload-existing-cv")
    public ResponseEntity<GenerateCvRequest> uploadExistingCv(@PathVariable("userId") String userId, @RequestBody MultipartFile cv) throws IOException {
        GenerateCvRequest cvRequest = apiService.uploadExistingCv(cv);
        return ResponseEntity.ok().body(cvRequest);
    }
    
    @PostMapping("/enhance-linkedin-cv")
    public ResponseEntity<byte[][]> enhanceLinkedinCv(@RequestBody MultipartFile cvFile) throws IOException, OldTokenException {
        GenerateCvRequest cvRequest = apiService.generateCvFromLinkedin(cvFile);
        byte[][] file = templeteCreationService.createLinkedinCv(cvRequest);
        return ResponseEntity.ok(file);
    }
}
