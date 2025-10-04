package upcareer.app.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import upcareer.app.exception.PromotionNotFound;
import upcareer.app.model.Promotion;
import upcareer.app.repository.PromotionRepository;
import upcareer.app.request.PromotionRequest;

@Service
public class PromotionService {
    @Autowired
    private PromotionRepository promotionRepository;

    public Promotion createPromotion(String code, LocalDate expiryDate, int usageLimit, float discountPercentage, String promotionType) {
        Promotion promotion = new Promotion(code, expiryDate, usageLimit, discountPercentage, promotionType);
        return promotionRepository.save(promotion);
    }

    public Optional<Promotion> getPromotionByCode(String code) {
        return Optional.ofNullable(promotionRepository.findByCode(code));
    }

    public Promotion usePromotion(Promotion promotion) {
        promotion.useCode();
        return promotionRepository.save(promotion);
    }
    
    // new code 
      public List<Promotion> getAllPromotions(){
        return promotionRepository.findAll();
    }

    public Promotion getPromotionById(UUID promotionId){
        return promotionRepository.findById(promotionId)
        .orElseThrow(()-> new PromotionNotFound("Promotion with id "+promotionId+" not found"));
    }

    public void deletePromotion(UUID promotionId){
        try {
            Promotion promotion = promotionRepository.findById(promotionId)
        .orElseThrow(()-> new PromotionNotFound("Promotion with id "+promotionId+" not found"));
        promotionRepository.delete(promotion);
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete promotion", e);
        }
        
    }

    public Promotion editPromotion(UUID promotionId, PromotionRequest promotionRequest){
        Promotion promotion = promotionRepository.findById(promotionId)
        .orElseThrow(()-> new PromotionNotFound("Promotion with id "+promotionId+" not found"));
        promotion.setCode(promotionRequest.getCode());
        promotion.setDiscountPercentage(promotionRequest.getDiscountPercentage());
        promotion.setExpiryDate(promotionRequest.getExpiryDate());
        promotion.setPromotionType(promotionRequest.getPromotionType());
        if (promotion.getDiscountPercentage() > 100 && promotion.getPromotionType().equals("percentage")) {
            promotion.setDiscountPercentage(100);
        }
        promotion.setUsageLimit(promotionRequest.getUsageLimit());
        
        return promotionRepository.save(promotion);
    }

}
