package com.example.jobportal.config;

import com.example.jobportal.model.AuthProvider;
import com.example.jobportal.model.Role;
import com.example.jobportal.model.User;
import com.example.jobportal.repository.UserRepository;
import com.example.jobportal.security.JwtUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    @Value("${app.frontend.url:http://localhost:8081}")
    private String frontendUrl;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        Map<String, Object> attributes = oAuth2User.getAttributes();

        // Determine provider from the request URI
        String requestUri = request.getRequestURI();
        AuthProvider provider = requestUri.contains("google") ? AuthProvider.GOOGLE : AuthProvider.LINKEDIN;

        String email;
        String firstName;
        String lastName;

        if (provider == AuthProvider.GOOGLE) {
            email = (String) attributes.get("email");
            firstName = (String) attributes.get("given_name");
            lastName = (String) attributes.get("family_name");
        } else {
            // LinkedIn
            email = (String) attributes.get("email");
            firstName = (String) attributes.get("given_name");
            lastName = (String) attributes.get("family_name");
            if (firstName == null) firstName = (String) attributes.get("localizedFirstName");
            if (lastName == null) lastName = (String) attributes.get("localizedLastName");
        }

        if (email == null) {
            // Fallback
            email = (String) attributes.get("email");
        }

        if (firstName == null) firstName = "User";
        if (lastName == null) lastName = "";

        // Find or create user
        Optional<User> existingUser = userRepository.findByEmail(email);
        User user;

        if (existingUser.isPresent()) {
            user = existingUser.get();
            // Update auth provider if needed
            if (user.getAuthProvider() == null || user.getAuthProvider() == AuthProvider.LOCAL) {
                user.setAuthProvider(provider);
            }
            // OAuth users are always verified
            if (!Boolean.TRUE.equals(user.getEmailVerified())) {
                user.setEmailVerified(true);
                user.setVerificationToken(null);
            }
            userRepository.save(user);
        } else {
            // Create new user
            user = new User();
            user.setEmail(email);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setPassword(""); // No password for OAuth users
            user.setRole(Role.USER);
            user.setAuthProvider(provider);
            user.setEmailVerified(true); // OAuth = already verified
            user = userRepository.save(user);
        }

        // Generate JWT
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

        // Redirect to frontend with token info
        String redirectUrl = frontendUrl + "/login?token=" + URLEncoder.encode(token, StandardCharsets.UTF_8)
                + "&userId=" + user.getId()
                + "&email=" + URLEncoder.encode(user.getEmail(), StandardCharsets.UTF_8)
                + "&role=" + user.getRole().name()
                + "&firstName=" + URLEncoder.encode(user.getFirstName(), StandardCharsets.UTF_8);

        if (user.getCompany() != null) {
            redirectUrl += "&companyId=" + user.getCompany().getId();
        }

        getRedirectStrategy().sendRedirect(request, response, redirectUrl);
    }
}
