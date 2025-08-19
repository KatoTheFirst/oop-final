package webchat.libmanagementproject.auth;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import webchat.libmanagementproject.enums.LOGIN_TYPE;
import webchat.libmanagementproject.store.sql.UserDataAcessService;

import java.io.IOException;
import java.security.GeneralSecurityException;

@Component
public class UserAuth {

    @Autowired
    private AuthResultHandle result;

    @Autowired
    private UserDataAcessService userDataAcessService;

    @Autowired
    private final GoogleOAuthService googleOAuthService;

    public UserAuth (UserDataAcessService userDataAcessService, GoogleOAuthService googleOAuthService) {
        this.userDataAcessService = userDataAcessService;
        this.googleOAuthService = googleOAuthService;
    }


     /**Annotate @Async methods for executing auth process in another thread from user-specific thread context
     * //@param username
     * //@param password
     * //@return
     * //@throws AuthExceptionHandling
      * */

     public AuthResultHandle register_auth(String username,  String password) throws AuthExceptionHandling{
         result.copyData(userDataAcessService, LOGIN_TYPE.USERNAME_PASSWORD);
         result.ReturnAuthResultNewUserWithPassword(username, password);
         return result;
     }

    public AuthResultHandle password_auth(String username, String password)  throws AuthExceptionHandling{
        result.copyData(userDataAcessService, LOGIN_TYPE.USERNAME_PASSWORD);
        result.ReturnAuthResultUsernamePassword(username, password);
        return result;
    }


    public AuthResultHandle google_auth(String credentials) throws AuthExceptionHandling, GeneralSecurityException, IOException {
        GoogleIdToken.Payload payload = googleOAuthService.verify(credentials);
        result.copyData(userDataAcessService, LOGIN_TYPE.GOOGLE_ACCOUNT);
        result.ReturnAuthResultGoogle(payload);
        return result;
    }
}
