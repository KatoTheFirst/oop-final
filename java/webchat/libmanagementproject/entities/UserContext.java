package webchat.libmanagementproject.entities;

import jakarta.persistence.*;

import java.util.*;

import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;
import webchat.libmanagementproject.enums.LOGIN_TYPE;

/**
 * Class for storing immediate user info to avoid making redundant requests to server
 */
@Component
// One user = one session
// Persists across requests from that user (until timeout or logout)
// Not tied to a WebSocket/TCP connection, maintained via cookie
@SessionScope(proxyMode = ScopedProxyMode.TARGET_CLASS)
@Entity
@Table(name = "users_data")
public class UserContext {

    /**
     * Unique UUID for user with formatted BINARY type in the SQL database
     * JPA auto converts BINARY to UUID when a retrieval request occurs.
     */
    @Id
    @GeneratedValue
    @Column(columnDefinition = "BINARY(16)")
    private UUID id;

    public enum Role {
        USER,
        ADMIN
    }

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    private String email;

    private String last_login;

    private Boolean verified_user_status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LOGIN_TYPE login_type;

    @Column(name = "username")
    private String username;

    private String password;

    public UserContext() {}

    public UserContext(String lastLogin, String registeredGmail, Boolean verifiedSessionStatus,  Role role, LOGIN_TYPE login_type) {
        this.last_login = lastLogin;
        this.email = registeredGmail;
        this.verified_user_status = verifiedSessionStatus;
        this.role = role;
        this.login_type = login_type;
        this.username = username;
        this.password = password;
    }

    //-------------------------------------------------------------------------

    /**
     *  Joins table to create user_favorites table from
     *  UserContext entity + BookInfo entity using mapping for key IDs
     *  user_favorites table is consisted of two key values: user_id and book_id
     * <p>
     *  JPA knows favoriteBooks is not a column in UserContext db (users_data table)
     *  but only maintains this relationship via the user_favorites join table.
     *  <p>
     *  ONLY After saving user (overwriting/updating pre-existing users_data row),
     *  JPA automatically updates the join table
     */
    @ManyToMany
    @JoinTable(
            name = "user_favorites",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "book_id")
    )
    private Set<BookInfo> favoriteBooks = new HashSet<BookInfo>();

    public Set<BookInfo> getFavoriteBooks() {
        return this.favoriteBooks;
    }

    //---- Utility Methods ----
    /**
     * Function to copy data from another UserContext instance and save to this session-specific bean
     * Checks for differences in a variable, if not then keep
     * @return
     */
    public UserContext copyData(UserContext updatedData) {
        if (!Objects.equals(this.getId(), updatedData.getId())){
            this.setId(updatedData.getId());
        }

        if (!Objects.equals(this.getEmail(), updatedData.getEmail())) {
            this.setEmail(updatedData.getEmail());
        }

        if(!Objects.equals(this.getUsername(), updatedData.getUsername())) {
            this.setUsername(updatedData.getUsername());
        }

        if (!Objects.equals(this.getLast_login(), updatedData.getLast_login())) {
            this.setLast_login(updatedData.getLast_login());
        }

        if (!Objects.equals(this.getVerified_user_status(), updatedData.getVerified_user_status())) {
            this.setVerified_user_status(updatedData.getVerified_user_status());
        }

        if (this.getRole() != updatedData.getRole()) {
            this.setRole(updatedData.getRole());
        }

        if (this.getLogin_type() != updatedData.getLogin_type()) {
            this.setLogin_type(updatedData.getLogin_type());
        }
        return this;
    }

    @Override
    public String toString() {
        return "UserContext{" +
                "id=" + id +
                ", email='" + email + '\'' +
                ", role=" + role +
                ", verified=" + verified_user_status +
                '}';
    }

    // --- Getters and Setters ---
    public LOGIN_TYPE getLogin_type() {
        return login_type;
    }

    public void setLogin_type(LOGIN_TYPE login_type) {
        this.login_type = login_type;
    }

    public String getPassword(){
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getLast_login() {
        return last_login;
    }

    public void setLast_login(String last_login) {
        this.last_login = last_login;
    }

    public Boolean getVerified_user_status() {
        return verified_user_status;
    }

    public void setVerified_user_status(Boolean verified_user_status) {
        this.verified_user_status = verified_user_status;
    }

}
