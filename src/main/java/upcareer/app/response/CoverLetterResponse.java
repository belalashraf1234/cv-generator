package upcareer.app.response;

public class CoverLetterResponse {
    private String title;
    private String name;
    private String city;
    private String phone;
    private String country;
    private String description;
    private String email;
    private String linkedIn;

    public CoverLetterResponse() { }

    public CoverLetterResponse(String title, String name, String city, String phone, String country, String description, String email, String linkedIn) {
        this.title = title;
        this.name = name;
        this.city = city;
        this.phone = phone;
        this.country = country;
        this.description = description;
        this.email = email;
        this.linkedIn = linkedIn;
    }

    public String getTitle() {
        return title;
    }

    public String getName() {
        return name;
    }

    public String getCity() {
        return city;
    }

    public String getPhone() {
        return phone;
    }

    public String getCountry() {
        return country;
    }

    public String getDescription() {
        return description;
    }

    public String getEmail() {
        return email;
    }

    public String getLinkedIn() {
        return linkedIn;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setLinkedIn(String linkedIn) {
        this.linkedIn = linkedIn;
    }

    @Override
    public String toString() {
        return "CoverLetterResponse [city=" + city + ", country=" + country + ", description=" + description + ", email="
                + email + ", linkedIn=" + linkedIn + ", name=" + name + ", phone=" + phone + ", title=" + title + "]";
    }
}
