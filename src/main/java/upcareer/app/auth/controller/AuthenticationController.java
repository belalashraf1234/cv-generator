package upcareer.app.auth.controller;

import java.util.Date;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import upcareer.app.auth.model.AuthUser;
import upcareer.app.auth.repository.AuthUserRepository;
import upcareer.app.auth.request.AuthenticationRequest;
import upcareer.app.auth.request.RefreshTokenRequest;
import upcareer.app.auth.response.ErrorResponse;
import upcareer.app.auth.service.AuthenticationService;
import upcareer.app.auth.util.JwtUtil;
import upcareer.app.auth.util.UserInfoUtil;
import upcareer.app.model.User;

import upcareer.app.auth.request.ForgotPasswordRequest;
import upcareer.app.auth.request.ConfirmOtpRequest;
import upcareer.app.auth.service.OtpService;
import upcareer.app.service.UserService;

@RestController
@RequestMapping("/auth")
public class AuthenticationController extends UserInfoUtil {
	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired
	private JwtUtil jwtUtil;

	@Autowired
	private AuthUserRepository authUserRepository;

	@Autowired
	private AuthenticationService authenticationService;

	@Autowired
	private OtpService otpService;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Value("${admin.default.email}")
	private String adminEmail;	

	@Value("${admin.default.password}")
	private String adminPassword;
	@Autowired
	private UserService userService;

	@PostMapping("/loginAsGuest")
	public ResponseEntity<?> loginAsGuest() {
		AuthUser authUser = authenticationService.createGuestUser();
		final String accessToken = jwtUtil.generateAccessToken(authUser.getEmail(), "GUEST");
		final String refreshToken = jwtUtil.generateRefreshToken(authUser.getEmail());
		authUser.setRefreshToken(refreshToken);

		authUser = authUserRepository.save(authUser);
		User user = authenticationService.updateSuperUser(authUser);

		return ResponseEntity
				.ok(Map.of("accessToken", accessToken, "refreshToken", refreshToken, "userId", user.getUserId()));
	}

	@PostMapping("/loginWithGoogle")
	public ResponseEntity<?> login(@RequestBody AuthenticationRequest authenticationRequest)  {
		AuthUser user = authUserRepository.findByEmail(authenticationRequest.getEmail()).orElse(null);
		if (user == null) {
			return handleGoogleAuthentication(authenticationRequest);
		} else {
			if (!user.getRole().equals("GOOGLE")) {
				return ResponseEntity.badRequest().body("Email already exists with different authentication method");
			}
			return handleEmailAuthentication(authenticationRequest, user);
		}
	}

	private ResponseEntity<?> handleGoogleAuthentication(AuthenticationRequest authenticationRequest) {
		if (authenticationService.verifyEmail(authenticationRequest.getEmail(),
				authenticationRequest.getAccessToken())) {
			AuthUser user = authenticationService.createGoogleUser(authenticationRequest);
			String accessToken = jwtUtil.generateAccessToken(user.getEmail(), "GOOGLE");
			return generateAndSaveTokens(user, accessToken);
		} else {
			return ResponseEntity.ok("Email not verified");
		}
	}

	private ResponseEntity<?> handleEmailAuthentication(AuthenticationRequest authenticationRequest, AuthUser user) {
		try {
			String accessToken = jwtUtil.generateAccessToken(user);
			return generateAndSaveTokens(user, accessToken);
		} catch (BadCredentialsException e) {
			return ResponseEntity.ok("Invalid password");
		}
	}

	private ResponseEntity<?> generateAndSaveTokens(AuthUser authUser, String accessToken) {
		String refreshToken = jwtUtil.generateRefreshToken(authUser.getEmail());
		authUser.setRefreshToken(refreshToken);

		User user = authenticationService.updateSuperUser(authUser);

		return ResponseEntity.ok(Map.of("accessToken", accessToken, "refreshToken", refreshToken, "userId",
			user.getUserId(), "role", authUser.getRole(), "name", authUser.getName()));
	}

	@PostMapping("/loginAsUser")
	public ResponseEntity<?> loginAsUser(@RequestBody AuthenticationRequest authenticationRequest) {
		AuthUser user = authUserRepository
				.findByEmail(authenticationRequest.getEmail()).orElse(null);
		if (user != null) {
			if (authenticationRequest.getEmail().equals(adminEmail)
					&& authenticationRequest.getSub().equals(adminPassword)) {
				String accessToken = jwtUtil.generateAccessToken(user);
				return generateAndSaveTokens(user, accessToken);
			}

			if (!passwordEncoder.matches(authenticationRequest.getSub(), user.getSub())) {
				return ResponseEntity.ok("Invalid email or password");
			}
			authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authenticationRequest.getEmail(),
					authenticationRequest.getSub()));
			String accessToken = jwtUtil.generateAccessToken(user);
			return generateAndSaveTokens(user, accessToken);
		} else {
			return ResponseEntity.ok("Invalid email or password");
		}
	}

	@PostMapping("/loginWithLinkedIn")
	public ResponseEntity<?> getLinkedInAccessToken(@RequestBody String authCode) {
		try {
			String token = authenticationService.getLinkedInAccessToken(authCode);
			if (token == null) {
				return ResponseEntity.ok("Invalid authentication with linkedin email or password");
			}
			AuthUser user = authenticationService.getLinkedInProfileAndEmail(token);

			AuthUser userExist = authUserRepository.findByEmailAndRole(user.getEmail(), user.getRole()).orElse(null);
			if (userExist == null) {
				user = authUserRepository.save(user);
			} else {
				user = userExist;
			}

			return generateAndSaveTokens(user, jwtUtil.generateAccessToken(user));
		} catch (Exception e) {
			return ResponseEntity.ok("Invalid authentication with linkedin email or password");
		}
	}

	@PostMapping("/createUser")
	public ResponseEntity<?> createUser(@RequestBody AuthenticationRequest authenticationRequest) {
		AuthUser authUser = authUserRepository.findByEmail(authenticationRequest.getEmail()).orElse(null);
		if (authUser != null) {
			return ResponseEntity.ok("Email already exists");
		} else {
			authUser = authenticationService.createUser(authenticationRequest);
			final String accessToken = jwtUtil.generateAccessToken(authUser.getEmail(), "USER");
			final String refreshToken = jwtUtil.generateRefreshToken(authUser.getEmail());
			authUser.setRefreshToken(refreshToken);

			authUser = authUserRepository.save(authUser);
			User user = authenticationService.updateSuperUser(authUser);

			return ResponseEntity.ok(Map.of("accessToken", accessToken, "refreshToken", refreshToken, "userId",
				user.getUserId(), "role", authUser.getRole()));
		}
	}

	@PostMapping("/refresh-token")
	public ResponseEntity<?> refreshToken(@RequestBody RefreshTokenRequest refreshTokenRequest) {
		AuthUser authUser = authUserRepository.findByRefreshToken(refreshTokenRequest.getRefreshToken()).orElse(null);

		try {
			if (authUser != null && jwtUtil.extractExpiration(refreshTokenRequest.getRefreshToken()).after(new Date())) {
				String newAccessToken = jwtUtil.generateAccessToken(authUser.getEmail(), authUser.getRole());
				authenticationService.updateSuperUser(authUser);

				return ResponseEntity.ok(Map.of("accessToken", newAccessToken));
			} else {
				return ResponseEntity.ok("Invalid refresh token");
			}
		} catch (Exception e) {
			return ResponseEntity.ok("Invalid refresh token");
		}

	}

	@PostMapping("/logoutUser")
	public ResponseEntity<?> logout(@RequestBody RefreshTokenRequest refreshTokenRequest) {
		AuthUser authUser = authUserRepository.findByRefreshToken(refreshTokenRequest.getRefreshToken()).orElse(null);
		if (authUser != null) {
			authUser.setRefreshToken(null);
			authUserRepository.save(authUser);
			authenticationService.updateSuperUser(authUser);

			return ResponseEntity.ok("User logged out successfully");
		} else {
			return ResponseEntity.ok("Invalid refresh token");
		}
	}

	@PostMapping("/reset-password")
	public ResponseEntity<?> resetPassword(@RequestBody AuthenticationRequest authenticationRequest) {
		AuthUser authUser = authUserRepository.findByEmail(authenticationRequest.getEmail()).orElse(null);
		if (authUser != null) {
			authUser = authenticationService.resetPassword(authUser, authenticationRequest);
			String accessToken = jwtUtil.generateAccessToken(authUser);
			return generateAndSaveTokens(authUser, accessToken);
		} else {
			return ResponseEntity.ok("Invalid email");
		}
	}

	@PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequest request) {
		try {
			otpService.generateAndSendOtp(request.getEmail());
			return ResponseEntity.ok().build();
		} catch (Exception e) {
			System.out.println("Error sending OTP: " + e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to send OTP");
		}
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> confirmOtp(@RequestBody ConfirmOtpRequest request) {
        boolean valid = otpService.validateOtp(request.getEmail(), request.getOtp());
        if (valid) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid OTP");
        }
    }
	@GetMapping("/getAdminId")
	public ResponseEntity<?> getAdminId(){
		try {
			// Log the request to help with debugging
			System.out.println("Received request for admin ID");

			// Use the admin email from @Value injection
			System.out.println("Admin email from config: " + adminEmail);

			User user = userService.findUserByName();
			if (user == null) {
				System.out.println("Admin user not found in database");
				return ResponseEntity.status(HttpStatus.NOT_FOUND)
						.body(new ErrorResponse("Admin user not found in database. Check if user with email '" + adminEmail + "' exists."));
			}

			if (user.getAuthUser() == null) {
				System.out.println("Admin user found but AuthUser is null");
				return ResponseEntity.status(HttpStatus.NOT_FOUND)
						.body(new ErrorResponse("Admin user found but AuthUser is null"));
			}

			UUID adminId = user.getAuthUser().getAuthUserId();
			System.out.println("Admin ID retrieved successfully: " + adminId);
			return ResponseEntity.ok(adminId);
		} catch (Exception e) {
			System.out.println("Error retrieving admin ID: " + e.getMessage());
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ErrorResponse("Error retrieving admin ID: " + e.getMessage()));
		}
	}
}
