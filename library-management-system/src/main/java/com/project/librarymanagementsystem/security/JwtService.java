package com.project.librarymanagementsystem.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    // Obtiene la clave secreta desde application.properties
    @Value("${jwt.secret}")
    private String secret;

    // Obtiene el tiempo de expiración desde application.properties
    @Value("${jwt.expiration}")
    private long expiration;

    // Convierte la clave Base64 en una SecretKey que JJWT puede utilizar.
    private SecretKey getSigningKey() {

        // Decodifica la cadena Base64.
        byte[] keyBytes = Decoders.BASE64.decode(secret);

        // Convierte los bytes en una clave para HMAC.
        return Keys.hmacShaKeyFor(keyBytes);
    }
    
    public String generateToken(UserDetails userDetails) {

        return Jwts.builder()
                .subject(userDetails.getUsername())
                .issuedAt(new Date())
                .expiration(
                    new Date(System.currentTimeMillis() + expiration)
                )
                .signWith(getSigningKey())
                .compact();
    }
    
    public String extractUsername(String token) {

        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }
}
