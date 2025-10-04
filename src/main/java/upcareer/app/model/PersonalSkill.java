package upcareer.app.model;

public class PersonalSkill {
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
        return "PersonalSkill{" +
                "skill='" + skill + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}
