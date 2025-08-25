package com.schedula.schedulaserver.auth.service;

import com.schedula.schedulaserver.auth.dto.response.TokenResponse;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Optional;

public interface CookieService {
    Optional<String> getCookieValue(Cookie[] cookies, String name);
    Cookie createCookie(String name, String value, int maxAge, boolean secure, boolean httpOnly, String path);
    Cookie createHttpOnlyCookie(String name, String value, int maxAge);
    void addTokensToHttpOnlyCookie(TokenResponse tokens, HttpServletResponse response);
    void removeTokensFromHttpOnlyCookie(HttpServletResponse response);
}
