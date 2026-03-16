package in.binaryBrains.AuthService.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import org.springframework.security.config.annotation.web.configurers.oauth2.server.resource.OAuth2ResourceServerConfigurer;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.filter.OncePerRequestFilter;

import java.util.Date;
import java.util.HashMap;

import java.security.Key;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;

@Service
public class JWTService  {

    String secretKey = "5367577859703373367639792S423F452848284D6251655468576D5A71347437";

    public String generateToken(String userName){
        HashMap<String,Object>claims = new HashMap<>();
        claims.put("hello", "world");
        claims.put("role", "user");
        String token = OAuth2ResourceServerConfigurer.JwtConfigurer.class.descriptorString();
        return Jwts.builder()
                .claims()
                .subject(userName)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis()+60*60*30))
                .and()
                .signWith(getKey())
                .compact();
    }
    private SecretKey getKey(){
        byte[]keyInBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyInBytes);
    }

    public String extractUserName(String token){
//        now extract claims(Jwts Parser)
        Claims claims = Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return claims.getSubject();
    }

    public Boolean extractExpireTime(String token){
//        now extract claims(Jwts Parser)
        Claims claims = Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return !claims.getExpiration().before(new Date());
    }

    public Boolean validateToken(String token, String userName, UserDetails userDetails){
        return userName.equals(userDetails.getUsername()) &&  extractExpireTime(token);
    }

}
