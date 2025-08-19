package webchat.libmanagementproject.entities;


import java.util.UUID;

public class UserProfileUpdateRequest {
    private UUID id;
    private String username;  // read-only, but included for context
    private String email;
    private String password;

    // Getters & Setters
    public UUID getId() {
        return id;
    }
    public void setId(UUID id) {
        this.id = id;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
