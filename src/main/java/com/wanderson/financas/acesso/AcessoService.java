package com.wanderson.financas.acesso;

import com.wanderson.financas.config.AppProperties;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;

@Service
public class AcessoService {

    private final AppProperties appProperties;

    public AcessoService(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    public boolean liberarSeValido(HttpServletRequest request, HttpServletResponse response) {
        String tokenEsperado = appProperties.getAccessToken();
        if (!StringUtils.hasText(tokenEsperado)) {
            return false;
        }

        String tokenQuery = request.getParameter("k");
        if (tokenValido(tokenQuery, tokenEsperado)) {
            gravarCookie(response, tokenEsperado);
            return true;
        }

        return cookieValido(request, tokenEsperado);
    }

    private boolean cookieValido(HttpServletRequest request, String tokenEsperado) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return false;
        }

        return Arrays.stream(cookies)
                .filter(cookie -> appProperties.getCookieName().equals(cookie.getName()))
                .map(Cookie::getValue)
                .anyMatch(valor -> tokenValido(valor, tokenEsperado));
    }

    private void gravarCookie(HttpServletResponse response, String token) {
        Cookie cookie = new Cookie(appProperties.getCookieName(), token);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(appProperties.getCookieMaxAgeDays() * 24 * 60 * 60);
        cookie.setSecure(appProperties.isCookieSecure());
        response.addCookie(cookie);
    }

    private boolean tokenValido(String informado, String esperado) {
        if (!StringUtils.hasText(informado) || !StringUtils.hasText(esperado)) {
            return false;
        }
        byte[] a = informado.getBytes(StandardCharsets.UTF_8);
        byte[] b = esperado.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(a, b);
    }
}
