package com.wanderson.financas.acesso;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AcessoInterceptor implements HandlerInterceptor {

    private final AcessoService acessoService;

    public AcessoInterceptor(AcessoService acessoService) {
        this.acessoService = acessoService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if (acessoService.liberarSeValido(request, response)) {
            return true;
        }

        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        request.getRequestDispatcher("/acesso-negado").forward(request, response);
        return false;
    }
}
