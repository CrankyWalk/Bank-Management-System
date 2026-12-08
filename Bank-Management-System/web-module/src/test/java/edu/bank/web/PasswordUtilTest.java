package edu.bank.web;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Unit tests for password hashing and verification used by servlet authentication. */
class PasswordUtilTest {
    @Test
    void generatedHashVerifiesOriginalPassword() throws Exception {
        char[] password = "Demo-Only-Password-42".toCharArray();
        String stored = PasswordUtil.hash(password);

        assertTrue(stored.startsWith("pbkdf2$"));
        assertTrue(PasswordUtil.verify(password, stored));
    }

    @Test
    void generatedHashRejectsDifferentPassword() throws Exception {
        String stored = PasswordUtil.hash("Correct-Demo-Password".toCharArray());

        assertFalse(PasswordUtil.verify("Wrong-Demo-Password".toCharArray(), stored));
    }

    @Test
    void malformedStoredValueIsRejected() throws Exception {
        assertFalse(PasswordUtil.verify("anything".toCharArray(), "not-a-valid-hash"));
    }
}
