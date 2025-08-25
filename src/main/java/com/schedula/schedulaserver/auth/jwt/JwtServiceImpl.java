package com.schedula.schedulaserver.auth.jwt;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSObject;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.schedula.schedulaserver.auth.properties.JwtProperties;
import com.schedula.schedulaserver.auth.role.Permission;
import com.schedula.schedulaserver.commons.exception.TokenGenerationException;
import com.schedula.schedulaserver.user.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class JwtServiceImpl implements JwtService {

    private final JwtProperties jwtProperties;

    @Override
    public String generateAccessToken(User user, Duration expiration) {
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);

        Instant now = Instant.now();

        JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                .subject(user.getId())
                .claim("username", user.getUsername())
                .claim("authorities", getAuthorities(user))
                .issuer("schedula.com")
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plus(expiration)))
                .build();

        Payload payload = new Payload(claimsSet.toJSONObject());

        JWSObject jwsObject = new JWSObject(header, payload);

        try {
            jwsObject.sign(new MACSigner(jwtProperties.getSecretKey().getBytes()));
            return jwsObject.serialize();
        } catch (Exception e) {
            log.error("Failed to generate access token", e);
            throw new TokenGenerationException("access token");
        }
    }

    @Override
    public String generateRefreshToken(User user, Duration expiration) {
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);

        Instant now = Instant.now();

        JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                .subject(user.getId())
                .claim("token_type", "refresh")
                .issuer("schedula.com")
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plus(expiration)))
                .build();

        Payload payload = new Payload(claimsSet.toJSONObject());

        JWSObject jwsObject = new JWSObject(header, payload);

        try {
            jwsObject.sign(new MACSigner(jwtProperties.getSecretKey().getBytes()));
            return jwsObject.serialize();
        } catch (Exception e) {
            log.error("Failed to generate refresh token", e);
            throw new TokenGenerationException("refresh token");
        }
    }

    @Override
    public boolean verifyToken(String token) {
        try {
            JWSVerifier verifier = new MACVerifier(jwtProperties.getSecretKey().getBytes());

            SignedJWT signedJWT = SignedJWT.parse(token);

            Date expiration = signedJWT.getJWTClaimsSet().getExpirationTime();

            if (!signedJWT.verify(verifier) || expiration == null) {
                return false;
            }

            return new Date().before(expiration);
        } catch (ParseException | JOSEException e) {
            return false;
        }
    }

    @Override
    public String extractSubjectFromToken(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            JWTClaimsSet claimsSet = signedJWT.getJWTClaimsSet();
            return claimsSet.getStringClaim("sub");
        } catch (ParseException e) {
            log.error("Failed to parse token", e);
            throw new TokenGenerationException("Failed to extract username from token");
        }
    }

    private List<String> getAuthorities(User user) {
        return user.getRoles().stream()
                .flatMap(role -> {
                    var permissions = role.getPermissions().stream()
                            .map(Permission::getName);
                    return Stream.concat(Stream.of("ROLE_" + role.getName()), permissions);
                })
                .toList();
    }
}
