package upcareer.app.controller;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import upcareer.app.auth.response.ErrorResponse;
import upcareer.app.model.InterviewContainer;
import upcareer.app.model.InterviewVideos;
import upcareer.app.model.RecordContainer;
import upcareer.app.model.RecordedVideos;
import upcareer.app.model.User;
import upcareer.app.model.UserData;
import upcareer.app.response.OkResponse;
import upcareer.app.service.ApiService;
import upcareer.app.service.UserDetailsService;
import upcareer.app.service.UserService;

@RestController
@RequestMapping("/api")
public class ApiController {
    @Autowired
    private ApiService apiService;

    @Autowired
    private UserDetailsService userDetailsService;


    @GetMapping("/generate/{prompt}")
    public ResponseEntity<?> generatePrompt(@PathVariable String prompt) {
        try {
            return ResponseEntity.ok(apiService.generatePrompt(prompt));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Error generating prompt: " + e.getMessage()));
        }
    }
    @PostMapping("/upload-interview-video")
    public ResponseEntity<?> uploadInterviewVideo(@RequestParam List<MultipartFile> videos,
                                         @RequestParam String title,
                                         @RequestParam String description,
                                         @RequestParam List<Integer> durations,
                                                  @RequestParam String instructionTitle,
                                                  @RequestParam String instructionDescription) {
        try {
            return  ResponseEntity.ok(apiService.uploadInterviewVideos(
                    instructionTitle,instructionDescription,title,description, durations,videos
            ));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Error uploading interview video: " + e.getMessage()));
        }
    }
    @PostMapping("/upload-record-video")
    public ResponseEntity<?> uploadRecordVideo(@RequestParam List<MultipartFile> videos,
                                         @RequestParam String title,
                                         @RequestParam int duration,
                                         @RequestParam String feedbackResponse) {
        try {
            return  ResponseEntity.ok(apiService.uploadRecordedVideos(
                    feedbackResponse, title, duration, videos
            ));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Error uploading record video: " + e.getMessage()));
        }
    }

    @PostMapping("/scan-cv")
    public ResponseEntity<?> scanCV(@RequestBody MultipartFile cv) {
        try {
            return ResponseEntity.ok(apiService.generateCVRatedPrompt(cv));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Error scanning CV: " + e.getMessage()));
        }
    }

    @PostMapping("/scan-linkedin")
    public ResponseEntity<?> scanLinkedIn(@RequestBody MultipartFile cv) {
        try {
            return ResponseEntity.ok(apiService.generateLinkedInRatedPrompt(cv));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Error scanning LinkedIn profile: " + e.getMessage()));
        }
    }

    @PostMapping("/extract-data")
    public ResponseEntity<?> extractData(@RequestBody MultipartFile file) {
        String fileName = file.getOriginalFilename();
        if (fileName == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse("Invalid file name."));
        }

        try {
            if (fileName.endsWith(".docx")) {
                return ResponseEntity.ok(new OkResponse(apiService.extractTextFromWord(file)));
            } else if (fileName.endsWith(".pdf")) {
                return ResponseEntity.ok(new OkResponse(apiService.extractTextFromPdf(file)));
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse("Unsupported file type."));
            }
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error processing the file: " + e.getMessage()));
        }
    }
    @GetMapping("/get-interview-videos/{id}")
    public ResponseEntity<?> getInterviewVideos(@PathVariable UUID id){
        try {
            InterviewContainer interviewContainer = userDetailsService.getInterviewVideosByUserId(id);
            if (interviewContainer == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ErrorResponse("Interview videos not found for user ID: " + id));
            }
            return ResponseEntity.ok(interviewContainer);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error retrieving interview videos: " + e.getMessage()));
        }
    }
    @GetMapping("/get-record-videos/{id}")
    public ResponseEntity<?> getRecordedVideos(@PathVariable UUID id){
        try {
            RecordContainer recordContainer = userDetailsService.getRecordedVideosByUserId(id);
            if (recordContainer == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ErrorResponse("Record videos not found for user ID: " + id));
            }
            return ResponseEntity.ok(recordContainer);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error retrieving record videos: " + e.getMessage()));
        }
    }


}
