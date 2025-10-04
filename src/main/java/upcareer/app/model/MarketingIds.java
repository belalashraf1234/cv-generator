package upcareer.app.model;

import java.util.UUID;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Entity
public class MarketingIds {
    @Id
    @GeneratedValue
    private UUID id;

    private String type;
    private String value;


    public MarketingIds() {
    }

    public MarketingIds(String type, String value){
        this.type = type;
        this.value = value;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }


    public String getType() {
        return type;
    }
    public String getValue() {
        return value;
    }
    public void setType(String type) {
        this.type = type;
    }
    public void setValue(String value) {
        this.value = value;
    }
}
