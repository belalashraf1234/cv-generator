package upcareer.app.prompt;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.interactive.action.PDActionURI;
import org.apache.pdfbox.pdmodel.interactive.annotation.PDAnnotation;
import org.apache.pdfbox.pdmodel.interactive.annotation.PDAnnotationLink;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.theokanning.openai.completion.chat.ChatMessage;

import upcareer.app.service.CvScanService;

public class PromptGenerator extends CvScanService {
	
	public List<ChatMessage> createPrompt() throws IOException {
		return getPromptFile("prompt.json");
	}

	public List<ChatMessage> createScanCvPrompt() throws IOException {
		return getPromptFile("scan-cv-prompt.json");
	}

	public List<ChatMessage> createScanLinkedInPrompt() throws IOException {
		return getPromptFile("scan-linkedin-prompt.json");
	}

	public List<ChatMessage> createCvLinkedinPrompt() throws IOException {
		return getPromptFile("linkedin-cv-prompt.json");
	}

	public List<ChatMessage> createEnhanceCvPrompt() throws IOException {
		return getPromptFile("generate-cv-prompt.json");
	}

	public List<ChatMessage> uploadExistingCvPrompt() throws IOException {
		return getPromptFile("upload-existing-cv-prompt.json");
	}

	public List<ChatMessage> createCoverLetterPrompt() throws IOException {
		return getPromptFile("cover-letter-prompt.json");
	}

	private List<ChatMessage> getPromptFile(String fileName) throws IOException {
		ObjectMapper objectMapper = new ObjectMapper();
		InputStream inputStream = getClass().getClassLoader().getResourceAsStream("prompt/" + fileName);
		if (inputStream == null) {
			throw new FileNotFoundException("Resource not found: " + fileName);
		}
		return objectMapper.readValue(inputStream, new TypeReference<List<ChatMessage>>() {
		});
	}

	public String extractCVRatingCriteria() throws IOException {
		String resourcePath = "prompt/cv-rating-criteria.docx";
		StringBuilder extractedText = new StringBuilder();
	
		try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(resourcePath);
			 XWPFDocument document = new XWPFDocument(inputStream)) {
			if (inputStream == null) {
				throw new FileNotFoundException("Resource not found: " + resourcePath);
			}
			document.getParagraphs().forEach(paragraph -> extractedText.append(paragraph.getText()).append("\n"));
		}
	
		return extractedText.toString();
	}

	public String extractCVText(MultipartFile cv) throws IOException {
		StringBuilder extractedText = new StringBuilder();
		try (PDDocument document = PDDocument.load(cv.getInputStream())) {
			if (!document.isEncrypted()) {
				PDFTextStripper pdfStripper = new PDFTextStripper();
				pdfStripper.setSortByPosition(true);
				extractedText.append(pdfStripper.getText(document));

				for (int page = 0; page < document.getNumberOfPages(); page++) {
					List<PDAnnotation> annotations = document.getPage(page).getAnnotations();
					for (PDAnnotation annotation : annotations) {
						if (annotation instanceof PDAnnotationLink) {
							PDAnnotationLink link = (PDAnnotationLink) annotation;
							if (link.getAction() instanceof PDActionURI) {
								PDActionURI uri = (PDActionURI) link.getAction();
								extractedText.append("\nLink: ").append(uri.getURI());
							}
						}
					}
				}
			} else {
				throw new IOException("The PDF document is encrypted and cannot be read.");
			}
		}
		return extractedText.toString();
	}
}
