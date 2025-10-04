package upcareer.app.auth.util;

import org.springframework.beans.factory.annotation.Autowired;

import upcareer.app.auth.model.AuthUser;
import upcareer.app.auth.repository.AuthUserRepository;
import jakarta.servlet.http.HttpServletRequest;

public class UserInfoUtil {
	@Autowired
	JwtUtil jwtUtil;

	@Autowired
	AuthUserRepository userRepository;

	public AuthUser getUserFromHeader(HttpServletRequest request) {
		String authHeader = request.getHeader("Authorization");

		if (authHeader != null && authHeader.startsWith("Bearer ")) {
			String token = authHeader.substring(7);
			String userEmail = jwtUtil.extractEmail(token);
			return userRepository.findByEmail(userEmail).get();
		}
		return null;
	}
}
