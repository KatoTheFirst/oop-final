package webchat.libmanagementproject.auth;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import webchat.libmanagementproject.store.sql.UserDataAcessService;

@RestController
@RequestMapping("/api/auth")
public class UserAuthGet {

    @Autowired
    UserDataAcessService userDataAcessService;

    @GetMapping("/username-available")
    public boolean available(@RequestParam String username) {
        return !userDataAcessService.isUsernameExist(username);
    }

}
