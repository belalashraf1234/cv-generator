package upcareer.app.controller;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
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

import jakarta.annotation.security.PermitAll;
import upcareer.app.exception.PromotionNotFound;
import upcareer.app.model.Promotion;
import upcareer.app.request.PromotionRequest;
import upcareer.app.service.PromotionService;

@RestController
@RequestMapping("/api")
public class PromotionController {

    @Autowired
    private PromotionService promotionService;

    @PostMapping("/promotion/addpromotion")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'DEVELOPER')") 
    public ResponseEntity<Promotion> createPromotion(@RequestBody PromotionRequest promotionRequest) {
        Promotion promotion = promotionService.createPromotion(
                promotionRequest.getCode(),
                promotionRequest.getExpiryDate(),
                promotionRequest.getUsageLimit(),
                promotionRequest.getDiscountPercentage(),
                promotionRequest.getPromotionType());
        return new ResponseEntity<>(promotion, HttpStatus.CREATED);
    }

    @PermitAll
    @PostMapping("/promotion/usepromotion")
    public ResponseEntity<Promotion> usePromotion(@RequestBody String code) {
        Optional<Promotion> optionalPromotion = promotionService.getPromotionByCode(code);
        if (!optionalPromotion.isPresent()) {
            throw new PromotionNotFound("Promotion not found");
        }

        Promotion promotion = optionalPromotion.get();
        promotionService.usePromotion(promotion);
        return new ResponseEntity<>(promotion, HttpStatus.OK);
    }
    
    @GetMapping("/promotion/{promotionId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'DEVELOPER')") 
    public ResponseEntity<Promotion> getPromotionById(@PathVariable UUID promotionId){
        return ResponseEntity.ok(promotionService.getPromotionById(promotionId));
    }
    @PutMapping("/promotion/{promotionId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'DEVELOPER')") 
    public ResponseEntity<Promotion> updatePromotion(@PathVariable UUID promotionId,@RequestBody PromotionRequest request){
        return ResponseEntity.ok(promotionService.editPromotion(promotionId, request));
    }
    @DeleteMapping("/promotion/{promotionId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'DEVELOPER')") 
    public ResponseEntity<Void> deletePromotion(@PathVariable UUID promotionId){
        promotionService.deletePromotion(promotionId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/promotions")
   @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'DEVELOPER')") 
    public ResponseEntity<List<Promotion>> getAllPromotions(){
        return ResponseEntity.ok(promotionService.getAllPromotions());
    }
}
