package com.schedula.schedulaserver.auth;

import com.schedula.schedulaserver.auth.dto.request.LoginRequest;
import com.schedula.schedulaserver.auth.dto.request.RegistrationRequest;
import com.schedula.schedulaserver.auth.dto.response.LoginResponse;
import com.schedula.schedulaserver.auth.dto.response.TokenResponse;
import com.schedula.schedulaserver.auth.event.UserVerificationEvent;
import com.schedula.schedulaserver.auth.jwt.JwtService;
import com.schedula.schedulaserver.auth.properties.JwtProperties;
import com.schedula.schedulaserver.auth.service.TokenCacheService;
import com.schedula.schedulaserver.commons.exception.LoginException;
import com.schedula.schedulaserver.commons.exception.RefreshTokenException;
import com.schedula.schedulaserver.commons.exception.RegistrationException;
import com.schedula.schedulaserver.email.service.EmailValidationService;
import com.schedula.schedulaserver.user.User;
import com.schedula.schedulaserver.user.UserService;
import com.schedula.schedulaserver.user.dto.response.UserProfileResponse;
import com.schedula.schedulaserver.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final EmailValidationService emailValidationService;
    private final UserService userService;
    private final TokenCacheService tokenCacheService;
    private final ApplicationEventPublisher eventPublisher;
    private final PasswordEncoder passwordEncoder;

    private static final int TOKEN_EXPIRATION_MINUTES = 5;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final JwtProperties jwtProperties;

    @Override
    public String register(RegistrationRequest request) {
//        if (!emailValidationService.validateEmail(request.getEmail())) {
//            throw new UserRegistrationException("Email doesn't exist");
//        }

        userService.createUser(request);

        String token = UUID.randomUUID().toString();
        sendVerificationEmail(request.getEmail(), token, request.getFullName());

        return "Please check your email to verify your account";
    }

    @Override
    public String verifyEmail(String token) {
        if (!tokenCacheService.isTokenValid(token)) {
            throw new RegistrationException("Invalid token");
        }

        String email = tokenCacheService.getEmailByToken(token);
        userService.activateUserByEmail(email);

        tokenCacheService.deleteToken(email);

        log.info("Email {} has been verified successfully", email);
        return "Email has been verified successfully";
    }

    @Override
    public String resendVerificationEmail(String email) {
        User user = userService.getUserByEmail(email);

        if (Boolean.TRUE.equals(user.getActive())) {
            throw new RegistrationException("User is already verified");
        }

        String token = UUID.randomUUID().toString();
        sendVerificationEmail(user.getEmail(), token, user.getFullName());

        log.info("Resent verification email to {}", email);
        return "Verification email has been resent";
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        log.info("Login attempt for user: {}", request.identifier());

        User user = userService.getUserByIdentifier(request.identifier())
                .orElseThrow(() -> new LoginException("User not found"));

        if (Boolean.FALSE.equals(user.getActive())) {
            log.warn("User {} is not active", request.identifier());
            throw new LoginException("User is not active");
        }

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            log.warn("Invalid password attempt for user: {}", request.identifier());
            throw new LoginException("Invalid credentials");
        }

        TokenResponse tokenResponse = assignTokens(user);

        UserProfileResponse userProfileResponse = userMapper.toUserProfileResponse(user);

        log.info("User {} logged in successfully", request.identifier());

        return new LoginResponse(
                tokenResponse,
                userProfileResponse
        );
    }

    @Override
    public TokenResponse assignTokens(User user) {
        log.info("Assigning tokens for user: {}", user.getEmail());

        String accessToken = jwtService.generateAccessToken(user, Duration.ofMinutes(15));
        String refreshToken = jwtService.generateRefreshToken(user, Duration.ofDays(7));

        log.info("Tokens assigned for user: {}", user.getEmail());
        return new TokenResponse(
                accessToken,
                refreshToken
        );
    }

    @Override
    public TokenResponse refreshToken(String refreshToken) {
        if (!jwtService.verifyToken(refreshToken)) {
            throw new RefreshTokenException("Invalid or expired refresh token");
        }

        String userId = jwtService.extractSubjectFromToken(refreshToken);
        User user = userService.getUserById(userId);

        String newAccessToken = jwtService.generateAccessToken(user, jwtProperties.getAccessTokenExp());
        String newRefreshToken = jwtService.generateRefreshToken(user, jwtProperties.getRefreshTokenExp());

        return TokenResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .build();
    }

    private void sendVerificationEmail(String email, String token, String fullName) {
        assignVerificationToken(token, email);
        eventPublisher.publishEvent(new UserVerificationEvent(
                email,
                fullName,
                token)
        );
    }

    private void assignVerificationToken(String token, String email) {
        tokenCacheService.cacheToken(token, email, TOKEN_EXPIRATION_MINUTES);
        log.info("Assigning verification token {} to email {}", token, email);
    }
}
