package com.schedula.schedulaserver.user;

import com.schedula.schedulaserver.auth.dto.request.RegistrationRequest;

import java.util.Optional;

public interface UserService {
    void createUser(RegistrationRequest request);
    User getUserByEmail(String email);
    User getUserById(String id);
    void activateUserByEmail(String email);
    Optional<User> getUserByIdentifier(String identifier);
}
