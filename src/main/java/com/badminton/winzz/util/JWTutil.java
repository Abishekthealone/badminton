package com.badminton.winzz.util;



import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;

@Component
public class JWTutil {

    private final String SECRET_KEY="my-super-secret-key-my-super-secret-key-12345";

    @Value("${jwt.accessTokenExpirationMs}")
    private Long accessTokenExpirationMs;

    private final SecretKey key =
            Keys.hmacShaKeyFor(SECRET_KEY.getBytes());

    public String generateJwt(String username){

        Date now = new Date();

        Date expiration = new Date(
                now.getTime() + accessTokenExpirationMs
        );


       return Jwts.builder()
                .subject(username)
                .issuedAt(new Date())
                .expiration(expiration)
        .signWith(key).compact();
    }

    public String extractUsername(String token){

        return extractClaims(token).getSubject();
    }

    public Claims extractClaims(String token){
        return Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token).getPayload();
    }

    public boolean validateToken(String token, UserDetails userDetails, String username) {
        boolean sameUser = username.equals(userDetails.getUsername());
        System.out.println("sameUser=" + userDetails.getUsername()
                + "username "+username
                + " | tokenUser=" + username
                + " | detailsUser=" + userDetails.getUsername());
        try {
            boolean expired = isExpiredToken(token);
            System.out.println("expired=" + expired);
            return sameUser && !expired;
        } catch (JwtException e) {
            System.out.println("JwtException: " + e);   // now the failure is visible
            return false;
        }
    }

    private boolean isExpiredToken(String token) {

            return extractClaims(token).getExpiration().before(new Date());
    }
}
