//package in.binaryBrains.AuthService.controller;
//
//import in.binaryBrains.AuthService.model.User;
//import in.binaryBrains.AuthService.service.UserService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.core.userdetails.UserDetailsService;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RestController;
//
//@RestController
//
//public class UseController {
//
//    @Autowired
//     UserService userService;
//
//    @PostMapping("/create-user")
//    ResponseEntity<?> register(@RequestBody User user){
//        return ResponseEntity.ok(userService .register(user));
//    }
//}
package in.binaryBrains.AuthService.controller;

import in.binaryBrains.AuthService.model.User;
import in.binaryBrains.AuthService.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {

    @Autowired
    UserService userService;

//    @Autowired
    UserDetails userDetails;

    @PostMapping("/register")
    ResponseEntity<?> register(@RequestBody User user){
        return ResponseEntity.ok(userService.register(user));
    }



    @PostMapping("/login")
    ResponseEntity<?> login(@RequestBody User user){
        return ResponseEntity.ok(userService.login(user));
    }
}