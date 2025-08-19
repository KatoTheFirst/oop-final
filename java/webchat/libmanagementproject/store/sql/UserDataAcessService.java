package webchat.libmanagementproject.store.sql;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import webchat.libmanagementproject.entities.UserContext;

import java.util.Optional;
import java.util.UUID;

@Service
public class UserDataAcessService {

    private final UserDataRepository userDataRepository;

    public UserDataAcessService(UserDataRepository userDataRepository) {
        this.userDataRepository = userDataRepository;
    }

    //----------------------------------------------------------------------------------------------

    public boolean isUsernameExist(String username) {
        return userDataRepository.existsByUsername(username);
    }


    public boolean isIdExist(UUID id){
        return userDataRepository.existsById(id);
    }

    public long getUserCount(){
        return userDataRepository.count();
    }

    public boolean isEmailExist(String email) {return userDataRepository.existsByEmail(email);}

    public UserContext getUserWithEmail(String email) {return userDataRepository.getUserContextByEmail(email);}

    public UserContext getUserWithUsername(String username) {return userDataRepository.getUserContextByUsername(username);}

    public UserContext getUserWithId(UUID id) {return userDataRepository.getUserContextById(id);}

    //----------------------------------------------------------------------------------------------
    public void flush(){
        userDataRepository.flush();
    }

    public UserContext findByEmail(String query) {
        return userDataRepository.getUserContextByEmail(query);
    }


    //----------------------------------------------------------------------------------------------




}
