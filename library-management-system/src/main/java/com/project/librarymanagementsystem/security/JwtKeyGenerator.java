package com.project.librarymanagementsystem.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Encoders;

import javax.crypto.SecretKey;

public class JwtKeyGenerator {

    public static void main(String[] args) {

        // Genera una clave segura adecuada para HS256.
        SecretKey key = Jwts.SIG.HS256.key().build();

        // Convierte la clave binaria a texto Base64 para poder guardarla.
        String secret = Encoders.BASE64.encode(key.getEncoded());

        System.out.println(secret);
    }
}