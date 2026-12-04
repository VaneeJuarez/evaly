package com.simulator.auth;

import static org.assertj.core.api.Assertions.assertThat;

import com.simulator.auth.security.OriginValidationFilter;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class OriginValidationFilterTest {

    private final OriginValidationFilter filter = new OriginValidationFilter(List.of("https://evaly.example.org"));

    private MockHttpServletResponse run(MockHttpServletRequest request) throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, new MockFilterChain());
        return response;
    }

    @Test
    void allowsUnsafeRequestFromAllowedOrigin() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/auth/login");
        request.addHeader("Origin", "https://evaly.example.org");

        assertThat(run(request).getStatus()).isEqualTo(200);
    }

    @Test
    void rejectsUnsafeRequestFromOtherOrigin() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/auth/login");
        request.addHeader("Origin", "https://attacker.example.com");

        MockHttpServletResponse response = run(request);
        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(response.getContentAsString()).contains("ORIGIN_NOT_ALLOWED");
    }

    @Test
    void rejectsNullOrigin() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("DELETE", "/api/x");
        request.addHeader("Origin", "null");

        assertThat(run(request).getStatus()).isEqualTo(403);
    }

    @Test
    void fallsBackToRefererWhenOriginIsMissing() throws Exception {
        MockHttpServletRequest allowed = new MockHttpServletRequest("POST", "/api/x");
        allowed.addHeader("Referer", "https://evaly.example.org/front-evaly/login");
        MockHttpServletRequest rejected = new MockHttpServletRequest("POST", "/api/x");
        rejected.addHeader("Referer", "https://attacker.example.com/page");

        assertThat(run(allowed).getStatus()).isEqualTo(200);
        assertThat(run(rejected).getStatus()).isEqualTo(403);
    }

    @Test
    void letsSafeMethodsAndRequestsWithoutOriginThrough() throws Exception {
        MockHttpServletRequest get = new MockHttpServletRequest("GET", "/api/x");
        get.addHeader("Origin", "https://attacker.example.com");
        MockHttpServletRequest noOrigin = new MockHttpServletRequest("POST", "/api/x");

        assertThat(run(get).getStatus()).isEqualTo(200);
        assertThat(run(noOrigin).getStatus()).isEqualTo(200);
    }
}
