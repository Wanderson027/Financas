package com.wanderson.financas.config;

import com.wanderson.financas.acesso.AcessoInterceptor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableConfigurationProperties(AppProperties.class)
public class AppConfig implements WebMvcConfigurer {

    private final AcessoInterceptor acessoInterceptor;

    public AppConfig(AcessoInterceptor acessoInterceptor) {
        this.acessoInterceptor = acessoInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(acessoInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/css/**", "/error", "/favicon.ico", "/acesso-negado", "/health");
    }
}
