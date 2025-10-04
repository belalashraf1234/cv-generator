package upcareer.app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import upcareer.app.model.Stats;
import upcareer.app.service.StatsService;

@RestController
@RequestMapping("/api/stats")
public class StatsController {
    @Autowired
    private StatsService statsService;

    @GetMapping()
    public ResponseEntity<Stats> getStats(){
        return ResponseEntity.ok(statsService.getAllStats());
    }
}
