package com.bulcartech.web.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordPolicyTest {
    private final PasswordPolicy policy=new PasswordPolicy();
    @Test void acceptsLongMixedPasswordsAndRejectsMissingCharacterTypes() {
        assertTrue(policy.accepts("Roca!Luna82Firme7","operador"));
        for (String value:new String[]{"Abc!23", "abcdefghijklmnop!2", "ABCDEFGHIJKLMNOP!2", "Abcdefghijklmnop!", "Abcdefghijklmnop2", "Password!2026Fuerte", "Operador!2026Seguro"})
            assertFalse(policy.accepts(value,"operador"),value);
    }
    @Test void enforcesCharacterAndBcryptByteBoundariesWithoutTruncation() {
        assertTrue(policy.accepts("Aa1!"+"x".repeat(8),"operador"));
        assertFalse(policy.accepts("Aa1!"+"x".repeat(7),"operador"));
        assertTrue(policy.accepts("Aa1!"+"x".repeat(60),"operador"));
        assertFalse(policy.accepts("Aa1!"+"x".repeat(61),"operador"));
        assertFalse(policy.accepts("Aa1!"+"á".repeat(35),"operador"));
        assertFalse(policy.accepts("Aa1!abcdefghijk\n","operador"));
        assertFalse(policy.accepts(null,"operador"));
    }
}
