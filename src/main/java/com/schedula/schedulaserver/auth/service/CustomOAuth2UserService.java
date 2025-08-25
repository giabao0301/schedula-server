package com.schedula.schedulaserver.auth.service;

import com.schedula.schedulaserver.auth.dto.response.CustomOAuth2User;
import com.schedula.schedulaserver.auth.role.Role;
import com.schedula.schedulaserver.auth.role.RoleService;
import com.schedula.schedulaserver.commons.enumeration.UserRole;
import com.schedula.schedulaserver.user.User;
import com.schedula.schedulaserver.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class CustomOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private final OAuth2UserService<OAuth2UserRequest, OAuth2User> delegate = new DefaultOAuth2UserService();
    private final UserRepository userRepository;
    private final RoleService roleService;

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauth2User = delegate.loadUser(userRequest);
        String email = oauth2User.getAttribute("email");
        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        log.info("OAuth2 login request from provider: {} with email: {}", registrationId, email);

        User user = userRepository.findByEmail(email).orElseGet(() -> {
            log.info("No existing user found with email: {}. Creating new user...", email);

            Role role = roleService.getRoleByName(UserRole.USER.name());
            return userRepository.save(User.builder()
                    .email(email)
                    .username(email)
                    .fullName(oauth2User.getAttribute("name"))
                    .avatarUrl(oauth2User.getAttribute("picture"))
                    .timeZone("UTC")
                    .active(true)
                    .roles(Set.of(role))
                    .oauthId(registrationId)
                    .build());
        });

        return new CustomOAuth2User(user, oauth2User.getAuthorities());
    }
}
