package com.schedula.schedulaserver.user;

import com.schedula.schedulaserver.auth.role.Role;
import com.schedula.schedulaserver.auth.dto.request.RegistrationRequest;
import com.schedula.schedulaserver.auth.role.RoleService;
import com.schedula.schedulaserver.commons.enumeration.UserRole;
import com.schedula.schedulaserver.commons.exception.ResourceAlreadyExistsException;
import com.schedula.schedulaserver.commons.exception.ResourceNotFoundException;
import com.schedula.schedulaserver.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.swing.text.html.Option;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void createUser(RegistrationRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResourceAlreadyExistsException("Email address already in use");
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ResourceAlreadyExistsException("Username already exists");
        }

        User user = userMapper.toUser(request);

        user.setPassword(passwordEncoder.encode(request.getPassword()));

        Role userRole = roleService.getRoleByName(UserRole.USER.name());
        user.setRoles(Set.of(userRole));
        user.setActive(false);
        userRepository.save(user);

        log.info("User {} signed up successfully with inactive status", request.getUsername());
    }

    @Override
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User" + "email" + email));
    }

    @Override
    public User getUserById(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
    }

    @Override
    public void activateUserByEmail(String email) {
        userRepository.activateUserByEmail(email);
    }

    @Override
    public Optional<User> getUserByIdentifier(String identifier) {
        Optional<User> userWithUsername = userRepository.findByUsername(identifier);
        Optional<User> userWithEmail = userRepository.findByEmail(identifier);

        return userWithUsername.or(() -> userWithEmail);
    }
}
