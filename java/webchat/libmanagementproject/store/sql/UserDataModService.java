package webchat.libmanagementproject.store.sql;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import webchat.libmanagementproject.entities.UserContext;
import webchat.libmanagementproject.entities.UserProfileUpdateRequest;
import webchat.libmanagementproject.enums.LOGIN_TYPE;

import java.util.Optional;
import java.util.UUID;

@Service
public class UserDataModService {

    @Autowired
    private final UserDataRepository userDataRepository;

    public UserDataModService(UserDataRepository userDataRepository) {
        this.userDataRepository = userDataRepository;
    }

    //------------------------------------------------------------------------------------

    @Transactional
    public UserContext createUser(UserContext userContext) {
        return userDataRepository.save(userContext);
    }

    public UserContext updateUser(UserContext userContext) {
        if(userContext.getId() != null){
            return userDataRepository.save(userContext);
        }
        return null;
    }

    public boolean deleteUser(UserContext userContext) {
        userDataRepository.delete(userContext);
        UUID id = userContext.getId();
        return userDataRepository.existsById(id);
    }

    public void updateUserProfile(UserProfileUpdateRequest request) {
        Optional<UserContext> optionalUser = userDataRepository.findById(request.getId());
        if (optionalUser.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        UserContext user = optionalUser.get();
        boolean changed = false;

        switch (user.getLogin_type()) {
            case LOGIN_TYPE.USERNAME_PASSWORD:
                // Username update (with uniqueness check)
                if (request.getUsername() != null && !request.getUsername().equals(user.getUsername())) {
                    if (userDataRepository.existsByUsername(request.getUsername())) {
                        throw new RuntimeException("Username already exists: " + request.getUsername());
                    }
                    user.setUsername(request.getUsername());
                    changed = true;
                }

                // Password update
                if (request.getPassword() != null && !request.getPassword().equals(user.getPassword())) {
                    // ⚠️ Use a password encoder in real-world applications!
                    user.setPassword(request.getPassword());
                    changed = true;
                }

                // Email update
                if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
                    user.setEmail(request.getEmail());
                    changed = true;
                }
                break;

            case LOGIN_TYPE.GOOGLE_ACCOUNT:
                // Username update (with uniqueness check)
                if (request.getUsername() != null && !request.getUsername().equals(user.getUsername())) {
                    if (userDataRepository.existsByUsername(request.getUsername())) {
                        throw new RuntimeException("Username already exists: " + request.getUsername());
                    }
                    user.setUsername(request.getUsername());
                    changed = true;
                }

                // Disallowed fields
                if (request.getPassword() != null) {
                    System.out.println("Password cannot be changed for GOOGLE_ACCOUNT accounts");
                }
                if (request.getEmail() != null) {
                    System.out.println("Email cannot be changed for GOOGLE_ACCOUNT accounts");
                }
                break;

            default:
                throw new RuntimeException("Unsupported login type: " + user.getLogin_type());
        }

        if (changed) {
            userDataRepository.save(user);
        } else {
            System.out.println("No allowed changes detected for user: " + user.getId());
        }
    }


}
