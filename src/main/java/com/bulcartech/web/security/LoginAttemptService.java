package com.bulcartech.web.security;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Servicio defensivo contra ataques de fuerza bruta y diccionario en el inicio de sesión.
 * Bloquea temporalmente direcciones IP o usuarios tras exceder el límite de intentos fallidos.
 */
@Service
public class LoginAttemptService {

    public static final int MAX_ATTEMPTS = 5;
    public static final long BLOCK_DURATION_SECONDS = 15 * 60; // 15 minutos

    private static class AttemptRecord {
        int attempts;
        Instant firstAttemptAt;
        Instant blockedUntil;

        AttemptRecord() {
            this.attempts = 1;
            this.firstAttemptAt = Instant.now();
            this.blockedUntil = null;
        }
    }

    private final Map<String, AttemptRecord> attemptsCache = new ConcurrentHashMap<>();

    public void loginSucceeded(String key) {
        attemptsCache.remove(key);
    }

    public void loginFailed(String key) {
        Instant now = Instant.now();
        attemptsCache.compute(key, (k, record) -> {
            if (record == null) {
                return new AttemptRecord();
            }

            // Si el registro previo expiró hace más del tiempo de bloqueo, reiniciar
            if (record.blockedUntil != null && now.isAfter(record.blockedUntil)) {
                return new AttemptRecord();
            }
            if (record.blockedUntil == null && now.isAfter(record.firstAttemptAt.plusSeconds(BLOCK_DURATION_SECONDS))) {
                return new AttemptRecord();
            }

            record.attempts++;
            if (record.attempts >= MAX_ATTEMPTS) {
                record.blockedUntil = now.plusSeconds(BLOCK_DURATION_SECONDS);
            }
            return record;
        });
    }

    public boolean isBlocked(String key) {
        AttemptRecord record = attemptsCache.get(key);
        if (record == null) {
            return false;
        }

        Instant now = Instant.now();
        if (record.blockedUntil != null) {
            if (now.isBefore(record.blockedUntil)) {
                return true;
            } else {
                // El bloqueo ya expiró
                attemptsCache.remove(key);
                return false;
            }
        }
        return false;
    }

    public int getRemainingAttempts(String key) {
        AttemptRecord record = attemptsCache.get(key);
        if (record == null) {
            return MAX_ATTEMPTS;
        }
        return Math.max(0, MAX_ATTEMPTS - record.attempts);
    }
}

