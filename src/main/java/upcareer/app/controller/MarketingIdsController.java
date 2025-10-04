package upcareer.app.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import upcareer.app.model.MarketingIds;
import upcareer.app.request.MarketingIdRequest;
import upcareer.app.service.MarketingIdService;

@RestController
@RequestMapping("/api/marketingIds")
public class MarketingIdsController {

    @Autowired
    private MarketingIdService marketingIdService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<MarketingIds>> getAllIds() {
        return ResponseEntity.ok(marketingIdService.getIds());
    }

    @GetMapping("/{type}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MarketingIds> getIdByType(@PathVariable String type) {
        return ResponseEntity.ok(marketingIdService.getMarketingIdByType(type));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MarketingIds> createId(@RequestBody MarketingIdRequest request) {
        return ResponseEntity.ok(marketingIdService.createId(request));
    }

    @PutMapping("/{type}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MarketingIds> updateId(@PathVariable String type, @RequestBody MarketingIds updatedId) {
        return ResponseEntity.ok(marketingIdService.editId(type, updatedId));
    }

    @DeleteMapping("/{type}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteId(@PathVariable String type) {
        return ResponseEntity.ok(marketingIdService.deleteId(type));
    }
}
