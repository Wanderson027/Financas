package com.wanderson.financas.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private String accessToken = "dev-token";
    private String timezone = "America/Sao_Paulo";
    private String cookieName = "financas_acesso";
    private int cookieMaxAgeDays = 365;
    private boolean cookieSecure = false;

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public String getCookieName() {
        return cookieName;
    }

    public void setCookieName(String cookieName) {
        this.cookieName = cookieName;
    }

    public int getCookieMaxAgeDays() {
        return cookieMaxAgeDays;
    }

    public void setCookieMaxAgeDays(int cookieMaxAgeDays) {
        this.cookieMaxAgeDays = cookieMaxAgeDays;
    }

    public boolean isCookieSecure() {
        return cookieSecure;
    }

    public void setCookieSecure(boolean cookieSecure) {
        this.cookieSecure = cookieSecure;
    }
}
