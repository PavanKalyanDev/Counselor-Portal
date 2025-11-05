// src/main/java/com/example/security/JwtUtil.java
package com.example.demo.Security;

/*//src/main/java/com/example/security/JwtUtil.java
package com.example.security;
*/
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JwtUtil {

 @Value("${jwt.secret}")
 private String secret;

 @Value("${jwt.expiration}")
 private long expiration;

 // Generate token using email
 public String generateToken(UserDetails userDetails) {
     return Jwts.builder()
             .setSubject(userDetails.getUsername()) // email
             .setIssuedAt(new Date())
             .setExpiration(new Date(System.currentTimeMillis() + expiration))
             .signWith(Keys.hmacShaKeyFor(secret.getBytes()))
             .compact();
 }

 // Extract email
 public String extractEmail(String token) {
     return extractClaim(token, Claims::getSubject);
 }

 // Validate token
 public boolean validateToken(String token, UserDetails userDetails) {
     final String email = extractEmail(token);
     return (email.equals(userDetails.getUsername()) && !isTokenExpired(token));
 }

 private boolean isTokenExpired(String token) {
     return extractExpiration(token).before(new Date());
 }

 private Date extractExpiration(String token) {
     return extractClaim(token, Claims::getExpiration);
 }

 private <T> T extractClaim(String token, java.util.function.Function<Claims, T> claimsResolver) {
     final Claims claims = extractAllClaims(token);
     return claimsResolver.apply(claims);
 }

 // FIXED: Use .parser() NOT .parserBuilder()
 private Claims extractAllClaims(String token) {
     return Jwts.parser()
             .setSigningKey(Keys.hmacShaKeyFor(secret.getBytes()))
             .build()
             .parseClaimsJws(token)
             .getBody();
 }
}