package webchat.libmanagementproject.auth;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;
import webchat.libmanagementproject.entities.UserContext;
import webchat.libmanagementproject.enums.LOGIN_TYPE;
import webchat.libmanagementproject.enums.RESULT_TYPE;
import webchat.libmanagementproject.store.sql.UserDataAcessService;
import webchat.libmanagementproject.store.sql.UserDataModService;
import webchat.libmanagementproject.store.sql.update_view.UserDataPreload;

import java.time.LocalDate;

@Service
@SessionScope(proxyMode = ScopedProxyMode.TARGET_CLASS)
public class AuthResultHandle {

    private UserDataAcessService userDataAcessService;

    @Autowired
    private UserDataModService userDataModService;

    @Autowired
    public UserDataPreload userDataPreload;

    private LOGIN_TYPE loginType;

    private RESULT_TYPE resultType;

    //---------------------------------------------------------------------------------

    public AuthResultHandle copyData(UserDataAcessService userDataAcessService, LOGIN_TYPE loginType) {
        this.userDataAcessService = userDataAcessService;
        this.loginType = loginType;
        return this;
    }

    //---------------------------------------------------------------------------------

     /**
     * Returns an ENUM_TYPE that shows the results of the Auth attempt from user
     **/
    public void ReturnAuthResultUsernamePassword (String username, String password) {
        if(userDataAcessService.isUsernameExist(username)) {
            if(userDataAcessService.getUserWithUsername(username).getPassword().equals(password)) {
                this.resultType = RESULT_TYPE.SUCCESS_LOGIN_USERNAME_PASSWORD;
                userDataPreload.preloadContext(userDataAcessService.getUserWithUsername(username).getId());
            }
            else{
                this.resultType = RESULT_TYPE.USER_EXISTS_WRONG_PASSWORD;
            }
        }
        else{
            this.resultType = RESULT_TYPE.USER_NOT_EXISTS;
        }
    }

    public void ReturnAuthResultNewUserWithPassword (String username, String password) {
        UserContext newUser = new UserContext();
        newUser.setUsername(username);
        newUser.setPassword(password);
        newUser.setLogin_type(LOGIN_TYPE.USERNAME_PASSWORD);
        newUser.setVerified_user_status(true);
        newUser.setLast_login(LocalDate.now().toString());
        newUser.setRole(UserContext.Role.USER);
        UserContext savedUser = userDataModService.createUser(newUser);
        userDataPreload.preloadContext(savedUser.getId());
        if(userDataAcessService.isUsernameExist(savedUser.getUsername())){
            this.resultType = RESULT_TYPE.SUCCESS_REGISTER_PASSWORD;
        }
        System.out.println(userDataAcessService.getUserWithUsername(username).toString());
    }

    public void ReturnAuthResultGoogle (GoogleIdToken.Payload payload) {
        if(!payload.isEmpty()){
            // User's email
            String email = payload.getEmail();
            // User's unique Google ID across all platforms
            String google_id = payload.getSubject();

            if(userDataAcessService.isEmailExist(email) && userDataAcessService.getUserWithEmail(email).getLogin_type() == LOGIN_TYPE.GOOGLE_ACCOUNT) {
                this.resultType = RESULT_TYPE.SUCCESS_LOGIN_GOOGLE;
                userDataPreload.preloadContext(userDataAcessService.getUserWithEmail(email).getId());
            }
            else if(userDataAcessService.isEmailExist(email) && userDataAcessService.getUserWithEmail(email).getLogin_type() == LOGIN_TYPE.USERNAME_PASSWORD){
                this.resultType = RESULT_TYPE.EMAIL_ALREADY_EXISTS;
            }
            else if(!userDataAcessService.isEmailExist(email)){
                this.resultType = RESULT_TYPE.SUCCESS_LOGIN_GOOGLE;
                userDataModService.createUser(new UserContext(LocalDate.now().toString(), email,
                        true, UserContext.Role.USER, LOGIN_TYPE.GOOGLE_ACCOUNT ));
                userDataPreload.preloadContext(userDataAcessService.getUserWithEmail(email).getId());
            }
        }
        else{
            this.resultType = RESULT_TYPE.ERROR;
        }
    }


    public LOGIN_TYPE GetLoginType() {
        return loginType;
    }
    public RESULT_TYPE GetResultType() {
        return resultType;
    }
}
