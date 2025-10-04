package upcareer.app.service;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.json.JSONException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import upcareer.app.auth.model.AuthUser;
import upcareer.app.auth.repository.AuthUserRepository;
import upcareer.app.model.*;
import upcareer.app.repository.*;
import upcareer.app.response.CvResponses.CvResponse;
import upcareer.app.response.CvResponses.VideosResponse;
import upcareer.app.response.LinkedInResponses.LinkedinResponse;

@Service
public class UserDetailsService {
    @Autowired
    private AuthUserRepository authUserRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserDataRepository UserDataRepository;
    @Autowired
    private CvRepository cvRepository;
    @Autowired
    private StatsService statsService;
    @Autowired
    private InterviewVideosRepository interviewVideosRepository;
    @Autowired
    private RecordedVideosRepository recordedVideosRepository;
    @Autowired
    private InterviewContainerRepository interviewContainerRepository;
    @Autowired
    private RecordContainerRepository recordContainerRepository;



    public void saveUserGeneratedCV(String loggedInUserEmail, byte[] cvData, String type) {
        String fileName = "newcv_" + UUID.randomUUID() + ".pdf";
        String uploadDir = "assets/cvs/";
        Path uploadPath = Paths.get(uploadDir);
        try {
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            Path filePath = uploadPath.resolve(fileName);
            Files.write(filePath, cvData);
            AuthUser authUser = authUserRepository.findByEmail(loggedInUserEmail)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            User user = userRepository.findByAuthUser_AuthUserId(authUser.getAuthUserId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            if (user.getUserData() == null) {
                user.setUserData(new UserData());
                UserDataRepository.save(user.getUserData());
            }
            if (type == "cv") {
                CV cv = new CV(filePath.toString(), "created-CV", user.getUserData());
                cvRepository.save(cv);
                statsService.incrementTotalCvCreated();
            } else if (type == "linkedin") {
                CV cv = new CV(filePath.toString(), "created-LinkedIn", user.getUserData());
                cvRepository.save(cv);
                statsService.incrementTotalLinkedinCreated();
            }
            userRepository.save(user);

        } catch (IOException e) {
            System.out.println("Error " + e.getMessage());
        }
    }

    public void saveUserUploadedCVandEvaluation(String loggedInUserEmail, MultipartFile cv, CvResponse cvResponse) {
        // Save file
        try {
            String uploadDir = "assets/cvs/";
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            String fileName = UUID.randomUUID() + cv.getOriginalFilename();
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(cv.getInputStream(), filePath);

            AuthUser authUser = authUserRepository.findByEmail(loggedInUserEmail)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            User user = userRepository.findByAuthUser_AuthUserId(authUser.getAuthUserId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            if (user.getUserData() == null) {
                user.setUserData(new UserData());
                UserDataRepository.save(user.getUserData());
            }

            try {
                ObjectMapper objectMapper = new ObjectMapper();
                String json = objectMapper.writeValueAsString(cvResponse);
                CV scannedCV = new CV(filePath.toString(), "scanned-CV", user.getUserData());
                scannedCV.setCvEvaluation(json);
                cvRepository.save(scannedCV);
            } catch (JsonProcessingException e) {
                throw new JSONException(e.getMessage());
            }
            userRepository.save(user);
            statsService.incrementTotalCvEvaluation();
        } catch (IOException e) {
            System.out.println("Error " + e.getMessage());
        }

    }

    public void saveUserUploadedCVandEvaluation(String loggedInUserEmail, MultipartFile cv,
            LinkedinResponse cvResponse) {
        // Save file
        try {
            String uploadDir = "assets/cvs/";
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            String fileName = UUID.randomUUID() + cv.getOriginalFilename();
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(cv.getInputStream(), filePath);

            AuthUser authUser = authUserRepository.findByEmail(loggedInUserEmail)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            User user = userRepository.findByAuthUser_AuthUserId(authUser.getAuthUserId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            if (user.getUserData() == null) {
                user.setUserData(new UserData());
                UserDataRepository.save(user.getUserData());

            }
            // map cv response into a json string and save to user data
            try {
                ObjectMapper objectMapper = new ObjectMapper();
                String json = objectMapper.writeValueAsString(cvResponse);
                CV scannedCV = new CV(filePath.toString(), "scanned-Linkedin", user.getUserData());
                scannedCV.setCvEvaluation(json);
                cvRepository.save(scannedCV);
            } catch (JsonProcessingException e) {
                throw new JSONException(e.getMessage());
            }
            userRepository.save(user);
            statsService.incrementTotalLinkedinEvaluation();
        } catch (IOException e) {
            System.out.println("Error " + e.getMessage());
        }

    }

    public VideosResponse saveInterviewsVideos(String loggedInUserEmail, String instructionTitle,
            String instructiondescription, String title, String description, List<Integer> durations,
            List<MultipartFile> videos) {
        try {

            String uploadDir = "assets/interviews-videos/";
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            AuthUser authUser = authUserRepository.findByEmail(loggedInUserEmail)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            User user = userRepository.findByAuthUser_AuthUserId(authUser.getAuthUserId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            if (user.getUserData() == null) {
                user.setUserData(new UserData());
                UserDataRepository.save(user.getUserData());
            }

            VideosResponse videoResponse = new VideosResponse();

            // Create InterviewContainer first
            InterviewContainer interviewContainer;
            if (user.getUserData().getInterviewContainer() == null) {
                interviewContainer = new InterviewContainer(instructionTitle, instructiondescription, user.getUserData());
                interviewContainerRepository.save(interviewContainer);
                user.getUserData().setInterviewContainer(interviewContainer);
            } else {
                interviewContainer = user.getUserData().getInterviewContainer();
                interviewContainer.setTitle(instructionTitle);
                interviewContainer.setDescription(instructiondescription);
                interviewContainerRepository.save(interviewContainer);
            }

            List<InterviewVideos> videosList = new ArrayList<>();

            int index = 0;
            for (MultipartFile video : videos) {
                String fileName = UUID.randomUUID() + video.getOriginalFilename();
                Path filePath = uploadPath.resolve(fileName);
                Files.copy(video.getInputStream(), filePath);
                videoResponse.setVideoUrl(filePath.toString().replace("\\", "/"));

                // Create InterviewVideos with InterviewContainer
                InterviewVideos interviewVideo = new InterviewVideos(title, description,
                        filePath.toString().replace("\\", "/"), durations.get(index), user.getUserData(), interviewContainer);
                interviewVideosRepository.save(interviewVideo);
                videosList.add(interviewVideo);
                index++;
            }

            // Update the videos list in the container
            if (interviewContainer.getVideos() != null) {
                videosList.addAll(interviewContainer.getVideos());
            }
            interviewContainer.setVideos(videosList);
            userRepository.save(user);
            return videoResponse;

        } catch (Exception e) {
            System.out.println("Error " + e.getMessage());
            return null;
        }
    }

    public InterviewContainer getInterviewVideosByUserId(UUID userId) {

        User user = userRepository.findByAuthUser_AuthUserId(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserData userData = user.getUserData();
        if (userData == null || userData.getInterviewContainer() == null) {
            return null;
        }

        return userData.getInterviewContainer();
    }

    public VideosResponse saveRecodedVideos(String loggedInUserEmail, String title, String feedbackResponse,
            int duration, List<MultipartFile> videos) {
        try {

            String uploadDir = "assets/recoded-videos/";
            String tempAudioDir = "assets/recoded-audios/";
            Path uploadPath = Paths.get(uploadDir);
            Path audioPath = Paths.get(tempAudioDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            if (!Files.exists(audioPath)) {
                Files.createDirectories(audioPath);
            }
            AuthUser authUser = authUserRepository.findByEmail(loggedInUserEmail)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            User user = userRepository.findByAuthUser_AuthUserId(authUser.getAuthUserId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            if (user.getUserData() == null) {
                user.setUserData(new UserData());
                UserDataRepository.save(user.getUserData());
            }

            // Create or get RecordContainer
            RecordContainer recordContainer;
            if (user.getUserData().getRecordContainer() == null) {
                recordContainer = new RecordContainer(feedbackResponse, user.getUserData());
                recordContainerRepository.save(recordContainer);
                user.getUserData().setRecordContainer(recordContainer);
            } else {
                recordContainer = user.getUserData().getRecordContainer();
                recordContainer.setResponse(feedbackResponse);
                recordContainerRepository.save(recordContainer);
            }

            VideosResponse videoResponse = new VideosResponse();
            List<RecordedVideos> recordsList = new ArrayList<>();

            for (MultipartFile video : videos) {
                // Sanitize the original filename to remove problematic characters
                String sanitizedFilename = video.getOriginalFilename().replaceAll("[^a-zA-Z0-9.-]", "_");
                String fileName = UUID.randomUUID() + sanitizedFilename;
                Path filePath = uploadPath.resolve(fileName);
                Files.copy(video.getInputStream(), filePath);
              String transcribe=  transcribeVideo(filePath.toString());


                videoResponse.setVideoUrl(filePath.toString().replace("\\", "/"));
                videoResponse.setTrasncribe(transcribe);

                RecordedVideos recordedVideo = new RecordedVideos(title, filePath.toString().replace("\\", "/"),
                        user.getUserData(), recordContainer, duration);
                recordedVideosRepository.save(recordedVideo);
                recordsList.add(recordedVideo);
            }


            if (recordContainer.getRecords() != null) {
                recordsList.addAll(recordContainer.getRecords());
            }
            recordContainer.setRecords(recordsList);

            // Ensure the relationship is established in both directions
            user.getUserData().setRecordContainer(recordContainer);
            userRepository.save(user);
            return videoResponse;

        } catch (Exception e) {
            System.out.println("Error " + e.getMessage());
            return null;
        }
    }

    public RecordContainer getRecordedVideosByUserId(UUID userId) {

        User user = userRepository.findByAuthUser_AuthUserId(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserData userData = user.getUserData();
        if (userData == null || userData.getRecordContainer() == null) {
            return null;
        }

        return userData.getRecordContainer();
    }

    public void saveUserGeneratedCV(byte[] cv) {
        String currentUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        AuthUser authUser = authUserRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        User user = userRepository.findByAuthUser_AuthUserId(authUser.getAuthUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getUserData() == null) {
            user.setUserData(new UserData());
            UserDataRepository.save(user.getUserData());
        }

        try {
            String uploadDir = "assets/cvs/generated/";
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String cvFileName = UUID.randomUUID() + "_cv.pdf";

            Path cvPath = uploadPath.resolve(cvFileName);

            Files.write(cvPath, cv);

            CV generatedCV = new CV(cvPath.toString(), "generated-cv", user.getUserData());

            cvRepository.save(generatedCV);
            userRepository.save(user);
            statsService.incrementTotalCvCreated();
        } catch (IOException e) {
            throw new RuntimeException("Failed to save generated CV", e);
        }
    }
    public  String transcribeVideo(String videoPath) {
        String os = System.getProperty("os.name").toLowerCase();
        String pythonCmd;

        // Decide python command based on OS
        if (os.contains("win")) {
            pythonCmd = "python"; // Windows usually has python.exe
        } else {
            pythonCmd = "python3"; // macOS and Linux typically use python3
        }

        // Path to the script (relative to project root)
        File scriptFile = new File("scripts/main.py");
        String scriptPath = scriptFile.getAbsolutePath();

        StringBuilder transcript = new StringBuilder();

        try {
            ProcessBuilder builder = new ProcessBuilder(pythonCmd, scriptPath, videoPath);
            builder.redirectErrorStream(true);
            Process process = builder.start();

            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            boolean startCapture = false;
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.contains("=== TRANSCRIPT ===")) {
                    startCapture = true;
                    continue;
                }
                if (startCapture) {
                    transcript.append(line).append("\n");
                }
            }

            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new RuntimeException("Python script failed with exit code: " + exitCode);
            }

        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Error while transcribing video", e);
        }
        System.out.println(transcript.toString());
        return transcript.toString();
    }
}
