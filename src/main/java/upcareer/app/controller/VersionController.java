package upcareer.app.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;




@RestController
@RequestMapping("/api")
public class VersionController {

	@Value("${jar.version}")
	private String version;	
	
	@SuppressWarnings("unused")
	private final Environment env;

    public VersionController(Environment env) {
        this.env = env;
    }
    
	@GetMapping("/version")
	public ResponseEntity<?> sayHello() {		
		return ResponseEntity.ok("Hello, World! Version: ");
	}

}
