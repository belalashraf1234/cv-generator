package upcareer.app.service;
import upcareer.app.exception.ResourceNotFoundException;
import  upcareer.app.model.MarketingIds;
import  upcareer.app.repository.MarketingIdsRepository;
import upcareer.app.request.MarketingIdRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MarketingIdService {
    
    @Autowired
    private MarketingIdsRepository repository;

    public List<MarketingIds> getIds() {
        return repository.findAll();
    }

    public MarketingIds editId(String type, MarketingIds updatedId) {
        MarketingIds existingId = repository.findByType(type).orElseThrow(()-> new ResourceNotFoundException("Id with type "+ type+" not found!"));
        if(updatedId.getType() != null)
            existingId.setType(updatedId.getType());
        if(updatedId.getValue() != null)
            existingId.setValue(updatedId.getValue());
        return repository.save(existingId);
    }

    public MarketingIds createId(MarketingIdRequest requestBody){
         if(repository.existsByType(requestBody.getType())){
            throw new IllegalArgumentException("A marketing ID with this type already exists.");
        }
        MarketingIds marketingId = new MarketingIds(requestBody.getType(),requestBody.getValue());
         return repository.save(marketingId);
        
    };

    public String deleteId(String type){
        MarketingIds marketingId = repository.findByType(type)
            .orElseThrow(() -> new ResourceNotFoundException("Marketing ID with this type not found."));
        repository.delete(marketingId);
        return "Id deleted successfully";
    }

    public MarketingIds getMarketingIdByType(String type) {
        return repository.findByType(type)
            .orElseThrow(() -> new ResourceNotFoundException("Marketing ID with this type not found."));
    }

}
