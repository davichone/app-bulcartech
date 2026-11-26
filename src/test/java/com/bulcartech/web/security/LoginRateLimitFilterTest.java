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

    @Test void passwordsMissingRequiredCharacterTypesCannotReachAuthentication() throws Exception {
        var chain = new MockFilterChain();
        new LoginRateLimitFilter(org.mockito.Mockito.mock(LoginAttemptService.class)).doFilter(request("admin", "123"), new MockHttpServletResponse(), chain);
        assertNull(chain.getRequest());
    }

    @Test void newShorterAndExistingLongerPasswordsReachAuthentication() throws Exception {
        for (String password : new String[]{"Roca!82", "Roca!Luna82Firme7"}) {
            var chain = new MockFilterChain();
            new LoginRateLimitFilter(org.mockito.Mockito.mock(LoginAttemptService.class)).doFilter(request("admin", password), new MockHttpServletResponse(), chain);
            assertNotNull(chain.getRequest());
        }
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
