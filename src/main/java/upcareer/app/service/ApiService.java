package upcareer.app.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.theokanning.openai.completion.chat.ChatMessage;
import com.theokanning.openai.completion.chat.ChatMessageRole;
import upcareer.app.exception.RequestTypeNotFound;
import upcareer.app.openai.GPT4;
import upcareer.app.openairesponse.GenerateJSONService;
import upcareer.app.prompt.PromptGenerator;
import upcareer.app.request.GenerateCvRequest;
import upcareer.app.response.ApiResponse;
import upcareer.app.response.CoverLetterResponse;
import upcareer.app.response.CvResponses.CvResponse;
import upcareer.app.response.CvResponses.Format;
import upcareer.app.response.CvResponses.VideosResponse;
import upcareer.app.response.LinkedInResponses.LinkedinResponse;

@Service
@Transactional
public class ApiService extends PromptGenerator {
    @Autowired
    private GPT4 gpt4;

    @Autowired
    private GenerateJSONService generateJSONService;
    @Autowired
    private UserDetailsService userDetailsService;


    public ApiResponse generatePrompt(String prompt) throws IOException, RequestTypeNotFound {
        List<ChatMessage> chatMessages = new ArrayList<ChatMessage>();

        chatMessages.addAll(createPrompt());

        chatMessages.add(new ChatMessage(ChatMessageRole.USER.value(), createUserPrompt(prompt)));

        String gptResponse = gpt4.sendMessage(chatMessages);

        ApiResponse apiResponse = generateJSONService.createApiResponse(gptResponse);

        return apiResponse;
    }

    public CvResponse generateCVRatedPrompt(MultipartFile cv) throws IOException, RequestTypeNotFound {
        List<ChatMessage> chatMessages = new ArrayList<ChatMessage>();
        String cvText = extractCVText(cv);

        chatMessages.addAll(createScanCvPrompt());

        Format manualCvResponse = createManualCvResponse(cv);

        chatMessages.add(new ChatMessage(ChatMessageRole.USER.value(), createScanCvPrompt(cvText)));

        String gptResponse = gpt4.sendMessage(chatMessages);

        CvResponse cvResponse = generateJSONService.createAutoCvResponse(gptResponse);
        cvResponse.setFormat(manualCvResponse);

        String currentUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        userDetailsService.saveUserUploadedCVandEvaluation(currentUserEmail, cv, cvResponse);
        return cvResponse;
    }


    public LinkedinResponse generateLinkedInRatedPrompt(MultipartFile cv) throws IOException, RequestTypeNotFound {
        List<ChatMessage> chatMessages = new ArrayList<ChatMessage>();
        String cvText = extractCVText(cv);

        chatMessages.addAll(createScanLinkedInPrompt());


        chatMessages.add(new ChatMessage(ChatMessageRole.USER.value(), createScanLinkedInPrompt(cvText)));

        String gptResponse = gpt4.sendMessage(chatMessages);

        LinkedinResponse cvResponse = generateJSONService.createLinkedinResponse(gptResponse);

        String currentUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        userDetailsService.saveUserUploadedCVandEvaluation(currentUserEmail, cv, cvResponse);
        
        return cvResponse;
    }

    public GenerateCvRequest generateCvRequest(GenerateCvRequest cvRequest) throws IOException {
        List<ChatMessage> chatMessages = new ArrayList<ChatMessage>();

        chatMessages.addAll(createEnhanceCvPrompt());

        chatMessages.add(new ChatMessage(ChatMessageRole.USER.value(), createEnhanceCvPrompt(cvRequest)));

        String gptResponse = gpt4.sendMessage(chatMessages);

        GenerateCvRequest cvResponse = generateJSONService.createEnhanceCvResponse(gptResponse);

        return cvResponse;
    }

    public GenerateCvRequest uploadExistingCv(MultipartFile cvFile) throws IOException {
        List<ChatMessage> chatMessages = new ArrayList<ChatMessage>();
        String cvText = extractCVText(cvFile);

        chatMessages.addAll(uploadExistingCvPrompt());

        chatMessages.add(new ChatMessage(ChatMessageRole.USER.value(), uploadExistingCvPrompt(cvText)));

        String gptResponse = gpt4.sendMessage(chatMessages);

        GenerateCvRequest cvResponse = generateJSONService.createEnhanceCvResponse(gptResponse);

        return cvResponse;
    }

    public CoverLetterResponse generateCoverLetterPrompt(GenerateCvRequest cvRequest)
            throws IOException, RequestTypeNotFound {
        List<ChatMessage> chatMessages = new ArrayList<ChatMessage>();

        chatMessages.addAll(createCoverLetterPrompt());

        chatMessages.add(new ChatMessage(ChatMessageRole.USER.value(), createCoverLetterPrompt(cvRequest)));

        String gptResponse = gpt4.sendMessage(chatMessages);

        CoverLetterResponse coverLetterResponse = generateJSONService.createCoverLetterResponse(gptResponse);

        return coverLetterResponse;
    }

    public CoverLetterResponse generateCoverLetterPrompt(MultipartFile cv)
            throws IOException, RequestTypeNotFound {
        List<ChatMessage> chatMessages = new ArrayList<ChatMessage>();
        String cvText = extractCVText(cv);

        chatMessages.addAll(createCoverLetterPrompt());

        chatMessages.add(new ChatMessage(ChatMessageRole.USER.value(), createCoverLetterPrompt(cvText)));

        String gptResponse = gpt4.sendMessage(chatMessages);

        CoverLetterResponse coverLetterResponse = generateJSONService.createCoverLetterResponse(gptResponse);

        return coverLetterResponse;
    }

    public GenerateCvRequest generateCvFromLinkedin(MultipartFile cvFile) throws IOException {
        List<ChatMessage> chatMessages = new ArrayList<ChatMessage>();
        String cvText = extractCVText(cvFile);

        chatMessages.addAll(createCvLinkedinPrompt());

        chatMessages.add(new ChatMessage(ChatMessageRole.USER.value(), createCvLinkedinPrompt(cvText)));

        String gptResponse = gpt4.sendMessage(chatMessages);

        GenerateCvRequest cvResponse = generateJSONService.createEnhanceCvResponse(gptResponse);

        return cvResponse;
    }
    public VideosResponse uploadInterviewVideos(String instructionTitle,String instructionDescription,String title, String description, List<Integer> durations, List<MultipartFile> videos) throws IOException {
        String currentUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        return  userDetailsService.saveInterviewsVideos(currentUserEmail, instructionTitle, instructionDescription, title, description, durations, videos);


    }
    public VideosResponse uploadRecordedVideos(String feedbackResponse ,String title, int duration, List<MultipartFile> videos) throws IOException {
        String currentUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        return  userDetailsService.saveRecodedVideos(currentUserEmail, title, feedbackResponse, duration, videos);


    }

    private String createUserPrompt(String prompt) {
        return "The user prompt is: " + prompt + "\n";
    }

    private String createCvLinkedinPrompt(String cv) {
        return "The CV from LinkedIn is: " + cv + "\n";
    }

    private String createScanCvPrompt(String cv) {
        return "The CV to scan is: " + cv + "\n";
    }

    private String createScanLinkedInPrompt(String cv) {
        return "The LinkedIn profile to scan is: " + cv + "\n";
    }

    private String createEnhanceCvPrompt(GenerateCvRequest cv) {
        return "The CV to enhance is: " + cv.toString() + "\n";
    }

    private String uploadExistingCvPrompt(String cv) {
        return "The CV is: " + cv + "\n";
    }

    private String createCoverLetterPrompt(GenerateCvRequest cv) {
        return "The CV to create cover letter from it is: " + cv.toString() + "\n";
    }

    private String createCoverLetterPrompt(String cv) {
        return "The CV to create cover letter from it is: " + cv + "\n";
    }

    public String extractTextFromWord(MultipartFile file) throws IOException {
        try (XWPFDocument doc = new XWPFDocument(file.getInputStream())) {
            StringBuilder extractedText = new StringBuilder();
            doc.getParagraphs().forEach(paragraph -> extractedText.append(paragraph.getText()).append("\n"));

            doc.getTables().forEach(table -> table.getRows().forEach(
                    row -> row.getTableCells().forEach(cell -> extractedText.append(cell.getText()).append("\n"))));

            doc.getHeaderList().forEach(header -> header.getParagraphs()
                    .forEach(paragraph -> extractedText.append(paragraph.getText()).append("\n")));
            doc.getFooterList().forEach(footer -> footer.getParagraphs()
                    .forEach(paragraph -> extractedText.append(paragraph.getText()).append("\n")));

            return extractedText.toString();
        }
    }

    public String extractTextFromPdf(MultipartFile file) throws IOException {
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            stripper.setStartPage(0);
            stripper.setEndPage(document.getNumberOfPages());

            return stripper.getText(document);
        }
    }

}
