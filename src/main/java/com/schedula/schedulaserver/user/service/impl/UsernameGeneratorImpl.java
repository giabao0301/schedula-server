package com.schedula.schedulaserver.user.service.impl;

import com.schedula.schedulaserver.user.UserRepository;
import com.schedula.schedulaserver.user.service.UsernameGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsernameGeneratorImpl implements UsernameGenerator {

    private final UserRepository userRepository;

    @Override
    public String generateFromEmail(String email) {
        String base = extractEmailPrefix(email);
        String candidate = base;

        int suffix = 1;
        while (userRepository.existsByUsername(candidate)) {
            candidate = base + suffix;
            suffix++;
        }

        return candidate;
    }

    private String extractEmailPrefix(String email) {
        int atIndex = email.indexOf('@');
        if (atIndex > 0) {
            return normalize(email.substring(0, atIndex));
        }
        throw new IllegalArgumentException("Invalid email: " + email);
    }

    private String normalize(String input) {
        return input.toLowerCase().replaceAll("[^a-z0-9._-]", "");
    }
}
