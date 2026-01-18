package com.jhra.library.security.Services;

import java.security.Key;
import java.util.Base64;
import java.util.Date;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;

@Service
public class JwtService {

	private Key key;

	@Value("${jwt.base64-secret}")
	private String base64Secret;

	@Value("${jwt.expiration-ms:3600000}")
	private long jwtExpirationMs;

	@PostConstruct
	public void init() {
		if (base64Secret == null || base64Secret.isBlank()) {
			this.key = Keys.secretKeyFor(SignatureAlgorithm.HS256);
		} else {
			byte[] secretBytes = Base64.getDecoder().decode(base64Secret);
			this.key = Keys.hmacShaKeyFor(secretBytes);
		}
	}

	public String generateToken(String email, Set<String> roles) {

		Date now = new Date();
		Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

		return Jwts.builder()
				.setSubject(email)
				.claim("Roles", roles)
				.setIssuedAt(now)
				.setExpiration(expiryDate)
				.signWith(key, SignatureAlgorithm.HS256)
				.compact();
	}

	public boolean validateToken(String token, String userEmail) {
		try {
			String sub = getEmailFromToken(token);
			return (sub.equals(userEmail) && !isExpired(token));
		} catch (JwtException | IllegalArgumentException e) {
			return false;
		}
	}

	public String getEmailFromToken(String token) {
		return Jwts.parserBuilder()
				.setSigningKey(key)
				.build()
				.parseClaimsJws(token)
				.getBody()
				.getSubject();
	}

	public Date getExpirationDateFromToken(String token) {
		return Jwts.parserBuilder()
				.setSigningKey(key)
				.build()
				.parseClaimsJws(token)
				.getBody()
				.getExpiration();
	}

	private boolean isExpired(String token) {
		return getExpirationDateFromToken(token).before(new Date());
	}

}