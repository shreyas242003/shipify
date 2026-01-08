package com.logistics.shipmentservice.auth.config;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.Date;
import java.security.Key;

@Component
public class JwtUtils {
    @Value("${jwt.secret}")
    private String jwtsecret;
    @Value("${jwt.expiration}")
    private long jwtExpirations;
    //Key is the interface it is basically a container to hold the keys
    //Keys is used to create and validate the key it gives weakkey exception

    private Key getSigningKey(){
        //create HMAC compatible key using the the byte array here it jwtsecret
        return Keys.hmacShaKeyFor(jwtsecret.getBytes());
    }
    public String generateToken(String username){
        //Jwts is used for builder,parsing and validation
        //signWith get the signing key and second parameter tells the algorithm
        //and we get the signature which is part of jwt(Header,payload,signature)
        //.compact() finalizes the JWT and returns it as String HEADER.PAYLOAD.SIGNATURE all are encoded

        String token= Jwts.builder().setSubject(username).setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis()+jwtExpirations))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
        return token;
    }
    public String getUsernameFromToken(String token){
        return Jwts.parserBuilder().setSigningKey(getSigningKey())
                .build()
                //Splits the JWT into header.payload.signature.
                //Decodes the header and payload from Base64URL.
                //HMAC_SHA256(signingKey, headerEncoded + "." + payloadEncoded) == signatureEncoded
                .parseClaimsJws(token)
                .getBody()
                .getSubject();

    }
    public Boolean validateToken(String token){
        try{
            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build().parseClaimsJws(token);
            return true;
        }catch(JwtException|IllegalArgumentException e){
            return false;
        }
    }
    //signWith : Header+Payload-->Signature
    //compact : Header+Payload+Signature

}
