package upcareer.app.response.CvResponses;

public class Headline {
    private int firstName = 0;
    private int lastName = 0;
    private int email = 0;
    private int phoneNumber = 0;
    private int countryCode = 0;
    private int country = 0;
    private int city = 0;
    private int linkedinUrl = 0;

    public Headline() {}

    public Headline(int firstName, int lastName, int email, int phoneNumber, int countryCode, int country, int city, int linkedinUrl) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.countryCode = countryCode;
        this.country = country;
        this.city = city;
        this.linkedinUrl = linkedinUrl;
    }

    public int getFirstName() {
        return firstName;
    }

    public int getLastName() {
        return lastName;
    }

    public int getEmail() {
        return email;
    }

    public int getPhoneNumber() {
        return phoneNumber;
    }

    public int getCountryCode() {
        return countryCode;
    }

    public int getCountry() {
        return country;
    }

    public int getCity() {
        return city;
    }

    public int getLinkedinUrl() {
        return linkedinUrl;
    }

    public void setFirstName(int firstName) {
        this.firstName = firstName;
    }

    public void setLastName(int lastName) {
        this.lastName = lastName;
    }

    public void setEmail(int email) {
        this.email = email;
    }

    public void setPhoneNumber(int phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setCountryCode(int countryCode) {
        this.countryCode = countryCode;
    }

    public void setCountry(int country) {
        this.country = country;
    }

    public void setCity(int city) {
        this.city = city;
    }

    public void setLinkedinUrl(int linkedinUrl) {
        this.linkedinUrl = linkedinUrl;
    }

    @Override
    public String toString() {
        return "AutoCvResponse{" +
                "firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", countryCode='" + countryCode + '\'' +
                ", country='" + country + '\'' +
                ", city='" + city + '\'' +
                ", linkedinUrl='" + linkedinUrl +
                '}';
    }
}
