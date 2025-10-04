package upcareer.app.model;

public class Languages {
    private String name;
    private String level;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    @Override
    public String toString() {
        return "Languages{" +
                "name='" + name + '\'' +
                ", level='" + level + '\'' +
                '}';
    }
}
