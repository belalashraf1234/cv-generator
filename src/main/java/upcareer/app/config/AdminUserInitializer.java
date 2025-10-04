package upcareer.app.config;

import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;


import upcareer.app.auth.model.AuthUser;
import upcareer.app.auth.repository.AuthUserRepository;
import upcareer.app.model.User;
import upcareer.app.payment.model.PaymentUser;
import upcareer.app.repository.UserRepository;

@Component
public class AdminUserInitializer implements CommandLineRunner {

    @Autowired
    private AuthUserRepository authUserRepository;
    @Autowired
    private UserRepository userRepository;

    @Value("${admin.default.email}")
    private String defaultEmail;

    @Value("${admin.default.password}")
    private String defaultPassword;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
      

        if (!authUserRepository.existsByEmail(defaultEmail)) {
            PaymentUser paymentUser = new PaymentUser();
            paymentUser.setPayments(new ArrayList<>());
            AuthUser admin = new AuthUser();
            admin.setEmail(defaultEmail);
            admin.setPassword(defaultPassword);
            admin.setSub(passwordEncoder.encode(defaultPassword));
            admin.setRole("ADMIN");
            admin.setName("GenAI");
            User user = new User(admin, paymentUser);
            userRepository.save(user);

            System.out.println("Admin user created.");
        } else {
            System.out.println("Admin user already exists.");
        }
    }
}