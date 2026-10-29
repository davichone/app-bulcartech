package com.bulcartech.web.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LoginAttemptServiceTest {
    @Test void blocksOnlyAfterFiveFailuresAndSuccessClearsTheCounter() {
        var service = new LoginAttemptService();
        assertEquals(5, service.getRemainingAttempts("user"));
        for (int i = 1; i < 5; i++) {
            service.loginFailed("user");
            assertFalse(service.isBlocked("user"));
            assertEquals(5 - i, service.getRemainingAttempts("user"));
        }
        service.loginFailed("user");
        assertTrue(service.isBlocked("user"));
        assertEquals(0, service.getRemainingAttempts("user"));
        assertFalse(service.isBlocked("other"));
        service.loginSucceeded("user");
        assertFalse(service.isBlocked("user"));
        assertEquals(5, service.getRemainingAttempts("user"));
    }
}
