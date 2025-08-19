package webchat.libmanagementproject.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import webchat.libmanagementproject.auth.*;
import webchat.libmanagementproject.enums.RESULT_TYPE;

import java.io.IOException;
import java.security.GeneralSecurityException;

@Controller
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    private AuthResultHandle result;

    @Autowired
    private final UserAuth userAuth;

    public AuthController(UserAuth userAuth) {
        this.userAuth = userAuth;
    }

    // GET redirect to pages
    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password, Model model) {
        try {
            result = userAuth.password_auth(username, password);
            if(result.GetResultType() == RESULT_TYPE.SUCCESS_LOGIN_USERNAME_PASSWORD){
                return "redirect:/user/reload";
            }
            else{
                model.addAttribute("content", "Wrong username or password");
                return "user_auth";
            }
        } catch (AuthExceptionHandling e) {
            return "user_auth";
        }
    }

    @GetMapping("/register")
    public String register(Model model, @RequestParam String username, @RequestParam String password) {
        try {
            result = userAuth.register_auth(username, password);
            if(result.GetResultType() == RESULT_TYPE.SUCCESS_REGISTER_PASSWORD){
                System.out.println("Successfully registered user");
                return "redirect:/user/reload";
            }
        } catch (AuthExceptionHandling e){
            return "user_auth";
        }
        return "user_auth";
    }

    @PostMapping("/google")
    public String googleLogin(Model model, @RequestParam("credential") String credential) {
        //Redirect to user's dashboard if google login successful
        try {
            result = userAuth.google_auth(credential);
            if(result.GetResultType() == RESULT_TYPE.SUCCESS_LOGIN_GOOGLE){
                return "redirect:/user/reload";
            }
            else{

            }
        } catch (AuthExceptionHandling | GeneralSecurityException | IOException e) {
            return "user_auth";
        }
        return "user_auth"; //Dummy return
    }

}
