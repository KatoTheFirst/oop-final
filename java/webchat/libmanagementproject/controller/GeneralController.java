package webchat.libmanagementproject.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class GeneralController {

    @GetMapping("/")
    public String auth() {
        return "user_auth";
    }

    @GetMapping("/admin")
    public String admin() {
        return "redirect:admin/reload-browse";
    }
}
