package Entity;

import java.io.Serializable;

public class Credentials implements Serializable {
    private String website;
    private String username;
    private String password;

    public Credentials(String website, String username, String password) {
        this.website = website;
        this.username = username;
        this.password = password;
    }

    public String getWebsite() {
        return website;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String toString() {
        return """
                Website: %s
                Username: %s
                Password: %s
                """
                .formatted(website, username, password);
    }
}
