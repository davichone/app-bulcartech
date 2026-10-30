package com.bulcartech.web.security;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import static org.junit.jupiter.api.Assertions.*;

class LoginRateLimitFilterTest {
    @Test void emptyAndOversizedCredentialsAreRejectedBeforeAuthentication() throws Exception {
        for (String username : new String[]{"", "  ", "a".repeat(51)}) {
            var request = request(username, "123");
            var response = new MockHttpServletResponse();
            var chain = new MockFilterChain();
            new LoginRateLimitFilter(org.mockito.Mockito.mock(LoginAttemptService.class)).doFilter(request, response, chain);
            assertEquals("/login?error", response.getRedirectedUrl());
            assertNull(chain.getRequest());
        }
    }

    @Test void shortPasswordsCannotReachAuthentication() throws Exception {
        var chain = new MockFilterChain();
        new LoginRateLimitFilter(org.mockito.Mockito.mock(LoginAttemptService.class)).doFilter(request("admin", "123"), new MockHttpServletResponse(), chain);
        assertNull(chain.getRequest());
    }

    @Test void strongPasswordsReachAuthentication() throws Exception {
        var chain = new MockFilterChain();
        new LoginRateLimitFilter(org.mockito.Mockito.mock(LoginAttemptService.class)).doFilter(request("admin", "Roca!Luna82Firme7"), new MockHttpServletResponse(), chain);
        assertNotNull(chain.getRequest());
    }

    @Test void bcryptLimitIsMeasuredInUtf8Bytes() throws Exception {
        var response = new MockHttpServletResponse();
        var chain = new MockFilterChain();
        new LoginRateLimitFilter(org.mockito.Mockito.mock(LoginAttemptService.class)).doFilter(request("admin", "á".repeat(37)), response, chain);
        assertEquals("/login?error", response.getRedirectedUrl());
        assertNull(chain.getRequest());
    }

    private MockHttpServletRequest request(String username, String password) {
        var request = new MockHttpServletRequest("POST", "/login"); request.setServletPath("/login");
        request.setParameter("username", username); request.setParameter("password", password);
        return request;
    }
}
