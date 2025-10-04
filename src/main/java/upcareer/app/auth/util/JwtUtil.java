package upcareer.app.auth.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import upcareer.app.auth.exception.OldTokenException;
import upcareer.app.auth.model.AuthUser;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@SuppressWarnings("deprecation")
@Component
public class JwtUtil {
	@Value("${jwt.secret}")
	private String secret;

	@Value("${jwt.access.token.expiration}")
	private long accessTokenExpiration;

	@Value("${jwt.refresh.token.expiration}")
	private long refreshTokenExpiration;

	public String generateAccessToken(String email, String role) {
		Map<String, Object> claims = new HashMap<>();
		claims.put("role", role);
		return Jwts.builder().setClaims(claims).setSubject(email).setIssuedAt(new Date(System.currentTimeMillis()))
				.setExpiration(new Date(System.currentTimeMillis() + accessTokenExpiration * 1000))
				.signWith(SignatureAlgorithm.HS256, secret).compact();

	}

	public String generateAccessToken(AuthUser user) {
		Map<String, Object> claims = new HashMap<>();
		claims.put("role", user.getRole());
		return Jwts.builder().setClaims(claims).setSubject(user.getEmail())
				.setIssuedAt(new Date(System.currentTimeMillis()))
				.setExpiration(new Date(System.currentTimeMillis() + accessTokenExpiration * 1000))
				.signWith(SignatureAlgorithm.HS256, secret).compact();
	}

	public String generateRefreshToken(String email) {
		Map<String, Object> claims = new HashMap<>();
		return Jwts.builder().setClaims(claims).setSubject(email).setIssuedAt(new Date(System.currentTimeMillis()))
				.setExpiration(new Date(System.currentTimeMillis() + refreshTokenExpiration * 1000))
				.signWith(SignatureAlgorithm.HS256, secret).compact();
	}

	public String extractRole(String token) throws OldTokenException {
		Claims claims = extractAllClaims(token);
		String role = claims.get("role", String.class);

		if (role == null) {
			throw new OldTokenException("Token does not contain a role or is an old token.");
		}

		return role;
	}

	public String extractEmail(String token) {
		return extractClaim(token, Claims::getSubject);
	}

	public Date extractExpiration(String token) {
		return extractClaim(token, Claims::getExpiration);
	}

	public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
		final Claims claims = extractAllClaims(token);
		return claimsResolver.apply(claims);
	}

	private Claims extractAllClaims(String token) {
		return Jwts.parser().setSigningKey(secret).parseClaimsJws(token).getBody();
	}

	public Boolean isTokenExpired(String token) {
		return extractExpiration(token).before(new Date());
	}

	public Boolean validateToken(String token) {
		try {
			Jwts.parser().setSigningKey(secret).parseClaimsJws(token);
			return true;
		} catch (Exception e) {
			return false;
		}
	}
}
