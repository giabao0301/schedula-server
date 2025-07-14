package com.schedula.schedulaserver.auth;

import com.schedula.schedulaserver.auth.dto.request.LoginRequest;
import com.schedula.schedulaserver.auth.dto.request.RegistrationRequest;
import com.schedula.schedulaserver.auth.dto.response.LoginResponse;
import com.schedula.schedulaserver.user.dto.response.UserProfileResponse;
import org.springframework.web.bind.annotation.RequestBody;

public interface AuthService {
    String register(RegistrationRequest registrationRequest);
    String verifyEmail(String token);
    String resendVerificationEmail(String email);
    LoginResponse login(LoginRequest loginRequest);
}
