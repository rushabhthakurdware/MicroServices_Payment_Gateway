package in.binaryBrains.AuthService.service;

import in.binaryBrains.AuthService.model.User;
import in.binaryBrains.AuthService.repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserService {
    @Autowired
    UserRepo userRepo;

    @Autowired
    JWTService jwtService;

    @Autowired
    AuthenticationManager authenticationManager ;

    public User register(User user){
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

        user.setPassword(encoder.encode(user.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        return userRepo.save(user);
    }

    public String login(User user){
       Authentication auth = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(user.getName() , user.getPassword()));

       if(auth.isAuthenticated()){
           return jwtService.generateToken(user.getName());
       }else{
           return "try again";
       }
    }



//    public User register(User user){
////        user.setPassword((user.getPassword()));
//        return userRepo.save(user);
////        return user;
//    }

}
