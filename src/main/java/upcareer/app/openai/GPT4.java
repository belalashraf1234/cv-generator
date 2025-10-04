package upcareer.app.openai;

import java.time.Duration;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.theokanning.openai.OpenAiHttpException;
import com.theokanning.openai.completion.chat.ChatCompletionRequest;
import com.theokanning.openai.completion.chat.ChatCompletionResult;
import com.theokanning.openai.completion.chat.ChatMessage;
import com.theokanning.openai.service.OpenAiService;

import jakarta.annotation.PostConstruct;
import upcareer.app.model.GPTLog;
import upcareer.app.repository.GPTLogRepository;

@Service
public class GPT4 {
	@Value("${openai.api4.secret.key}")
	private String secretKey;

	@Value("${openai.api4.duration.time}")
	private int durationTime;

	@Value("${openai.api4.model.name}")
	private String modelName;

	@Autowired
	private GPTLogRepository gptLogRepository;

	private OpenAiService service;

	public GPT4() {

	}

	@PostConstruct
	private void init() {
		service = new OpenAiService(secretKey, Duration.ofSeconds(durationTime));
	}

	public String sendMessage(List<ChatMessage> messages){
		for (ChatMessage chatMessage:messages) {
			System.out.println("{'Role': '" + chatMessage.getRole() + "', content: '" + chatMessage.getContent() + "'" );
		}
		
		ChatCompletionRequest chatCompletionRequest = null;
		ChatCompletionResult gptResponse = null;

		try {

			chatCompletionRequest = ChatCompletionRequest.builder().model(modelName).messages(messages).build();
			gptResponse = service.createChatCompletion(chatCompletionRequest);
			System.out.println(gptResponse.getChoices().get(0).getMessage().getContent());

		} catch (OpenAiHttpException e) {
			 GPTLog log = new GPTLog();
            log.setStatusCode(e.statusCode);
            log.setErrorMessage(e.getMessage());
            gptLogRepository.save(log);
			
			 return switch (e.statusCode) {
                case 400 -> "Error Code : 400\nToken Exceeded Limit";
                case 401 -> "Error Code : 401\nUnauthorized";
                case 429 -> "Error Code : 429\nRate Limit Reached";
                case 500 -> "Error Code : 500\nInternal Server Error";
                case 503 -> "Error Code : 503\nService Unavailable";
                default -> "Error Code : " + e.statusCode + "\nUnexpected Error";
            };
		}		

		return gptResponse.getChoices().get(0).getMessage().getContent();
	}
}
