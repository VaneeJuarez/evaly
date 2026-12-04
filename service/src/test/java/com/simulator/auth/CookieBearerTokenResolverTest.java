package com.simulator.auth;

import static org.assertj.core.api.Assertions.assertThat;

import com.simulator.auth.security.CookieBearerTokenResolver;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

class CookieBearerTokenResolverTest {

    private final CookieBearerTokenResolver resolver = new CookieBearerTokenResolver("EVALY_AUTH");

    @Test
    void readsTokenFromSessionCookie() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/auth/me");
        request.setCookies(new Cookie("OTHER", "x"), new Cookie("EVALY_AUTH", "jwt-value"));

        assertThat(resolver.resolve(request)).isEqualTo("jwt-value");
    }

    @Test
    void ignoresAuthorizationHeader() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/auth/me");
        request.addHeader("Authorization", "Bearer from-header");

        assertThat(resolver.resolve(request)).isNull();
    }

    @Test
    void returnsNullOnPublicAuthEndpointsSoStaleCookiesDoNotBlockLogin() {
        for (String path : new String[] {"/api/auth/login", "/api/auth/register", "/api/auth/logout", "/api/auth/csrf"}) {
            MockHttpServletRequest request = new MockHttpServletRequest("POST", path);
            request.setCookies(new Cookie("EVALY_AUTH", "expired-jwt"));

            assertThat(resolver.resolve(request)).as(path).isNull();
        }
    }

    @Test
    void returnsNullForBlankCookie() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/auth/me");
        request.setCookies(new Cookie("EVALY_AUTH", ""));

        assertThat(resolver.resolve(request)).isNull();
    }
}
