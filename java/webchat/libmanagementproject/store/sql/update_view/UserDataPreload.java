package webchat.libmanagementproject.store.sql.update_view;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import webchat.libmanagementproject.entities.UserContext;
import webchat.libmanagementproject.store.sql.UserDataAcessService;
import webchat.libmanagementproject.store.sql.UserDataModService;

import java.util.UUID;

@Service
public class UserDataPreload {

    @Autowired
    private UserContext userContext;

    @Autowired
    private UserDataAcessService userDataAcessService;

    @Autowired
    private UserDataModService userDataModService;

    public UserDataPreload(){};

    /**
     * Updates the session-specific bean UserContext with user data from SQL db after successful login
     *
     * @param user_id
     */
    public void preloadContext(UUID user_id){
        if(userDataAcessService.getUserWithId(user_id) != null){
            updateSessionContext(userDataAcessService.getUserWithId(user_id));
        }
    };


    /**
     * Function reserved for updating UserContext row entity inside SQL db.
     * Updates already-existing user with matching UUID (Checked if .getId() != null to proceed)
     * @param user
     * @return
     */
    public UserContext updateContextDB(UserContext user) {
        return updateSessionContext(userDataModService.updateUser(user));
    }

    /**
     *  ONLY CALLS from another function : WHERE users update their information : TRIGGERS after that
      */
    private UserContext updateSessionContext(UserContext user) {
        return userContext.copyData(user);
    }
}
