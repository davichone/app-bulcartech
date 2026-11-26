package com.bulcartech.web.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordPolicyTest {
    private final PasswordPolicy policy=new PasswordPolicy();
    @Test void acceptsShorterMixedPasswordsAndRejectsMissingCharacterTypes() {
        assertTrue(policy.accepts("Roca!82","operador"));
        for (String value:new String[]{"abcdefghi!2", "ABCDEFGHI!2", "Abcdefghij!", "Abcdefghij2", "Password!2Xx", "Operador!2Aa"})
            assertFalse(policy.accepts(value,"operador"),value);
    }
    @Test void newPasswordsAcceptAtMostTwelveCharactersWhileLoginSupportsExistingPasswords() {
        assertTrue(policy.accepts("Aa1!"+"x".repeat(8),"operador"));
        assertFalse(policy.accepts("Aa1!"+"x".repeat(9),"operador"));
        assertTrue(policy.acceptsLogin("Roca!82","operador"));
        assertTrue(policy.acceptsLogin("Aa1!"+"x".repeat(60),"operador"));
        assertFalse(policy.acceptsLogin("Aa1!"+"x".repeat(61),"operador"));
        assertFalse(policy.acceptsLogin("Aa1!"+"á".repeat(35),"operador"));
        assertFalse(policy.accepts("Aa1!x\n","operador"));
        assertFalse(policy.accepts(null,"operador"));
    }
}
