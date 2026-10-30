package com.bulcartech.web.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LoginAttemptServiceTest {
    private final org.springframework.jdbc.core.JdbcTemplate jdbc = database();
    private final MutableClock clock = new MutableClock();
    private LoginAttemptService service() {
        var service = new LoginAttemptService(jdbc, clock); service.initialize(); return service;
    }
    private static org.springframework.jdbc.core.JdbcTemplate database() {
        var jdbc = new org.springframework.jdbc.core.JdbcTemplate(new org.springframework.jdbc.datasource.DriverManagerDataSource(
                "jdbc:h2:mem:login-"+java.util.UUID.randomUUID()+";MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "sa", ""));
        jdbc.execute("create schema seguridad"); return jdbc;
    }
    private static class MutableClock extends java.time.Clock {
        java.time.Instant now = java.time.Instant.parse("2026-10-29T12:00:00Z");
        public java.time.ZoneId getZone() { return java.time.ZoneOffset.UTC; }
        public java.time.Clock withZone(java.time.ZoneId zone) { return this; }
        public java.time.Instant instant() { return now; }
        void advance(long seconds) { now = now.plusSeconds(seconds); }
    }
    @Test void blocksOnlyAfterFiveFailuresAndSuccessClearsTheCounter() {
        var service = service();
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

    @Test void countersSurviveServiceRecreationAndExpiredRowsAreCleaned() {
        var first=service(); for(int i=0;i<5;i++) first.loginFailed("client");
        assertTrue(service().isBlocked("client"));
        clock.advance(901); first.cleanup();
        assertEquals(0, jdbc.queryForObject("select count(*) from seguridad.login_attempts",Integer.class));
        assertEquals(5, first.getRemainingAttempts("client"));
    }

    @Test void blockDurationStartsAtTheFifthFailureRatherThanTheFirst() {
        var service=service(); for(int i=0;i<4;i++) service.loginFailed("client");
        clock.advance(899); service.loginFailed("client"); clock.advance(2);
        assertTrue(service.isBlocked("client"));
        clock.advance(899); assertFalse(service.isBlocked("client"));
        service.loginFailed("client"); assertEquals(4,service.getRemainingAttempts("client"));
    }
}
