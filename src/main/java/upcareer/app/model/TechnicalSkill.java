package upcareer.app.model;

public class TechnicalSkill {
    private String skill;
    private String description;

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSkill() {
        return skill;
    }

    public void setSkill(String skill) {
        this.skill = skill;
    }

    @Override
    public String toString() {
        return "TechnicalSkill{" +
                "skill='" + skill + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}
