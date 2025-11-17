

public class Entry {
    private String website;
    private String password;

    // Default constructor
    public Entry() {}

    // Parameterized constructor (optional)
    public Entry(String website, String password) {
        this.website = website;
        this.password = password;
    }

    // Getter for website
    public String getWebsite() {
        return website;
    }

    // Setter for website
    public void setWebsite(String website) {
        this.website = website;
    }

    // Getter for password
    public String getPassword() {
        return password;
    }

    // Setter for password
    public void setPassword(String password) {
        this.password = password;
    }

    // toString method for easy display
    @Override
    public String toString() {
        return "Website: " + website + ", Password: " + password;
    }
}



