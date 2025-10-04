package upcareer.app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import upcareer.app.model.GPTLog;
import upcareer.app.repository.GPTLogRepository;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class GPTLogController {

    @Autowired
    private GPTLogRepository gptLogRepository;

    @GetMapping("/gpt-logs")
     public ResponseEntity<?> getAllLogs() {
        List<GPTLog> logs = gptLogRepository.findAll();
        if (logs.isEmpty()) {
            return ResponseEntity.ok(Map.of("message", "No error messages found"));
        } else {
            return ResponseEntity.ok(logs);
        }
    }
}
