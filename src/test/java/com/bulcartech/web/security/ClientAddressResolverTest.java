package com.bulcartech.web.security;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import static org.junit.jupiter.api.Assertions.*;

class ClientAddressResolverTest {
    @Test void ignoresSpoofedHeadersFromUntrustedClients() {
        var request = new MockHttpServletRequest(); request.setRemoteAddr("203.0.113.10");
        request.addHeader("X-Forwarded-For", "1.2.3.4");
        assertEquals("203.0.113.10",new ClientAddressResolver("").resolve(request));
    }
    @Test void readsTheFirstUntrustedHopFromTheRight() {
        var request = new MockHttpServletRequest(); request.setRemoteAddr("127.0.0.1");
        request.addHeader("X-Forwarded-For", "1.2.3.4, 203.0.113.10");
        assertEquals("203.0.113.10",new ClientAddressResolver("127.0.0.1/32").resolve(request));
    }
}
