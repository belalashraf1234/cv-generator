package upcareer.app.auth.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Map;
import java.util.Random;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import upcareer.app.auth.model.AuthUser;
import upcareer.app.auth.repository.AuthUserRepository;
import upcareer.app.auth.request.AuthenticationRequest;
import upcareer.app.model.User;
import upcareer.app.payment.model.PaymentUser;
import upcareer.app.repository.UserRepository;

@Service
@Transactional
public class AuthenticationService {
    @Value("${oauth.domain}")
    private String oauthDomain;

    @Value("${linkedin.client-id}")
    private String linkedInClientId;

    @Value("${linkedin.client-secret}")
    private String linkedInClientSecret;

    @Value("${linkedin.redirect-uri}")
    private String linkedInRedirectUri;

    @Value("${linkedin.domain.access-token}")
    private String linkedInDomainAccessToken;

    @Value("${linkedin.domain.profile}")
    private String linkedInDomainProfile;

    @Autowired
    private AuthUserRepository authUserRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final Random RANDOM = new SecureRandom();
    private final String ALPHABET = "abcdefghijklmnopqrstuvwxyz";

    public AuthUser createGoogleUser(AuthenticationRequest authenticationRequest) {
        AuthUser user = new AuthUser();
        user.setEmail(authenticationRequest.getEmail());
        user.setSub(passwordEncoder.encode(authenticationRequest.getSub()));
        user.setName(authenticationRequest.getName());
        user.setPicture(authenticationRequest.getPicture());
        user.setCreationDate(LocalDateTime.now());
        user.setRole("GOOGLE");
        authUserRepository.save(user);
        return user;
    }

    public AuthUser createGuestUser() {
        AuthUser user = new AuthUser();
        String uniqueName = "Guest_" + System.currentTimeMillis() + "_" + new Random().nextInt(10000);
        user.setName(uniqueName);
        user.setEmail(this.generateRandomEmail());
        user.setSub(passwordEncoder.encode(this.generateRandomEmail()));
        user.setPicture("noimage");
        user.setCreationDate(LocalDateTime.now());
        user.setRole("GUEST");
        authUserRepository.save(user);
        return user;
    }

    public AuthUser createUser(AuthenticationRequest authenticationRequest) {
        AuthUser user = new AuthUser();
        user.setEmail(authenticationRequest.getEmail());
        user.setSub(passwordEncoder.encode(authenticationRequest.getSub()));
        user.setName(authenticationRequest.getName());
        user.setPicture(authenticationRequest.getPicture());
        user.setCreationDate(LocalDateTime.now());
        user.setPassword(authenticationRequest.getSub());
        user.setRole("USER");
        authUserRepository.save(user);
        return user;
    }

    public AuthUser createLinkedInUser(JSONObject user) {
        AuthUser linkedInUser = new AuthUser();
        linkedInUser.setEmail(user.optString("email"));
        linkedInUser.setSub(user.optString("sub"));
        linkedInUser.setPicture(user.optString("picture"));
        linkedInUser.setName(user.optString("name"));
        linkedInUser.setRefreshToken(user.optString("accessToken"));
        linkedInUser.setCreationDate(LocalDateTime.now());
        linkedInUser.setRole("LINKEDIN");
        authUserRepository.save(linkedInUser);

        return linkedInUser;
    }

    public AuthUser switchGuestToGoogle(AuthUser user, AuthenticationRequest authenticationRequest) {
        user.setEmail(authenticationRequest.getEmail());
        user.setSub(passwordEncoder.encode(authenticationRequest.getSub()));
        user.setName(authenticationRequest.getName());
        user.setPicture(authenticationRequest.getPicture());

        user.setRole("GOOGLE");
        authUserRepository.save(user);

        return user;
    }

    public User updateSuperUser(AuthUser authUser) {
        userRepository.findByAuthUser_AuthUserId(authUser.getAuthUserId()).ifPresentOrElse(
            user -> {
                user.setAuthUser(authUser);
                userRepository.save(user);
            },
            () -> {                
                User user = new User();
                user.setAuthUser(authUser);

                PaymentUser paymentUser = new PaymentUser();
                user.setPaymentUser(paymentUser);
                
                userRepository.save(user);
            }
        );
        return userRepository.findByAuthUser_AuthUserId(authUser.getAuthUserId()).orElse(null);
    }
    
    public AuthUser switchGuestToExsistGoogle(AuthUser guestUser, AuthUser googleUser,
            AuthenticationRequest authenticationRequest) {
        authUserRepository.save(googleUser);
        return googleUser;
    }

    public AuthUser resetPassword(AuthUser authUser, AuthenticationRequest authenticationRequest) {
        if (!authUser.isOtpVerified()) {
            throw new RuntimeException("OTP not verified");
        } else {
            authUser.setSub(passwordEncoder.encode(authenticationRequest.getSub()));
            authUser.setOtpVerified(false);
        }
        return authUserRepository.save(authUser);
    }

    public AuthUser getLinkedInProfileAndEmail(String token) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

            HttpEntity<String> entity = new HttpEntity<>(headers);
            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<String> profileResponse = restTemplate.exchange(linkedInDomainProfile, HttpMethod.GET,
                    entity, String.class);
            String profileData = profileResponse.getBody();

            JSONObject user = new JSONObject(profileData);
            AuthUser linkedInUser = new AuthUser();
            linkedInUser.setEmail(user.optString("email"));
            linkedInUser.setSub(user.optString("sub"));
            linkedInUser.setPicture(user.optString("picture"));
            linkedInUser.setName(user.optString("name"));
            linkedInUser.setCreationDate(LocalDateTime.now());
            linkedInUser.setRole("LINKEDIN");
            return linkedInUser;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private String extractJsonValue(String json, String key) {
        int start = json.indexOf(key) + key.length() + 3;
        int end = json.indexOf("\"", start);
        return json.substring(start, end);
    }

    public String getLinkedInAccessToken(String authCode) {
        try {
            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(linkedInDomainAccessToken);
            MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
            map.add("grant_type", "authorization_code");
            map.add("code", authCode);
            map.add("redirect_uri", linkedInRedirectUri);
            map.add("client_id", linkedInClientId);
            map.add("client_secret", linkedInClientSecret);

            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(map, headers);
            ResponseEntity<String> response = restTemplate.exchange(builder.toUriString(), HttpMethod.POST, entity,
                    String.class);

            String responseBody = response.getBody();
            String accessToken = extractJsonValue(responseBody, "access_token");
            return accessToken;

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error while exchanging authorization code for access token: " + e.getMessage());
        }
    }

    public boolean verifyEmail(String email, String accessToken) {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + accessToken);

        HttpEntity<String> entity = new HttpEntity<>("parameters", headers);

        @SuppressWarnings("rawtypes")
        ResponseEntity<Map> response = restTemplate.exchange(oauthDomain + "/v1/userinfo", HttpMethod.GET,
                entity, Map.class);

        @SuppressWarnings("unchecked")
        Map<String, Object> responseBody = response.getBody();

        if (responseBody != null && email.equals(responseBody.get("email"))) {
            return true;
        }
        return false;
    }

    private String generateRandomEmail() {
        StringBuilder randomString = new StringBuilder(10);

        for (int i = 0; i < 10; i++) {
            randomString.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }

        return randomString.toString() + "@genaiauth.com";
    }
}