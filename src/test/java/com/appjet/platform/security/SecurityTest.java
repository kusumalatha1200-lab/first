package com.appjet.platform.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Guards the security primitives behind registration, login and the contact form. */
class SecurityTest {

    @Test
    void passwordHashesAreSaltedAndVerifiable() {
        String hash = Passwords.hash("Demo1234");
        assertNotNull(hash);
        assertTrue(hash.startsWith("pbkdf2$"), "hash must carry its algorithm marker");
        assertTrue(Passwords.verify("Demo1234", hash));
        assertFalse(Passwords.verify("demo1234", hash));
        assertNotEquals(hash, Passwords.hash("Demo1234"), "each hash uses a fresh salt");
    }

    @Test
    void malformedHashesNeverVerify() {
        assertFalse(Passwords.verify("Demo1234", ""));
        assertFalse(Passwords.verify("Demo1234", "pbkdf2$broken"));
        assertFalse(Passwords.verify(null, null));
    }

    @Test
    void emailValidationRejectsObviousMistakes() {
        assertNull(Validation.email("ava@nova.app"));
        assertNotNull(Validation.email("ava@nova"));
        assertNotNull(Validation.email("ava nova.app"));
        assertNotNull(Validation.email(""));
    }

    @Test
    void passwordRulesRequireLengthAndMixedCharacters() {
        assertNull(Validation.password("Nova1234"));
        assertNotNull(Validation.password("short1"));
        assertNotNull(Validation.password("alllowercaseonly"));
        assertNotNull(Validation.password("12345678"));
    }

    @Test
    void contactFieldsRejectEmptyOrOversizedInput() {
        assertNull(Validation.name("Ava Bennett"));
        assertNotNull(Validation.name("A"));
        assertNull(Validation.message("Hello team, I would like a demo of Nova."));
        assertNotNull(Validation.message("too short"));
    }
}
