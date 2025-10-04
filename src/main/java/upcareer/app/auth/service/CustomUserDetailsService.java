package upcareer.app.auth.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import upcareer.app.auth.model.AuthUser;
import upcareer.app.auth.repository.AuthUserRepository;

@Service
@Transactional
public class CustomUserDetailsService implements UserDetailsService {
        @Autowired
        private AuthUserRepository userRepository;

        @Override
        public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
                AuthUser user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new UsernameNotFoundException(
                                                "User not found with email: " + email));

                String role = "ROLE_" + user.getRole().toUpperCase();
                List<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority(role));

                return new org.springframework.security.core.userdetails.User(
                                user.getEmail(),
                                user.getSub(),
                                authorities);
        }

        public UserDetails loadUserByEmailAndRole(String email, String role) throws UsernameNotFoundException {
                AuthUser user = userRepository.findByEmailAndRole(email, role)
                                .orElseThrow(() -> new UsernameNotFoundException(
                                                "User not found with email: " + email + " and role: " + role));

                String springRole = "ROLE_" + role.toUpperCase();

                List<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority(springRole));

                return new org.springframework.security.core.userdetails.User(user.getEmail(), user.getSub(),
                                authorities);
        }
}
