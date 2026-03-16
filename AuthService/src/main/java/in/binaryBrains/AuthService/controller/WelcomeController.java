package in.binaryBrains.AuthService.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WelcomeController {

    @GetMapping("/")
    public String show(HttpServletRequest request){
        String sid = request.getSession().getId();
        System.out.println("server is running on http://localhost:8081");
        return "hello this is 1st security project" + sid;
    }

    @GetMapping("/csrf")
    public CsrfToken createCsrf(HttpServletRequest request){
       CsrfToken csrf = (CsrfToken) request.getAttribute("_csrf");
       return csrf;
    }

    @PostMapping("/send")
    public String create(){
        return "create student";
    }
}
