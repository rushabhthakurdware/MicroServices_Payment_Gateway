package in.binaryBrains.AuthService.filter;

import in.binaryBrains.AuthService.model.CustomUserDetails;
import in.binaryBrains.AuthService.service.CustomUserDetailsService;
import in.binaryBrains.AuthService.service.JWTService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.context.ApplicationContext;

import java.io.IOException;
import java.net.http.HttpResponse;

@Component
public class JWTFilter extends OncePerRequestFilter {

@Autowired
    JWTService jwtService;


//@Autowired
UserDetails userDetails;


@Autowired
    ApplicationContext context;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String token = request.getHeader("Authorization");
        String Username=null;

        if(token != null && token.startsWith("Bearer"  )){
            token = token.substring(7).trim();
//            token.substring(7);
            Username = jwtService.extractUserName(token);

        }

        if(Username != null && SecurityContextHolder.getContext().getAuthentication() == null){

//            userDetails = new CustomUserDetailsService().loadUserByUsername(Username);
            userDetails = context.getBean(CustomUserDetailsService.class).loadUserByUsername(Username);
            if(jwtService.validateToken(token,Username,userDetails)){
                UsernamePasswordAuthenticationToken userPassToken = new UsernamePasswordAuthenticationToken(userDetails,null,userDetails.getAuthorities());
//            userPassToken.setAuthenticated(jwtService.validateToken(token,Username,userDetails));
                userPassToken.setDetails(new WebAuthenticationDetailsSource()
                        .buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(userPassToken);
            }


        }
        filterChain.doFilter(request, response);
    }
}

//eyJhbGciOiJIUzM4NCJ9.eyJzdWIiOiJzYXJ0aGFrayIsImlhdCI6MTc2NzM2OTg4NSwiZXhwIjoxNzY3MzY5OTkzfQ.z-RkXSMmdvTKCztXQLWJQhhDlyPnpQ9H9zgvmqg9D1lKiJVdqtw1gVYSrdVhG9zu