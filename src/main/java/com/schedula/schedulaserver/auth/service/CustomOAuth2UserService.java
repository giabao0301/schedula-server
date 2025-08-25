package com.goldenowl.schedula.auth.service;

import com.goldenowl.schedula.auth.entity.CustomOAuth2User;
import com.goldenowl.schedula.auth.entity.RoleEntity;
import com.goldenowl.schedula.auth.enumeration.UserDefaultType;
import com.goldenowl.schedula.availability.repository.AvailabilityRepository;
import com.goldenowl.schedula.availability.service.AvailabilityService;
import com.goldenowl.schedula.user.entity.UserEntity;
import com.goldenowl.schedula.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Custom implementation of OAuth2UserService to handle user registration and login
 * using third-party OAuth2 providers like Google or GitHub.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class CustomOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private final OAuth2UserService<OAuth2UserRequest, OAuth2User> delegate = new DefaultOAuth2UserService();
    private final UserRepository userRepository;
    private final RoleService roleService;
    private final AvailabilityService availabilityService;
    private final AvailabilityRepository availabilityRepository;

    /**
     * Loads the user details from the OAuth2 provider and registers the user if they do not exist.
     *
     * @param userRequest the OAuth2UserRequest containing the client registration and access token
     * @return an instance of CustomOAuth2User containing user details and authorities
     * @throws OAuth2AuthenticationException if there is an error during authentication
     */
    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauth2User = delegate.loadUser(userRequest);
        String email = oauth2User.getAttribute("email");
        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        log.info("OAuth2 login request from provider: {} with email: {}", registrationId, email);

        UserEntity user = userRepository.findByEmail(email).orElseGet(() -> {
            log.info("No existing user found with email: {}. Creating new user...", email);

            RoleEntity role = roleService.getRoleByName(UserDefaultType.USER.name());
            return userRepository.save(UserEntity.builder()
                    .email(email)
                    .username(email)
                    .name(oauth2User.getAttribute("name"))
                    .roles(Set.of(role))
                    .oauthId(registrationId)
                    .build());
        });

        if (!availabilityRepository.existsByUserId(user.getId())) {
            log.info("No availability found for user: {}. Saving default availability...", user.getEmail());
            availabilityService.saveDefaultAvailabilityForUser(user);
        } else {
            log.info("User {} already has availability set.", user.getEmail());
        }

        return new CustomOAuth2User(user, oauth2User.getAuthorities());
    }
}
