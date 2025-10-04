package upcareer.app.auth.service;

import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import upcareer.app.auth.model.AuthUser;
import upcareer.app.auth.repository.AuthUserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

@Service
public class OtpService {
    @Value("${spring.mail.username}")
    private String senderEmail;

    @Value("${mail.redirect.uri}")
    private String redirectUri;

    private final JavaMailSender mailSender;
    private final Map<String, OtpEntry> otpStorage = new ConcurrentHashMap<>();

    private static final long OTP_EXPIRATION_MILLIS = 10 * 60 * 1000; // 10 minutes

    @Autowired
    private AuthUserRepository authUserRepository;

    public OtpService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void generateAndSendOtp(String email) {
        String otp = String.valueOf(new Random().nextInt(899999) + 100000);
        otpStorage.put(email, new OtpEntry(otp, System.currentTimeMillis()));
        sendOtpEmail(email, otp);
    }

    public boolean validateOtp(String email, String otp) {
        OtpEntry entry = otpStorage.get(email);
        if (entry == null) return false;
        if (System.currentTimeMillis() - entry.timestamp > OTP_EXPIRATION_MILLIS) {
            otpStorage.remove(email);
            return false;
        }

        Boolean isValid = entry.otp.equals(otp);
        if (isValid) {
            otpStorage.remove(email);
            Optional<AuthUser> authUser = authUserRepository.findByEmail(email);
            if (authUser.isPresent()) {
                AuthUser user = authUser.get();
                user.setOtpVerified(true);
                authUserRepository.save(user);
            }
        }

        return isValid;
    }

    private void sendOtpEmail(String email, String otp) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Your OTP Code");
        message.setText("Your OTP is: " + otp + "\n\nClick here to verify: " + redirectUri + "/verify-otp?email=" + email + "&otp=" + otp + "\n\n" +
                "This OTP is valid for 10 minutes.");
        message.setFrom(senderEmail);
        mailSender.send(message);
    }

    private static class OtpEntry {
        final String otp;
        final long timestamp;

        OtpEntry(String otp, long timestamp) {
            this.otp = otp;
            this.timestamp = timestamp;
        }
    }
}
