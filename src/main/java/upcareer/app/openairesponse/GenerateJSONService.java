package upcareer.app.openairesponse;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

import upcareer.app.response.ApiResponse;
import upcareer.app.response.CoverLetterResponse;
import upcareer.app.response.CvResponses.CvResponse;
import upcareer.app.response.LinkedInResponses.LinkedinResponse;
import upcareer.app.request.GenerateCvRequest;

@Service
public class GenerateJSONService {

	public ApiResponse createApiResponse(String complexString) {

		String jsonString = extractJsonFromString(complexString);

		ObjectMapper objectMapper = new ObjectMapper();
		try {
			return objectMapper.readValue(jsonString, ApiResponse.class);
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	public CvResponse createAutoCvResponse(String complexString) {
		String jsonString = extractJsonFromString(complexString);

		ObjectMapper objectMapper = new ObjectMapper();
		try {
			return objectMapper.readValue(jsonString, CvResponse.class);
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	public LinkedinResponse createLinkedinResponse(String complexString) {
		String jsonString = extractJsonFromString(complexString);

		ObjectMapper objectMapper = new ObjectMapper();
		try {
			return objectMapper.readValue(jsonString, LinkedinResponse.class);
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	public GenerateCvRequest createEnhanceCvResponse(String complexString) {
		String jsonString = extractJsonFromString(complexString);

		ObjectMapper objectMapper = new ObjectMapper();
		try {
			return objectMapper.readValue(jsonString, GenerateCvRequest.class);
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	public CoverLetterResponse createCoverLetterResponse(String complexString) {
		String jsonString = extractJsonFromString(complexString);

		ObjectMapper objectMapper = new ObjectMapper();
		try {
			return objectMapper.readValue(jsonString, CoverLetterResponse.class);
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	public CvResponse createCvResponse(String complexString) {

		String jsonString = extractJsonFromString(complexString);

		ObjectMapper objectMapper = new ObjectMapper();
		try {
			return objectMapper.readValue(jsonString, CvResponse.class);
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	private String extractJsonFromString(String complexString) {
		int braceCount = 0;
		int startIndex = -1;
		int endIndex = -1;

		// Iterate through the string to find the JSON object
		for (int i = 0; i < complexString.length(); i++) {
			if (complexString.charAt(i) == '{') {
				braceCount++;
				if (startIndex == -1) {
					startIndex = i;
				}
			} else if (complexString.charAt(i) == '}') {
				braceCount--;
				if (braceCount == 0 && startIndex != -1) {
					endIndex = i + 1;
					break;
				}
			}
		}

		if (startIndex == -1 || endIndex == -1) {
			// JSON not found or invalid format
			return null;
		}

		return complexString.substring(startIndex, endIndex);
	}
}
