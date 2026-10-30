package com.bulcartech.web.security;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.sql.init.dependency.DependsOnDatabaseInitialization;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.context.annotation.DependsOn;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Timestamp;
import java.time.*;
import java.util.HexFormat;

/** Persistent, expiring counters shared by application instances. Raw IPs are not stored. */
@Service
@DependsOnDatabaseInitialization
@DependsOn("entityManagerFactory")
public class LoginAttemptService {
    public static final int MAX_ATTEMPTS = 5;
    public static final long BLOCK_DURATION_SECONDS = 15 * 60;
    private final JdbcTemplate jdbc;
    private final Clock clock;

    @Autowired
    public LoginAttemptService(JdbcTemplate jdbc) { this(jdbc, Clock.systemUTC()); }
    public LoginAttemptService(JdbcTemplate jdbc, Clock clock) { this.jdbc = jdbc; this.clock = clock; }

    @PostConstruct
    public void initialize() {
        new ResourceDatabasePopulator(new ClassPathResource("bd/login-attempts.sql")).execute(jdbc.getDataSource());
    }

    public void loginSucceeded(String key) { jdbc.update("delete from seguridad.login_attempts where client_key=?", hash(key)); }

    public void loginFailed(String key) {
        String hashed = hash(key);
        Instant now = clock.instant();
        if (increment(hashed, now) > 0) return;
        try {
            jdbc.update("insert into seguridad.login_attempts(client_key,attempts,first_attempt_at,expires_at) values (?,1,?,?)",
                    hashed, Timestamp.from(now), Timestamp.from(now.plusSeconds(BLOCK_DURATION_SECONDS)));
        } catch (DuplicateKeyException exception) { increment(hashed, now); }
    }

    private int increment(String key, Instant now) {
        Timestamp time = Timestamp.from(now), deadline = Timestamp.from(now.plusSeconds(BLOCK_DURATION_SECONDS));
        return jdbc.update("""
            update seguridad.login_attempts set
              attempts=case when expires_at<=? then 1 when attempts<5 then attempts+1 else attempts end,
              first_attempt_at=case when expires_at<=? then ? else first_attempt_at end,
              blocked_until=case when expires_at<=? then null when attempts>=4 then coalesce(blocked_until,?) else null end,
              expires_at=case when expires_at<=? then ? when attempts>=4 then coalesce(blocked_until,?) else expires_at end
            where client_key=?
            """, time, time, time, time, deadline, time, deadline, deadline, key);
    }

    public boolean isBlocked(String key) {
        return jdbc.query("select blocked_until from seguridad.login_attempts where client_key=? and expires_at>?",
                (row, index) -> row.getTimestamp(1), hash(key), Timestamp.from(clock.instant()))
                .stream().anyMatch(until -> until != null && until.toInstant().isAfter(clock.instant()));
    }

    public int getRemainingAttempts(String key) {
        return jdbc.query("select attempts from seguridad.login_attempts where client_key=? and expires_at>?",
                (row,index) -> Math.max(0,MAX_ATTEMPTS-row.getInt(1)), hash(key), Timestamp.from(clock.instant()))
                .stream().findFirst().orElse(MAX_ATTEMPTS);
    }

    @Scheduled(fixedDelayString="${security.login.cleanup-ms:60000}")
    public void cleanup() { jdbc.update("delete from seguridad.login_attempts where expires_at<=?", Timestamp.from(clock.instant())); }

    private String hash(String key) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest((key == null ? "unknown" : key).getBytes(StandardCharsets.UTF_8))); }
        catch (java.security.NoSuchAlgorithmException exception) { throw new IllegalStateException(exception); }
    }
}
