package upcareer.app.model;

public class Certificates {
    private String name;
    private String organization;
    private String date;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getOrganization() {
        return organization;
    }

    public void setOrganization(String organization) {
        this.organization = organization;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    @Override
    public String toString() {
        return "Certificates{" +
                "name='" + name + '\'' +
                ", organization='" + organization + '\'' +
                ", date='" + date + '\'' +
                '}';
    }
}
